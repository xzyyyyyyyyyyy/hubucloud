package com.hubu.cloud.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.hubu.cloud.entity.Announcement;
import com.hubu.cloud.repository.AnnouncementRepository;
import com.hubu.cloud.service.AnnouncementService;
import com.hubu.cloud.service.UnifiedImageService;

@Service
@CacheConfig(cacheNames = "announcement")
public class AnnouncementServiceImpl implements AnnouncementService {
    
    @Autowired
    private AnnouncementRepository announcementRepository;
    
    @Autowired
    private UnifiedImageService unifiedImageService;

    /**
     * 处理公告封面图片
     */
    private void processCoverImage(Announcement announcement) {
        try {
            if (StringUtils.hasText(announcement.getCoverImage()) && 
                announcement.getCoverImage().startsWith("data:image/")) {
                System.out.println("Service: 检测到Base64图片，开始处理");
                String imageUrl = unifiedImageService.saveBase64Image(announcement.getCoverImage());
                announcement.setCoverImage(imageUrl);
                System.out.println("Service: Base64图片处理完成，新URL: " + imageUrl);
            } else {
                System.out.println("Service: 无需处理封面图片");
            }
        } catch (Exception e) {
            System.err.println("Service: 处理封面图片失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("处理封面图片失败: " + e.getMessage(), e);
        }
    }
    
    // 用户端接口实现
    @Override
    @Cacheable(key = "'published_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<Announcement> getPublishedAnnouncements(Pageable pageable) {
        return announcementRepository.findPublishedAnnouncements(LocalDateTime.now(), pageable);
    }
    
    @Override
    @Cacheable(key = "'announcement_' + #id")
    public Announcement getAnnouncementById(Long id) {
        return announcementRepository.findByIdAndNotDeleted(id).orElse(null);
    }
    
    @Override
    @Cacheable(key = "'type_' + #type + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<Announcement> getAnnouncementsByType(String type, Pageable pageable) {
        return announcementRepository.findByType(type, LocalDateTime.now(), pageable);
    }
    
    @Override
    @Cacheable(key = "'priority_' + #priority + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<Announcement> getAnnouncementsByPriority(String priority, Pageable pageable) {
        return announcementRepository.findByPriority(priority, LocalDateTime.now(), pageable);
    }
    
    @Override
    public Page<Announcement> searchAnnouncements(String keyword, Pageable pageable) {
        return announcementRepository.searchAnnouncements(keyword, LocalDateTime.now(), pageable);
    }
    
    @Override
    @Cacheable(key = "'pinned'")
    public List<Announcement> getPinnedAnnouncements() {
        return announcementRepository.findPinnedAnnouncements(LocalDateTime.now());
    }
    
    @Override
    @Cacheable(key = "'popup'")
    public List<Announcement> getPopupAnnouncements() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30); // 默认30天内的弹窗
        return announcementRepository.findPopupAnnouncements(LocalDateTime.now(), cutoffDate);
    }
    
    @Override
    public List<Announcement> getRecentPopupAnnouncements(int hours) {
        LocalDateTime sinceDate = LocalDateTime.now().minusHours(hours);
        return announcementRepository.findRecentPopupAnnouncements(LocalDateTime.now(), sinceDate);
    }
    
    @Override
    @Transactional
    @CacheEvict(key = "'announcement_' + #id")
    public void incrementViewCount(Long id) {
        announcementRepository.incrementViewCount(id, LocalDateTime.now());
    }
    
    @Override
    @Transactional
    @CacheEvict(key = "'announcement_' + #id")
    public void incrementReadCount(Long id) {
        announcementRepository.incrementReadCount(id, LocalDateTime.now());
    }
    
    // 管理员接口实现
    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public Announcement createAnnouncement(Announcement announcement) {
        try {
            System.out.println("Service: 开始创建公告 - " + announcement.getTitle());
            
            // 处理封面图片
            System.out.println("Service: 开始处理封面图片");
            processCoverImage(announcement);
            System.out.println("Service: 封面图片处理完成");
            
            announcement.setCreatedAt(LocalDateTime.now());
            announcement.setUpdatedAt(LocalDateTime.now());
            
            if (announcement.getStatus() == null) {
                announcement.setStatus(0); // 默认为草稿
            }
            
            if (announcement.getStatus() == 1 && announcement.getPublishedAt() == null) {
                announcement.setPublishedAt(LocalDateTime.now());
            }
            
            System.out.println("Service: 开始保存到数据库");
            Announcement result = announcementRepository.save(announcement);
            System.out.println("Service: 保存成功，ID: " + result.getId());
            return result;
        } catch (Exception e) {
            System.err.println("Service: 创建公告失败 - " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("创建公告失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public Announcement updateAnnouncement(Announcement announcement) {
        // 处理封面图片
        processCoverImage(announcement);
        
        announcement.setUpdatedAt(LocalDateTime.now());
        
        // 如果状态改为发布且之前没有发布时间，设置发布时间
        if (announcement.getStatus() == 1 && announcement.getPublishedAt() == null) {
            announcement.setPublishedAt(LocalDateTime.now());
        }
        
        return announcementRepository.save(announcement);
    }
    
    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public void deleteAnnouncement(Long id) {
        announcementRepository.batchSoftDelete(List.of(id), LocalDateTime.now());
    }
    
    @Override
    public Page<Announcement> getAllAnnouncementsForAdmin(Pageable pageable) {
        return announcementRepository.findAllForAdmin(pageable);
    }
    
    @Override
    public Page<Announcement> getAnnouncementsByStatusForAdmin(Integer status, Pageable pageable) {
        return announcementRepository.findByStatusForAdmin(status, pageable);
    }
    
    @Override
    public Page<Announcement> searchAnnouncementsForAdmin(String keyword, Pageable pageable) {
        return announcementRepository.searchForAdmin(keyword, pageable);
    }
    
    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public void batchDeleteAnnouncements(List<Long> ids) {
        announcementRepository.batchSoftDelete(ids, LocalDateTime.now());
    }
    
    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        announcementRepository.batchUpdateStatus(ids, status, LocalDateTime.now());
    }
    
    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public void batchPublishAnnouncements(List<Long> ids) {
        announcementRepository.batchPublish(ids, LocalDateTime.now());
    }
    
    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public void publishAnnouncement(Long id) {
        Announcement announcement = announcementRepository.findById(id).orElse(null);
        if (announcement != null) {
            announcement.setStatus(1);
            announcement.setPublishedAt(LocalDateTime.now());
            announcement.setUpdatedAt(LocalDateTime.now());
            announcementRepository.save(announcement);
        }
    }
    
    @Override
    @Transactional
    @CacheEvict(allEntries = true)
    public void withdrawAnnouncement(Long id) {
        Announcement announcement = announcementRepository.findById(id).orElse(null);
        if (announcement != null) {
            announcement.setStatus(2); // 已撤回
            announcement.setUpdatedAt(LocalDateTime.now());
            announcementRepository.save(announcement);
        }
    }
    
    @Override
    public Map<String, Long> getAnnouncementStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        statistics.put("published", announcementRepository.countPublished());
        statistics.put("drafts", announcementRepository.countDrafts());
        statistics.put("popup", announcementRepository.countPopupAnnouncements());
        statistics.put("total", announcementRepository.count());
        return statistics;
    }
}

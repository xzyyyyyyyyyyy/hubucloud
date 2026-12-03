package com.hubu.cloud.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.entity.Announcement;

public interface AnnouncementService {
    
    // 用户端接口
    /**
     * 获取已发布的公告（分页）
     */
    Page<Announcement> getPublishedAnnouncements(Pageable pageable);
    
    /**
     * 根据ID获取公告详情
     */
    Announcement getAnnouncementById(Long id);
    
    /**
     * 根据类型获取公告
     */
    Page<Announcement> getAnnouncementsByType(String type, Pageable pageable);
    
    /**
     * 根据优先级获取公告
     */
    Page<Announcement> getAnnouncementsByPriority(String priority, Pageable pageable);
    
    /**
     * 搜索公告
     */
    Page<Announcement> searchAnnouncements(String keyword, Pageable pageable);
    
    /**
     * 获取置顶公告
     */
    List<Announcement> getPinnedAnnouncements();
    
    /**
     * 获取弹窗公告
     */
    List<Announcement> getPopupAnnouncements();
    
    /**
     * 获取最近的弹窗公告
     */
    List<Announcement> getRecentPopupAnnouncements(int hours);
    
    /**
     * 增加查看次数
     */
    void incrementViewCount(Long id);
    
    /**
     * 增加阅读次数
     */
    void incrementReadCount(Long id);
    
    // 管理员接口
    /**
     * 创建公告
     */
    Announcement createAnnouncement(Announcement announcement);
    
    /**
     * 更新公告
     */
    Announcement updateAnnouncement(Announcement announcement);
    
    /**
     * 删除公告（软删除）
     */
    void deleteAnnouncement(Long id);
    
    /**
     * 管理端获取公告列表
     */
    Page<Announcement> getAllAnnouncementsForAdmin(Pageable pageable);
    
    /**
     * 管理端根据状态获取公告
     */
    Page<Announcement> getAnnouncementsByStatusForAdmin(Integer status, Pageable pageable);
    
    /**
     * 管理端搜索公告
     */
    Page<Announcement> searchAnnouncementsForAdmin(String keyword, Pageable pageable);
    
    /**
     * 批量删除公告
     */
    void batchDeleteAnnouncements(List<Long> ids);
    
    /**
     * 批量更新公告状态
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
    
    /**
     * 批量发布公告
     */
    void batchPublishAnnouncements(List<Long> ids);
    
    /**
     * 发布公告
     */
    void publishAnnouncement(Long id);
    
    /**
     * 撤回公告
     */
    void withdrawAnnouncement(Long id);
    
    /**
     * 获取公告统计信息
     */
    Map<String, Long> getAnnouncementStatistics();
}

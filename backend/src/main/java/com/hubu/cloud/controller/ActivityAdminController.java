package com.hubu.cloud.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Activity;
import com.hubu.cloud.repository.ActivityRepository;
import com.hubu.cloud.security.UserPrincipal;
import com.hubu.cloud.service.UnifiedImageService;

/**
 * 活动管理控制器 - 管理员后台接口
 */
@RestController
@RequestMapping("/admin/activities")
public class ActivityAdminController {

    private static final String SUCCESS_KEY = "success";
    private static final String MESSAGE_KEY = "message";

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private UnifiedImageService unifiedImageService;

    /**
     * 处理活动Banner图片
     */
    private void processBannerImage(Activity activity) {
        if (StringUtils.hasText(activity.getBannerImage()) && 
            activity.getBannerImage().startsWith("data:image/")) {
            try {
                String imageUrl = unifiedImageService.saveBase64Image(activity.getBannerImage());
                activity.setBannerImage(imageUrl);
            } catch (Exception e) {
                throw new RuntimeException("处理Banner图片失败: " + e.getMessage());
            }
        }
    }

    /**
     * 获取活动列表（管理员）
     */
    @GetMapping
    public ResponseEntity<Page<Activity>> getAllActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status
    ) {
        try {
            Sort sort = Sort.by(sortDir.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Activity> activities;
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                activities = activityRepository.findByKeywordAndStatusAndDeleted(keyword, status != null ? status : 1, 0, pageable);
            } else if (category != null && !category.isEmpty() && !"all".equals(category)) {
                activities = activityRepository.findByCategoryAndStatusAndDeleted(category, status != null ? status : 1, 0, pageable);
            } else if (status != null) {
                activities = activityRepository.findByStatusAndDeleted(status, 0, pageable);
            } else {
                activities = activityRepository.findByDeleted(0, pageable);
            }
            
            return ResponseEntity.ok(activities);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 根据ID获取活动详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Activity> getActivity(@PathVariable Long id) {
        Optional<Activity> activity = activityRepository.findById(id);
        return activity.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 创建新活动
     */
    @PostMapping
    public ResponseEntity<Activity> createActivity(
            @RequestBody Activity activity,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            // 设置创建时间和更新时间
            activity.setCreatedAt(LocalDateTime.now());
            activity.setUpdatedAt(LocalDateTime.now());
            
            // 设置默认值
            if (activity.getStatus() == null) {
                activity.setStatus(0); // 默认为草稿状态
            }
            if (activity.getIsFree() == null) {
                activity.setIsFree(true);
            }
            if (activity.getIsHot() == null) {
                activity.setIsHot(false);
            }
            if (activity.getIsFeatured() == null) {
                activity.setIsFeatured(false);
            }
            if (activity.getNeedsRegistration() == null) {
                activity.setNeedsRegistration(false);
            }
            if (activity.getParticipantCount() == null) {
                activity.setParticipantCount(0);
            }
            if (activity.getViewCount() == null) {
                activity.setViewCount(0);
            }
            if (activity.getSortOrder() == null) {
                activity.setSortOrder(0);
            }
            if (activity.getDeleted() == null) {
                activity.setDeleted(0);
            }
            if (activity.getFee() == null) {
                activity.setFee(0.0);
            }
            
            // 从当前登录用户获取创建者ID
            if (activity.getCreatedBy() == null) {
                activity.setCreatedBy(userPrincipal.getId());
            }
            
            // 处理Banner图片
            processBannerImage(activity);
            
            Activity savedActivity = activityRepository.save(activity);
            return ResponseEntity.ok(savedActivity);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 更新活动信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<Activity> updateActivity(@PathVariable Long id, @RequestBody Activity activityDetails) {
        try {
            Optional<Activity> optionalActivity = activityRepository.findById(id);
            if (!optionalActivity.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            Activity activity = optionalActivity.get();
            
            // 更新活动信息
            activity.setTitle(activityDetails.getTitle());
            activity.setDescription(activityDetails.getDescription());
            activity.setContent(activityDetails.getContent());
            activity.setBannerImage(activityDetails.getBannerImage());
            activity.setStartTime(activityDetails.getStartTime());
            activity.setEndTime(activityDetails.getEndTime());
            activity.setLocation(activityDetails.getLocation());
            activity.setOrganizer(activityDetails.getOrganizer());
            activity.setCategory(activityDetails.getCategory());
            activity.setMaxParticipants(activityDetails.getMaxParticipants());
            activity.setIsFree(activityDetails.getIsFree());
            activity.setFee(activityDetails.getFee());
            activity.setIsHot(activityDetails.getIsHot());
            activity.setIsFeatured(activityDetails.getIsFeatured());
            activity.setNeedsRegistration(activityDetails.getNeedsRegistration());
            activity.setContact(activityDetails.getContact());
            activity.setRequirements(activityDetails.getRequirements());
            activity.setAgenda(activityDetails.getAgenda());
            activity.setTags(activityDetails.getTags());
            activity.setStatus(activityDetails.getStatus());
            activity.setSortOrder(activityDetails.getSortOrder());
            activity.setUpdatedAt(LocalDateTime.now());
            
            // 处理Banner图片
            processBannerImage(activity);
            
            Activity updatedActivity = activityRepository.save(activity);
            return ResponseEntity.ok(updatedActivity);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 发布活动
     */
    @PutMapping("/{id}/publish")
    public ResponseEntity<Map<String, Object>> publishActivity(@PathVariable Long id) {
        try {
            Optional<Activity> optionalActivity = activityRepository.findById(id);
            if (!optionalActivity.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            Activity activity = optionalActivity.get();
            activity.setStatus(1); // 设置为已发布
            activity.setUpdatedAt(LocalDateTime.now());
            activityRepository.save(activity);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "活动发布成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 取消发布活动
     */
    @PutMapping("/{id}/unpublish")
    public ResponseEntity<Map<String, Object>> unpublishActivity(@PathVariable Long id) {
        try {
            Optional<Activity> optionalActivity = activityRepository.findById(id);
            if (!optionalActivity.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            Activity activity = optionalActivity.get();
            activity.setStatus(0); // 设置为草稿
            activity.setUpdatedAt(LocalDateTime.now());
            activityRepository.save(activity);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "活动已取消发布");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 删除活动（软删除）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteActivity(@PathVariable Long id) {
        try {
            Optional<Activity> optionalActivity = activityRepository.findById(id);
            if (!optionalActivity.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            Activity activity = optionalActivity.get();
            activity.setDeleted(1);
            activity.setUpdatedAt(LocalDateTime.now());
            activityRepository.save(activity);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "活动删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 批量更新活动状态
     */
    @PutMapping("/batch/status")
    public ResponseEntity<Map<String, Object>> batchUpdateStatus(
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            Integer status = (Integer) request.get("status");
            
            List<Activity> activities = activityRepository.findAllById(ids);
            for (Activity activity : activities) {
                activity.setStatus(status);
                activity.setUpdatedAt(LocalDateTime.now());
            }
            activityRepository.saveAll(activities);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "批量更新成功");
            response.put("count", activities.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 设置精选活动
     */
    @PutMapping("/{id}/featured")
    public ResponseEntity<Map<String, Object>> setFeatured(
            @PathVariable Long id, 
            @RequestBody Map<String, Boolean> request) {
        try {
            Optional<Activity> optionalActivity = activityRepository.findById(id);
            if (!optionalActivity.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            Activity activity = optionalActivity.get();
            activity.setIsFeatured(request.get("isFeatured"));
            activity.setUpdatedAt(LocalDateTime.now());
            activityRepository.save(activity);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, activity.getIsFeatured() ? "已设置为精选活动" : "已取消精选");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取活动管理统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getAdminStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 各状态活动数量
            long draftCount = activityRepository.countByStatusAndDeleted(0, 0);
            long publishedCount = activityRepository.countByStatusAndDeleted(1, 0);
            long endedCount = activityRepository.countByStatusAndDeleted(2, 0);
            long cancelledCount = activityRepository.countByStatusAndDeleted(3, 0);
            
            stats.put("draftCount", draftCount);
            stats.put("publishedCount", publishedCount);
            stats.put("endedCount", endedCount);
            stats.put("cancelledCount", cancelledCount);
            stats.put("totalCount", draftCount + publishedCount + endedCount + cancelledCount);
            
            // 精选活动数量
            long featuredCount = activityRepository.findByIsFeaturedAndStatusAndDeleted(true, 1, 0, 
                PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();
            stats.put("featuredCount", featuredCount);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

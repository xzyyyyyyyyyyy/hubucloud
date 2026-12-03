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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.Activity;
import com.hubu.cloud.repository.ActivityRepository;

/**
 * 活动控制器 - 前端用户接口
 */
@RestController
@RequestMapping("/activities")
public class ActivityController {

    @Autowired
    private ActivityRepository activityRepository;

    /**
     * 获取活动列表（分页）
     */
    @GetMapping
    public ResponseEntity<Page<Activity>> getActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String timeFilter
    ) {
        try {
            Sort sort = Sort.by(sortDir.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Activity> activities;
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                activities = activityRepository.findByKeywordAndStatusAndDeleted(keyword, 1, 0, pageable);
            } else if (category != null && !category.isEmpty() && !"all".equals(category)) {
                activities = activityRepository.findByCategoryAndStatusAndDeleted(category, 1, 0, pageable);
            } else if ("today".equals(timeFilter)) {
                LocalDateTime today = LocalDateTime.now();
                activities = convertToPage(activityRepository.findTodayActivities(today, 1, 0), pageable);
            } else if ("upcoming".equals(timeFilter)) {
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime endTime = now.plusDays(7);
                activities = convertToPage(activityRepository.findUpcomingActivities(now, endTime, 1, 0, pageable), pageable);
            } else if ("ongoing".equals(timeFilter)) {
                LocalDateTime now = LocalDateTime.now();
                activities = convertToPage(activityRepository.findOngoingActivities(now, 1, 0), pageable);
            } else {
                activities = activityRepository.findByStatusAndDeleted(1, 0, pageable);
            }
            
            return ResponseEntity.ok(activities);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取精选活动（轮播图用）
     */
    @GetMapping("/featured")
    public ResponseEntity<List<Activity>> getFeaturedActivities() {
        try {
            Pageable pageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "sortOrder", "createdAt"));
            Page<Activity> page = activityRepository.findByIsFeaturedAndStatusAndDeleted(true, 1, 0, pageable);
            return ResponseEntity.ok(page.getContent());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取热门活动
     */
    @GetMapping("/hot")
    public ResponseEntity<List<Activity>> getHotActivities() {
        try {
            Pageable pageable = PageRequest.of(0, 6);
            List<Activity> activities = activityRepository.findPopularActivities(1, 0, pageable);
            return ResponseEntity.ok(activities);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取今日活动
     */
    @GetMapping("/today")
    public ResponseEntity<List<Activity>> getTodayActivities() {
        try {
            LocalDateTime today = LocalDateTime.now();
            List<Activity> activities = activityRepository.findTodayActivities(today, 1, 0);
            return ResponseEntity.ok(activities);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取活动详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Activity> getActivity(@PathVariable Long id) {
        try {
            Optional<Activity> activity = activityRepository.findByIdAndStatusAndDeleted(id, 1, 0);
            if (activity.isPresent()) {
                // 增加浏览次数
                Activity act = activity.get();
                act.setViewCount(act.getViewCount() + 1);
                activityRepository.save(act);
                return ResponseEntity.ok(act);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 活动报名
     */
    @PostMapping("/{id}/register")
    public ResponseEntity<Map<String, Object>> registerActivity(@PathVariable Long id) {
        try {
            Optional<Activity> optionalActivity = activityRepository.findByIdAndStatusAndDeleted(id, 1, 0);
            if (!optionalActivity.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            Activity activity = optionalActivity.get();
            
            // 检查是否需要报名
            if (!activity.getNeedsRegistration()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "该活动无需报名");
                return ResponseEntity.badRequest().body(response);
            }

            // 检查是否已满员
            if (activity.getMaxParticipants() != null && 
                activity.getParticipantCount() >= activity.getMaxParticipants()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "活动报名已满");
                return ResponseEntity.badRequest().body(response);
            }

            // 增加报名人数
            activity.setParticipantCount(activity.getParticipantCount() + 1);
            activityRepository.save(activity);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "报名成功");
            response.put("participantCount", activity.getParticipantCount());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取活动统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            LocalDateTime now = LocalDateTime.now();
            
            // 总活动数
            long totalActivities = activityRepository.countByStatusAndDeleted(1, 0);
            stats.put("totalActivities", totalActivities);
            
            // 今日活动数
            List<Activity> todayActivities = activityRepository.findTodayActivities(now, 1, 0);
            stats.put("todayActivities", todayActivities.size());
            
            // 进行中活动数
            List<Activity> ongoingActivities = activityRepository.findOngoingActivities(now, 1, 0);
            stats.put("ongoingActivities", ongoingActivities.size());
            
            // 各分类活动数量
            Map<String, Long> categoryStats = new HashMap<>();
            String[] categories = {"academic", "cultural", "sports", "social", "career"};
            for (String category : categories) {
                long count = activityRepository.countByCategoryAndStatusAndDeleted(category, 1, 0);
                categoryStats.put(category, count);
            }
            stats.put("categoryStats", categoryStats);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 辅助方法：将List转换为Page（简单实现）
     */
    private Page<Activity> convertToPage(List<Activity> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<Activity> subList = start < list.size() ? list.subList(start, end) : List.of();
        return new org.springframework.data.domain.PageImpl<>(subList, pageable, list.size());
    }
}

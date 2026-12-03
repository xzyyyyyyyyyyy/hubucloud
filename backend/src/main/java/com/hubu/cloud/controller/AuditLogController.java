package com.hubu.cloud.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.dto.UserActionLogQueryRequest;
import com.hubu.cloud.entity.UserActionLog;
import com.hubu.cloud.service.UserActionLogService;

/**
 * 用户行为日志管理控制器
 * 提供日志查询和分析功能
 */
@RestController
@RequestMapping("/api/admin/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {
    
    private final UserActionLogService userActionLogService;
    
    public AuditLogController(UserActionLogService userActionLogService) {
        this.userActionLogService = userActionLogService;
    }
    
    /**
     * 分页查询用户行为日志
     */
    @GetMapping("/logs")
    public ResponseEntity<Page<UserActionLog>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
        UserActionLogQueryRequest queryRequest = new UserActionLogQueryRequest();
        queryRequest.setUserId(userId);
        queryRequest.setActionType(actionType);
        
        if (startTime != null) {
            queryRequest.setStartTime(LocalDateTime.parse(startTime));
        }
        if (endTime != null) {
            queryRequest.setEndTime(LocalDateTime.parse(endTime));
        }
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("actionTime").descending());
        Page<UserActionLog> logs = userActionLogService.queryUserActionLogs(queryRequest, pageRequest);
        
        return ResponseEntity.ok(logs);
    }
    
    /**
     * 获取用户行为统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<java.util.Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "24") int hours) {
        
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        LocalDateTime endTime = LocalDateTime.now();
        
        java.util.Map<String, Long> actionStats = userActionLogService.getActionStatistics(startTime, endTime);
        List<java.util.Map<String, Object>> suspiciousActivities = userActionLogService.detectSuspiciousActivities(hours, 10);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("actionStatistics", actionStats);
        result.put("suspiciousActivities", suspiciousActivities.size());
        result.put("period", hours + " hours");
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取可疑活动列表
     */
    @GetMapping("/suspicious")
    public ResponseEntity<List<java.util.Map<String, Object>>> getSuspiciousActivities(
            @RequestParam(defaultValue = "24") int hours,
            @RequestParam(defaultValue = "10") long threshold) {
        
        List<java.util.Map<String, Object>> activities = userActionLogService.detectSuspiciousActivities(hours, threshold);
        return ResponseEntity.ok(activities);
    }
    
    /**
     * 获取用户行为分析
     */
    @GetMapping("/user-analysis")
    public ResponseEntity<java.util.Map<String, Object>> analyzeUserBehavior(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "7") int days) {
        
        java.util.Map<String, Object> analysis = userActionLogService.getUserBehaviorAnalysis(userId, days);
        return ResponseEntity.ok(analysis);
    }
    
    /**
     * 获取高风险操作日志
     */
    @GetMapping("/high-risk")
    public ResponseEntity<Page<UserActionLog>> getHighRiskLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("actionTime").descending());
        Page<UserActionLog> logs = userActionLogService.getHighRiskLogs(pageRequest);
        
        return ResponseEntity.ok(logs);
    }
    
    /**
     * 获取登录失败统计
     */
    @GetMapping("/failed-logins")
    public ResponseEntity<List<UserActionLog>> getFailedLoginStatistics(
            @RequestParam(defaultValue = "24") int hours) {
        
        List<UserActionLog> failedLogins = userActionLogService.getFailedLogins(hours);
        return ResponseEntity.ok(failedLogins);
    }
}

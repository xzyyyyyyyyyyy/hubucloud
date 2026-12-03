package com.hubu.cloud.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.dto.UserActionLogQueryRequest;
import com.hubu.cloud.entity.UserActionLog;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 用户行为日志服务接口
 */
public interface UserActionLogService {
    
    /**
     * 记录用户行为日志
     */
    void logUserAction(String actionType, String actionDescription, HttpServletRequest request);
    
    /**
     * 记录用户行为日志（带用户信息）
     */
    void logUserAction(Long userId, String username, String actionType, String actionDescription, HttpServletRequest request);
    
    /**
     * 记录用户行为日志（完整信息）
     */
    void logUserAction(UserActionLog actionLog);
    
    /**
     * 异步记录用户行为日志
     */
    void logUserActionAsync(String actionType, String actionDescription, HttpServletRequest request);
    
    /**
     * 异步记录用户行为日志（带用户信息）
     */
    void logUserActionAsync(Long userId, String username, String actionType, String actionDescription, HttpServletRequest request);
    
    /**
     * 查询用户行为日志
     */
    Page<UserActionLog> queryUserActionLogs(UserActionLogQueryRequest request, Pageable pageable);
    
    /**
     * 根据用户ID查询行为日志
     */
    Page<UserActionLog> getUserActionLogs(Long userId, Pageable pageable);
    
    /**
     * 根据IP地址查询行为日志
     */
    Page<UserActionLog> getActionLogsByIp(String sourceIp, Pageable pageable);
    
    /**
     * 获取高风险操作日志
     */
    Page<UserActionLog> getHighRiskLogs(Pageable pageable);
    
    /**
     * 获取失败操作日志
     */
    Page<UserActionLog> getFailedActionLogs(Pageable pageable);
    
    /**
     * 检测可疑行为
     */
    List<Map<String, Object>> detectSuspiciousActivities(int hours, long threshold);
    
    /**
     * 获取用户最近登录记录
     */
    List<UserActionLog> getRecentLogins(Long userId, int limit);
    
    /**
     * 获取异常登录记录
     */
    List<UserActionLog> getFailedLogins(int hours);
    
    /**
     * 统计指定时间范围内的操作数量
     */
    Map<String, Long> getActionStatistics(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 清理过期日志
     */
    int cleanupExpiredLogs(int daysToKeep);
    
    /**
     * 导出日志数据
     */
    byte[] exportLogs(UserActionLogQueryRequest request);
    
    /**
     * 获取用户行为分析报告
     */
    Map<String, Object> getUserBehaviorAnalysis(Long userId, int days);
    
    /**
     * 检查IP是否被频繁使用（可能的攻击）
     */
    boolean isIpSuspicious(String sourceIp, int hours, long threshold);
    
    /**
     * 检查用户操作频率是否异常
     */
    boolean isUserActivityAbnormal(Long userId, int hours, long threshold);
}

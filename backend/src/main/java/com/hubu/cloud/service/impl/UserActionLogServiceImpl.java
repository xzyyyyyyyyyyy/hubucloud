package com.hubu.cloud.service.impl;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.hubu.cloud.dto.UserActionLogQueryRequest;
import com.hubu.cloud.entity.UserActionLog;
import com.hubu.cloud.repository.UserActionLogRepository;
import com.hubu.cloud.security.UserPrincipal;
import com.hubu.cloud.service.UserActionLogService;
import com.hubu.cloud.utils.RequestUtils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 用户行为日志服务实现
 */
@Service
@Transactional
public class UserActionLogServiceImpl implements UserActionLogService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserActionLogServiceImpl.class);
    
    @Autowired
    private UserActionLogRepository userActionLogRepository;
    
    @Override
    public void logUserAction(String actionType, String actionDescription, HttpServletRequest request) {
        // 从当前安全上下文获取用户信息
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = null;
        String username = null;
        
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) auth.getPrincipal();
            userId = userPrincipal.getId();
            username = userPrincipal.getUsername();
        }
        
        logUserAction(userId, username, actionType, actionDescription, request);
    }
    
    @Override
    public void logUserAction(Long userId, String username, String actionType, String actionDescription, HttpServletRequest request) {
        UserActionLog actionLog = createUserActionLog(userId, username, actionType, actionDescription, request);
        userActionLogRepository.save(actionLog);
    }
    
    @Override
    public void logUserAction(UserActionLog actionLog) {
        if (actionLog.getActionTime() == null) {
            actionLog.setActionTime(LocalDateTime.now());
        }
        if (actionLog.getCreatedAt() == null) {
            actionLog.setCreatedAt(LocalDateTime.now());
        }
        userActionLogRepository.save(actionLog);
    }
    
    @Async
    @Override
    public void logUserActionAsync(String actionType, String actionDescription, HttpServletRequest request) {
        CompletableFuture.runAsync(() -> {
            try {
                logUserAction(actionType, actionDescription, request);
            } catch (Exception e) {
                logger.error("异步记录用户行为日志失败: {}", e.getMessage(), e);
            }
        });
    }
    
    @Async
    @Override
    public void logUserActionAsync(Long userId, String username, String actionType, String actionDescription, HttpServletRequest request) {
        CompletableFuture.runAsync(() -> {
            try {
                logUserAction(userId, username, actionType, actionDescription, request);
            } catch (Exception e) {
                logger.error("异步记录用户行为日志失败: {}", e.getMessage(), e);
            }
        });
    }
    
    @Override
    public Page<UserActionLog> queryUserActionLogs(UserActionLogQueryRequest request, Pageable pageable) {
        return userActionLogRepository.findByMultipleConditions(
            request.getUserId(),
            request.getActionType(),
            request.getSourceIp(),
            request.getRiskLevel(),
            request.getIsSuccess(),
            request.getStartTime(),
            request.getEndTime(),
            pageable
        );
    }
    
    @Override
    public Page<UserActionLog> getUserActionLogs(Long userId, Pageable pageable) {
        return userActionLogRepository.findByUserIdOrderByActionTimeDesc(userId, pageable);
    }
    
    @Override
    public Page<UserActionLog> getActionLogsByIp(String sourceIp, Pageable pageable) {
        return userActionLogRepository.findBySourceIpOrderByActionTimeDesc(sourceIp, pageable);
    }
    
    @Override
    public Page<UserActionLog> getHighRiskLogs(Pageable pageable) {
        return userActionLogRepository.findByRiskLevelInOrderByActionTimeDesc(
            Arrays.asList("HIGH", "CRITICAL"), pageable);
    }
    
    @Override
    public Page<UserActionLog> getFailedActionLogs(Pageable pageable) {
        return userActionLogRepository.findByIsSuccessFalseOrderByActionTimeDesc(pageable);
    }
    
    @Override
    public List<Map<String, Object>> detectSuspiciousActivities(int hours, long threshold) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<Object[]> results = userActionLogRepository.findSuspiciousIPs(since, threshold);
        
        return results.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            map.put("sourceIp", row[0]);
            map.put("requestCount", row[1]);
            return map;
        }).toList();
    }
    
    @Override
    public List<UserActionLog> getRecentLogins(Long userId, int limit) {
        return userActionLogRepository.findRecentLoginsByUserId(userId, PageRequest.of(0, limit));
    }
    
    @Override
    public List<UserActionLog> getFailedLogins(int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return userActionLogRepository.findFailedLoginsRecently(since);
    }
    
    @Override
    public Map<String, Long> getActionStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Long> stats = new HashMap<>();
        
        long totalActions = userActionLogRepository.countByActionTimeBetween(startTime, endTime);
        stats.put("totalActions", totalActions);
        
        // 这里可以添加更多统计信息，如各种操作类型的数量等
        
        return stats;
    }
    
    @Override
    public int cleanupExpiredLogs(int daysToKeep) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(daysToKeep);
        return userActionLogRepository.deleteLogsOlderThan(cutoffTime);
    }
    
    @Override
    public byte[] exportLogs(UserActionLogQueryRequest request) {
        // 这里可以实现CSV或Excel导出功能
        // 现在返回空数组作为占位符
        return new byte[0];
    }
    
    @Override
    public Map<String, Object> getUserBehaviorAnalysis(Long userId, int days) {
        Map<String, Object> analysis = new HashMap<>();
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        LocalDateTime endTime = LocalDateTime.now();
        
        // 统计用户在指定天数内的操作次数
        Long actionCount = userActionLogRepository.countByUserIdAndActionTimeBetween(userId, startTime, endTime);
        analysis.put("actionCount", actionCount);
        analysis.put("period", days + " days");
        analysis.put("userId", userId);
        
        // 可以添加更多分析数据
        
        return analysis;
    }
    
    @Override
    public boolean isIpSuspicious(String sourceIp, int hours, long threshold) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        LocalDateTime endTime = LocalDateTime.now();
        
        Long count = userActionLogRepository.countBySourceIpAndActionTimeBetween(sourceIp, startTime, endTime);
        return count > threshold;
    }
    
    @Override
    public boolean isUserActivityAbnormal(Long userId, int hours, long threshold) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        LocalDateTime endTime = LocalDateTime.now();
        
        Long count = userActionLogRepository.countByUserIdAndActionTimeBetween(userId, startTime, endTime);
        return count > threshold;
    }
    
    /**
     * 创建用户行为日志对象
     */
    private UserActionLog createUserActionLog(Long userId, String username, String actionType, 
                                             String actionDescription, HttpServletRequest request) {
        UserActionLog actionLog = new UserActionLog();
        
        // 基本信息
        actionLog.setUserId(userId);
        actionLog.setUsername(username);
        actionLog.setActionType(actionType);
        actionLog.setActionDescription(actionDescription);
        actionLog.setActionTime(LocalDateTime.now());
        
        if (request != null) {
            // 网络信息
            actionLog.setSourceIp(RequestUtils.getClientIpAddress(request));
            actionLog.setUserAgent(request.getHeader("User-Agent"));
            actionLog.setHttpMethod(request.getMethod());
            actionLog.setRequestUrl(request.getRequestURL().toString());
            
            // 会话信息
            if (request.getSession(false) != null) {
                actionLog.setSessionId(request.getSession().getId());
            }
            
            // 设备和浏览器信息
            String userAgent = request.getHeader("User-Agent");
            if (StringUtils.hasText(userAgent)) {
                actionLog.setDeviceInfo(parseDeviceInfo(userAgent));
                actionLog.setOsInfo(parseOSInfo(userAgent));
            }
            
            // 目标地址（服务器地址）
            actionLog.setTargetAddress(request.getServerName());
            actionLog.setTargetPort(request.getServerPort());
        }
        
        // 默认值
        actionLog.setRiskLevel("LOW");
        actionLog.setIsSuccess(true);
        actionLog.setCreatedAt(LocalDateTime.now());
        
        return actionLog;
    }
    
    /**
     * 从User-Agent解析设备信息
     */
    private String parseDeviceInfo(String userAgent) {
        if (userAgent.contains("Mobile")) {
            return "Mobile";
        } else if (userAgent.contains("Tablet")) {
            return "Tablet";
        } else {
            return "Desktop";
        }
    }
    
    /**
     * 从User-Agent解析操作系统信息
     */
    private String parseOSInfo(String userAgent) {
        if (userAgent.contains("Windows")) {
            return "Windows";
        } else if (userAgent.contains("Mac OS")) {
            return "macOS";
        } else if (userAgent.contains("Linux")) {
            return "Linux";
        } else if (userAgent.contains("Android")) {
            return "Android";
        } else if (userAgent.contains("iOS")) {
            return "iOS";
        } else {
            return "Unknown";
        }
    }
}

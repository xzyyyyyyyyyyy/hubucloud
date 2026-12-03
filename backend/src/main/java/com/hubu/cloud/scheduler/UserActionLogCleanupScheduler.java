package com.hubu.cloud.scheduler;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.hubu.cloud.config.SecurityAuditConfig;
import com.hubu.cloud.repository.UserActionLogRepository;

/**
 * 用户行为日志清理定时任务
 */
@Component
public class UserActionLogCleanupScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(UserActionLogCleanupScheduler.class);
    
    private final UserActionLogRepository userActionLogRepository;
    private final SecurityAuditConfig securityAuditConfig;
    
    public UserActionLogCleanupScheduler(UserActionLogRepository userActionLogRepository, 
                                       SecurityAuditConfig securityAuditConfig) {
        this.userActionLogRepository = userActionLogRepository;
        this.securityAuditConfig = securityAuditConfig;
    }
    
    /**
     * 每天凌晨2点清理过期日志
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupExpiredLogs() {
        if (!securityAuditConfig.isEnabled()) {
            logger.info("用户行为日志功能已禁用，跳过日志清理");
            return;
        }
        
        try {
            LocalDateTime cutoffTime = LocalDateTime.now().minusDays(securityAuditConfig.getRetentionDays());
            
            logger.info("开始清理{}天前的用户行为日志，截止时间：{}", securityAuditConfig.getRetentionDays(), cutoffTime);
            
            int deletedCount = userActionLogRepository.deleteByActionTimeBefore(cutoffTime);
            
            logger.info("成功清理{}条过期的用户行为日志", deletedCount);
            
        } catch (Exception e) {
            logger.error("清理过期用户行为日志失败：{}", e.getMessage(), e);
        }
    }
    
    /**
     * 每小时统计日志数量
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void logStatistics() {
        if (!securityAuditConfig.isEnabled()) {
            return;
        }
        
        try {
            long totalCount = userActionLogRepository.count();
            
            LocalDateTime lastHour = LocalDateTime.now().minusHours(1);
            long recentCount = userActionLogRepository.countByActionTimeAfter(lastHour);
            
            logger.info("用户行为日志统计 - 总数：{}，最近1小时：{}", totalCount, recentCount);
            
        } catch (Exception e) {
            logger.error("统计用户行为日志数量失败：{}", e.getMessage(), e);
        }
    }
}

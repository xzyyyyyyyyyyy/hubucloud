package com.hubu.cloud.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 用户行为日志配置
 */
@Configuration
@ConfigurationProperties(prefix = "app.security.audit")
public class SecurityAuditConfig {
    
    /**
     * 是否启用用户行为审计日志
     */
    private boolean enabled = true;
    
    /**
     * 日志保留天数
     */
    private int retentionDays = 365;
    
    /**
     * 是否记录用户请求详情（包含请求参数）
     */
    private boolean logRequestDetails = true;
    
    /**
     * 是否记录用户响应详情
     */
    private boolean logResponseDetails = false;
    
    /**
     * 是否记录敏感操作（登录、注册、密码修改等）
     */
    private boolean logSensitiveActions = true;
    
    /**
     * 是否启用异常行为检测
     */
    private boolean enableAnomalyDetection = true;
    
    /**
     * 风险评估阈值
     */
    private int riskThreshold = 80;
    
    /**
     * 是否启用实时告警
     */
    private boolean enableRealTimeAlert = false;
    
    /**
     * 告警邮箱
     */
    private String alertEmail;
    
    /**
     * 批量处理大小
     */
    private int batchSize = 100;
    
    /**
     * 异步处理线程池大小
     */
    private int asyncPoolSize = 10;
    
    // Getters and Setters
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public int getRetentionDays() {
        return retentionDays;
    }
    
    public void setRetentionDays(int retentionDays) {
        this.retentionDays = retentionDays;
    }
    
    public boolean isLogRequestDetails() {
        return logRequestDetails;
    }
    
    public void setLogRequestDetails(boolean logRequestDetails) {
        this.logRequestDetails = logRequestDetails;
    }
    
    public boolean isLogResponseDetails() {
        return logResponseDetails;
    }
    
    public void setLogResponseDetails(boolean logResponseDetails) {
        this.logResponseDetails = logResponseDetails;
    }
    
    public boolean isLogSensitiveActions() {
        return logSensitiveActions;
    }
    
    public void setLogSensitiveActions(boolean logSensitiveActions) {
        this.logSensitiveActions = logSensitiveActions;
    }
    
    public boolean isEnableAnomalyDetection() {
        return enableAnomalyDetection;
    }
    
    public void setEnableAnomalyDetection(boolean enableAnomalyDetection) {
        this.enableAnomalyDetection = enableAnomalyDetection;
    }
    
    public int getRiskThreshold() {
        return riskThreshold;
    }
    
    public void setRiskThreshold(int riskThreshold) {
        this.riskThreshold = riskThreshold;
    }
    
    public boolean isEnableRealTimeAlert() {
        return enableRealTimeAlert;
    }
    
    public void setEnableRealTimeAlert(boolean enableRealTimeAlert) {
        this.enableRealTimeAlert = enableRealTimeAlert;
    }
    
    public String getAlertEmail() {
        return alertEmail;
    }
    
    public void setAlertEmail(String alertEmail) {
        this.alertEmail = alertEmail;
    }
    
    public int getBatchSize() {
        return batchSize;
    }
    
    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }
    
    public int getAsyncPoolSize() {
        return asyncPoolSize;
    }
    
    public void setAsyncPoolSize(int asyncPoolSize) {
        this.asyncPoolSize = asyncPoolSize;
    }
}

package com.hubu.cloud.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * 用户行为日志实体
 * 记录用户的所有操作行为，用于安全审计和监控
 */
@Entity
@Table(name = "user_action_logs", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_action_time", columnList = "action_time"),
    @Index(name = "idx_action_type", columnList = "action_type"),
    @Index(name = "idx_source_ip", columnList = "source_ip"),
    @Index(name = "idx_session_id", columnList = "session_id")
})
public class UserActionLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户ID，可为空（匿名操作）
     */
    @Column(name = "user_id")
    private Long userId;
    
    /**
     * 用户名，可为空（匿名操作）
     */
    @Column(name = "username", length = 50)
    private String username;
    
    /**
     * 操作时间
     */
    @Column(name = "action_time", nullable = false)
    private LocalDateTime actionTime;
    
    /**
     * 操作类型：LOGIN, LOGOUT, REGISTER, UPDATE_PROFILE, CHANGE_PASSWORD, 
     * UPLOAD_FILE, CREATE_POST, UPDATE_POST, DELETE_POST, STUDENT_AUTH, 
     * BLUECARD_AUTH, ADMIN_ACTION, VIEW_CONTENT, SEARCH, etc.
     */
    @Column(name = "action_type", nullable = false, length = 50)
    private String actionType;
    
    /**
     * 操作描述
     */
    @Column(name = "action_description", length = 500)
    private String actionDescription;
    
    /**
     * 网络源IP地址
     */
    @Column(name = "source_ip", length = 45)
    private String sourceIp;
    
    /**
     * 网络源端口
     */
    @Column(name = "source_port")
    private Integer sourcePort;
    
    /**
     * 目标地址（通常是服务器地址）
     */
    @Column(name = "target_address", length = 100)
    private String targetAddress;
    
    /**
     * 目标端口
     */
    @Column(name = "target_port")
    private Integer targetPort;
    
    /**
     * User-Agent（客户端硬件/软件特征）
     */
    @Column(name = "user_agent", length = 1000)
    private String userAgent;
    
    /**
     * 浏览器指纹
     */
    @Column(name = "browser_fingerprint", length = 500)
    private String browserFingerprint;
    
    /**
     * 设备信息
     */
    @Column(name = "device_info", length = 500)
    private String deviceInfo;
    
    /**
     * 操作系统信息
     */
    @Column(name = "os_info", length = 200)
    private String osInfo;
    
    /**
     * 会话ID
     */
    @Column(name = "session_id", length = 100)
    private String sessionId;
    
    /**
     * HTTP请求方法
     */
    @Column(name = "http_method", length = 10)
    private String httpMethod;
    
    /**
     * 请求URL
     */
    @Column(name = "request_url", length = 1000)
    private String requestUrl;
    
    /**
     * HTTP状态码
     */
    @Column(name = "http_status")
    private Integer httpStatus;
    
    /**
     * 请求体大小（字节）
     */
    @Column(name = "request_size")
    private Long requestSize;
    
    /**
     * 响应体大小（字节）
     */
    @Column(name = "response_size")
    private Long responseSize;
    
    /**
     * 处理耗时（毫秒）
     */
    @Column(name = "processing_time")
    private Long processingTime;
    
    /**
     * 地理位置信息（基于IP）
     */
    @Column(name = "geo_location", length = 200)
    private String geoLocation;
    
    /**
     * 国家代码
     */
    @Column(name = "country_code", length = 5)
    private String countryCode;
    
    /**
     * 城市
     */
    @Column(name = "city", length = 100)
    private String city;
    
    /**
     * 风险等级：LOW, MEDIUM, HIGH, CRITICAL
     */
    @Column(name = "risk_level", length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'LOW'")
    private String riskLevel = "LOW";
    
    /**
     * 是否成功
     */
    @Column(name = "is_success", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean isSuccess = true;
    
    /**
     * 错误信息
     */
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
    /**
     * 额外数据（JSON格式）
     */
    @Column(name = "extra_data", columnDefinition = "TEXT")
    private String extraData;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructors
    public UserActionLog() {}
    
    public UserActionLog(String actionType, String actionDescription) {
        this.actionType = actionType;
        this.actionDescription = actionDescription;
        this.actionTime = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDateTime getActionTime() {
        return actionTime;
    }

    public void setActionTime(LocalDateTime actionTime) {
        this.actionTime = actionTime;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getActionDescription() {
        return actionDescription;
    }

    public void setActionDescription(String actionDescription) {
        this.actionDescription = actionDescription;
    }

    public String getSourceIp() {
        return sourceIp;
    }

    public void setSourceIp(String sourceIp) {
        this.sourceIp = sourceIp;
    }

    public Integer getSourcePort() {
        return sourcePort;
    }

    public void setSourcePort(Integer sourcePort) {
        this.sourcePort = sourcePort;
    }

    public String getTargetAddress() {
        return targetAddress;
    }

    public void setTargetAddress(String targetAddress) {
        this.targetAddress = targetAddress;
    }

    public Integer getTargetPort() {
        return targetPort;
    }

    public void setTargetPort(Integer targetPort) {
        this.targetPort = targetPort;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getBrowserFingerprint() {
        return browserFingerprint;
    }

    public void setBrowserFingerprint(String browserFingerprint) {
        this.browserFingerprint = browserFingerprint;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getOsInfo() {
        return osInfo;
    }

    public void setOsInfo(String osInfo) {
        this.osInfo = osInfo;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }

    public Integer getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(Integer httpStatus) {
        this.httpStatus = httpStatus;
    }

    public Long getRequestSize() {
        return requestSize;
    }

    public void setRequestSize(Long requestSize) {
        this.requestSize = requestSize;
    }

    public Long getResponseSize() {
        return responseSize;
    }

    public void setResponseSize(Long responseSize) {
        this.responseSize = responseSize;
    }

    public Long getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(Long processingTime) {
        this.processingTime = processingTime;
    }

    public String getGeoLocation() {
        return geoLocation;
    }

    public void setGeoLocation(String geoLocation) {
        this.geoLocation = geoLocation;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public Boolean getIsSuccess() {
        return isSuccess;
    }

    public void setIsSuccess(Boolean isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getExtraData() {
        return extraData;
    }

    public void setExtraData(String extraData) {
        this.extraData = extraData;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "UserActionLog{" +
                "id=" + id +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", actionTime=" + actionTime +
                ", actionType='" + actionType + '\'' +
                ", actionDescription='" + actionDescription + '\'' +
                ", sourceIp='" + sourceIp + '\'' +
                ", riskLevel='" + riskLevel + '\'' +
                ", isSuccess=" + isSuccess +
                '}';
    }
}

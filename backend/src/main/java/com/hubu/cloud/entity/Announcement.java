package com.hubu.cloud.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

/**
 * 公告实体类
 */
@Entity
@Table(name = "announcements")
public class Announcement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "公告标题不能为空")
    @Column(nullable = false, length = 200)
    private String title;
    
    @NotBlank(message = "公告内容不能为空")
    @Lob
    @Column(nullable = false, name = "content")
    private String content; // 公告内容，支持富文本
    
    @Column(name = "summary", length = 500)
    private String summary; // 公告摘要
    
    @Column(name = "cover_image", length = 1000)
    private String coverImage; // 封面图片
    
    @Column(length = 50)
    private String type; // 公告类型：system(系统公告), event(活动公告), notice(通知公告), maintenance(维护公告)
    
    @Column(length = 20)
    private String priority; // 优先级：high(高), medium(中), low(低)
    
    @Column(name = "is_popup", columnDefinition = "boolean default false")
    private Boolean isPopup = false; // 是否弹窗显示
    
    @Column(name = "is_pinned", columnDefinition = "boolean default false")
    private Boolean isPinned = false; // 是否置顶
    
    @Column(name = "popup_duration", columnDefinition = "int default 0")
    private Integer popupDuration = 0; // 弹窗显示天数，0为不限制
    
    @Column(name = "target_audience", length = 100)
    private String targetAudience; // 目标受众：all(全部), students(学生), bluecard(黑卡用户)
    
    @Column(name = "effective_start")
    private LocalDateTime effectiveStart; // 生效开始时间
    
    @Column(name = "effective_end")
    private LocalDateTime effectiveEnd; // 生效结束时间
    
    @Column(columnDefinition = "int default 1")
    private Integer status = 1; // 状态：0=草稿，1=已发布，2=已撤回
    
    @Column(name = "view_count", columnDefinition = "int default 0")
    private Integer viewCount = 0; // 查看次数
    
    @Column(name = "read_count", columnDefinition = "int default 0")
    private Integer readCount = 0; // 已读次数
    
    @Column(name = "sort_order", columnDefinition = "int default 0")
    private Integer sortOrder = 0; // 排序权重
    
    @Column(name = "created_by")
    private Long createdBy; // 创建者ID
    
    @Column(name = "published_at")
    private LocalDateTime publishedAt; // 发布时间
    
    // 保持向后兼容
    @Column(name = "publish_time")
    private LocalDateTime publishTime; // 原有字段，保持兼容性
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(columnDefinition = "int default 0")
    private Integer deleted = 0; // 软删除标记
    
    // 构造方法
    public Announcement() {}
    
    public Announcement(String title, String content) {
        this.title = title;
        this.content = content;
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
    
    public String getCoverImage() {
        return coverImage;
    }
    
    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public Boolean getIsPopup() {
        return isPopup;
    }
    
    public void setIsPopup(Boolean isPopup) {
        this.isPopup = isPopup;
    }
    
    public Boolean getIsPinned() {
        return isPinned;
    }
    
    public void setIsPinned(Boolean isPinned) {
        this.isPinned = isPinned;
    }
    
    public Integer getPopupDuration() {
        return popupDuration;
    }
    
    public void setPopupDuration(Integer popupDuration) {
        this.popupDuration = popupDuration;
    }
    
    public String getTargetAudience() {
        return targetAudience;
    }
    
    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }
    
    public LocalDateTime getEffectiveStart() {
        return effectiveStart;
    }
    
    public void setEffectiveStart(LocalDateTime effectiveStart) {
        this.effectiveStart = effectiveStart;
    }
    
    public LocalDateTime getEffectiveEnd() {
        return effectiveEnd;
    }
    
    public void setEffectiveEnd(LocalDateTime effectiveEnd) {
        this.effectiveEnd = effectiveEnd;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Integer getViewCount() {
        return viewCount;
    }
    
    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }
    
    public Integer getReadCount() {
        return readCount;
    }
    
    public void setReadCount(Integer readCount) {
        this.readCount = readCount;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public Long getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }
    
    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }
    
    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
    
    // 保持向后兼容的方法
    public LocalDateTime getPublishTime() {
        return publishTime;
    }
    
    public void setPublishTime(LocalDateTime publishTime) {
        this.publishTime = publishTime;
        // 同时设置新字段以保持一致性
        if (this.publishedAt == null) {
            this.publishedAt = publishTime;
        }
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Integer getDeleted() {
        return deleted;
    }
    
    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }
}

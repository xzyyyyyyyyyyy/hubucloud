package com.hubu.cloud.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 活动实体类
 */
@Entity
@Table(name = "activities")
public class Activity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "活动标题不能为空")
    @Column(nullable = false, length = 200)
    private String title;
    
    @NotBlank(message = "活动描述不能为空")
    @Column(nullable = false, length = 500)
    private String description;
    
    @Lob
    @Column(name = "content")
    private String content; // 图文内容，JSON格式存储
    
    @Column(name = "banner_image", length = 1000)
    private String bannerImage; // 封面图片
    
    @NotNull(message = "开始时间不能为空")
    @Column(name = "start_time", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    @Column(name = "end_time", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    @NotBlank(message = "活动地点不能为空")
    @Column(nullable = false, length = 200)
    private String location;
    
    @NotBlank(message = "主办方不能为空")
    @Column(nullable = false, length = 100)
    private String organizer;
    
    @Column(length = 50)
    private String category; // 活动分类：academic, cultural, sports, social, career
    
    @Column(name = "max_participants")
    private Integer maxParticipants; // 最大参与人数
    
    @Column(name = "participant_count", columnDefinition = "int default 0")
    private Integer participantCount = 0; // 当前参与人数
    
    @Column(name = "is_free", columnDefinition = "boolean default true")
    private Boolean isFree = true; // 是否免费
    
    @Column(columnDefinition = "decimal(10,2) default 0")
    private Double fee = 0.0; // 费用
    
    @Column(name = "is_hot", columnDefinition = "boolean default false")
    private Boolean isHot = false; // 是否热门
    
    @Column(name = "needs_registration", columnDefinition = "boolean default false")
    private Boolean needsRegistration = false; // 是否需要报名
    
    @Column(length = 200)
    private String contact; // 联系方式
    
    @Column(columnDefinition = "text")
    private String requirements; // 参与要求，JSON格式
    
    @Column(columnDefinition = "text")
    private String agenda; // 活动议程，JSON格式
    
    @Column(columnDefinition = "text")
    private String tags; // 标签，JSON格式
    
    @Column(columnDefinition = "int default 1")
    private Integer status = 1; // 状态：0=草稿，1=已发布，2=已结束，3=已取消
    
    @Column(name = "view_count", columnDefinition = "int default 0")
    private Integer viewCount = 0; // 浏览次数
    
    @Column(name = "is_featured", columnDefinition = "boolean default false")
    private Boolean isFeatured = false; // 是否精选（显示在轮播图）
    
    @Column(name = "sort_order", columnDefinition = "int default 0")
    private Integer sortOrder = 0; // 排序权重
    
    @NotNull(message = "创建者ID不能为空")
    @Column(name = "created_by", nullable = false)
    private Long createdBy; // 创建者ID
    
    @Column(name = "created_at", nullable = false, updatable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(columnDefinition = "int default 0")
    private Integer deleted = 0; // 软删除标记
    
    // 构造方法
    public Activity() {}
    
    public Activity(String title, String description, LocalDateTime startTime, 
                   LocalDateTime endTime, String location, String organizer) {
        this.title = title;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.organizer = organizer;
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getBannerImage() {
        return bannerImage;
    }
    
    public void setBannerImage(String bannerImage) {
        this.bannerImage = bannerImage;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getOrganizer() {
        return organizer;
    }
    
    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public Integer getMaxParticipants() {
        return maxParticipants;
    }
    
    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }
    
    public Integer getParticipantCount() {
        return participantCount;
    }
    
    public void setParticipantCount(Integer participantCount) {
        this.participantCount = participantCount;
    }
    
    public Boolean getIsFree() {
        return isFree;
    }
    
    public void setIsFree(Boolean isFree) {
        this.isFree = isFree;
    }
    
    public Double getFee() {
        return fee;
    }
    
    public void setFee(Double fee) {
        this.fee = fee;
    }
    
    public Boolean getIsHot() {
        return isHot;
    }
    
    public void setIsHot(Boolean isHot) {
        this.isHot = isHot;
    }
    
    public Boolean getNeedsRegistration() {
        return needsRegistration;
    }
    
    public void setNeedsRegistration(Boolean needsRegistration) {
        this.needsRegistration = needsRegistration;
    }
    
    public String getContact() {
        return contact;
    }
    
    public void setContact(String contact) {
        this.contact = contact;
    }
    
    public String getRequirements() {
        return requirements;
    }
    
    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }
    
    public String getAgenda() {
        return agenda;
    }
    
    public void setAgenda(String agenda) {
        this.agenda = agenda;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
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
    
    public Boolean getIsFeatured() {
        return isFeatured;
    }
    
    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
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

package com.hubu.cloud.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "lost_found")
public class LostFound {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String itemName; // 物品名称
    private String title; // 兼容旧字段
    private String description; // 描述
    private String category; // 分类
    private String imageUrl; // 图片URL
    private Integer type; // 1-寻物启事 2-失物招领
    private Integer status; // 0-待认领 1-已认领 2-已归还 3-已关闭
    private LocalDateTime publishTime; // 发布时间
    private LocalDateTime claimTime; // 认领时间
    private Long publisherId; // 发布者ID
    private String publisherName; // 发布者姓名
    private String publisherPhone; // 发布者电话
    private Long claimerId; // 认领者ID
    private String claimerName; // 认领者姓名
    private String claimerPhone; // 认领者电话
    private String remark; // 备注
    
    // 失物招领特有字段
    private String lostLocation; // 丢失地点
    private String foundLocation; // 拾取地点
    private LocalDateTime lostTime; // 丢失时间
    private LocalDateTime foundTime; // 拾取时间
    private String contactInfo; // 联系方式
    private Boolean isUrgent = false; // 是否紧急
    
    // getter/setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }
    
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    
    public LocalDateTime getPublishTime() { return publishTime; }
    public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }
    
    public Long getPublisherId() { return publisherId; }
    public void setPublisherId(Long publisherId) { this.publisherId = publisherId; }
    
    public LocalDateTime getClaimTime() { return claimTime; }
    public void setClaimTime(LocalDateTime claimTime) { this.claimTime = claimTime; }
    
    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }
    
    public String getPublisherPhone() { return publisherPhone; }
    public void setPublisherPhone(String publisherPhone) { this.publisherPhone = publisherPhone; }
    
    public Long getClaimerId() { return claimerId; }
    public void setClaimerId(Long claimerId) { this.claimerId = claimerId; }
    
    public String getClaimerName() { return claimerName; }
    public void setClaimerName(String claimerName) { this.claimerName = claimerName; }
    
    public String getClaimerPhone() { return claimerPhone; }
    public void setClaimerPhone(String claimerPhone) { this.claimerPhone = claimerPhone; }
    
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    
    public String getLostLocation() { return lostLocation; }
    public void setLostLocation(String lostLocation) { this.lostLocation = lostLocation; }
    
    public String getFoundLocation() { return foundLocation; }
    public void setFoundLocation(String foundLocation) { this.foundLocation = foundLocation; }
    
    public LocalDateTime getLostTime() { return lostTime; }
    public void setLostTime(LocalDateTime lostTime) { this.lostTime = lostTime; }
    
    public LocalDateTime getFoundTime() { return foundTime; }
    public void setFoundTime(LocalDateTime foundTime) { this.foundTime = foundTime; }
    
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    
    public Boolean getIsUrgent() { return isUrgent; }
    public void setIsUrgent(Boolean isUrgent) { this.isUrgent = isUrgent; }
}

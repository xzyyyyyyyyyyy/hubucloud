package com.hubu.cloud.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "flea_items")
public class FleaItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "seller_id")
    private Long sellerId;
    
    @Column(name = "seller_name")
    private String sellerName;
    
    @Column(name = "seller_phone")
    private String sellerPhone;
    
    @Column(name = "seller_avatar")
    private String sellerAvatar;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private String category = "其他";
    
    @Column(name = "original_price")
    private Integer originalPrice; // 以分为单位
    
    @Column(name = "current_price")
    private Integer currentPrice; // 以分为单位
    
    @Column(name = "condition_status")
    private String condition = "八成新";
    
    private String location;
    
    @Column(name = "contact_info")
    private String contactInfo;
    
    @Column(name = "publish_time")
    private LocalDateTime publishTime;
    
    @Column(name = "update_time")
    private LocalDateTime updateTime;
    
    @Column(columnDefinition = "int default 1")
    private Integer status = 1; // 0-下架 1-在售 2-已预定 3-已售出
    
    @Column(name = "view_count", columnDefinition = "int default 0")
    private Integer viewCount = 0;
    
    @Column(name = "like_count", columnDefinition = "int default 0")
    private Integer likeCount = 0;
    
    @Column(name = "comment_count", columnDefinition = "int default 0")
    private Integer commentCount = 0;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "flea_item_images", joinColumns = @JoinColumn(name = "item_id"))
    @Column(name = "image_url", columnDefinition = "LONGTEXT")  // 支持base64大数据
    private List<String> images;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "flea_item_tags", joinColumns = @JoinColumn(name = "item_id"))
    @Column(name = "tag")
    private List<String> tags;
    
    @Column(name = "is_negotiable", columnDefinition = "boolean default false")
    private Boolean isNegotiable = false;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "flea_item_delivery_methods", joinColumns = @JoinColumn(name = "item_id"))
    @Column(name = "method")
    private List<String> deliveryMethod;

    // Constructors
    public FleaItem() {
        // Default constructor for JPA
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    
    public String getSellerPhone() { return sellerPhone; }
    public void setSellerPhone(String sellerPhone) { this.sellerPhone = sellerPhone; }
    
    public String getSellerAvatar() { return sellerAvatar; }
    public void setSellerAvatar(String sellerAvatar) { this.sellerAvatar = sellerAvatar; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public Integer getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(Integer originalPrice) { this.originalPrice = originalPrice; }
    
    public Integer getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(Integer currentPrice) { this.currentPrice = currentPrice; }
    
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    
    public LocalDateTime getPublishTime() { return publishTime; }
    public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }
    
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    
    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
    
    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }
    
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    
    public Boolean getIsNegotiable() { return isNegotiable; }
    public void setIsNegotiable(Boolean isNegotiable) { this.isNegotiable = isNegotiable; }
    
    public List<String> getDeliveryMethod() { return deliveryMethod; }
    public void setDeliveryMethod(List<String> deliveryMethod) { this.deliveryMethod = deliveryMethod; }
    
    @PrePersist
    protected void onCreate() {
        publishTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}

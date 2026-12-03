package com.hubu.cloud.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "jobs")
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    private String description;
    private Integer status; // 0-待审核 1-招聘中 2-已暂停 3-已结束
    private LocalDateTime publishTime;
    private Long publisherId;
    
    // 商家相关字段
    private Long merchantId;
    private String merchantName;
    private String merchantDesc; // 新增：商家描述
    private String companyLogo; // 新增：公司logo图片路径
    
    // 工作相关字段
    private String workLocation;
    private String workTime;
    private String salary;
    private String requirements;
    private String benefits; // 新增：福利待遇
    private String contactInfo; // 统一使用contactInfo，移除contact字段
    private String category;
    private String tags; // JSON字符串存储
    private String deadline;
    private Integer maxApplicants;
    private Integer currentApplicants = 0;
    private Boolean isUrgent = false;
    // getter/setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getPublishTime() { return publishTime; }
    public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }
    public Long getPublisherId() { return publisherId; }
    public void setPublisherId(Long publisherId) { this.publisherId = publisherId; }
    
    // 商家相关字段的getter/setter
    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    public String getMerchantDesc() { return merchantDesc; }
    public void setMerchantDesc(String merchantDesc) { this.merchantDesc = merchantDesc; }
    public String getCompanyLogo() { return companyLogo; }
    public void setCompanyLogo(String companyLogo) { this.companyLogo = companyLogo; }
    
    // 工作相关字段的getter/setter
    public String getWorkLocation() { return workLocation; }
    public void setWorkLocation(String workLocation) { this.workLocation = workLocation; }
    public String getWorkTime() { return workTime; }
    public void setWorkTime(String workTime) { this.workTime = workTime; }
    public String getSalary() { return salary; }
    public void setSalary(String salary) { this.salary = salary; }
    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    public String getBenefits() { return benefits; }
    public void setBenefits(String benefits) { this.benefits = benefits; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public Integer getMaxApplicants() { return maxApplicants; }
    public void setMaxApplicants(Integer maxApplicants) { this.maxApplicants = maxApplicants; }
    public Integer getCurrentApplicants() { return currentApplicants; }
    public void setCurrentApplicants(Integer currentApplicants) { this.currentApplicants = currentApplicants; }
    public Boolean getIsUrgent() { return isUrgent; }
    public void setIsUrgent(Boolean isUrgent) { this.isUrgent = isUrgent; }
}

package com.hubu.cloud.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * 认证申请实体类
 */
@Entity
@Table(name = "auth_applications")
public class AuthApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(length = 50)
    private String nickname;

    @Column(name = "student_id", length = 20)
    private String studentId;

    @Column(name = "real_name", length = 50)
    private String realName;

    @Column(length = 100)
    private String major;
    
    @Column(length = 100)
    private String college; // 学院

    @Column(name = "grade_year")
    private Integer gradeYear;
    
    @Column(name = "id_card", length = 18)
    private String idCard; // 身份证号
    
    @Column(length = 20)
    private String phone; // 手机号
    
    @Column(length = 100)
    private String company; // 工作单位
    
    @Column(length = 100)
    private String position; // 职位

    @Column(length = 20)
    private String type; // student, bluecard

    @ElementCollection
    @Column(name = "material_urls")
    private List<String> materialUrls;
    
    @Column(name = "student_id_image")
    private String studentIdImage; // 学生证照片
    
    @Column(name = "id_card_image")
    private String idCardImage; // 身份证照片
    
    @Column(name = "work_proof_image")
    private String workProofImage; // 工作证明照片

    private Integer status = 0; // 0-待审核, 1-已通过, 2-已拒绝

    @Column(name = "review_comment", length = 500)
    private String reviewComment;

    @Column(name = "reviewer_id")
    private Long reviewerId;

    @Column(name = "review_time")
    private LocalDateTime reviewTime;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    private Integer deleted = 0; // 0-未删除, 1-已删除

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public Integer getGradeYear() { return gradeYear; }
    public void setGradeYear(Integer gradeYear) { this.gradeYear = gradeYear; }
    
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public List<String> getMaterialUrls() { return materialUrls; }
    public void setMaterialUrls(List<String> materialUrls) { this.materialUrls = materialUrls; }
    
    public String getStudentIdImage() { return studentIdImage; }
    public void setStudentIdImage(String studentIdImage) { this.studentIdImage = studentIdImage; }
    
    public String getIdCardImage() { return idCardImage; }
    public void setIdCardImage(String idCardImage) { this.idCardImage = idCardImage; }
    
    public String getWorkProofImage() { return workProofImage; }
    public void setWorkProofImage(String workProofImage) { this.workProofImage = workProofImage; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }

    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }

    public LocalDateTime getReviewTime() { return reviewTime; }
    public void setReviewTime(LocalDateTime reviewTime) { this.reviewTime = reviewTime; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}

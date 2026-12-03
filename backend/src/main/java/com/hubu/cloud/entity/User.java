package com.hubu.cloud.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * 用户实体类
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Entity
@Table(name = "users")
public class User {

    // 权限状态常量
    public static final Integer PERMISSION_USER = 0;        // 普通用户
    public static final Integer PERMISSION_ADMIN = 1;       // 管理员  
    public static final Integer PERMISSION_SUPER_ADMIN = 2; // 超级管理员

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(unique = true, length = 100)
    private String email;

    @Column(length = 50)
    private String nickname;

    @Column(name = "student_id", length = 20)
    private String studentId;

    @Column(length = 100)
    private String major;

    @Column(name = "grade_year")
    private Integer gradeYear;

    @Column(length = 20)
    private String phone;

    private Integer gender; // 0-未知, 1-男, 2-女

    private LocalDate birthday;

    @Column(length = 255)
    private String avatar;

    @Column(length = 500)
    private String bio; // 个人简介

    private Integer status = 1; // 0-禁用, 1-启用

    /**
     * 在线状态 0-离线 1-在线
     */
    @Column(name = "online_status")
    private Integer onlineStatus = 0;

    /**
     * 权限状态 0-普通用户 1-管理员 2-超级管理员 ...
     */
    @Column(name = "permission_status")
    private Integer permissionStatus = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 是否为学生 0-否 1-是
     */
    @Column(name = "is_student")
    private Boolean isStudent = false;
    
    /**
     * 是否为黑卡用户 0-否 1-是
     */
    @Column(name = "is_blue_card")
    private Boolean isBlueCard = false;
    
    /**
     * 真实姓名
     */
    @Column(name = "real_name", length = 50)
    private String realName;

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

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public Integer getGradeYear() { return gradeYear; }
    public void setGradeYear(Integer gradeYear) { this.gradeYear = gradeYear; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }

    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }


    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Integer getOnlineStatus() { return onlineStatus; }
    public void setOnlineStatus(Integer onlineStatus) { this.onlineStatus = onlineStatus; }

    public Integer getPermissionStatus() { return permissionStatus; }
    public void setPermissionStatus(Integer permissionStatus) { this.permissionStatus = permissionStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getLastLoginTime() { return lastLoginTime; }
    public void setLastLoginTime(LocalDateTime lastLoginTime) { this.lastLoginTime = lastLoginTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    
    public Boolean getIsStudent() { return isStudent; }
    public void setIsStudent(Boolean isStudent) { this.isStudent = isStudent; }
    
    public Boolean getIsBlueCard() { return isBlueCard; }
    public void setIsBlueCard(Boolean isBlueCard) { this.isBlueCard = isBlueCard; }
    
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    
    // 权限检查便利方法
    /**
     * 是否为普通用户
     */
    public boolean isUser() {
        return PERMISSION_USER.equals(this.permissionStatus);
    }
    
    /**
     * 是否为管理员
     */
    public boolean isAdmin() {
        return PERMISSION_ADMIN.equals(this.permissionStatus);
    }
    
    /**
     * 是否为超级管理员
     */
    public boolean isSuperAdmin() {
        return PERMISSION_SUPER_ADMIN.equals(this.permissionStatus);
    }
    
    /**
     * 是否有管理员权限（包括管理员和超级管理员）
     */
    public boolean hasAdminPermission() {
        return isAdmin() || isSuperAdmin();
    }
    
    /**
     * 获取权限状态描述
     */
    public String getPermissionStatusDescription() {
        if (PERMISSION_USER.equals(this.permissionStatus)) {
            return "普通用户";
        } else if (PERMISSION_ADMIN.equals(this.permissionStatus)) {
            return "管理员";
        } else if (PERMISSION_SUPER_ADMIN.equals(this.permissionStatus)) {
            return "超级管理员";
        } else {
            return "未知权限";
        }
    }
}
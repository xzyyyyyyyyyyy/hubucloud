package com.hubu.cloud.dto.admin;

/**
 * 管理系统统计数据DTO
 */
public class AdminSystemStats {
    
    private Long totalUsers;
    private Long totalStudents;
    private Long totalBlueCardUsers;
    private Long pendingStudentAuth;
    private Long pendingBlueCardAuth;
    private Long approvedStudentAuth;
    private Long approvedBlueCardAuth;
    private Long rejectedStudentAuth;
    private Long rejectedBlueCardAuth;

    public AdminSystemStats() {}

    public AdminSystemStats(Long totalUsers, Long totalStudents, Long totalBlueCardUsers,
                           Long pendingStudentAuth, Long pendingBlueCardAuth,
                           Long approvedStudentAuth, Long approvedBlueCardAuth,
                           Long rejectedStudentAuth, Long rejectedBlueCardAuth) {
        this.totalUsers = totalUsers;
        this.totalStudents = totalStudents;
        this.totalBlueCardUsers = totalBlueCardUsers;
        this.pendingStudentAuth = pendingStudentAuth;
        this.pendingBlueCardAuth = pendingBlueCardAuth;
        this.approvedStudentAuth = approvedStudentAuth;
        this.approvedBlueCardAuth = approvedBlueCardAuth;
        this.rejectedStudentAuth = rejectedStudentAuth;
        this.rejectedBlueCardAuth = rejectedBlueCardAuth;
    }

    public Long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public Long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(Long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public Long getTotalBlueCardUsers() {
        return totalBlueCardUsers;
    }

    public void setTotalBlueCardUsers(Long totalBlueCardUsers) {
        this.totalBlueCardUsers = totalBlueCardUsers;
    }

    public Long getPendingStudentAuth() {
        return pendingStudentAuth;
    }

    public void setPendingStudentAuth(Long pendingStudentAuth) {
        this.pendingStudentAuth = pendingStudentAuth;
    }

    public Long getPendingBlueCardAuth() {
        return pendingBlueCardAuth;
    }

    public void setPendingBlueCardAuth(Long pendingBlueCardAuth) {
        this.pendingBlueCardAuth = pendingBlueCardAuth;
    }

    public Long getApprovedStudentAuth() {
        return approvedStudentAuth;
    }

    public void setApprovedStudentAuth(Long approvedStudentAuth) {
        this.approvedStudentAuth = approvedStudentAuth;
    }

    public Long getApprovedBlueCardAuth() {
        return approvedBlueCardAuth;
    }

    public void setApprovedBlueCardAuth(Long approvedBlueCardAuth) {
        this.approvedBlueCardAuth = approvedBlueCardAuth;
    }

    public Long getRejectedStudentAuth() {
        return rejectedStudentAuth;
    }

    public void setRejectedStudentAuth(Long rejectedStudentAuth) {
        this.rejectedStudentAuth = rejectedStudentAuth;
    }

    public Long getRejectedBlueCardAuth() {
        return rejectedBlueCardAuth;
    }

    public void setRejectedBlueCardAuth(Long rejectedBlueCardAuth) {
        this.rejectedBlueCardAuth = rejectedBlueCardAuth;
    }
}

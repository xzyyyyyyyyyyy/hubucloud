package com.hubu.cloud.service.impl;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hubu.cloud.dto.admin.AdminSystemStats;
import com.hubu.cloud.dto.admin.BlueCardAuthApprovalRequest;
import com.hubu.cloud.dto.admin.StudentAuthApprovalRequest;
import com.hubu.cloud.entity.AuthApplication;
import com.hubu.cloud.entity.BlueCardAuthRecord;
import com.hubu.cloud.entity.StudentAuthRecord;
import com.hubu.cloud.entity.User;
import com.hubu.cloud.repository.AuthApplicationRepository;
import com.hubu.cloud.repository.BlueCardAuthRecordRepository;
import com.hubu.cloud.repository.StudentAuthRecordRepository;
import com.hubu.cloud.repository.UserRepository;
import com.hubu.cloud.service.AdminService;

/**
 * 管理员服务实现
 */
@Service
public class AdminServiceImpl implements AdminService {
    
    private final StudentAuthRecordRepository studentAuthRecordRepository;
    private final BlueCardAuthRecordRepository blueCardAuthRecordRepository;
    private final AuthApplicationRepository authApplicationRepository;
    private final UserRepository userRepository;
    
    public AdminServiceImpl(StudentAuthRecordRepository studentAuthRecordRepository,
                           BlueCardAuthRecordRepository blueCardAuthRecordRepository,
                           AuthApplicationRepository authApplicationRepository,
                           UserRepository userRepository) {
        this.studentAuthRecordRepository = studentAuthRecordRepository;
        this.blueCardAuthRecordRepository = blueCardAuthRecordRepository;
        this.authApplicationRepository = authApplicationRepository;
        this.userRepository = userRepository;
    }
    
    @Override
    public Page<StudentAuthRecord> getPendingStudentAuth(Pageable pageable) {
        return studentAuthRecordRepository.findPendingRecords(pageable);
    }
    
    @Override
    @Transactional
    public void approveStudentAuth(StudentAuthApprovalRequest request, Long adminId) {
        StudentAuthRecord authRecord = studentAuthRecordRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("认证记录不存在"));
        
        authRecord.setStatus(request.getStatus());
        authRecord.setApprovalReason(request.getReason());
        authRecord.setApprovedBy(adminId);
        authRecord.setApprovalTime(LocalDateTime.now());
        
        studentAuthRecordRepository.save(authRecord);
        
        // 如果审核通过，更新用户的学生状态
        if (request.getStatus() == 1) {
            User user = userRepository.findById(authRecord.getUserId())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            user.setIsStudent(true);
            user.setRealName(authRecord.getRealName());
            user.setStudentId(authRecord.getStudentId());
            userRepository.save(user);
        }
    }
    
    @Override
    public Page<BlueCardAuthRecord> getPendingBlueCardAuth(Pageable pageable) {
        return blueCardAuthRecordRepository.findPendingRecords(pageable);
    }
    
    @Override
    @Transactional
    public void approveBlueCardAuth(BlueCardAuthApprovalRequest request, Long adminId) {
        BlueCardAuthRecord authRecord = blueCardAuthRecordRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("认证记录不存在"));
        
        authRecord.setStatus(request.getStatus());
        authRecord.setApprovalReason(request.getReason());
        authRecord.setApprovedBy(adminId);
        authRecord.setApprovalTime(LocalDateTime.now());
        
        blueCardAuthRecordRepository.save(authRecord);
        
        // 如果审核通过，更新用户的黑卡状态
        if (request.getStatus() == 1) {
            User user = userRepository.findById(authRecord.getUserId())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            user.setIsBlueCard(true);
            user.setRealName(authRecord.getRealName());
            userRepository.save(user);
        }
    }
    
    @Override
    public AdminSystemStats getSystemStats() {
        Long totalUsers = userRepository.count();
        Long totalStudents = userRepository.countByIsStudentAndDeleted(true, 0);
        Long totalBlueCardUsers = userRepository.countByIsBlueCardAndDeleted(true, 0);
        
        Long pendingStudentAuth = studentAuthRecordRepository.countByStatus(0);
        Long approvedStudentAuth = studentAuthRecordRepository.countByStatus(1);
        Long rejectedStudentAuth = studentAuthRecordRepository.countByStatus(2);
        
        Long pendingBlueCardAuth = blueCardAuthRecordRepository.countByStatus(0);
        Long approvedBlueCardAuth = blueCardAuthRecordRepository.countByStatus(1);
        Long rejectedBlueCardAuth = blueCardAuthRecordRepository.countByStatus(2);
        
        AdminSystemStats stats = new AdminSystemStats();
        stats.setTotalUsers(totalUsers);
        stats.setTotalStudents(totalStudents);
        stats.setTotalBlueCardUsers(totalBlueCardUsers);
        stats.setPendingStudentAuth(pendingStudentAuth);
        stats.setPendingBlueCardAuth(pendingBlueCardAuth);
        stats.setApprovedStudentAuth(approvedStudentAuth);
        stats.setApprovedBlueCardAuth(approvedBlueCardAuth);
        stats.setRejectedStudentAuth(rejectedStudentAuth);
        stats.setRejectedBlueCardAuth(rejectedBlueCardAuth);
        
        return stats;
    }
    
    @Override
    public Page<StudentAuthRecord> getApprovedStudentAuth(Pageable pageable) {
        // 查询AuthApplication表中已通过的学生认证，然后转换为StudentAuthRecord格式
        Page<AuthApplication> authApps = authApplicationRepository.findByStatusAndTypeAndDeleted(1, "student", 0, pageable);
        return authApps.map(this::convertToStudentAuthRecord);
    }
    
    @Override
    public Page<BlueCardAuthRecord> getApprovedBlueCardAuth(Pageable pageable) {
        // 查询AuthApplication表中已通过的黑卡认证，然后转换为BlueCardAuthRecord格式
        Page<AuthApplication> authApps = authApplicationRepository.findByStatusAndTypeAndDeleted(1, "bluecard", 0, pageable);
        return authApps.map(this::convertToBlueCardAuthRecord);
    }
    
    private StudentAuthRecord convertToStudentAuthRecord(AuthApplication authApp) {
        StudentAuthRecord authRecord = new StudentAuthRecord();
        authRecord.setId(authApp.getId());
        authRecord.setUserId(authApp.getUserId());
        authRecord.setUsername(authApp.getUsername());
        authRecord.setRealName(authApp.getRealName());
        authRecord.setStudentId(authApp.getStudentId());
        authRecord.setMajor(authApp.getMajor());
        authRecord.setStatus(authApp.getStatus());
        authRecord.setApprovalTime(authApp.getReviewTime());
        authRecord.setCreatedTime(authApp.getCreatedAt());
        authRecord.setStudentCardImage(authApp.getStudentIdImage());
        return authRecord;
    }
    
    private BlueCardAuthRecord convertToBlueCardAuthRecord(AuthApplication authApp) {
        BlueCardAuthRecord authRecord = new BlueCardAuthRecord();
        authRecord.setId(authApp.getId());
        authRecord.setUserId(authApp.getUserId());
        authRecord.setUsername(authApp.getUsername());
        authRecord.setRealName(authApp.getRealName());
        authRecord.setStatus(authApp.getStatus());
        authRecord.setApprovalTime(authApp.getReviewTime());
        authRecord.setCreateTime(authApp.getCreatedAt());
        // 黑卡编号存储在company字段中
        authRecord.setBlueCardNumber(authApp.getCompany());
        return authRecord;
    }
    
    @Override
    @Transactional
    public void revokeStudentAuth(StudentAuthApprovalRequest request, Long adminId) {
        // 查询AuthApplication表中的认证记录
        AuthApplication authRecord = authApplicationRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("认证记录不存在"));
        
        // 撤销认证：设置状态为拒绝
        authRecord.setStatus(2);
        authRecord.setReviewComment(request.getReason() != null ? request.getReason() : "管理员撤销认证");
        authRecord.setReviewTime(LocalDateTime.now());
        
        authApplicationRepository.save(authRecord);
        
        // 更新用户状态：取消学生认证
        User user = userRepository.findById(authRecord.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setIsStudent(false);
        user.setStudentId(null);
        userRepository.save(user);
    }
    
    @Override
    @Transactional
    public void revokeBlueCardAuth(BlueCardAuthApprovalRequest request, Long adminId) {
        // 查询AuthApplication表中的认证记录
        AuthApplication authRecord = authApplicationRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("认证记录不存在"));
        
        // 撤销认证：设置状态为拒绝
        authRecord.setStatus(2);
        authRecord.setReviewComment(request.getReason() != null ? request.getReason() : "管理员撤销认证");
        authRecord.setReviewTime(LocalDateTime.now());
        
        authApplicationRepository.save(authRecord);
        
        // 更新用户状态：取消黑卡认证
        User user = userRepository.findById(authRecord.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setIsBlueCard(false);
        userRepository.save(user);
    }
}

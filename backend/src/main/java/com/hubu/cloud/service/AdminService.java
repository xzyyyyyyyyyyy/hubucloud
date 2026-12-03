package com.hubu.cloud.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hubu.cloud.dto.admin.AdminSystemStats;
import com.hubu.cloud.dto.admin.BlueCardAuthApprovalRequest;
import com.hubu.cloud.dto.admin.StudentAuthApprovalRequest;
import com.hubu.cloud.entity.BlueCardAuthRecord;
import com.hubu.cloud.entity.StudentAuthRecord;

/**
 * 管理员服务接口
 */
public interface AdminService {
    
    /**
     * 获取待审核的学生认证记录
     */
    Page<StudentAuthRecord> getPendingStudentAuth(Pageable pageable);
    
    /**
     * 审核学生认证
     */
    void approveStudentAuth(StudentAuthApprovalRequest request, Long adminId);
    
    /**
     * 获取待审核的黑卡认证记录
     */
    Page<BlueCardAuthRecord> getPendingBlueCardAuth(Pageable pageable);
    
    /**
     * 审核黑卡认证
     */
    void approveBlueCardAuth(BlueCardAuthApprovalRequest request, Long adminId);
    
    /**
     * 获取系统统计数据
     */
    AdminSystemStats getSystemStats();
    
    /**
     * 获取已通过的学生认证（需要二次审核）
     */
    Page<StudentAuthRecord> getApprovedStudentAuth(Pageable pageable);
    
    /**
     * 获取已通过的黑卡认证（需要二次审核）
     */
    Page<BlueCardAuthRecord> getApprovedBlueCardAuth(Pageable pageable);
    
    /**
     * 撤销学生认证
     */
    void revokeStudentAuth(StudentAuthApprovalRequest request, Long adminId);
    
    /**
     * 撤销黑卡认证
     */
    void revokeBlueCardAuth(BlueCardAuthApprovalRequest request, Long adminId);
}

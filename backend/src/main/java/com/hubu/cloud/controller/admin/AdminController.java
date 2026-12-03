package com.hubu.cloud.controller.admin;

import com.hubu.cloud.common.Result;
import com.hubu.cloud.dto.admin.AdminSystemStats;
import com.hubu.cloud.dto.admin.BlueCardAuthApprovalRequest;
import com.hubu.cloud.dto.admin.StudentAuthApprovalRequest;
import com.hubu.cloud.entity.BlueCardAuthRecord;
import com.hubu.cloud.entity.StudentAuthRecord;
import com.hubu.cloud.service.AdminService;
import com.hubu.cloud.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员控制器
 */
@Tag(name = "管理员接口", description = "管理员相关的操作接口")
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * 获取待审核的学生认证记录
     */
    @Operation(summary = "获取待审核的学生认证记录")
    @GetMapping("/student-auth/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<StudentAuthRecord>> getPendingStudentAuth(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<StudentAuthRecord> records = adminService.getPendingStudentAuth(pageable);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 审核学生认证
     */
    @Operation(summary = "审核学生认证")
    @PostMapping("/student-auth/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> approveStudentAuth(
            @Valid @RequestBody StudentAuthApprovalRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            adminService.approveStudentAuth(request, userPrincipal.getId());
            String action = request.getStatus() == 1 ? "通过" : "拒绝";
            return Result.success("学生认证审核" + action + "成功");
        } catch (Exception e) {
            return Result.error("审核失败: " + e.getMessage());
        }
    }

    /**
     * 获取待审核的黑卡认证记录
     */
    @Operation(summary = "获取待审核的黑卡认证记录")
    @GetMapping("/blue-card-auth/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<BlueCardAuthRecord>> getPendingBlueCardAuth(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<BlueCardAuthRecord> records = adminService.getPendingBlueCardAuth(pageable);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 审核黑卡认证
     */
    @Operation(summary = "审核黑卡认证")
    @PostMapping("/blue-card-auth/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> approveBlueCardAuth(
            @Valid @RequestBody BlueCardAuthApprovalRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            adminService.approveBlueCardAuth(request, userPrincipal.getId());
            String action = request.getStatus() == 1 ? "通过" : "拒绝";
            return Result.success("黑卡认证审核" + action + "成功");
        } catch (Exception e) {
            return Result.error("审核失败: " + e.getMessage());
        }
    }

    /**
     * 获取系统统计数据
     */
    @Operation(summary = "获取系统统计数据")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<AdminSystemStats> getSystemStats() {
        try {
            AdminSystemStats stats = adminService.getSystemStats();
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取已通过的学生认证（需要二次审核）
     */
    @Operation(summary = "获取已通过的学生认证（需要二次审核）")
    @GetMapping("/student-auth/approved")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<StudentAuthRecord>> getApprovedStudentAuth(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<StudentAuthRecord> records = adminService.getApprovedStudentAuth(pageable);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 获取已通过的黑卡认证（需要二次审核）
     */
    @Operation(summary = "获取已通过的黑卡认证（需要二次审核）")
    @GetMapping("/blue-card-auth/approved")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<BlueCardAuthRecord>> getApprovedBlueCardAuth(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<BlueCardAuthRecord> records = adminService.getApprovedBlueCardAuth(pageable);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 撤销学生认证
     */
    @Operation(summary = "撤销学生认证")
    @PostMapping("/student-auth/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> revokeStudentAuth(
            @Valid @RequestBody StudentAuthApprovalRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            adminService.revokeStudentAuth(request, userPrincipal.getId());
            return Result.success("学生认证撤销成功");
        } catch (Exception e) {
            return Result.error("撤销失败: " + e.getMessage());
        }
    }

    /**
     * 撤销黑卡认证
     */
    @Operation(summary = "撤销黑卡认证")
    @PostMapping("/blue-card-auth/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> revokeBlueCardAuth(
            @Valid @RequestBody BlueCardAuthApprovalRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            adminService.revokeBlueCardAuth(request, userPrincipal.getId());
            return Result.success("黑卡认证撤销成功");
        } catch (Exception e) {
            return Result.error("撤销失败: " + e.getMessage());
        }
    }
}

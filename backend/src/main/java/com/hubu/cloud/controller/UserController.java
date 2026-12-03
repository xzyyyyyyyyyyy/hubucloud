package com.hubu.cloud.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hubu.cloud.common.Result;
import com.hubu.cloud.dto.BlueCardAuthRequest;
import com.hubu.cloud.dto.ChangePasswordRequest;
import com.hubu.cloud.dto.StudentAuthRequest;
import com.hubu.cloud.dto.UpdateProfileRequest;
import com.hubu.cloud.service.UserService;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 学生认证
     */
    @PostMapping("/student/auth")
    public Result<String> studentAuth(@ModelAttribute StudentAuthRequest request) {
        try {
            userService.studentAuth(request);
            return Result.success("学生认证申请已提交，请等待管理员审核");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 黑卡认证
     */
    @PostMapping("/blue-card/auth")
    public Result<String> blueCardAuth(@ModelAttribute BlueCardAuthRequest request) {
        try {
            userService.blueCardAuth(request);
            return Result.success("黑卡认证申请已提交，请等待管理员审核");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public Result<Map<String, Object>> getProfile() {
        try {
            Map<String, Object> profile = userService.getCurrentUserProfile();
            return Result.success(profile);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户资料
     */
    @PostMapping("/profile/update")
    public Result<String> updateProfile(@RequestBody UpdateProfileRequest request) {
        try {
            userService.updateProfile(request);
            return Result.success("资料更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PostMapping("/password/change")
    public Result<String> changePassword(@RequestBody ChangePasswordRequest request) {
        try {
            userService.changePassword(request);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户认证状态
     */
    @GetMapping("/auth/status")
    public Result<Map<String, Object>> getAuthStatus() {
        try {
            Map<String, Object> authStatus = userService.getUserAuthStatus();
            return Result.success(authStatus);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消学生认证
     */
    @PostMapping("/student/cancel")
    public Result<String> cancelStudentAuth() {
        try {
            userService.cancelStudentAuth();
            return Result.success("学生认证已取消");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消黑卡认证
     */
    @PostMapping("/blue-card/cancel")
    public Result<String> cancelBlueCardAuth() {
        try {
            userService.cancelBlueCardAuth();
            return Result.success("黑卡认证已取消");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 头像上传
     */
    @PostMapping("/avatar/upload")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            String avatarUrl = userService.uploadAvatar(file);
            Map<String, String> result = Map.of("url", avatarUrl);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

package com.hubu.cloud.service;

import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.hubu.cloud.dto.BlueCardAuthRequest;
import com.hubu.cloud.dto.ChangePasswordRequest;
import com.hubu.cloud.dto.StudentAuthRequest;
import com.hubu.cloud.dto.UpdateProfileRequest;
import com.hubu.cloud.dto.UserRegisterRequest;

public interface UserService {
    void register(UserRegisterRequest request);

    /**
     * 学生身份认证
     */
    void studentAuth(StudentAuthRequest request);

    /**
     * 黑卡会员认证
     */
    void blueCardAuth(BlueCardAuthRequest request);

    /**
     * 更新用户资料
     */
    void updateProfile(UpdateProfileRequest request);

    /**
     * 修改密码
     */
    void changePassword(ChangePasswordRequest request);

    /**
     * 获取当前用户资料
     */
    Map<String, Object> getCurrentUserProfile();

    /**
     * 获取用户认证状态
     */
    Map<String, Object> getUserAuthStatus();

    /**
     * 取消学生认证
     */
    void cancelStudentAuth();

    /**
     * 取消黑卡认证
     */
    void cancelBlueCardAuth();

    /**
     * 头像上传
     */
    String uploadAvatar(MultipartFile file);
}

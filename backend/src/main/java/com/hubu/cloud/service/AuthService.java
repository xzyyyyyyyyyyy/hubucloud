package com.hubu.cloud.service;

import com.hubu.cloud.dto.LoginRequest;
import com.hubu.cloud.dto.LoginResponse;
import com.hubu.cloud.dto.RegisterRequest;
import com.hubu.cloud.entity.User;

/**
 * 认证服务接口
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
public interface AuthService {

    /**
     * 用户注册
     */
    User register(RegisterRequest registerRequest);

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 刷新Token
     */
    LoginResponse refreshToken(String token);

    /**
     * 用户登出
     */
    void logout(String token);
}
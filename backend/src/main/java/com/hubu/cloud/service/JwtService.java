package com.hubu.cloud.service;

import com.hubu.cloud.entity.User;
import java.util.Map;

public interface JwtService {
    /**
     * 生成JWT Token
     */
    String generateToken(User user, Map<String, Object> claims);

    /**
     * 校验并解析Token，返回用户名
     */
    String validateAndGetUsername(String token);

    /**
     * 判断Token是否有效
     */
    boolean isTokenValid(String token, User user);
}

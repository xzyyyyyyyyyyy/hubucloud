package com.hubu.cloud.service;

import com.hubu.cloud.entity.User;

public interface UserSessionService {
    /**
     * 保存用户会话到Redis
     */
    void saveUserSession(String token, User user);

    /**
     * 通过token获取用户信息
     */
    User getUserByToken(String token);

    /**
     * 删除用户会话
     */
    void deleteUserSession(String token);
}

// ...已移除重复声明，保留标准接口定义...
package com.hubu.cloud.service;

import com.hubu.cloud.entity.User;

/**
 * 缓存服务接口
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
public interface CacheService {
    /**
     * 通用缓存：存储任意对象
     */
    void put(String key, Object value);

    /**
     * 通用缓存：获取任意对象
     */
    Object get(String key);

    /**
     * 通用缓存：删除缓存
     */
    void remove(String key);

    /**
     * 缓存用户信息
     */
    void cacheUserInfo(Long userId, User user);

    /**
     * 获取缓存的用户信息
     */
    User getCachedUserInfo(Long userId);

    /**
     * 删除缓存的用户信息
     */
    void deleteCachedUserInfo(Long userId);

    /**
     * 缓存用户Token
     */
    void cacheUserToken(String token, Long userId, long expireSeconds);

    /**
     * 获取缓存的用户ID
     */
    Long getCachedUserId(String token);

    /**
     * 删除用户Token
     */
    void deleteUserToken(String token);

    /**
     * 缓存验证码
     */
    void cacheVerificationCode(String email, String code, long expireSeconds);

    /**
     * 获取缓存的验证码
     */
    String getCachedVerificationCode(String email);

    /**
     * 删除验证码
     */
    void deleteVerificationCode(String email);
}
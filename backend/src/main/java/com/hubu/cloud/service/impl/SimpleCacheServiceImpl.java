
package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.User;
import com.hubu.cloud.service.CacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 简单内存缓存服务实现
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Service
public class SimpleCacheServiceImpl implements CacheService {
    @Override
    public void put(String key, Object value) {
        cache.put(key, value);
    }

    @Override
    public Object get(String key) {
        return cache.get(key);
    }

    @Override
    public void remove(String key) {
        cache.remove(key);
    }

    private static final Logger logger = LoggerFactory.getLogger(SimpleCacheServiceImpl.class);
    
    private final ConcurrentMap<String, Object> cache = new ConcurrentHashMap<>();

    @Override
    public void cacheUserInfo(Long userId, User user) {
        String key = "user:info:" + userId;
        cache.put(key, user);
        logger.debug("缓存用户信息: {}", userId);
    }

    @Override
    public User getCachedUserInfo(Long userId) {
        String key = "user:info:" + userId;
        return (User) cache.get(key);
    }

    @Override
    public void deleteCachedUserInfo(Long userId) {
        String key = "user:info:" + userId;
        cache.remove(key);
    }

    @Override
    public void cacheUserToken(String token, Long userId, long expireSeconds) {
        String key = "token:" + token;
        cache.put(key, userId);
        logger.debug("缓存用户Token: {}", userId);
        // 注意：简单实现不支持过期时间，实际项目中应该使用Redis
    }

    @Override
    public Long getCachedUserId(String token) {
        String key = "token:" + token;
        Object result = cache.get(key);
        return result != null ? (Long) result : null;
    }

    @Override
    public void deleteUserToken(String token) {
        String key = "token:" + token;
        cache.remove(key);
    }

    @Override
    public void cacheVerificationCode(String email, String code, long expireSeconds) {
        String key = "verify:" + email;
        cache.put(key, code);
        // 注意：简单实现不支持过期时间
    }

    @Override
    public String getCachedVerificationCode(String email) {
        String key = "verify:" + email;
        Object result = cache.get(key);
        return result != null ? (String) result : null;
    }

    @Override
    public void deleteVerificationCode(String email) {
        String key = "verify:" + email;
        cache.remove(key);
    }
}
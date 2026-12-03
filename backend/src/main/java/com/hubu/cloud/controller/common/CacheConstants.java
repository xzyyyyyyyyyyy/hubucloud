package com.hubu.cloud.controller.common;

/**
 * 缓存常量
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
public class CacheConstants {

    /**
     * Private constructor to hide the implicit public one
     */
    private CacheConstants() {
        // Utility class
    }

    /**
     * 系统前缀
     */
    public static final String SYSTEM_PREFIX = "hubucloud:";

    /**
     * 用户信息缓存前缀
     */
    public static final String USER_INFO = SYSTEM_PREFIX + "user:info:";

    /**
     * 用户Token缓存前缀
     */
    public static final String USER_TOKEN = SYSTEM_PREFIX + "user:token:";

    /**
     * 用户登录失败次数前缀
     */
    public static final String USER_LOGIN_ATTEMPTS = SYSTEM_PREFIX + "user:login:attempts:";

    /**
     * 帖子信息缓存前缀
     */
    public static final String POST_INFO = SYSTEM_PREFIX + "post:info:";

    /**
     * 帖子浏览次数前缀
     */
    public static final String POST_VIEW_COUNT = SYSTEM_PREFIX + "post:view:";

    /**
     * 热门帖子缓存
     */
    public static final String HOT_POSTS = SYSTEM_PREFIX + "posts:hot";

    /**
     * 系统配置缓存前缀
     */
    public static final String CONFIG = SYSTEM_PREFIX + "config:";

    /**
     * 验证码缓存前缀
     */
    public static final String CAPTCHA = SYSTEM_PREFIX + "captcha:";

    /**
     * 默认过期时间（秒）- 1小时
     */
    public static final long DEFAULT_EXPIRE = 3600L;

    /**
     * 用户信息过期时间（秒）- 24小时
     */
    public static final long USER_EXPIRE = 86400L;

    /**
     * 帖子信息过期时间（秒）- 30分钟
     */
    public static final long POST_EXPIRE = 1800L;

    /**
     * 热门数据过期时间（秒）- 10分钟
     */
    public static final long HOT_DATA_EXPIRE = 600L;

    /**
     * 验证码过期时间（秒）- 5分钟
     */
    public static final long CAPTCHA_EXPIRE = 300L;
}
package com.hubu.cloud.common;

/**
 * 响应状态码枚举
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
public enum ResultCode {

    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "数据冲突"),
    VALIDATION_ERROR(422, "参数校验失败"),

    // 服务器错误
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),

    // 业务错误码 (10000-19999)
    // 用户相关 (10000-10999)
    USER_NOT_FOUND(10001, "用户不存在"),
    USER_ALREADY_EXISTS(10002, "用户已存在"),
    USERNAME_OR_PASSWORD_ERROR(10003, "用户名或密码错误"),
    USER_ACCOUNT_DISABLED(10004, "用户账号已禁用"),
    USER_NOT_VERIFIED(10005, "用户未认证"),

    // 认证相关 (11000-11999)
    TOKEN_INVALID(11001, "Token无效"),
    TOKEN_EXPIRED(11002, "Token已过期"),
    LOGIN_EXPIRED(11003, "登录已过期"),
    PERMISSION_DENIED(11004, "权限不足"),

    // 文件相关 (12000-12999)
    FILE_UPLOAD_ERROR(12001, "文件上传失败"),
    FILE_NOT_FOUND(12002, "文件不存在"),
    FILE_TYPE_NOT_SUPPORTED(12003, "文件类型不支持"),
    FILE_SIZE_EXCEEDED(12004, "文件大小超出限制"),

    // 数据相关 (13000-13999)
    DATA_NOT_FOUND(13001, "数据不存在"),
    DATA_ALREADY_EXISTS(13002, "数据已存在"),
    DATA_CONSTRAINT_VIOLATION(13003, "数据约束冲突"),

    // 缓存相关 (14000-14999)
    CACHE_ERROR(14001, "缓存操作失败"),

    // 搜索相关 (15000-15999)
    SEARCH_ERROR(15001, "搜索服务异常");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}

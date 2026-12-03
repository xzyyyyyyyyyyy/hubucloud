package com.hubu.cloud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录响应DTO
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Schema(description = "登录响应")
public class LoginResponse {

    @Schema(description = "JWT Token")
    private String token;

    @Schema(description = "Token类型", example = "Bearer")
    private String type;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "邮箱")
    private String email;

    // 默认构造函数
    public LoginResponse() {
    }

    // 全参构造函数
    public LoginResponse(String token, Long userId, String username, String nickname, String email) {
        this.token = token;
        this.type = "Bearer";
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.email = email;
    }

    // Getter和Setter方法
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
package com.hubu.cloud.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * 更新用户资料请求 DTO
 */
public class UpdateProfileRequest {
    
    @Size(min = 2, max = 20, message = "昵称长度在 2 到 20 个字符")
    private String nickname;
    
    @Email(message = "请输入正确的邮箱地址")
    private String email;
    
    @Size(max = 11, message = "手机号长度不能超过11位")
    private String phone;
    
    @Size(max = 200, message = "个人简介不能超过200字符")
    private String bio;

    // Getters and Setters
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}

package com.hubu.cloud.entity;

/**
 * 用户类型枚举
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
public enum UserType {
    STUDENT("学生"),
    TEACHER("教师"),
    ADMIN("管理员");
    
    private final String description;
    
    UserType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}

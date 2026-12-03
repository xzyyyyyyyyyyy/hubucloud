package com.hubu.cloud.dto;

import org.springframework.web.multipart.MultipartFile;

public class StudentAuthRequest {
    private String studentId;
    private String realName;  // 对应前端的 realName
    private String major;     // 对应前端的 major
    private String className; // 对应前端的 className
    private MultipartFile studentCard; // 对应前端的 studentCard

    public String getStudentId() {
        return studentId;
    }
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    public String getRealName() {
        return realName;
    }
    public void setRealName(String realName) {
        this.realName = realName;
    }
    public String getMajor() {
        return major;
    }
    public void setMajor(String major) {
        this.major = major;
    }
    public String getClassName() {
        return className;
    }
    public void setClassName(String className) {
        this.className = className;
    }
    public MultipartFile getStudentCard() {
        return studentCard;
    }
    public void setStudentCard(MultipartFile studentCard) {
        this.studentCard = studentCard;
    }
}

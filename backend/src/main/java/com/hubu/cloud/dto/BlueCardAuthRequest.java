package com.hubu.cloud.dto;

/**
 * 黑卡会员认证请求 DTO - 使用编号+姓名验证模式
 */
public class BlueCardAuthRequest {
    private String blueCardNumber; // 黑卡编号
    private String realName; // 真实姓名（需与黑卡记录中的姓名匹配）

    public String getBlueCardNumber() {
        return blueCardNumber;
    }
    
    public void setBlueCardNumber(String blueCardNumber) {
        this.blueCardNumber = blueCardNumber;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
}

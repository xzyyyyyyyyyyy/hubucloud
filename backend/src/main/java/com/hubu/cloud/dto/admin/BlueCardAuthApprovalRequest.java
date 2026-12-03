package com.hubu.cloud.dto.admin;

import jakarta.validation.constraints.NotNull;

/**
 * 黑卡认证审核请求DTO
 */
public class BlueCardAuthApprovalRequest {
    
    @NotNull(message = "认证记录ID不能为空")
    private Long id;
    
    @NotNull(message = "审核状态不能为空")
    private Integer status;
    
    private String reason;

    public BlueCardAuthApprovalRequest() {}

    public BlueCardAuthApprovalRequest(Long id, Integer status, String reason) {
        this.id = id;
        this.status = status;
        this.reason = reason;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

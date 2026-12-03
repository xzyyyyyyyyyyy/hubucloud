
package com.hubu.cloud.controller.common;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.common.Result;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 错误处理控制器
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@RestController
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public ResponseEntity<Result<String>> handleError(HttpServletRequest request) {
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String errorMessage = (String) request.getAttribute("jakarta.servlet.error.message");
        
        if (statusCode == null) {
            statusCode = 500;
        }
        
        String message = switch (statusCode) {
            case 403 -> "访问被拒绝，请检查权限";
            case 404 -> "请求的资源不存在";
            case 405 -> "请求方法不被允许";
            case 500 -> "服务器内部错误";
            default -> errorMessage != null ? errorMessage : "未知错误";
        };
        
        return ResponseEntity.status(statusCode)
                .body(Result.error("错误码: " + statusCode + ", " + message));
    }
}
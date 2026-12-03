package com.hubu.cloud.controller.common;

import com.hubu.cloud.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Tag(name = "系统健康检查", description = "系统状态检查接口")
@RestController
@RequestMapping("/health")
public class HealthController {

    @Operation(summary = "系统健康检查", description = "检查系统是否正常运行")
    @GetMapping("/check")
    public Result<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("service", "hubucloud-backend");
        health.put("version", "1.0.0");
        
        return Result.success("系统运行正常", health);
    }

    @Operation(summary = "简单ping测试", description = "最基础的连通性测试")
    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.success("pong");
    }
}
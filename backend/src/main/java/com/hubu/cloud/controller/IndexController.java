package com.hubu.cloud.controller;

import com.hubu.cloud.common.Result;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 首页控制器
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Tag(name = "系统首页", description = "系统首页和基本信息")
@RestController
public class IndexController {

    @Operation(summary = "系统首页", description = "获取系统基本信息")
    @GetMapping("/")
    public Result<Map<String, Object>> index() {
        Map<String, Object> data = new HashMap<>();
        data.put("application", "湖大萧云云");
        data.put("description", "校园生活一站式服务平台");
        data.put("version", "1.0.0");
        data.put("timestamp", LocalDateTime.now());
        
        Map<String, String> links = new HashMap<>();
        links.put("health", "/health");
        links.put("h2-console", "/h2-console");
        links.put("api-docs", "/swagger-ui.html");
        data.put("links", links);
        
        return Result.success("欢迎使用湖大萧云云API", data);
    }

    @Hidden
    @GetMapping("/favicon.ico")
    public void favicon() {
        // 空实现，避免404错误
    }
}
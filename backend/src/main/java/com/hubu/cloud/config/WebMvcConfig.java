package com.hubu.cloud.config;

import java.io.File;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 统一Web静态资源配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保上传目录存在
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 配置静态资源映射
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(31536000);
                
        // 配置图片上传路径映射 - 统一使用/upload/路径
        // 由于context-path是/api，实际访问路径是/api/upload/
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadDir.getAbsolutePath() + File.separator)
                .setCachePeriod(31536000);
                
        // 为了向后兼容，同时支持/files/路径
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + uploadDir.getAbsolutePath() + File.separator)
                .setCachePeriod(31536000);
    }
}

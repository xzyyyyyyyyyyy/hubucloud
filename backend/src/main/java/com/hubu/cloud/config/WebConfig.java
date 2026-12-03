package com.hubu.cloud.config;

import java.io.File;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.hubu.cloud.interceptor.UserActionLogInterceptor;
import com.hubu.cloud.service.UserActionLogService;

/**
 * Web配置
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.path:uploads}")
    private String uploadPath;
    
    private final UserActionLogService userActionLogService;
    
    public WebConfig(@Lazy UserActionLogService userActionLogService) {
        this.userActionLogService = userActionLogService;
    }

    /**
     * 配置CORS
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns(
                    "https://hubucloud.com",
                    "http://hubucloud.com", 
                    "https://www.hubucloud.com",
                    "http://www.hubucloud.com",
                    "http://localhost:*",
                    "http://127.0.0.1:*",
                    "http://192.168.*.*:*"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 配置静态资源处理
     * 注意：/api/files/** 路径由 FileAccessController 处理，不在这里配置
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保上传目录存在
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 只配置其他静态资源，不包括 /api/files/**
        registry.addResourceHandler("/api/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(31536000);
                
        // 兼容uploads路径（用于直接文件系统访问）
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir.getAbsolutePath() + File.separator)
                .setCachePeriod(31536000);
    }

    /**
     * 配置视图控制器
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 重定向根路径下的一些常见请求
        registry.addRedirectViewController("/docs", "/swagger-ui.html");
        registry.addRedirectViewController("/swagger", "/swagger-ui.html");
    }
    
    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册用户行为日志拦截器
        registry.addInterceptor(new UserActionLogInterceptor(userActionLogService))
                .addPathPatterns("/**") // 拦截所有路径
                .excludePathPatterns(
                    "/static/**",           // 静态资源
                    "/css/**",              // CSS文件
                    "/js/**",               // JS文件
                    "/images/**",           // 图片文件
                    "/favicon.ico",         // 网站图标
                    "/error",               // 错误页面
                    "/actuator/**",         // Spring Boot Actuator
                    "/swagger-ui/**",       // Swagger UI
                    "/api-docs/**",         // API文档
                    "/v3/api-docs/**",      // OpenAPI文档
                    "/api/static/**",       // 应用静态资源
                    "/uploads/**"           // 上传文件
                );
    }
}

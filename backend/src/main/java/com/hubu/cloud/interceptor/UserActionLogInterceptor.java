package com.hubu.cloud.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.hubu.cloud.security.UserPrincipal;
import com.hubu.cloud.service.UserActionLogService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 用户行为日志拦截器
 * 自动记录所有HTTP请求的用户行为
 */
public class UserActionLogInterceptor implements HandlerInterceptor {
    
    private static final Logger logger = LoggerFactory.getLogger(UserActionLogInterceptor.class);
    
    private final UserActionLogService userActionLogService;
    
    public UserActionLogInterceptor(UserActionLogService userActionLogService) {
        this.userActionLogService = userActionLogService;
    }
    
    // 请求开始时间的线程本地变量
    private static final ThreadLocal<Long> REQUEST_START_TIME = new ThreadLocal<>();
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 记录请求开始时间
        REQUEST_START_TIME.set(System.currentTimeMillis());
        return true;
    }
    
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 在视图渲染之前，可以在这里进行一些处理
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        try {
            // 计算处理时间
            Long startTime = REQUEST_START_TIME.get();
            long processingTime = startTime != null ? System.currentTimeMillis() - startTime : 0;
            
            // 获取当前用户信息
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Long userId = null;
            String username = null;
            
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserPrincipal userPrincipal) {
                userId = userPrincipal.getId();
                username = userPrincipal.getUsername();
            }
            
            // 确定操作类型
            String actionType = determineActionType(request);
            
            // 构建操作描述
            String actionDescription = buildActionDescription(request, response, processingTime);
            
            // 异步记录用户行为日志
            userActionLogService.logUserActionAsync(userId, username, actionType, actionDescription, request);
            
        } catch (Exception e) {
            logger.error("记录用户行为日志失败: {}", e.getMessage(), e);
        } finally {
            // 清理线程本地变量
            REQUEST_START_TIME.remove();
        }
    }
    
    /**
     * 根据请求确定操作类型
     */
    private String determineActionType(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        
        // 使用策略简化复杂度
        String actionType = determineActionByUri(uri);
        if (actionType != null) {
            return actionType;
        }
        
        // 默认按HTTP方法分类
        return getDefaultActionType(method);
    }
    
    /**
     * 根据URI确定操作类型
     */
    private String determineActionByUri(String uri) {
        // 认证相关
        if (uri.contains("/login")) return "LOGIN";
        if (uri.contains("/logout")) return "LOGOUT";
        if (uri.contains("/register")) return "REGISTER";
        if (uri.contains("/student-auth")) return "STUDENT_AUTH";
        if (uri.contains("/blue-card-auth")) return "BLUECARD_AUTH";
        
        // 特殊功能
        if (uri.contains("/upload")) return "UPLOAD_FILE";
        if (uri.contains("/admin")) return "ADMIN_ACTION";
        if (uri.contains("/search")) return "SEARCH";
        if (uri.contains("/profile")) return "VIEW_PROFILE";
        
        return null; // 让调用者使用默认逻辑
    }
    
    /**
     * 获取默认操作类型
     */
    private String getDefaultActionType(String method) {
        return switch (method) {
            case "GET" -> "VIEW_CONTENT";
            case "POST" -> "CREATE_CONTENT";
            case "PUT", "PATCH" -> "UPDATE_CONTENT";
            case "DELETE" -> "DELETE_CONTENT";
            default -> "HTTP_REQUEST";
        };
    }
    
    /**
     * 构建操作描述
     */
    private String buildActionDescription(HttpServletRequest request, HttpServletResponse response, long processingTime) {
        StringBuilder description = new StringBuilder();
        
        description.append(request.getMethod()).append(" ");
        description.append(request.getRequestURI());
        
        // 添加查询参数（如果有的话）
        String queryString = request.getQueryString();
        if (queryString != null && !queryString.isEmpty()) {
            description.append("?").append(queryString);
        }
        
        description.append(" - ");
        description.append("Status: ").append(response.getStatus());
        description.append(", Time: ").append(processingTime).append("ms");
        
        return description.toString();
    }
}

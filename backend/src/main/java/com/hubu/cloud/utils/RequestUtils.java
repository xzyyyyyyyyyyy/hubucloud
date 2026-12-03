package com.hubu.cloud.utils;

import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * HTTP请求工具类
 */
public class RequestUtils {
    
    private static final String[] IP_HEADER_CANDIDATES = {
        "X-Forwarded-For",
        "Proxy-Client-IP",
        "WL-Proxy-Client-IP", 
        "HTTP_X_FORWARDED_FOR",
        "HTTP_X_FORWARDED",
        "HTTP_X_CLUSTER_CLIENT_IP",
        "HTTP_CLIENT_IP",
        "HTTP_FORWARDED_FOR",
        "HTTP_FORWARDED",
        "HTTP_VIA",
        "REMOTE_ADDR",
        "X-Real-IP"
    };
    
    private static final String UNKNOWN = "unknown";
    private static final String LOCALHOST_IPV4 = "127.0.0.1";
    private static final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";
    
    /**
     * 获取客户端真实IP地址
     * 
     * @param request HTTP请求对象
     * @return 客户端IP地址
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return UNKNOWN;
        }
        
        for (String header : IP_HEADER_CANDIDATES) {
            String ip = request.getHeader(header);
            if (isValidIp(ip)) {
                // 多级代理的情况，第一个IP为客户端真实IP
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }
        
        // 如果所有header都没有找到，使用request.getRemoteAddr()
        String ip = request.getRemoteAddr();
        
        // 本机访问时，返回真实IP
        if (LOCALHOST_IPV4.equals(ip) || LOCALHOST_IPV6.equals(ip)) {
            try {
                ip = java.net.InetAddress.getLocalHost().getHostAddress();
            } catch (Exception e) {
                // 忽略异常，返回原IP
            }
        }
        
        return ip;
    }
    
    /**
     * 验证IP地址是否有效
     * 
     * @param ip IP地址字符串
     * @return 是否为有效IP
     */
    private static boolean isValidIp(String ip) {
        return StringUtils.hasText(ip) && 
               !UNKNOWN.equalsIgnoreCase(ip) &&
               !ip.trim().isEmpty();
    }
    
    /**
     * 获取请求的完整URL
     * 
     * @param request HTTP请求对象
     * @return 完整URL
     */
    public static String getFullRequestUrl(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        
        StringBuilder url = new StringBuilder(request.getRequestURL().toString());
        String queryString = request.getQueryString();
        
        if (StringUtils.hasText(queryString)) {
            url.append("?").append(queryString);
        }
        
        return url.toString();
    }
    
    /**
     * 获取请求的用户代理信息
     * 
     * @param request HTTP请求对象
     * @return User-Agent字符串
     */
    public static String getUserAgent(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        return request.getHeader("User-Agent");
    }
    
    /**
     * 获取请求的Referer信息
     * 
     * @param request HTTP请求对象
     * @return Referer字符串
     */
    public static String getReferer(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        return request.getHeader("Referer");
    }
    
    /**
     * 判断是否为Ajax请求
     * 
     * @param request HTTP请求对象
     * @return 是否为Ajax请求
     */
    public static boolean isAjaxRequest(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        
        String xRequestedWith = request.getHeader("X-Requested-With");
        return "XMLHttpRequest".equals(xRequestedWith);
    }
    
    /**
     * 判断是否为移动端请求
     * 
     * @param request HTTP请求对象
     * @return 是否为移动端请求
     */
    public static boolean isMobileRequest(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        
        String userAgent = getUserAgent(request);
        if (!StringUtils.hasText(userAgent)) {
            return false;
        }
        
        userAgent = userAgent.toLowerCase();
        return userAgent.contains("mobile") || 
               userAgent.contains("android") || 
               userAgent.contains("iphone") || 
               userAgent.contains("ipad") || 
               userAgent.contains("windows phone");
    }
    
    /**
     * 获取请求体大小（字节）
     * 
     * @param request HTTP请求对象
     * @return 请求体大小
     */
    public static long getRequestSize(HttpServletRequest request) {
        if (request == null) {
            return 0;
        }
        
        int contentLength = request.getContentLength();
        return contentLength > 0 ? contentLength : 0;
    }
}

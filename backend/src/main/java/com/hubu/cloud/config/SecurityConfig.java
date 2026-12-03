package com.hubu.cloud.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import com.hubu.cloud.security.JwtAuthenticationFilter;
import com.hubu.cloud.service.UserDetailsServiceImpl;

/**
 * Spring Security配置类
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {


    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.disable())  // 暂时禁用CORS，使用WebConfig中的配置
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authorize -> authorize
                // 所有路径使用AntPathRequestMatcher保持一致
                .requestMatchers(
                    new AntPathRequestMatcher("/"),                    // 根路径
                    new AntPathRequestMatcher("/auth/**"),             // 认证相关
                    new AntPathRequestMatcher("/database/**"),         // 数据库管理
                    new AntPathRequestMatcher("/health/**"),           // 健康检查
                    new AntPathRequestMatcher("/h2-console/**"),       // H2控制台
                    new AntPathRequestMatcher("/swagger-ui/**"),       // Swagger UI
                    new AntPathRequestMatcher("/swagger-ui.html"),     // Swagger主页
                    new AntPathRequestMatcher("/v3/api-docs/**"),      // OpenAPI文档
                    new AntPathRequestMatcher("/swagger-resources/**"),// Swagger资源
                    new AntPathRequestMatcher("/webjars/**"),          // 静态资源
                    new AntPathRequestMatcher("/error"),               // 错误页面
                    new AntPathRequestMatcher("/favicon.ico"),         // 图标
                    new AntPathRequestMatcher("/post/list"),           // 允许/post/list匿名访问
                    new AntPathRequestMatcher("/api/files/**"),        // 文件访问路径
                    new AntPathRequestMatcher("/api/upload/**"),       // 上传文件访问路径 - 重要！
                    new AntPathRequestMatcher("/upload/**"),           // 直接上传路径
                    new AntPathRequestMatcher("/files/**"),            // 旧的文件访问路径
                    
                    // === 游客可访问的查看类API ===
                    // 商铺相关查看API
                    new AntPathRequestMatcher("/api/restaurant/list", "GET"),
                    new AntPathRequestMatcher("/api/restaurant/category/**", "GET"),
                    new AntPathRequestMatcher("/api/restaurant/*/detail", "GET"),
                    new AntPathRequestMatcher("/api/restaurant/reviews/**", "GET"),
                    
                    // 论坛查看API
                    new AntPathRequestMatcher("/api/post/list", "GET"),
                    new AntPathRequestMatcher("/api/post/*/detail", "GET"),
                    new AntPathRequestMatcher("/api/post/category/**", "GET"),
                    
                    // 活动查看API
                    new AntPathRequestMatcher("/api/events/list", "GET"),
                    new AntPathRequestMatcher("/api/events/*/detail", "GET"),
                    
                    // 公告查看API
                    new AntPathRequestMatcher("/api/announcements/list", "GET"),
                    new AntPathRequestMatcher("/api/announcements/*/detail", "GET"),
                    
                    // 兼职信息查看API
                    new AntPathRequestMatcher("/api/jobs/list", "GET"),
                    new AntPathRequestMatcher("/api/jobs/*/detail", "GET"),
                    
                    // 二手市场查看API
                    new AntPathRequestMatcher("/api/market/list", "GET"),
                    new AntPathRequestMatcher("/api/market/*/detail", "GET"),
                    
                    // 失物招领查看API
                    new AntPathRequestMatcher("/api/lostfound/list", "GET"),
                    new AntPathRequestMatcher("/api/lostfound/*/detail", "GET"),
                    
                    // 快递代拿查看API
                    new AntPathRequestMatcher("/api/express/list", "GET"),
                    new AntPathRequestMatcher("/api/express/*/detail", "GET"),
                    
                    // 搜索API
                    new AntPathRequestMatcher("/api/search/**", "GET"),
                    
                    // 用户认证状态查询（无需登录也能调用）
                    new AntPathRequestMatcher("/api/auth/status", "GET"),
                    
                    // 开发环境临时允许所有GET请求
                    new AntPathRequestMatcher("/api/**", "GET")
                ).permitAll()
                // 其他请求需要认证
                .anyRequest().authenticated()
            )
            .headers(headers -> headers
                .frameOptions(org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig::disable) // 允许H2控制台使用iframe
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
}
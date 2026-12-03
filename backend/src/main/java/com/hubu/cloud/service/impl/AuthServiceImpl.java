package com.hubu.cloud.service.impl;

import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.hubu.cloud.dto.LoginRequest;
import com.hubu.cloud.dto.LoginResponse;
import com.hubu.cloud.dto.RegisterRequest;
import com.hubu.cloud.entity.User;
import com.hubu.cloud.exception.BusinessException;
import com.hubu.cloud.repository.UserRepository;
import com.hubu.cloud.service.AuthService;
import com.hubu.cloud.service.CacheService;
import com.hubu.cloud.utils.JwtUtil;

/**
 * 认证服务实现类
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private JwtUtil jwtUtil;

    // 使用简单的密码编码器
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User register(RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsernameAndDeleted(registerRequest.getUsername(), 0)) {
            throw new BusinessException("用户名已存在");
        }

        // 检查邮箱是否已存在（只有在邮箱不为空时才检查）
        if (registerRequest.getEmail() != null && 
            !registerRequest.getEmail().trim().isEmpty() &&
            userRepository.existsByEmailAndDeleted(registerRequest.getEmail(), 0)) {
            throw new BusinessException("邮箱已被使用");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setNickname(registerRequest.getNickname());
        // 处理邮箱字段：空字符串转换为null
        String email = registerRequest.getEmail();
        user.setEmail((email != null && !email.trim().isEmpty()) ? email : null);
        user.setStudentId(registerRequest.getStudentId());
        user.setMajor(registerRequest.getMajor());
        user.setGradeYear(registerRequest.getGradeYear());
        user.setStatus(1); // 默认激活状态
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDeleted(0);

        User savedUser = userRepository.save(user);
        
        // 缓存用户信息
        cacheService.cacheUserInfo(savedUser.getId(), savedUser);
        
        logger.info("用户注册成功: {}", savedUser.getUsername());
        return savedUser;
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // 查找用户
        Optional<User> userOpt = userRepository.findByUsernameAndDeleted(
            loginRequest.getUsername(), 0);
        
        if (userOpt.isEmpty()) {
            throw new BusinessException("用户名或密码错误");
        }

        User user = userOpt.get();
        
        // 验证密码
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }

        // 生成JWT Token（使用重载方法）
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        
        // 缓存Token
        cacheService.cacheUserToken(token, user.getId(), 604800); // 7天
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        // 构建响应（使用默认构造函数 + setter）
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setType("Bearer");
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setEmail(user.getEmail());

        logger.info("用户登录成功: {}", user.getUsername());
        return response;
    }

    @Override
    public LoginResponse refreshToken(String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null) {
            throw new BusinessException("Token无效");
        }

        Optional<User> userOpt = userRepository.findByUsernameAndDeleted(username, 0);
        if (userOpt.isEmpty()) {
            throw new BusinessException("用户不存在");
        }

        User user = userOpt.get();
        String newToken = jwtUtil.generateToken(user.getUsername(), user.getId());
        
        // 删除旧Token，缓存新Token
        cacheService.deleteUserToken(token);
        cacheService.cacheUserToken(newToken, user.getId(), 604800);

        LoginResponse response = new LoginResponse();
        response.setToken(newToken);
        response.setType("Bearer");
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setEmail(user.getEmail());

        return response;
    }

    @Override
    public void logout(String token) {
        cacheService.deleteUserToken(token);
        logger.info("用户登出成功");
    }
}
package com.hubu.cloud.service.impl;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.hubu.cloud.dto.BlueCardAuthRequest;
import com.hubu.cloud.dto.ChangePasswordRequest;
import com.hubu.cloud.dto.UpdateProfileRequest;
import com.hubu.cloud.dto.UserRegisterRequest;
import com.hubu.cloud.entity.AuthApplication;
import com.hubu.cloud.entity.User;
import com.hubu.cloud.repository.AuthApplicationRepository;
import com.hubu.cloud.repository.UserRepository;
import com.hubu.cloud.service.UnifiedImageService;
import com.hubu.cloud.service.UserService;

@Service
public class UserServiceImpl implements UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    private static final String USER_NOT_FOUND = "用户不存在";
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthApplicationRepository authApplicationRepository;
    private final UnifiedImageService unifiedImageService;
    
    public UserServiceImpl(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          AuthApplicationRepository authApplicationRepository,
                          UnifiedImageService unifiedImageService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authApplicationRepository = authApplicationRepository;
        this.unifiedImageService = unifiedImageService;
    }

    /**
     * 黑卡会员认证实现
     * 使用统一的AuthApplication系统
     */
    @Override
    public void blueCardAuth(BlueCardAuthRequest request) {
        if (request == null || !StringUtils.hasText(request.getBlueCardNumber()) 
                || !StringUtils.hasText(request.getRealName())) {
            throw new IllegalArgumentException("黑卡编号和姓名不能为空");
        }

        // 获取当前用户
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

        // 检查是否已有待审核的黑卡认证申请
        boolean hasPendingAuth = !authApplicationRepository.findByUserIdAndTypeAndStatusAndDeleted(
                user.getId(), "bluecard", 1, 0).isEmpty(); // 检查已通过的申请
        if (hasPendingAuth) {
            throw new IllegalArgumentException("您已有黑卡认证申请，如需修改请联系管理员");
        }

        // 创建认证申请记录
        AuthApplication authApplication = new AuthApplication();
        authApplication.setUserId(user.getId());
        authApplication.setUsername(user.getUsername());
        authApplication.setNickname(user.getNickname());
        authApplication.setRealName(request.getRealName());
        authApplication.setType("bluecard");
        authApplication.setStatus(1); // 自动通过（前端显示认证成功）
        authApplication.setReviewTime(java.time.LocalDateTime.now());
        authApplication.setReviewComment("自动通过，等待管理员二次审核");
        
        // 保存黑卡相关信息到其他字段
        authApplication.setCompany(request.getBlueCardNumber()); // 临时存储黑卡编号
        
        authApplicationRepository.save(authApplication);
        
        // 立即更新用户的黑卡状态（前端显示认证成功）
        user.setIsBlueCard(true);
        user.setRealName(request.getRealName());
        userRepository.save(user);
        
        logger.info("黑卡认证申请提交成功并自动通过（等待管理员二次审核）: 用户ID={}, 黑卡编号={}", 
                   authApplication.getUserId(), request.getBlueCardNumber());
    }
    
    /**
     * 学生身份认证实现
     * 使用统一的AuthApplication系统
     */
    @Override
    public void studentAuth(com.hubu.cloud.dto.StudentAuthRequest request) {
        if (request == null || !org.springframework.util.StringUtils.hasText(request.getStudentId())
                || !org.springframework.util.StringUtils.hasText(request.getRealName())
                || !org.springframework.util.StringUtils.hasText(request.getMajor())
                || request.getStudentCard() == null || request.getStudentCard().isEmpty()) {
            throw new IllegalArgumentException("参数不完整");
        }

        // 获取当前登录用户
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

        // 检查是否已有待审核的学生认证申请
        boolean hasPendingAuth = !authApplicationRepository.findByUserIdAndTypeAndStatusAndDeleted(
                user.getId(), "student", 0, 0).isEmpty();
        if (hasPendingAuth) {
            throw new IllegalArgumentException("您已有待审核的学生认证申请，请耐心等待");
        }

        // 保存学生证图片
        String studentCardImageUrl = null;
        if (request.getStudentCard() != null && !request.getStudentCard().isEmpty()) {
            try {
                // 将MultipartFile转换为Base64格式并保存
                byte[] fileBytes = request.getStudentCard().getBytes();
                String contentType = request.getStudentCard().getContentType();
                if (contentType == null) {
                    contentType = "image/jpeg";
                }
                String base64Data = "data:" + contentType + ";base64," + 
                                   java.util.Base64.getEncoder().encodeToString(fileBytes);
                studentCardImageUrl = unifiedImageService.saveBase64Image(base64Data);
            } catch (IOException e) {
                throw new IllegalArgumentException("学生证图片保存失败: " + e.getMessage());
            }
        }

        // 创建认证申请记录
        AuthApplication authApplication = new AuthApplication();
        authApplication.setUserId(user.getId());
        authApplication.setUsername(user.getUsername());
        authApplication.setNickname(user.getNickname());
        authApplication.setStudentId(request.getStudentId());
        authApplication.setRealName(request.getRealName());
        authApplication.setMajor(request.getMajor());
        authApplication.setType("student");
        authApplication.setStudentIdImage(studentCardImageUrl);
        authApplication.setStatus(1); // 自动通过（前端显示认证成功）
        authApplication.setReviewTime(java.time.LocalDateTime.now());
        authApplication.setReviewComment("自动通过，等待管理员二次审核");
        
        authApplicationRepository.save(authApplication);
        
        // 立即更新用户的学生状态（前端显示认证成功）
        user.setIsStudent(true);
        user.setRealName(request.getRealName());
        user.setStudentId(request.getStudentId());
        userRepository.save(user);
        
        logger.info("学生认证申请提交成功并自动通过（等待管理员二次审核）: 用户ID={}, 学号={}", 
                   authApplication.getUserId(), authApplication.getStudentId());
    }

    @Override
    public void register(UserRegisterRequest request) {
        // 检查用户名是否已注册
        if (userRepository.existsByUsernameAndDeleted(request.getUsername(), 0)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        // 检查邮箱是否已注册（只有当邮箱不为空时才检查）
        if (StringUtils.hasText(request.getEmail()) && 
            userRepository.existsByEmailAndDeleted(request.getEmail(), 0)) {
            throw new IllegalArgumentException("邮箱已注册");
        }
        
        // 保存用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // 只有当邮箱不为空时才设置邮箱
        if (StringUtils.hasText(request.getEmail())) {
            user.setEmail(request.getEmail());
        } else {
            user.setEmail(null); // 确保存储NULL而不是空字符串
        }
        
        // 设置其他可选字段
        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StringUtils.hasText(request.getStudentId())) {
            user.setStudentId(request.getStudentId());
        }
        if (StringUtils.hasText(request.getMajor())) {
            user.setMajor(request.getMajor());
        }
        if (request.getGradeYear() != null) {
            user.setGradeYear(request.getGradeYear());
        }
        
        userRepository.save(user);
    }

    /**
     * 更新用户资料
     */
    @Override
    public void updateProfile(UpdateProfileRequest request) {
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

        // 更新用户信息
        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StringUtils.hasText(request.getEmail())) {
            // 检查新邮箱是否已被其他用户使用
            if (userRepository.existsByEmailAndDeleted(request.getEmail(), 0) && 
                !request.getEmail().equals(user.getEmail())) {
                throw new IllegalArgumentException("该邮箱已被使用");
            }
            user.setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }

        userRepository.save(user);
    }

    /**
     * 修改密码
     */
    @Override
    public void changePassword(ChangePasswordRequest request) {
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

        // 验证当前密码
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("当前密码不正确");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    /**
     * 获取当前用户资料
     */
    @Override
    public java.util.Map<String, Object> getCurrentUserProfile() {
        // 获取当前认证的用户
        org.springframework.security.core.Authentication authentication = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getName())) {
            throw new IllegalStateException("用户未登录");
        }
        
        String currentUsername = authentication.getName();
        User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

        java.util.Map<String, Object> profile = new java.util.HashMap<>();
        
        // 基本用户信息
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("nickname", user.getNickname());
        profile.put("email", user.getEmail());
        profile.put("phone", user.getPhone());
        profile.put("avatar", user.getAvatar());
        profile.put("bio", user.getBio());
        
        // 学生信息
        profile.put("studentId", user.getStudentId());
        profile.put("realName", user.getRealName());
        profile.put("major", user.getMajor());
        profile.put("gradeYear", user.getGradeYear());
        profile.put("isStudent", user.getIsStudent() != null && user.getIsStudent());
        profile.put("isBlueCard", user.getIsBlueCard() != null && user.getIsBlueCard());
        
        // 权限状态 - 这是关键字段
        profile.put("permissionStatus", user.getPermissionStatus());
        
        // 账户状态
        profile.put("status", user.getStatus());
        profile.put("gender", user.getGender());
        profile.put("birthday", user.getBirthday());
        profile.put("onlineStatus", user.getOnlineStatus());
        profile.put("createdAt", user.getCreatedAt());
        profile.put("updatedAt", user.getUpdatedAt());
        profile.put("lastLoginTime", user.getLastLoginTime());
        
        return profile;
    }

    /**
     * 获取用户认证状态
     */
    @Override
    public java.util.Map<String, Object> getUserAuthStatus() {
        // 获取当前认证的用户
        org.springframework.security.core.Authentication authentication = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        
        // 检查是否有有效的认证用户
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getName())) {
            // 返回默认的未认证状态
            java.util.Map<String, Object> authStatus = new java.util.HashMap<>();
            authStatus.put("isStudent", false);
            authStatus.put("isBlueCard", false);
            authStatus.put("realName", null);
            authStatus.put("studentId", null);
            authStatus.put("phone", null);
            authStatus.put("studentAuth", null);
            authStatus.put("blueCardAuth", null);
            return authStatus;
        }
        
        String currentUsername = authentication.getName();
        User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

        java.util.Map<String, Object> authStatus = new java.util.HashMap<>();
        
        // 基本用户信息
        authStatus.put("isStudent", user.getIsStudent() != null && user.getIsStudent());
        authStatus.put("isBlueCard", user.getIsBlueCard() != null && user.getIsBlueCard());
        authStatus.put("realName", user.getRealName());
        authStatus.put("studentId", user.getStudentId());
        authStatus.put("phone", user.getPhone());
        
        // 学生认证状态 - 从AuthApplication表查询
        java.util.List<AuthApplication> studentAuthApps = authApplicationRepository.findByUserIdAndTypeAndDeleted(
                user.getId(), "student", 0, org.springframework.data.domain.PageRequest.of(0, 1, 
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"))).getContent();
        if (!studentAuthApps.isEmpty()) {
            AuthApplication latestStudentAuth = studentAuthApps.get(0);
            java.util.Map<String, Object> studentAuthStatus = new java.util.HashMap<>();
            studentAuthStatus.put("status", latestStudentAuth.getStatus());
            studentAuthStatus.put("reason", latestStudentAuth.getReviewComment());
            studentAuthStatus.put("submittedAt", latestStudentAuth.getCreatedAt());
            studentAuthStatus.put("approvedAt", latestStudentAuth.getReviewTime());
            authStatus.put("studentAuth", studentAuthStatus);
        } else {
            authStatus.put("studentAuth", null);
        }
        
        // 黑卡认证状态 - 从AuthApplication表查询
        java.util.List<AuthApplication> blueCardAuthApps = authApplicationRepository.findByUserIdAndTypeAndDeleted(
                user.getId(), "bluecard", 0, org.springframework.data.domain.PageRequest.of(0, 1, 
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"))).getContent();
        if (!blueCardAuthApps.isEmpty()) {
            AuthApplication latestBlueCardAuth = blueCardAuthApps.get(0);
            java.util.Map<String, Object> blueCardAuthStatus = new java.util.HashMap<>();
            blueCardAuthStatus.put("status", latestBlueCardAuth.getStatus());
            blueCardAuthStatus.put("reason", latestBlueCardAuth.getReviewComment());
            blueCardAuthStatus.put("submittedAt", latestBlueCardAuth.getCreatedAt());
            blueCardAuthStatus.put("approvedAt", latestBlueCardAuth.getReviewTime());
            authStatus.put("blueCardAuth", blueCardAuthStatus);
        } else {
            authStatus.put("blueCardAuth", null);
        }
        
        return authStatus;
    }

    /**
     * 取消学生认证
     */
    @Override
    public void cancelStudentAuth() {
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

        // 清除用户的学生认证状态
        user.setIsStudent(false);
        user.setStudentId(null);
        userRepository.save(user);
    }

    /**
     * 取消黑卡认证
     */
    @Override
    public void cancelBlueCardAuth() {
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

        // 清除用户的黑卡认证状态
        user.setIsBlueCard(false);
        userRepository.save(user);
    }

    /**
     * 头像上传
     */
    @Override
    public String uploadAvatar(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("只支持图片文件");
        }

        // 验证文件大小 (最大30MB, 原10MB 已提升)
        if (file.getSize() > 30L * 1024 * 1024) {
            throw new IllegalArgumentException("文件大小不能超过30MB");
        }

        try {
            // 将MultipartFile转换为Base64格式
            byte[] fileBytes = file.getBytes();
            String base64Data = "data:" + contentType + ";base64," + 
                               java.util.Base64.getEncoder().encodeToString(fileBytes);

            // 使用UnifiedImageService保存文件
            String avatarUrl = unifiedImageService.saveBase64Image(base64Data);
            
            if (avatarUrl == null) {
                throw new RuntimeException("头像保存失败");
            }

            // 更新用户头像
            String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getName();
            User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
                    .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND));

            // 删除旧头像文件
            if (StringUtils.hasText(user.getAvatar()) && unifiedImageService.isBase64Image(user.getAvatar())) {
                unifiedImageService.deleteImage(user.getAvatar());
            }

            user.setAvatar(avatarUrl);
            userRepository.save(user);

            logger.info("用户 {} 上传头像成功: {}", currentUsername, avatarUrl);
            return avatarUrl;

        } catch (IOException e) {
            logger.error("头像上传失败", e);
            throw new RuntimeException("头像上传失败: " + e.getMessage());
        }
    }
}

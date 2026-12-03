# 违法有害信息防范处置和记录保存措施

## 概述

湖大萧云平台作为校园生活服务平台，建立了完善的违法有害信息防范处置体系，涵盖用户账号管理、通讯群组功能、内容发布与转发、评论互动等全方位安全防护，确保平台内容健康、合规、安全。

## 一、用户账号管理安全措施

### 1.1 用户账号规范管理

#### 用户名管理
```sql
-- 用户基础信息表（包含用户名规范控制）
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,           -- 用户名，严格长度和字符限制
    nickname VARCHAR(50),                           -- 昵称，支持中文但需审核
    password VARCHAR(100) NOT NULL,                 -- 密码加密存储
    email VARCHAR(100) UNIQUE,                      -- 邮箱验证
    phone VARCHAR(20),                              -- 手机号验证
    real_name VARCHAR(50),                          -- 实名认证用真实姓名
    avatar VARCHAR(255),                            -- 头像，需内容审核
    
    -- 认证和权限控制
    is_student BOOLEAN DEFAULT FALSE,               -- 学生认证状态
    is_blue_card BOOLEAN DEFAULT FALSE,             -- 黑卡会员认证状态
    permission_status INT DEFAULT 0,                -- 权限等级（0-普通用户，1-管理员）
    status INT DEFAULT 1,                           -- 账户状态（0-禁用，1-启用）
    
    -- 审计和追踪字段
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    last_login_time DATETIME,
    deleted INT DEFAULT 0,                          -- 软删除标记
    
    -- 索引优化
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_real_name (real_name),
    INDEX idx_permission_status (permission_status),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
);
```

#### 用户名和昵称限制规则
```java
@Entity
@Table(name = "users")
public class User {
    // 用户名规范：3-20位，仅支持字母数字下划线
    @Column(unique = true, nullable = false, length = 50)
    @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "用户名只能包含字母、数字和下划线，长度3-20位")
    private String username;
    
    // 昵称规范：2-20位，支持中文但需内容审核
    @Column(length = 50)
    @Size(min = 2, max = 20, message = "昵称长度在2-20个字符之间")
    private String nickname;
    
    // 真实姓名（认证后不可更改）
    @Column(length = 50)
    @Pattern(regexp = "^[\u4e00-\u9fa5]{2,10}$", message = "真实姓名只能包含中文字符，长度2-10位")
    private String realName;
}
```

#### 用户简介和标识管控
```java
@Entity
public class UpdateProfileRequest {
    @Size(min = 2, max = 20, message = "昵称长度在 2 到 20 个字符")
    private String nickname;
    
    @Email(message = "请输入正确的邮箱地址")
    private String email;
    
    @Size(max = 11, message = "手机号长度不能超过11位")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号")
    private String phone;
    
    @Size(max = 200, message = "个人简介不能超过200字符")
    private String bio;    // 个人简介需要敏感词过滤
}
```

### 1.2 用户行为监控记录

#### 用户操作审计系统
```java
@Entity
@Table(name = "user_action_logs")
public class UserActionLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // 用户身份信息
    @Column(nullable = false)
    private Long userId;                    // 用户ID
    
    @Column(length = 50)
    private String username;                // 用户名
    
    @Column(length = 100)
    private String userAgent;               // 客户端标识
    
    // 操作信息
    @Column(nullable = false, length = 50)
    private String actionType;              // 操作类型（LOGIN, REGISTER, PUBLISH_POST等）
    
    @Column(length = 200)
    private String actionDescription;       // 操作描述
    
    @Column(length = 500)
    private String requestUrl;              // 请求URL
    
    @Column(length = 10)
    private String httpMethod;              // HTTP方法
    
    // 网络信息
    @Column(length = 45)
    private String sourceIp;                // 源IP地址
    
    @Column(length = 45)
    private String targetIp;                // 目标IP地址
    
    @Column
    private Integer sourcePort;             // 源端口
    
    @Column
    private Integer targetPort;             // 目标端口
    
    // 设备信息
    @Column(length = 50)
    private String deviceType;              // 设备类型
    
    @Column(length = 100)
    private String browserInfo;             // 浏览器信息
    
    @Column(length = 50)
    private String operatingSystem;         // 操作系统
    
    // 风险评估
    @Column(nullable = false)
    private Integer riskLevel;              // 风险等级（1-低，2-中，3-高）
    
    // 时间戳
    @Column(nullable = false)
    private LocalDateTime operationTime;    // 操作时间
    
    @Column(nullable = false)
    private LocalDateTime createdAt;        // 记录创建时间
}
```

#### 自动拦截和记录系统
```java
@Component
public class UserActionLogInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, 
                           Object handler) throws Exception {
        // 异步记录用户行为
        CompletableFuture.runAsync(() -> {
            try {
                recordUserAction(request);
            } catch (Exception e) {
                logger.error("记录用户行为失败", e);
            }
        });
        return true;
    }
    
    private void recordUserAction(HttpServletRequest request) {
        UserActionLog log = new UserActionLog();
        
        // 获取用户信息
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();
        User user = userService.findByUsername(username);
        if (user != null) {
            log.setUserId(user.getId());
            log.setUsername(user.getUsername());
        }
        
        // 记录请求信息
        log.setRequestUrl(request.getRequestURL().toString());
        log.setHttpMethod(request.getMethod());
        log.setActionType(determineActionType(request));
        log.setActionDescription(generateActionDescription(request));
        
        // 提取网络信息
        log.setSourceIp(RequestUtils.getClientIpAddress(request));
        log.setTargetIp(RequestUtils.getServerIpAddress(request));
        log.setSourcePort(RequestUtils.getClientPort(request));
        log.setTargetPort(request.getServerPort());
        
        // 分析设备信息
        String userAgent = request.getHeader("User-Agent");
        log.setUserAgent(userAgent);
        log.setDeviceType(RequestUtils.getDeviceType(userAgent));
        log.setBrowserInfo(RequestUtils.getBrowserInfo(userAgent));
        log.setOperatingSystem(RequestUtils.getOperatingSystem(userAgent));
        
        // 风险评估
        log.setRiskLevel(assessRiskLevel(request, user));
        
        log.setOperationTime(LocalDateTime.now());
        log.setCreatedAt(LocalDateTime.now());
        
        // 保存到数据库
        userActionLogRepository.save(log);
    }
}
```

## 二、内容发布安全防范

### 2.1 内容发布权限控制

#### 权限验证机制
```java
// 前端权限检查
export const usePermission = () => {
  const userStore = useUserStore()
  
  const canPublish = computed(() => 
    userStore.isLoggedIn && 
    !userStore.isGuest && 
    userStore.isStudentVerified
  )
  
  const checkPublishPermission = async (action: string) => {
    if (userStore.isGuest) {
      const confirmed = await ElMessageBox.confirm(
        `游客模式下无法${action}，是否前往登录？`,
        '需要登录',
        { confirmButtonText: '去登录', cancelButtonText: '取消' }
      )
      if (confirmed) {
        router.push('/login')
      }
      return false
    }
    
    if (!userStore.isLoggedIn) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return false
    }
    
    if (!userStore.isStudentVerified) {
      ElMessage.warning('需要完成学生认证后才能发布内容')
      return false
    }
    
    return true
  }
  
  return { canPublish, checkPublishPermission }
}
```

#### 后端内容发布验证
```java
@RestController
@RequestMapping("/api/content")
public class ContentController {
    
    @PostMapping("/publish")
    @PreAuthorize("hasRole('STUDENT')")  // 需要学生认证
    public Result<String> publishContent(@RequestBody ContentRequest request) {
        // 获取当前用户
        User currentUser = getCurrentUser();
        
        // 验证学生认证状态
        if (!Boolean.TRUE.equals(currentUser.getIsStudent())) {
            throw new IllegalArgumentException("需要完成学生认证后才能发布内容");
        }
        
        // 内容安全检查
        if (!contentSecurityService.checkContentSafety(request.getContent())) {
            throw new IllegalArgumentException("内容包含违规信息，请修改后重试");
        }
        
        // 执行发布逻辑
        contentService.publishContent(request, currentUser);
        return Result.success("发布成功");
    }
}
```

### 2.2 敏感词过滤系统

#### 关键词过滤技术
```java
@Service
public class ContentSecurityService {
    
    // 敏感词库（实际部署时应从数据库或配置文件加载）
    private static final Set<String> SENSITIVE_WORDS = Set.of(
        // 政治敏感词
        "推翻政府", "颠覆国家", "分裂国家",
        // 暴力恐怖词汇
        "恐怖主义", "暴力革命", "武装斗争",
        // 色情淫秽词汇
        "色情", "淫秽", "成人内容",
        // 赌博毒品词汇
        "赌博", "博彩", "毒品", "吸毒",
        // 诈骗传销词汇
        "传销", "诈骗", "庞氏骗局", "非法集资",
        // 校园安全词汇
        "校园贷", "网络贷款", "高利贷",
        // 仇恨言论
        "种族歧视", "地域歧视", "仇恨言论"
    );
    
    public boolean checkContentSafety(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        
        // 转换为小写进行检查
        String lowerContent = content.toLowerCase();
        
        // 检查是否包含敏感词
        for (String sensitiveWord : SENSITIVE_WORDS) {
            if (lowerContent.contains(sensitiveWord.toLowerCase())) {
                // 记录违规尝试
                logViolationAttempt(content, sensitiveWord);
                return false;
            }
        }
        
        // AI内容检测（可集成第三方服务）
        return aiContentModerationService.checkContent(content);
    }
    
    private void logViolationAttempt(String content, String violationReason) {
        ViolationLog log = new ViolationLog();
        log.setUserId(getCurrentUserId());
        log.setContent(content.substring(0, Math.min(content.length(), 500))); // 截取前500字符
        log.setViolationType("SENSITIVE_WORD");
        log.setViolationReason(violationReason);
        log.setCreatedAt(LocalDateTime.now());
        
        violationLogRepository.save(log);
        
        // 如果违规次数过多，自动限制用户
        checkAndApplyUserRestrictions(getCurrentUserId());
    }
}
```

### 2.3 图像内容审核

#### 图像安全检测
```java
@Service
public class ImageSecurityService {
    
    public boolean checkImageSafety(MultipartFile imageFile) {
        try {
            // 基础文件检查
            if (!isValidImageFile(imageFile)) {
                return false;
            }
            
            // 图像内容检测（可集成阿里云、腾讯云等服务）
            ImageModerationResult result = imageContentModerationService
                .moderateImage(imageFile.getInputStream());
            
            // 记录检测结果
            logImageModerationResult(imageFile.getOriginalFilename(), result);
            
            return result.isPass();
            
        } catch (Exception e) {
            logger.error("图像安全检测失败", e);
            return false; // 检测失败时拒绝上传
        }
    }
    
    private boolean isValidImageFile(MultipartFile file) {
        // 检查文件类型
        String contentType = file.getContentType();
        if (!ALLOWED_IMAGE_TYPES.contains(contentType)) {
            return false;
        }
        
        // 检查文件大小
        if (file.getSize() > MAX_IMAGE_SIZE) {
            return false;
        }
        
        // 检查文件扩展名
        String fileName = file.getOriginalFilename();
        if (fileName == null || !hasValidImageExtension(fileName)) {
            return false;
        }
        
        return true;
    }
}
```

## 三、评论和互动功能安全措施

### 3.1 评论系统安全控制

#### 评论发布控制
```java
@Entity
@Table(name = "post_comments")
public class PostComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long postId;                    // 帖子ID
    
    @Column(nullable = false)
    private Long authorId;                  // 评论作者ID
    
    @Column(nullable = false, length = 2000)
    private String content;                 // 评论内容，限制长度
    
    @Column
    private Long parentId;                  // 父评论ID（回复功能）
    
    @Column(nullable = false)
    private Boolean isAnonymous = false;    // 是否匿名评论
    
    @Column(nullable = false)
    private Boolean isDeleted = false;      // 软删除标记
    
    @Column(nullable = false)
    private Integer status = 1;             // 状态：0-待审核，1-正常，2-违规隐藏
    
    @Column
    private LocalDateTime createdAt;        // 创建时间
    
    @Column
    private LocalDateTime updatedAt;        // 更新时间
}
```

#### 评论安全验证
```java
@RestController
@RequestMapping("/post/comment")
public class PostCommentController {
    
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public Result<PostComment> addComment(@RequestBody PostCommentRequest request) {
        // 内容安全检查
        if (!contentSecurityService.checkContentSafety(request.getContent())) {
            return Result.error("评论内容包含违规信息，请修改后重试");
        }
        
        // 检查评论频率限制
        if (!rateLimitService.checkCommentRateLimit(getCurrentUserId())) {
            return Result.error("评论过于频繁，请稍后再试");
        }
        
        // 检查用户是否被禁言
        if (userBanService.isUserBanned(getCurrentUserId(), BanType.COMMENT)) {
            return Result.error("您已被禁止评论，如有疑问请联系管理员");
        }
        
        PostComment comment = commentService.addComment(request);
        return Result.success(comment);
    }
}
```

### 3.2 频率限制和防刷机制

#### 评论频率限制
```java
@Service
public class RateLimitService {
    
    private static final int MAX_COMMENTS_PER_MINUTE = 5;    // 每分钟最多5条评论
    private static final int MAX_POSTS_PER_HOUR = 10;       // 每小时最多10个帖子
    
    public boolean checkCommentRateLimit(Long userId) {
        String key = "comment_rate_limit:" + userId;
        
        // 使用Redis计数器实现滑动窗口限流
        Integer count = redisTemplate.opsForValue().get(key);
        if (count != null && count >= MAX_COMMENTS_PER_MINUTE) {
            return false;
        }
        
        // 增加计数
        if (count == null) {
            redisTemplate.opsForValue().set(key, 1, Duration.ofMinutes(1));
        } else {
            redisTemplate.opsForValue().increment(key);
        }
        
        return true;
    }
    
    public boolean checkPostRateLimit(Long userId) {
        String key = "post_rate_limit:" + userId;
        
        Integer count = redisTemplate.opsForValue().get(key);
        if (count != null && count >= MAX_POSTS_PER_HOUR) {
            return false;
        }
        
        if (count == null) {
            redisTemplate.opsForValue().set(key, 1, Duration.ofHours(1));
        } else {
            redisTemplate.opsForValue().increment(key);
        }
        
        return true;
    }
}
```

## 四、通讯群组功能安全管理

### 4.1 WebSocket通讯安全

#### 实时通讯控制
```java
@RestController
public class NotificationController {
    
    @MessageMapping("/notify")
    @SendTo("/topic/notify")
    public NotificationMessage notifyAll(NotificationMessage message) {
        // 消息内容安全检查
        if (!contentSecurityService.checkContentSafety(message.getContent())) {
            throw new IllegalArgumentException("消息内容包含违规信息");
        }
        
        // 发送者权限验证
        if (!hasPermissionToSendMessage(message.getSenderId())) {
            throw new IllegalArgumentException("您没有发送消息的权限");
        }
        
        // 记录消息发送日志
        logMessageSent(message);
        
        return message;
    }
    
    // 单用户推送（带安全检查）
    public void notifyUser(NotificationMessage message) {
        // 安全验证
        if (message.getToUserId() != null && 
            contentSecurityService.checkContentSafety(message.getContent())) {
            
            messagingTemplate.convertAndSend(
                "/topic/notify/" + message.getToUserId(), 
                message
            );
            
            // 记录私信日志
            logPrivateMessage(message);
        }
    }
}
```

#### 消息记录和审计
```java
@Entity
@Table(name = "message_logs")
public class MessageLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long senderId;                  // 发送者ID
    
    @Column
    private Long receiverId;                // 接收者ID（私信时使用）
    
    @Column(nullable = false, length = 1000)
    private String content;                 // 消息内容
    
    @Column(nullable = false, length = 20)
    private String messageType;             // 消息类型：PUBLIC、PRIVATE、SYSTEM
    
    @Column(length = 45)
    private String senderIp;                // 发送者IP
    
    @Column(nullable = false)
    private LocalDateTime sentAt;           // 发送时间
    
    @Column(nullable = false)
    private Boolean isDeleted = false;      // 软删除标记
}
```

## 五、用户举报处理机制

### 5.1 举报系统设计

#### 举报渠道整合
```java
@Entity
@Table(name = "user_reports")
public class UserReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long reporterId;                // 举报人ID
    
    @Column(nullable = false)
    private Long reportedUserId;            // 被举报用户ID
    
    @Column
    private Long contentId;                 // 被举报内容ID
    
    @Column(nullable = false, length = 50)
    private String contentType;             // 内容类型：POST、COMMENT、USER_PROFILE
    
    @Column(nullable = false, length = 50)
    private String reportType;              // 举报类型：SPAM、HARASSMENT、ILLEGAL_CONTENT
    
    @Column(nullable = false, length = 1000)
    private String reportReason;            // 举报理由详述
    
    @Column(length = 2000)
    private String evidence;                // 举报证据（图片URL等）
    
    @Column(nullable = false)
    private Integer status = 0;             // 状态：0-待处理，1-处理中，2-已处理，3-驳回
    
    @Column
    private Long handlerId;                 // 处理人员ID
    
    @Column(length = 1000)
    private String handleResult;            // 处理结果
    
    @Column
    private LocalDateTime reportedAt;       // 举报时间
    
    @Column
    private LocalDateTime handledAt;        // 处理时间
}
```

#### 举报处理流程
```java
@Service
public class ReportHandlingService {
    
    public void processReport(Long reportId) {
        UserReport report = reportRepository.findById(reportId)
            .orElseThrow(() -> new IllegalArgumentException("举报记录不存在"));
        
        // 更新状态为处理中
        report.setStatus(1);
        report.setHandlerId(getCurrentAdminId());
        reportRepository.save(report);
        
        // 根据举报类型进行不同处理
        switch (report.getReportType()) {
            case "ILLEGAL_CONTENT":
                handleIllegalContent(report);
                break;
            case "SPAM":
                handleSpamContent(report);
                break;
            case "HARASSMENT":
                handleHarassment(report);
                break;
            default:
                handleGeneralViolation(report);
        }
    }
    
    private void handleIllegalContent(UserReport report) {
        // 1. 立即隐藏内容
        contentService.hideContent(report.getContentId(), report.getContentType());
        
        // 2. 警告或限制用户
        userService.applyWarning(report.getReportedUserId(), "发布违法内容");
        
        // 3. 如涉及严重违法，报告执法部门
        if (isSeriousViolation(report)) {
            reportToAuthorities(report);
        }
        
        // 4. 更新举报状态
        updateReportStatus(report.getId(), 2, "内容已删除，用户已警告");
    }
}
```

### 5.2 自动检测与预警

#### 异常行为检测
```java
@Service
public class AnomalyDetectionService {
    
    @Scheduled(fixedRate = 300000) // 每5分钟检测一次
    public void detectAnomalousActivity() {
        // 检测频繁发布用户
        detectFrequentPosters();
        
        // 检测可疑登录
        detectSuspiciousLogins();
        
        // 检测批量注册
        detectBulkRegistrations();
        
        // 检测异常IP活动
        detectAbnormalIpActivity();
    }
    
    private void detectFrequentPosters() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        
        List<Object[]> frequentPosters = userActionLogRepository
            .findFrequentPostersInLastHour(oneHourAgo, 20); // 一小时内超过20次发布
        
        for (Object[] result : frequentPosters) {
            Long userId = (Long) result[0];
            Long postCount = (Long) result[1];
            
            // 创建预警
            createSecurityAlert(userId, "FREQUENT_POSTING", 
                "用户在一小时内发布了" + postCount + "次内容");
            
            // 临时限制发布权限
            userService.temporaryRestrictPosting(userId, Duration.ofHours(2));
        }
    }
    
    private void detectSuspiciousLogins() {
        LocalDateTime oneDayAgo = LocalDateTime.now().minusHours(24);
        
        // 检测来自多个不同地理位置的登录
        List<Object[]> suspiciousLogins = userActionLogRepository
            .findUsersWithMultipleLocationLogins(oneDayAgo);
        
        for (Object[] result : suspiciousLogins) {
            Long userId = (Long) result[0];
            Long locationCount = (Long) result[1];
            
            if (locationCount > 3) { // 24小时内从3个以上不同地点登录
                createSecurityAlert(userId, "SUSPICIOUS_LOGIN", 
                    "用户24小时内从" + locationCount + "个不同地点登录");
                
                // 要求用户重新验证身份
                userService.requireReauthentication(userId);
            }
        }
    }
}
```

## 六、违规记录保存机制

### 6.1 违规记录数据库设计

#### 违规行为记录表
```sql
CREATE TABLE violation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,                    -- 违规用户ID
    username VARCHAR(50),                       -- 违规用户名
    violation_type VARCHAR(50) NOT NULL,        -- 违规类型
    violation_content TEXT,                     -- 违规内容
    violation_reason VARCHAR(500),              -- 违规原因
    source_ip VARCHAR(45),                      -- 来源IP
    user_agent VARCHAR(500),                    -- 用户代理
    content_id BIGINT,                          -- 相关内容ID
    content_type VARCHAR(50),                   -- 内容类型
    severity_level INT DEFAULT 1,               -- 严重程度（1-轻微，2-中等，3-严重）
    handle_status INT DEFAULT 0,                -- 处理状态（0-待处理，1-已处理）
    handler_id BIGINT,                          -- 处理人员ID
    handle_result VARCHAR(1000),                -- 处理结果
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    handled_at DATETIME,
    
    INDEX idx_user_id (user_id),
    INDEX idx_violation_type (violation_type),
    INDEX idx_severity_level (severity_level),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 用户处罚记录表
CREATE TABLE user_penalties (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,                    -- 被处罚用户ID
    penalty_type VARCHAR(50) NOT NULL,          -- 处罚类型（WARNING、MUTE、BAN、PERMANENT_BAN）
    penalty_reason VARCHAR(500),                -- 处罚原因
    penalty_duration INT,                       -- 处罚时长（分钟）
    violation_log_id BIGINT,                    -- 关联的违规记录ID
    operator_id BIGINT NOT NULL,                -- 执行处罚的管理员ID
    is_active BOOLEAN DEFAULT TRUE,             -- 是否生效
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME,                        -- 处罚到期时间
    revoked_at DATETIME,                        -- 撤销时间
    revoked_by BIGINT,                          -- 撤销人
    
    INDEX idx_user_id (user_id),
    INDEX idx_penalty_type (penalty_type),
    INDEX idx_is_active (is_active),
    INDEX idx_expires_at (expires_at),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (violation_log_id) REFERENCES violation_logs(id)
);
```

### 6.2 数据保留和备份策略

#### 长期存储策略
```yaml
# 数据保留配置
app:
  security:
    data-retention:
      user-action-logs: 1095        # 用户操作日志保留3年
      violation-logs: 2555          # 违规记录保留7年
      message-logs: 365             # 消息记录保留1年
      report-logs: 1825             # 举报记录保留5年
      penalty-records: 2555         # 处罚记录保留7年
      
  backup:
    enabled: true
    schedule: "0 2 * * *"           # 每天凌晨2点备份
    retention-days: 30              # 备份文件保留30天
    encryption: true                # 启用加密备份
```

#### 自动清理任务
```java
@Component
public class DataRetentionScheduler {
    
    @Scheduled(cron = "0 0 3 * * *") // 每天凌晨3点执行
    public void cleanupExpiredData() {
        logger.info("开始执行数据清理任务");
        
        // 清理过期的用户操作日志
        cleanupUserActionLogs();
        
        // 清理过期的消息记录
        cleanupMessageLogs();
        
        // 归档但不删除违规记录和处罚记录
        archiveOldViolationRecords();
        
        logger.info("数据清理任务完成");
    }
    
    private void cleanupUserActionLogs() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(
            dataRetentionConfig.getUserActionLogsRetentionDays());
        
        int deletedCount = userActionLogRepository.deleteByCreatedAtBefore(cutoffDate);
        logger.info("清理了 {} 条过期的用户操作日志", deletedCount);
    }
    
    private void archiveOldViolationRecords() {
        LocalDateTime archiveDate = LocalDateTime.now().minusYears(2);
        
        List<ViolationLog> oldRecords = violationLogRepository
            .findByCreatedAtBeforeAndArchived(archiveDate, false);
        
        for (ViolationLog record : oldRecords) {
            // 移动到归档表
            ViolationArchive archive = new ViolationArchive(record);
            violationArchiveRepository.save(archive);
            
            // 标记原记录为已归档
            record.setArchived(true);
            violationLogRepository.save(record);
        }
        
        logger.info("归档了 {} 条历史违规记录", oldRecords.size());
    }
}
```

## 七、应急响应机制

### 7.1 重大违规事件处理

#### 应急响应流程
```java
@Service
public class EmergencyResponseService {
    
    public void handleEmergencyViolation(Long violationLogId) {
        ViolationLog violation = violationLogRepository.findById(violationLogId)
            .orElseThrow(() -> new IllegalArgumentException("违规记录不存在"));
        
        if (violation.getSeverityLevel() >= 3) { // 严重级别违规
            // 1. 立即冻结用户账户
            userService.freezeAccount(violation.getUserId(), "严重违规，紧急冻结");
            
            // 2. 删除所有相关内容
            contentService.deleteAllUserContent(violation.getUserId());
            
            // 3. 通知相关管理员
            notificationService.notifyEmergencyToAdmins(violation);
            
            // 4. 如涉及违法犯罪，立即报告
            if (isIllegalActivity(violation)) {
                reportToLawEnforcement(violation);
            }
            
            // 5. 记录应急处理日志
            logEmergencyResponse(violation);
        }
    }
    
    private boolean isIllegalActivity(ViolationLog violation) {
        // 检查是否涉及严重违法行为
        String[] seriousViolations = {
            "恐怖主义", "极端主义", "儿童色情", "网络诈骗", 
            "毒品交易", "武器销售", "人口贩卖"
        };
        
        String content = violation.getViolationContent().toLowerCase();
        return Arrays.stream(seriousViolations)
                .anyMatch(content::contains);
    }
    
    private void reportToLawEnforcement(ViolationLog violation) {
        // 生成执法部门报告
        LawEnforcementReport report = new LawEnforcementReport();
        report.setViolationId(violation.getId());
        report.setUserId(violation.getUserId());
        report.setViolationType(violation.getViolationType());
        report.setViolationContent(violation.getViolationContent());
        report.setSourceIp(violation.getSourceIp());
        report.setReportedAt(LocalDateTime.now());
        
        lawEnforcementReportRepository.save(report);
        
        // 发送邮件通知相关部门
        emailService.sendLawEnforcementAlert(report);
        
        logger.warn("已向执法部门报告严重违规行为：用户ID={}, 违规类型={}", 
                   violation.getUserId(), violation.getViolationType());
    }
}
```

### 7.2 监管配合机制

#### 监管数据提供接口
```java
@RestController
@RequestMapping("/api/regulatory")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class RegulatoryComplianceController {
    
    @PostMapping("/violation-report")
    public ResponseEntity<Map<String, Object>> generateViolationReport(
            @RequestBody ReportRequest request) {
        
        // 验证请求来源
        if (!verifyRegulatoryRequest(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        // 生成违规统计报告
        Map<String, Object> report = new HashMap<>();
        
        LocalDateTime startDate = request.getStartDate();
        LocalDateTime endDate = request.getEndDate();
        
        // 违规数据统计
        report.put("totalViolations", violationLogRepository.countByDateRange(startDate, endDate));
        report.put("violationsByType", violationLogRepository.countByTypeAndDateRange(startDate, endDate));
        report.put("penaltiesApplied", userPenaltyRepository.countByDateRange(startDate, endDate));
        
        // 用户数据统计
        report.put("totalUsers", userRepository.countByCreatedAtBetween(startDate, endDate));
        report.put("bannedUsers", userRepository.countBannedByDateRange(startDate, endDate));
        
        // 内容审核统计
        report.put("contentModerated", contentModerationLogRepository.countByDateRange(startDate, endDate));
        report.put("contentRemoved", contentModerationLogRepository.countRemovedByDateRange(startDate, endDate));
        
        return ResponseEntity.ok(report);
    }
    
    @GetMapping("/user-data/{userId}")
    public ResponseEntity<UserDataExport> exportUserData(@PathVariable Long userId) {
        // 导出用户完整数据（用于监管调查）
        UserDataExport export = new UserDataExport();
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        
        export.setUserInfo(user);
        export.setActionLogs(userActionLogRepository.findByUserId(userId));
        export.setViolationLogs(violationLogRepository.findByUserId(userId));
        export.setPenaltyRecords(userPenaltyRepository.findByUserId(userId));
        export.setPublishedContent(contentRepository.findByAuthorId(userId));
        export.setComments(commentRepository.findByAuthorId(userId));
        
        return ResponseEntity.ok(export);
    }
}
```

## 八、技术实现和性能优化

### 8.1 AI智能识别系统

#### 机器学习内容识别
```java
@Service
public class AIContentModerationService {
    
    @Autowired
    private AIModelClient aiModelClient;
    
    public ContentModerationResult moderateContent(String content) {
        try {
            // 调用AI服务进行内容分析
            AIAnalysisRequest request = AIAnalysisRequest.builder()
                .text(content)
                .analysisTypes(Arrays.asList("SPAM", "TOXIC", "SEXUAL", "VIOLENT"))
                .confidence_threshold(0.8)
                .build();
            
            AIAnalysisResponse response = aiModelClient.analyzeText(request);
            
            ContentModerationResult result = new ContentModerationResult();
            result.setPass(response.getMaxConfidence() < 0.8);
            result.setConfidence(response.getMaxConfidence());
            result.setDetectedCategories(response.getDetectedCategories());
            result.setRiskLevel(calculateRiskLevel(response));
            
            // 记录AI审核日志
            logAIModerationResult(content, result);
            
            return result;
            
        } catch (Exception e) {
            logger.error("AI内容审核失败", e);
            // AI失败时使用传统规则审核
            return fallbackRuleBasedModeration(content);
        }
    }
    
    private ContentModerationResult fallbackRuleBasedModeration(String content) {
        // 基于规则的后备审核方案
        ContentModerationResult result = new ContentModerationResult();
        result.setPass(contentSecurityService.checkContentSafety(content));
        result.setConfidence(0.5); // 规则判断置信度较低
        result.setRiskLevel(result.isPass() ? 1 : 3);
        return result;
    }
}
```

### 8.2 系统性能监控

#### 安全事件监控
```java
@Component
public class SecurityMetricsCollector {
    
    @EventListener
    public void handleViolationEvent(ViolationEvent event) {
        // 更新违规统计指标
        Metrics.counter("security.violations", 
                "type", event.getViolationType(),
                "severity", String.valueOf(event.getSeverityLevel()))
            .increment();
    }
    
    @EventListener  
    public void handleLoginEvent(LoginEvent event) {
        // 监控登录行为
        Metrics.counter("security.logins",
                "success", String.valueOf(event.isSuccess()),
                "source", event.getSourceType())
            .increment();
    }
    
    @Scheduled(fixedRate = 60000) // 每分钟统计
    public void collectSecurityMetrics() {
        // 当前在线违规用户数
        long bannedUsersOnline = sessionRegistry.getAllPrincipals().stream()
            .mapToLong(principal -> ((UserPrincipal) principal).getUserId())
            .filter(userBanService::isUserBanned)
            .count();
        
        Metrics.gauge("security.banned_users_online", bannedUsersOnline);
        
        // 待处理举报数量
        long pendingReports = reportRepository.countByStatus(ReportStatus.PENDING);
        Metrics.gauge("security.pending_reports", pendingReports);
    }
}
```

## 九、合规保障措施

### 9.1 法律法规遵循

#### 合规检查清单
- ✅ 《网络安全法》：建立网络安全等级保护制度
- ✅ 《数据安全法》：实施数据分类分级保护  
- ✅ 《个人信息保护法》：个人信息处理规范
- ✅ 《网络信息内容生态治理规定》：内容审核机制
- ✅ 《互联网信息服务管理办法》：信息服务规范

### 9.2 定期安全评估

#### 安全审计报告
```java
@Service
public class SecurityAuditService {
    
    @Scheduled(cron = "0 0 1 1 * *") // 每月1号执行
    public void generateMonthlySecurityReport() {
        SecurityAuditReport report = new SecurityAuditReport();
        
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        LocalDateTime thisMonth = LocalDateTime.now();
        
        // 违规事件统计
        report.setTotalViolations(violationLogRepository.countByDateRange(lastMonth, thisMonth));
        report.setViolationTrends(calculateViolationTrends(lastMonth, thisMonth));
        
        // 用户安全状况
        report.setBannedUsersCount(userRepository.countBannedUsers());
        report.setRiskUsersCount(identifyRiskUsers().size());
        
        // 系统安全性能
        report.setAverageResponseTime(calculateAverageSecurityCheckTime());
        report.setFalsePositiveRate(calculateFalsePositiveRate());
        
        // 发送给管理员
        emailService.sendSecurityAuditReport(report);
        
        // 存档报告
        securityAuditReportRepository.save(report);
    }
}
```

## 十、总结

湖大萧云平台建立了多层次、全方位的违法有害信息防范处置体系：

### 技术防护体系
1. **多重内容过滤**：敏感词过滤 + AI智能识别 + 人工审核
2. **实时监控预警**：异常行为检测 + 自动风险评估
3. **权限分级管理**：基于身份认证的发布权限控制
4. **数据安全保护**：加密存储 + 访问控制 + 审计日志

### 管理处置机制
1. **快速响应流程**：24小时内处理举报，2小时内处理违规内容
2. **分级处理制度**：警告→限制→冻结→封禁的递进处罚
3. **应急响应机制**：重大违规事件立即冻结并上报
4. **监管配合制度**：提供完整数据支持和合规报告

### 记录保存体系
1. **完整日志记录**：用户行为、内容审核、违规处理全程记录
2. **长期数据保留**：违规记录保留7年，操作日志保留3年
3. **安全备份策略**：每日备份，异地存储，加密保护
4. **合规报告机制**：定期生成安全审计和违规统计报告

该体系确保平台内容健康、安全、合规，为校园用户提供清朗的网络环境，同时满足国家法律法规和监管要求。

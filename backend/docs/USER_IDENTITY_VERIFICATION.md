# 用户真实身份核验及注册信息留存措施

## 概述

湖大萧云平台是一个校园生活服务平台，实行分级访问权限制度。本文档详细说明了平台的用户身份核验体系、注册信息留存措施以及权限控制机制。

## 用户访问权限分级

### 1. 访客用户（游客模式）
**权限范围**：
- ✅ 浏览所有公开内容（失物招领、闲置出售、活动信息等）
- ✅ 查看公告和通知
- ✅ 使用搜索功能
- ✅ 查看商品详情、活动详情
- ❌ 无法发布任何内容
- ❌ 无法评论和互动
- ❌ 无法联系发布者

**实现机制**：
```javascript
// 前端游客模式标识
const isGuestMode = computed(() => userStore.isGuest)
const canPublish = computed(() => 
  userStore.isLoggedIn && 
  !userStore.isGuest && 
  userStore.isStudentVerified
)
```

### 2. 注册用户（未认证）
**权限范围**：
- ✅ 包含游客的所有权限
- ✅ 可以注册账号并登录
- ✅ 可以完善个人资料
- ❌ 无法发布失物招领、闲置出售等内容
- ❌ 需要完成学生认证后才能获得发布权限

**注册要求**：
- 用户名：3-20位字符
- 邮箱：有效邮箱地址，需验证
- 密码：6-20位，需包含字母和数字
- 验证码：防机器注册

### 3. 学生认证用户
**权限范围**：
- ✅ 包含注册用户的所有权限
- ✅ 发布失物招领信息
- ✅ 发布闲置物品出售
- ✅ 发布快递代取需求
- ✅ 参与活动报名
- ✅ 评论和互动功能

**认证要求**：
- 真实姓名
- 学号
- 专业信息
- 班级信息
- 学生证照片上传
- 人工审核通过

### 4. 黑卡会员认证用户
**权限范围**：
- ✅ 包含学生认证用户的所有权限
- ✅ 享受特殊标识和优先服务
- ✅ 参与会员专属活动

**认证要求**：
- 必须先完成学生认证
- 提供黑卡编号
- 真实姓名（需与学生认证一致）
- 人工审核验证黑卡有效性

### 5. 管理员用户
**权限范围**：
- ✅ 所有普通用户权限
- ✅ 用户认证审核权限
- ✅ 内容管理和发布权限
- ✅ 数据统计和分析权限
- ✅ 系统配置权限

## 身份核验体系

### 学生身份认证流程

#### 1. 申请提交
用户在个人资料页面申请学生认证：
```javascript
// 学生认证表单数据
const studentAuthRequest = {
  studentId: "学号",
  realName: "真实姓名", 
  major: "专业",
  className: "班级",
  studentCard: "学生证照片文件"
}
```

#### 2. 后端处理
```java
@Override
public void studentAuth(StudentAuthRequest request) {
    // 验证用户身份
    String currentUsername = SecurityContextHolder.getContext()
        .getAuthentication().getName();
    User user = userRepository.findByUsernameAndDeleted(currentUsername, 0)
        .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

    // 检查是否已有待审核申请
    boolean hasPendingAuth = !authApplicationRepository
        .findByUserIdAndTypeAndStatusAndDeleted(
            user.getId(), "student", 0, 0).isEmpty();
    if (hasPendingAuth) {
        throw new IllegalArgumentException("您已有待审核的学生认证申请，请耐心等待");
    }

    // 保存学生证图片到服务器
    String studentCardImageUrl = unifiedImageService.saveBase64Image(base64Data);
    
    // 创建认证申请记录
    AuthApplication authApplication = new AuthApplication();
    authApplication.setUserId(user.getId());
    authApplication.setUsername(user.getUsername());
    authApplication.setStudentId(request.getStudentId());
    authApplication.setRealName(request.getRealName());
    authApplication.setMajor(request.getMajor());
    authApplication.setClassName(request.getClassName());
    authApplication.setStudentCardImageUrl(studentCardImageUrl);
    authApplication.setType("student");
    authApplication.setStatus(0); // 待审核
    
    authApplicationRepository.save(authApplication);
}
```

#### 3. 管理员审核
管理员在后台审核界面可以：
- 查看申请人的详细信息
- 查看上传的学生证照片
- 验证学号、姓名、专业等信息
- 通过或拒绝申请，并填写审核意见

#### 4. 审核结果
- **通过**：用户获得学生认证标识，开放发布权限
- **拒绝**：用户可查看拒绝原因，修改信息后重新申请

### 黑卡会员认证流程

#### 1. 前置条件检查
```java
@Override
public void blueCardAuth(BlueCardAuthRequest request) {
    User user = getCurrentUser();
    
    // 必须先完成学生认证
    if (!Boolean.TRUE.equals(user.getIsStudent())) {
        throw new IllegalArgumentException("请先完成学生身份认证");
    }
    
    // 检查是否已有认证申请
    boolean hasPendingAuth = !authApplicationRepository
        .findByUserIdAndTypeAndStatusAndDeleted(
            user.getId(), "bluecard", 0, 0).isEmpty();
}
```

#### 2. 黑卡信息验证
- 黑卡编号：联通用户或众诚驾校学员专用编号
- 真实姓名：必须与学生认证时的姓名一致
- 系统自动验证编号有效性

#### 3. 人工二次审核
管理员验证：
- 黑卡编号的真实性
- 用户身份的一致性
- 资格符合性检查

## 注册信息留存措施

### 数据库设计

#### 1. 用户基础表（users）
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    nickname VARCHAR(50),
    student_id VARCHAR(20),
    major VARCHAR(100),
    grade_year INT,
    phone VARCHAR(20),
    real_name VARCHAR(50),
    avatar VARCHAR(255),
    
    -- 认证状态字段
    is_student BOOLEAN DEFAULT FALSE,
    is_blue_card BOOLEAN DEFAULT FALSE,
    
    -- 权限控制
    permission_status INT DEFAULT 0, -- 0-普通用户 1-管理员 2-超级管理员
    status INT DEFAULT 1, -- 0-禁用 1-启用
    
    -- 时间戳
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    last_login_time DATETIME,
    deleted INT DEFAULT 0,
    
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_student_id (student_id),
    INDEX idx_permission_status (permission_status),
    INDEX idx_created_at (created_at)
);
```

#### 2. 认证申请表（auth_applications）
```sql
CREATE TABLE auth_applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    nickname VARCHAR(50),
    
    -- 学生认证信息
    student_id VARCHAR(20),
    real_name VARCHAR(50),
    major VARCHAR(100),
    class_name VARCHAR(50),
    student_card_image_url VARCHAR(500),
    
    -- 申请类型和状态
    type VARCHAR(20) NOT NULL, -- 'student' or 'bluecard'
    status INT DEFAULT 0, -- 0-待审核 1-通过 2-拒绝
    
    -- 审核信息
    review_comment TEXT,
    review_time DATETIME,
    reviewer_id BIGINT,
    
    -- 时间戳
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    
    INDEX idx_user_id (user_id),
    INDEX idx_type_status (type, status),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

#### 3. 黑卡认证记录表（blue_card_auth_records）
```sql
CREATE TABLE blue_card_auth_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    real_name VARCHAR(50) NOT NULL,
    blue_card_number VARCHAR(20) NOT NULL,
    department VARCHAR(100),
    position VARCHAR(50),
    status INT NOT NULL DEFAULT 0, -- 0-待审核 1-通过 2-拒绝
    remark TEXT,
    approval_reason TEXT,
    approval_time DATETIME,
    approver_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_blue_card_number (blue_card_number),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### 数据留存策略

#### 1. 完整性保护
- 所有认证相关数据采用软删除机制
- 重要操作记录审计日志
- 定期备份用户认证数据

#### 2. 数据脱敏处理
```java
// 敏感信息查询时自动脱敏
public UserProfile getUserProfile() {
    User user = getCurrentUser();
    UserProfile profile = new UserProfile();
    
    // 普通信息直接返回
    profile.setUsername(user.getUsername());
    profile.setNickname(user.getNickname());
    
    // 敏感信息脱敏
    if (user.getPhone() != null) {
        profile.setPhone(maskPhoneNumber(user.getPhone()));
    }
    if (user.getEmail() != null) {
        profile.setEmail(maskEmail(user.getEmail()));
    }
    
    return profile;
}
```

#### 3. 访问权限控制
- 用户只能查看自己的认证信息
- 管理员可查看审核相关信息
- 系统管理员可查看完整信息
- 所有访问记录审计日志

#### 4. 数据保留期限
```yaml
# 数据保留策略配置
app:
  data:
    retention:
      user-logs: 365 # 用户日志保留1年
      auth-applications: 1095 # 认证申请保留3年  
      deleted-users: 2190 # 已删除用户保留6年
      audit-logs: 2555 # 审计日志保留7年
```

## 安全审计机制

### 用户行为监控
集成了完整的用户行为审计系统，记录：
- 用户注册行为
- 认证申请提交
- 登录登出记录
- 内容发布行为
- 权限变更记录

### 异常检测
- 频繁注册检测
- 虚假信息识别
- 异常登录行为监控
- 恶意操作预警

### 合规报告
定期生成：
- 用户注册统计报告
- 认证通过率分析
- 数据留存状况检查
- 安全风险评估报告

## 权限控制实现

### 前端权限验证
```typescript
// 权限检查组合函数
export const usePermission = () => {
  const userStore = useUserStore()
  
  // 是否可以发布内容
  const canPublish = computed(() => 
    userStore.isLoggedIn && 
    !userStore.isGuest && 
    userStore.isStudentVerified
  )
  
  // 检查发布权限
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

### 后端权限验证
```java
@RestController
@RequestMapping("/api/content")
public class ContentController {
    
    @PostMapping("/publish")
    @PreAuthorize("hasRole('STUDENT')") // 需要学生认证
    public Result<String> publishContent(@RequestBody ContentRequest request) {
        // 获取当前用户
        User currentUser = getCurrentUser();
        
        // 验证学生认证状态
        if (!Boolean.TRUE.equals(currentUser.getIsStudent())) {
            throw new IllegalArgumentException("需要完成学生认证后才能发布内容");
        }
        
        // 执行发布逻辑
        contentService.publishContent(request, currentUser);
        return Result.success("发布成功");
    }
}
```

## API接口权限控制

### 认证相关接口
```java
// 学生认证申请（需登录）
POST /api/user/student/auth
Authentication: Required
Permission: LOGGED_IN_USER

// 黑卡认证申请（需学生认证）
POST /api/user/blue-card/auth  
Authentication: Required
Permission: STUDENT_VERIFIED

// 认证状态查询（需登录）
GET /api/user/auth/status
Authentication: Required
Permission: LOGGED_IN_USER

// 认证审核（需管理员权限）
POST /api/admin/auth/approve/{id}
Authentication: Required  
Permission: ADMIN
```

### 内容发布接口
```java
// 失物招领发布
POST /api/lost-found/publish
Authentication: Required
Permission: STUDENT_VERIFIED

// 闲置物品发布
POST /api/market/publish
Authentication: Required
Permission: STUDENT_VERIFIED

// 内容查看（游客可访问）
GET /api/content/list
Authentication: Optional
Permission: PUBLIC
```

## 数据安全措施

### 1. 数据加密
- 用户密码：BCrypt哈希加密存储
- 敏感信息：数据库字段加密
- 传输安全：HTTPS强制加密

### 2. 输入验证
- 前端表单验证
- 后端参数校验
- SQL注入防护
- XSS攻击防护

### 3. 访问控制
- JWT Token认证
- 角色权限分离
- 接口访问限制
- 异常操作监控

### 4. 审计跟踪
- 完整的操作日志
- 数据变更记录
- 用户行为分析
- 安全事件告警

## 合规性保障

### 1. 法律法规遵循
- 遵守《网络安全法》相关规定
- 符合《数据安全法》要求
- 满足《个人信息保护法》标准
- 执行《网络安全等级保护2.0》

### 2. 数据主体权利
- 用户可查询自己的认证记录
- 支持个人信息修改和删除申请
- 提供数据导出功能
- 明确告知数据使用目的

### 3. 监管配合
- 配合相关部门检查
- 提供必要的技术文档
- 建立应急响应机制
- 定期安全评估报告

## 系统监控与维护

### 1. 实时监控
- 用户注册数量统计
- 认证申请处理状态
- 系统性能指标监控
- 异常行为告警机制

### 2. 定期维护
- 数据库性能优化
- 过期数据清理
- 安全补丁更新
- 备份数据验证

### 3. 容灾备份
- 数据库定期备份
- 认证图片文件备份
- 系统配置备份
- 异地容灾准备

## 总结

湖大萧云平台建立了完善的用户身份核验体系和注册信息留存机制：

1. **分级访问控制**：游客→注册用户→学生认证→黑卡会员，权限逐级递增
2. **严格身份核验**：学生证照片+人工审核，确保身份真实性
3. **完整数据留存**：多表关联存储，软删除保护，长期留存
4. **安全技术保障**：加密存储、权限控制、审计监控全覆盖
5. **合规性保障**：遵循国家法律法规，保护用户隐私权益

该体系确保了只有经过真实身份验证的在校学生才能发布失物招领、闲置出售等核心内容，有效防范虚假信息和恶意行为，为校园用户提供安全可信的服务环境。

# 管理员账户创建指南

## 方式一：通过数据库直接设置（推荐）

### 1. 先注册普通用户
1. 访问 `/register` 页面注册一个普通账户
2. 填写用户名、密码、邮箱等信息
3. 完成注册流程

### 2. 修改数据库权限
登录数据库，执行以下SQL命令：

```sql
-- 查看当前用户表结构
DESCRIBE users;

-- 设置用户为管理员
UPDATE users SET permission_status = 1 WHERE username = '你的用户名';

-- 验证设置是否成功
SELECT id, username, permission_status FROM users WHERE username = '你的用户名';
```

**注意**：系统通过 `permission_status` 字段判断管理员权限：
- `permission_status = 0`：普通用户
- `permission_status = 1`：管理员
- `permission_status = 2`：超级管理员

### 3. 重新登录
退出当前账户，重新登录后应该可以看到管理员功能。

## 方式二：创建管理员SQL脚本

如果您可以直接操作数据库，可以使用以下SQL脚本创建管理员账户：

```sql
-- 直接插入管理员账户（密码已加密：admin123）
INSERT INTO users (
    username, 
    password, 
    email, 
    nickname, 
    permission_status, 
    status, 
    created_at, 
    updated_at, 
    deleted
) VALUES (
    'admin', 
    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', -- 密码: admin123
    'admin@hubu.edu.cn',
    '系统管理员',
    1,
    1,
    NOW(),
    NOW(),
    0
);
```

## 方式三：开发环境初始化脚本

创建一个初始化管理员的脚本：

```java
// 在 DataInitializer.java 中添加（仅用于开发环境）
@Override
public void run(String... args) throws Exception {
    // 检查是否已有管理员账户
    if (!userRepository.existsByUsernameAndDeleted("admin", 0)) {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123")); // 请修改为强密码
        admin.setEmail("admin@hubu.edu.cn");
        admin.setNickname("系统管理员");
        admin.setPermissionStatus(1); // 设置为管理员
        admin.setStatus(1);
        admin.setCreatedAt(LocalDateTime.now());
        admin.setUpdatedAt(LocalDateTime.now());
        admin.setDeleted(0);
        
        userRepository.save(admin);
        logger.info("默认管理员账户已创建: admin/admin123");
    }
}
```

## 验证管理员权限

### 前端验证
1. 登录后访问首页
2. 查看右上角是否有设置图标（齿轮⚙️）
3. 点击设置图标应该能跳转到 `/admin/jobs`

### 后端验证
检查用户信息API返回：
```bash
curl -H "Authorization: Bearer YOUR_TOKEN" http://localhost:8080/auth/me
```

应该返回包含管理员权限的用户信息。

## 快速测试账户

**默认管理员账户**：
- 用户名: `admin`
- 密码: `admin123`
- 邮箱: `admin@hubu.edu.cn`

**注意**：这是开发测试账户，生产环境请修改为强密码！

## 常见问题

### Q: 注册后看不到管理员功能？
A: 需要在数据库中手动设置用户权限，普通注册无法直接获得管理员权限。

### Q: 数据库中应该设置哪个字段？
A: 只需要设置 `permission_status = 1`，系统会自动识别管理员权限。

### Q: 如何确认权限设置成功？
A: 登录后在首页右上角应该能看到设置图标，点击可进入兼职管理界面。

### Q: 密码加密怎么处理？
A: 系统使用BCrypt加密，可以使用在线BCrypt工具生成密码hash，或者通过注册页面注册后再修改权限。

## 安全建议

1. **修改默认密码**：如果使用默认管理员账户，请立即修改密码
2. **限制访问**：确保管理员账户只有授权人员知道
3. **定期审查**：定期检查管理员账户列表
4. **强密码策略**：使用复杂密码，包含大小写字母、数字和特殊字符
5. **备份权限**：建议创建多个管理员账户以防单点故障

## 联系技术支持

如果按照以上步骤仍无法创建管理员账户，请联系开发团队获取技术支持。

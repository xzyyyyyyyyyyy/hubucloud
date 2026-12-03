# 用户行为安全审计系统

## 概述

本系统实现了全面的用户行为安全审计功能，记录和分析用户的所有操作行为，用于安全监控、合规审计和异常检测。

## 功能特性

### 1. 全面的日志记录
- **用户行为**: 记录用户的所有操作（登录、查看、修改、删除等）
- **网络信息**: 记录客户端IP地址、端口、地理位置信息
- **设备信息**: 记录用户设备类型、浏览器信息、操作系统
- **请求详情**: 记录HTTP请求方法、URL、参数、响应状态
- **时间信息**: 记录操作时间、处理时长
- **风险评估**: 自动评估操作风险等级

### 2. 智能分析
- **异常检测**: 自动检测异常登录、频繁操作、可疑IP等
- **行为分析**: 分析用户操作模式、访问频率
- **风险评估**: 基于多维度数据评估操作风险
- **统计报告**: 提供多维度的统计分析报告

### 3. 管理功能
- **日志查询**: 支持多条件组合查询
- **实时监控**: 实时监控用户行为和系统状态
- **数据导出**: 支持审计日志数据导出
- **自动清理**: 定时清理过期日志数据

## 技术架构

### 核心组件

1. **UserActionLog**: 审计日志实体类，包含25+个字段记录完整的用户行为信息
2. **UserActionLogRepository**: 数据访问层，提供复杂查询支持
3. **UserActionLogService**: 业务逻辑层，提供异步日志记录和分析功能
4. **UserActionLogInterceptor**: 拦截器，自动拦截所有HTTP请求进行日志记录
5. **AuditLogController**: REST API，提供日志查询和管理接口
6. **RequestUtils**: 请求分析工具，提取客户端信息
7. **SecurityAuditConfig**: 配置管理，控制审计功能行为

### 数据库设计

```sql
CREATE TABLE user_action_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    username VARCHAR(100),
    action_type VARCHAR(50) NOT NULL,
    action_description TEXT,
    action_time DATETIME NOT NULL,
    -- 网络信息
    source_ip VARCHAR(45),
    source_port INTEGER,
    target_ip VARCHAR(45), 
    target_port INTEGER,
    -- 地理位置
    country VARCHAR(100),
    region VARCHAR(100),
    city VARCHAR(100),
    -- 设备信息
    user_agent TEXT,
    device_type VARCHAR(50),
    operating_system VARCHAR(100),
    browser VARCHAR(100),
    browser_version VARCHAR(50),
    -- 请求信息
    request_method VARCHAR(10),
    request_url VARCHAR(500),
    request_parameters TEXT,
    response_status INTEGER,
    processing_time BIGINT,
    request_size BIGINT,
    response_size BIGINT,
    -- 安全信息
    session_id VARCHAR(100),
    risk_level INTEGER DEFAULT 1,
    is_successful BOOLEAN DEFAULT TRUE,
    error_message TEXT,
    INDEX idx_user_id (user_id),
    INDEX idx_action_time (action_time),
    INDEX idx_source_ip (source_ip),
    INDEX idx_action_type (action_type),
    INDEX idx_risk_level (risk_level)
);
```

## 配置说明

### application.yml 配置

```yaml
app:
  security:
    audit:
      enabled: true                    # 是否启用审计日志
      retention-days: 365              # 日志保留天数
      log-request-details: true        # 是否记录请求详情
      log-response-details: false      # 是否记录响应详情
      log-sensitive-actions: true      # 是否记录敏感操作
      enable-anomaly-detection: true   # 是否启用异常检测
      risk-threshold: 80               # 风险评估阈值
      enable-real-time-alert: false    # 是否启用实时告警
      alert-email: admin@example.com   # 告警邮箱
      batch-size: 100                  # 批量处理大小
      async-pool-size: 10              # 异步线程池大小
```

## API 接口

### 管理员审计日志接口

所有接口都需要管理员权限 (`@PreAuthorize("hasRole('ADMIN')")`)

#### 1. 分页查询审计日志
```
GET /api/admin/audit/logs
Parameters:
- page: 页码 (默认: 0)
- size: 每页大小 (默认: 20)
- userId: 用户ID (可选)
- actionType: 操作类型 (可选)
- startTime: 开始时间 (可选, ISO格式)
- endTime: 结束时间 (可选, ISO格式)
```

#### 2. 获取统计信息
```
GET /api/admin/audit/statistics
Parameters:
- userId: 用户ID (可选)
- hours: 统计时间范围小时数 (默认: 24)
```

#### 3. 获取可疑活动
```
GET /api/admin/audit/suspicious
Parameters:
- hours: 时间范围小时数 (默认: 24)
- threshold: 阈值 (默认: 10)
```

#### 4. 获取用户行为分析
```
GET /api/admin/audit/user-analysis
Parameters:
- userId: 用户ID (必需)
- days: 分析天数 (默认: 7)
```

#### 5. 获取高风险操作
```
GET /api/admin/audit/high-risk
Parameters:
- page: 页码 (默认: 0)
- size: 每页大小 (默认: 20)
```

#### 6. 获取登录失败记录
```
GET /api/admin/audit/failed-logins
Parameters:
- hours: 时间范围小时数 (默认: 24)
```

## 使用示例

### 1. 自动日志记录

系统会自动拦截所有HTTP请求并记录用户行为：

```java
// 用户登录时自动记录
POST /api/auth/login
-> 自动记录: LOGIN 操作，包含IP、设备信息等

// 用户查看内容时自动记录  
GET /api/announcements
-> 自动记录: VIEW_CONTENT 操作

// 用户上传文件时自动记录
POST /api/files/upload
-> 自动记录: UPLOAD_FILE 操作
```

### 2. 手动日志记录

在业务代码中手动记录特定操作：

```java
@Autowired
private UserActionLogService userActionLogService;

public void someBusinessOperation(HttpServletRequest request) {
    // 执行业务操作...
    
    // 记录用户行为
    userActionLogService.logUserActionAsync(
        userId, 
        username,
        "BUSINESS_OPERATION", 
        "执行了重要的业务操作",
        request
    );
}
```

### 3. 查询审计日志

```java
// 查询用户的所有操作记录
Page<UserActionLog> userLogs = userActionLogService.getUserActionLogs(userId, pageable);

// 查询可疑活动
List<Map<String, Object>> suspicious = userActionLogService.detectSuspiciousActivities(24, 10);

// 查询失败的登录尝试
List<UserActionLog> failedLogins = userActionLogService.getFailedLogins(24);
```

## 安全特性

### 1. 异常检测
- **频繁操作检测**: 检测单位时间内操作过于频繁的用户
- **异常IP检测**: 检测来自可疑地理位置或频繁更换的IP
- **登录失败检测**: 检测多次登录失败的账户
- **风险操作检测**: 检测高风险等级的操作

### 2. 数据安全
- **敏感数据脱敏**: 请求参数中的密码等敏感信息自动脱敏
- **数据完整性**: 使用数据库约束确保数据完整性
- **访问控制**: 审计日志查询仅限管理员权限
- **数据保留**: 自动清理过期数据，符合数据保留政策

### 3. 性能优化
- **异步处理**: 日志记录采用异步方式，不影响业务性能
- **批量处理**: 支持批量写入优化数据库性能
- **索引优化**: 关键字段建立索引，提高查询效率
- **定时清理**: 自动清理过期数据，控制存储空间

## 部署注意事项

1. **数据库配置**: 确保数据库有足够的存储空间用于审计日志
2. **索引维护**: 定期维护数据库索引，确保查询性能
3. **监控告警**: 配置系统监控，及时发现异常情况
4. **备份策略**: 制定审计日志的备份和恢复策略
5. **权限管理**: 严格控制审计日志的访问权限

## 合规支持

本系统支持以下合规要求：

- **等保2.0**: 满足网络安全等级保护2.0的审计要求
- **GDPR**: 支持数据主体权利和数据保留期限
- **SOX法案**: 提供完整的操作审计跟踪
- **ISO 27001**: 符合信息安全管理体系要求

## 故障排查

### 常见问题

1. **日志记录失败**
   - 检查数据库连接和权限
   - 查看应用日志中的错误信息
   - 确认异步线程池配置正确

2. **查询性能慢**
   - 检查数据库索引是否正确
   - 考虑增加查询条件减少结果集
   - 检查数据库服务器性能

3. **磁盘空间不足**
   - 调整日志保留天数配置
   - 手动清理过期日志
   - 考虑增加存储空间

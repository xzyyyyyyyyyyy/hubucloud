-- 湖大萧云云平台 - 生产环境数据库初始化脚本

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 创建默认管理员账户
-- 密码: HubuCloud@2024 (请在生产环境中修改)
INSERT IGNORE INTO users (
    id, username, password, email, phone, 
    permission_status, user_type, 
    created_at, updated_at, is_active
) VALUES (
    1, 
    'admin', 
    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', -- 请替换为实际加密密码
    'admin@hubu-cloud.com',
    '13800138000',
    2, -- 超级管理员
    'admin',
    NOW(),
    NOW(),
    true
);

-- 创建基础配置数据
INSERT IGNORE INTO system_config (config_key, config_value, description, created_at) VALUES
('site_name', '湖大萧云云', '网站名称', NOW()),
('site_description', '校园生活一站式服务平台', '网站描述', NOW()),
('max_upload_size', '10485760', '最大上传文件大小(字节)', NOW()),
('allowed_file_types', 'jpg,jpeg,png,gif,webp,pdf,doc,docx', '允许上传的文件类型', NOW()),
('registration_enabled', 'true', '是否允许新用户注册', NOW()),
('email_verification_required', 'false', '是否要求邮箱验证', NOW());

-- 创建基础分类数据
INSERT IGNORE INTO categories (name, type, sort_order, is_active, created_at) VALUES
('校园服务', 'service', 1, true, NOW()),
('生活服务', 'service', 2, true, NOW()),
('娱乐休闲', 'service', 3, true, NOW()),
('学习工具', 'service', 4, true, NOW());

-- 创建初始公告
INSERT IGNORE INTO announcements (
    title, content, type, is_top, is_popup, 
    start_time, end_time, created_by, created_at
) VALUES (
    '欢迎使用湖大萧云云平台',
    '欢迎来到湖大萧云云平台！这里是您的校园生活一站式服务中心。',
    'system',
    true,
    true,
    NOW(),
    DATE_ADD(NOW(), INTERVAL 30 DAY),
    1,
    NOW()
);

-- 设置自增ID起始值
ALTER TABLE users AUTO_INCREMENT = 1000;
ALTER TABLE announcements AUTO_INCREMENT = 1;
ALTER TABLE categories AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;

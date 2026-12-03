-- 创建学生认证记录表
CREATE TABLE IF NOT EXISTS student_auth_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    student_id VARCHAR(20) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    major VARCHAR(100),
    class_name VARCHAR(50),
    student_card_image VARCHAR(255),
    status INT DEFAULT 0 COMMENT '认证状态：0-待审核，1-审核通过，2-审核拒绝',
    approval_reason VARCHAR(255),
    approved_by BIGINT,
    approval_time DATETIME,
    created_time DATETIME NOT NULL,
    updated_time DATETIME,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
);

-- 创建黑卡认证记录表
CREATE TABLE IF NOT EXISTS blue_card_auth_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    real_name VARCHAR(50) NOT NULL,
    id_number VARCHAR(18) NOT NULL,
    phone VARCHAR(11) NOT NULL,
    id_card_front VARCHAR(255),
    id_card_back VARCHAR(255),
    status INT DEFAULT 0 COMMENT '认证状态：0-待审核，1-审核通过，2-审核拒绝',
    approval_reason VARCHAR(255),
    approved_by BIGINT,
    approval_time DATETIME,
    created_time DATETIME NOT NULL,
    updated_time DATETIME,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
);

-- 为用户表添加新字段（如果不存在）
ALTER TABLE users 
ADD COLUMN IF NOT EXISTS is_student BOOLEAN DEFAULT FALSE COMMENT '是否为学生',
ADD COLUMN IF NOT EXISTS is_blue_card BOOLEAN DEFAULT FALSE COMMENT '是否为黑卡用户',
ADD COLUMN IF NOT EXISTS real_name VARCHAR(50) COMMENT '真实姓名';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_users_is_student ON users(is_student);
CREATE INDEX IF NOT EXISTS idx_users_is_blue_card ON users(is_blue_card);

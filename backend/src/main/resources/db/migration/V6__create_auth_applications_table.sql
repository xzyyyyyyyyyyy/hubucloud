-- 创建认证申请表
CREATE TABLE IF NOT EXISTS auth_applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    nickname VARCHAR(50),
    student_id VARCHAR(20),
    real_name VARCHAR(50),
    major VARCHAR(100),
    college VARCHAR(100),
    grade_year INT,
    id_card VARCHAR(18),
    phone VARCHAR(20),
    company VARCHAR(100),
    position VARCHAR(100),
    type VARCHAR(20) NOT NULL COMMENT '认证类型：student-学生认证, bluecard-黑卡认证',
    student_id_image VARCHAR(255),
    id_card_image VARCHAR(255),
    work_proof_image VARCHAR(255),
    status INT DEFAULT 0 COMMENT '状态：0-待审核, 1-已通过, 2-已拒绝',
    review_comment VARCHAR(500),
    reviewer_id BIGINT,
    review_time DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    deleted INT DEFAULT 0 COMMENT '删除标记：0-未删除, 1-已删除',
    INDEX idx_user_id (user_id),
    INDEX idx_username (username),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted),
    INDEX idx_created_at (created_at)
);

-- 创建 auth_applications_material_urls 表（用于存储材料URL列表）
CREATE TABLE IF NOT EXISTS auth_applications_material_urls (
    auth_application_id BIGINT NOT NULL,
    material_urls VARCHAR(255),
    INDEX idx_auth_application_id (auth_application_id),
    FOREIGN KEY (auth_application_id) REFERENCES auth_applications(id) ON DELETE CASCADE
);

-- 插入测试数据
INSERT INTO auth_applications (
    user_id, username, nickname, student_id, real_name, major, college, grade_year, 
    type, student_id_image, status, created_at, updated_at
) VALUES 
(1, 'testuser1', '张三', '2021001', '张三', '计算机科学与技术', '计算机科学学院', 2021, 
 'student', '/uploads/student_card_1.jpg', 0, NOW(), NOW()),
(2, 'testuser2', '李四', '2021002', '李四', '软件工程', '计算机科学学院', 2021, 
 'student', '/uploads/student_card_2.jpg', 1, NOW(), NOW()),
(3, 'testuser3', '王五', NULL, '王五', NULL, NULL, NULL, 
 'bluecard', '/uploads/id_card_3.jpg', 0, NOW(), NOW());

-- 插入材料URL测试数据
INSERT INTO auth_applications_material_urls (auth_application_id, material_urls) VALUES
(1, '/uploads/student_card_1.jpg'),
(1, '/uploads/transcript_1.pdf'),
(2, '/uploads/student_card_2.jpg'),
(3, '/uploads/id_card_front_3.jpg'),
(3, '/uploads/id_card_back_3.jpg');

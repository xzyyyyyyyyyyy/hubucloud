-- 创建黑卡编号表
CREATE TABLE IF NOT EXISTS blue_card_numbers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_number VARCHAR(50) NOT NULL UNIQUE COMMENT '黑卡编号',
    holder_name VARCHAR(100) NOT NULL COMMENT '持卡人姓名',
    department VARCHAR(100) COMMENT '部门/学院',
    position VARCHAR(100) COMMENT '职位/身份',
    issue_date DATE COMMENT '发卡日期',
    expiry_date DATE COMMENT '有效期至',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：1-有效，0-无效',
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_card_number (card_number),
    INDEX idx_holder_name (holder_name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='黑卡编号表';

-- 插入一些测试数据
INSERT INTO blue_card_numbers (card_number, holder_name, department, position, issue_date, expiry_date, status) VALUES
('BC2024001', '张三', '计算机学院', '教授', '2024-01-01', '2026-12-31', 1),
('BC2024002', '李四', '数学学院', '副教授', '2024-01-15', '2026-12-31', 1),
('BC2024003', '王五', '物理学院', '讲师', '2024-02-01', '2026-12-31', 1),
('BC2024004', '赵六', '化学学院', '研究员', '2024-02-15', '2026-12-31', 1),
('BC2024005', '钱七', '生物学院', '博士生导师', '2024-03-01', '2026-12-31', 1);

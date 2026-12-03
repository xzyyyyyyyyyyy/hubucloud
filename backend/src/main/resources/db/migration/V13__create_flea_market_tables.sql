-- 创建跳蚤市场相关表

-- 跳蚤市场商品表
CREATE TABLE IF NOT EXISTS flea_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seller_id BIGINT NOT NULL,
    seller_name VARCHAR(100) NOT NULL,
    seller_phone VARCHAR(20),
    seller_avatar VARCHAR(500),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50) DEFAULT '其他',
    original_price INT DEFAULT 0,
    current_price INT DEFAULT 0,
    condition_status VARCHAR(50) DEFAULT '八成新',
    location VARCHAR(200),
    contact_info VARCHAR(200),
    publish_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    status INT DEFAULT 1,
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    is_negotiable BOOLEAN DEFAULT FALSE
);

-- 跳蚤市场商品图片表
CREATE TABLE IF NOT EXISTS flea_item_images (
    item_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    FOREIGN KEY (item_id) REFERENCES flea_items(id) ON DELETE CASCADE
);

-- 跳蚤市场商品标签表
CREATE TABLE IF NOT EXISTS flea_item_tags (
    item_id BIGINT NOT NULL,
    tag VARCHAR(50) NOT NULL,
    FOREIGN KEY (item_id) REFERENCES flea_items(id) ON DELETE CASCADE
);

-- 跳蚤市场交易方式表
CREATE TABLE IF NOT EXISTS flea_item_delivery_methods (
    item_id BIGINT NOT NULL,
    method VARCHAR(50) NOT NULL,
    FOREIGN KEY (item_id) REFERENCES flea_items(id) ON DELETE CASCADE
);

-- 跳蚤市场交易记录表
CREATE TABLE IF NOT EXISTS flea_trades (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    price DOUBLE NOT NULL,
    trade_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status INT DEFAULT 1,
    FOREIGN KEY (item_id) REFERENCES flea_items(id)
);

-- 插入一些测试数据
INSERT INTO flea_items (seller_id, seller_name, seller_phone, title, description, category, original_price, current_price, condition_status, location, contact_info) VALUES
(1, '张同学', '13800138001', '全新iPad Air', '刚买的iPad Air，因为换了MacBook，所以出售', '电子产品', 450000, 380000, '全新', '东区宿舍楼下', '13800138001'),
(2, '李同学', '13800138002', 'Java编程思想 第4版', '经典Java学习书籍，九成新', '书籍教材', 8900, 4500, '九成新', '图书馆门口', 'QQ: 123456789'),
(3, '王同学', '13800138003', '小米电饭煲', '宿舍用的小电饭煲，毕业出售', '生活用品', 19900, 12000, '八成新', '西区宿舍', '微信: xiaowang123');

-- 插入测试图片数据
INSERT INTO flea_item_images (item_id, image_url) VALUES
(1, 'uploads/2025/08/25/ipad_test.jpg'),
(2, 'uploads/2025/08/25/java_book_test.jpg'),
(3, 'uploads/2025/08/25/rice_cooker_test.jpg');

-- 插入测试交易方式
INSERT INTO flea_item_delivery_methods (item_id, method) VALUES
(1, '面交'),
(1, '校内配送'),
(2, '面交'),
(3, '面交'),
(3, '邮寄');

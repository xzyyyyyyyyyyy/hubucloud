-- ==========================================
-- 湖大萧云云初始数据
-- ==========================================

-- 1. 初始化角色数据
INSERT INTO roles (role_name, role_code, description) VALUES
('超级管理员', 'ADMIN', '系统超级管理员'),
('学生', 'STUDENT', '在校学生'),
('教师', 'TEACHER', '教职工'),
('商家', 'MERCHANT', '校内商家');

-- 2. 初始化管理员用户
INSERT INTO users (username, password, nickname, email, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEIlW', '系统管理员', 'admin@hubu.edu.cn', 1);

-- 3. 分配管理员角色
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);

-- 4. 初始化论坛分类
INSERT INTO forum_categories (name, description, icon, sort_order) VALUES
('学习交流', '学术讨论、学习资料分享', 'book', 1),
('生活杂谈', '日常生活、吃喝玩乐', 'chat', 2),
('兼职招聘', '兼职信息、实习机会', 'work', 3),
('二手交易', '二手物品买卖', 'shopping', 4),
('失物招领', '失物招领信息', 'search', 5),
('校园活动', '社团活动、讲座信息', 'calendar', 6);

-- 5. 初始化测试商家
INSERT INTO merchants (name, description, address, phone, business_hours, delivery_fee, min_order_amount) VALUES
('校园便利店', '24小时便利店，提供各种生活用品', '湖大萧云校内', '027-88888888', '24小时', 2.00, 15.00),
('湖大食堂', '学校食堂外卖服务', '湖大萧云第一食堂', '027-88888889', '06:00-22:00', 1.00, 10.00),
('奶茶小站', '各种网红奶茶饮品', '湖大萧云商业街', '027-88888890', '08:00-23:00', 3.00, 12.00);

-- 6. 初始化测试商品
INSERT INTO products (merchant_id, name, description, price, category, stock) VALUES
-- 便利店商品
(1, '康师傅红烧牛肉面', '经典方便面', 4.50, '食品', 100),
(1, '可口可乐500ml', '经典可乐', 3.00, '饮料', 50),
(1, '德芙巧克力', '丝滑巧克力', 15.00, '零食', 30),

-- 食堂商品
(2, '红烧肉套餐', '红烧肉+米饭+汤', 18.00, '套餐', 20),
(2, '宫保鸡丁套餐', '宫保鸡丁+米饭+汤', 16.00, '套餐', 25),
(2, '蒸蛋羹', '嫩滑蒸蛋', 6.00, '小食', 15),

-- 奶茶店商品
(3, '珍珠奶茶', '经典珍珠奶茶', 12.00, '奶茶', 0),
(3, '芝士莓莓', '草莓芝士奶茶', 18.00, '奶茶', 0),
(3, '柠檬蜂蜜茶', '清香柠檬茶', 15.00, '茶饮', 0);
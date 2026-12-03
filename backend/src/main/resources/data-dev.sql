-- 开发环境初始化数据

-- 插入测试用户（密码都是123456的BCrypt加密）
INSERT INTO users (username, password, email, nickname, student_id, major, grade_year, status, created_at, updated_at, deleted) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXXZK4yMtCIpBOHzG.2C1Bgjr3y', 'admin@hubu.edu.cn', '系统管理员', '2020000001', '计算机科学与技术', 2020, 1, NOW(), NOW(), 0),
('student01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXXZK4yMtCIpBOHzG.2C1Bgjr3y', 'student01@hubu.edu.cn', '测试学生1', '2021001001', '计算机科学与技术', 2021, 1, NOW(), NOW(), 0),
('student02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXXZK4yMtCIpBOHzG.2C1Bgjr3y', 'student02@hubu.edu.cn', '测试学生2', '2021001002', '软件工程', 2021, 1, NOW(), NOW(), 0);

-- 插入论坛分类
INSERT INTO forum_categories (name, description, sort_order, status, created_at, updated_at, deleted) VALUES
('学习交流', '学术讨论、学习资料分享', 1, 1, NOW(), NOW(), 0),
('生活分享', '校园生活、日常分享', 2, 1, NOW(), NOW(), 0),
('技术讨论', '技术交流、项目分享', 3, 1, NOW(), NOW(), 0),
('求助问答', '问题求助、答疑解惑', 4, 1, NOW(), NOW(), 0);

-- 插入测试帖子
INSERT INTO forum_posts (title, content, author_id, category_id, status, created_at, updated_at, deleted) VALUES
('欢迎来到湖大萧云云平台', '这是一个测试帖子，欢迎大家使用我们的校园平台！', 1, 1, 1, NOW(), NOW(), 0),
('Spring Boot学习心得', '分享一些Spring Boot的学习经验...', 2, 3, 1, NOW(), NOW(), 0),
('校园生活随拍', '今天天气真好，分享一些校园美景', 3, 2, 1, NOW(), NOW(), 0);
-- 生产环境数据库设置脚本
-- 请在MySQL中以root用户身份运行此脚本

-- 创建生产数据库
CREATE DATABASE IF NOT EXISTS hubucloud_prod 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 创建专用用户
CREATE USER IF NOT EXISTS 'hubucloud_user'@'%' IDENTIFIED BY 'change-me';

-- 授权
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER ON hubucloud_prod.* TO 'hubucloud_user'@'%';

-- 刷新权限
FLUSH PRIVILEGES;

-- 显示创建的用户
SELECT User, Host FROM mysql.user WHERE User = 'hubucloud_user';

-- 显示数据库
SHOW DATABASES LIKE 'hubucloud_prod';

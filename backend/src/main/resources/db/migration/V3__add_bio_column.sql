-- 添加用户个人简介字段
-- Version: V3
-- Description: Add bio column to users table

ALTER TABLE users ADD COLUMN bio VARCHAR(500) COMMENT '个人简介';

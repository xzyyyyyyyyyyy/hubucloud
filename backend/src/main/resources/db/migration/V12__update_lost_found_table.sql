-- 更新 lost_found 表，添加缺失字段
ALTER TABLE lost_found ADD COLUMN IF NOT EXISTS item_name VARCHAR(255);
ALTER TABLE lost_found ADD COLUMN IF NOT EXISTS lost_location VARCHAR(255);
ALTER TABLE lost_found ADD COLUMN IF NOT EXISTS found_location VARCHAR(255);
ALTER TABLE lost_found ADD COLUMN IF NOT EXISTS lost_time TIMESTAMP;
ALTER TABLE lost_found ADD COLUMN IF NOT EXISTS found_time TIMESTAMP;
ALTER TABLE lost_found ADD COLUMN IF NOT EXISTS contact_info VARCHAR(255);
ALTER TABLE lost_found ADD COLUMN IF NOT EXISTS is_urgent BOOLEAN DEFAULT FALSE;

-- 更新类型字段注释，确保正确的类型定义
COMMENT ON COLUMN lost_found.type IS '1-寻物启事 2-失物招领';
COMMENT ON COLUMN lost_found.status IS '0-待认领 1-已认领 2-已归还 3-已关闭';

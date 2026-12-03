-- 更新黑卡认证记录表结构，使用编号+姓名验证模式
ALTER TABLE blue_card_auth_records 
DROP COLUMN IF EXISTS id_number,
DROP COLUMN IF EXISTS phone,
DROP COLUMN IF EXISTS id_card_front,
DROP COLUMN IF EXISTS id_card_back,
DROP COLUMN IF EXISTS admin_id,
DROP COLUMN IF EXISTS admin_username;

-- 添加新的字段
ALTER TABLE blue_card_auth_records 
ADD COLUMN IF NOT EXISTS blue_card_number VARCHAR(20) NOT NULL DEFAULT '',
ADD COLUMN IF NOT EXISTS department VARCHAR(100),
ADD COLUMN IF NOT EXISTS position VARCHAR(50),
ADD COLUMN IF NOT EXISTS approval_reason VARCHAR(255),
ADD COLUMN IF NOT EXISTS approved_by BIGINT,
ADD COLUMN IF NOT EXISTS approval_time DATETIME;

-- 更新索引
CREATE INDEX IF NOT EXISTS idx_blue_card_auth_blue_card_number ON blue_card_auth_records(blue_card_number);
CREATE INDEX IF NOT EXISTS idx_blue_card_auth_approved_by ON blue_card_auth_records(approved_by);

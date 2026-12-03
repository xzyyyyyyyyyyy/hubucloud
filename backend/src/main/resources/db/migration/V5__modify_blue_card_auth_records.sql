-- 修改黑卡认证记录表结构，支持编号+姓名验证模式
-- V5__modify_blue_card_auth_records.sql

-- 首先删除旧的字段
ALTER TABLE `blue_card_auth_records` 
DROP COLUMN IF EXISTS `id_number`,
DROP COLUMN IF EXISTS `phone`,
DROP COLUMN IF EXISTS `id_card_front`,
DROP COLUMN IF EXISTS `id_card_back`,
DROP COLUMN IF EXISTS `approval_reason`,
DROP COLUMN IF EXISTS `approved_by`,
DROP COLUMN IF EXISTS `approval_time`,
DROP COLUMN IF EXISTS `created_time`,
DROP COLUMN IF EXISTS `updated_time`;

-- 添加新的字段
ALTER TABLE `blue_card_auth_records`
ADD COLUMN IF NOT EXISTS `blue_card_number` VARCHAR(20) NOT NULL COMMENT '黑卡编号',
ADD COLUMN IF NOT EXISTS `department` VARCHAR(100) COMMENT '所属部门',
ADD COLUMN IF NOT EXISTS `position` VARCHAR(50) COMMENT '职位',
ADD COLUMN IF NOT EXISTS `remark` VARCHAR(255) COMMENT '备注信息',
ADD COLUMN IF NOT EXISTS `admin_id` BIGINT COMMENT '审核管理员ID',
ADD COLUMN IF NOT EXISTS `admin_username` VARCHAR(50) COMMENT '审核管理员用户名',
ADD COLUMN IF NOT EXISTS `create_time` DATETIME COMMENT '创建时间',
ADD COLUMN IF NOT EXISTS `update_time` DATETIME COMMENT '更新时间';

-- 更新表注释
ALTER TABLE `blue_card_auth_records` COMMENT = '黑卡认证记录表（编号+姓名验证模式）';

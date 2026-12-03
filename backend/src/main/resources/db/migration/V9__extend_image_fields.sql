-- 扩展图片字段长度以支持存储文件URL
-- V9: 扩展公告和活动的图片字段长度

-- 扩展公告表的封面图片字段长度
ALTER TABLE announcements ALTER COLUMN cover_image TYPE VARCHAR(1000);

-- 扩展活动表的Banner图片字段长度  
ALTER TABLE activities ALTER COLUMN banner_image TYPE VARCHAR(1000);

-- 为未来考虑，更新实体注释
COMMENT ON COLUMN announcements.cover_image IS '封面图片URL，最大1000字符';
COMMENT ON COLUMN activities.banner_image IS '活动Banner图片URL，最大1000字符';

-- 为 jobs 表添加 company_logo 字段
ALTER TABLE jobs ADD COLUMN company_logo VARCHAR(500) COMMENT '公司logo图片路径';

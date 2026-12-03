-- ==========================================
-- 修复Job表结构迁移脚本
-- 将part_time_jobs表重命名为jobs并更新字段结构
-- ==========================================

-- 如果存在part_time_jobs表，先重命名为jobs
-- 这个脚本适用于已经存在part_time_jobs表的情况
SET @table_exists = 0;
SELECT COUNT(*) INTO @table_exists 
FROM information_schema.tables 
WHERE table_schema = DATABASE() 
AND table_name = 'part_time_jobs';

-- 只有当part_time_jobs表存在时才执行迁移
SET @sql = IF(@table_exists > 0, 
    'ALTER TABLE part_time_jobs RENAME TO jobs_temp', 
    'SELECT "part_time_jobs table does not exist" as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 如果成功重命名，则创建新的jobs表并迁移数据
SET @temp_table_exists = 0;
SELECT COUNT(*) INTO @temp_table_exists 
FROM information_schema.tables 
WHERE table_schema = DATABASE() 
AND table_name = 'jobs_temp';

-- 创建新的jobs表结构
SET @create_new_table = IF(@temp_table_exists > 0, 
    'CREATE TABLE jobs (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        title VARCHAR(200) NOT NULL COMMENT "兼职标题",
        description TEXT COMMENT "兼职描述",
        merchant_id BIGINT COMMENT "商家ID",
        merchant_name VARCHAR(100) COMMENT "商家名称",
        merchant_desc TEXT COMMENT "商家描述",
        contact_info VARCHAR(100) COMMENT "联系方式",
        work_location VARCHAR(255) COMMENT "工作地点",
        work_time VARCHAR(100) COMMENT "工作时间",
        salary VARCHAR(100) COMMENT "薪资待遇",
        requirements TEXT COMMENT "任职要求",
        benefits TEXT COMMENT "福利待遇",
        category VARCHAR(50) COMMENT "工作分类",
        tags JSON COMMENT "标签",
        deadline DATETIME COMMENT "截止时间",
        max_applicants INT COMMENT "最大申请人数",
        current_applicants INT DEFAULT 0 COMMENT "当前申请人数",
        is_urgent TINYINT DEFAULT 0 COMMENT "是否紧急：0-普通，1-紧急",
        status TINYINT DEFAULT 1 COMMENT "状态：0-待审核，1-招聘中，2-已暂停，3-已结束",
        view_count BIGINT DEFAULT 0 COMMENT "浏览次数",
        publisher_id BIGINT NOT NULL COMMENT "发布者ID",
        publish_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT "发布时间",
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
        updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        deleted TINYINT DEFAULT 0,
        FOREIGN KEY (publisher_id) REFERENCES users(id),
        INDEX idx_publisher_id (publisher_id),
        INDEX idx_status (status),
        INDEX idx_category (category),
        INDEX idx_is_urgent (is_urgent)
    ) COMMENT "兼职信息表"', 
    'SELECT "No migration needed" as message');
PREPARE stmt FROM @create_new_table;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 迁移数据
SET @migrate_data = IF(@temp_table_exists > 0, 
    'INSERT INTO jobs (
        id, title, description, merchant_name, contact_info, work_location,
        work_time, salary, requirements, benefits, category, 
        status, view_count, current_applicants, publisher_id, 
        publish_time, created_at, updated_at, deleted
    )
    SELECT 
        id, 
        title, 
        description,
        company_name as merchant_name,
        COALESCE(contact_phone, contact_email, CONCAT(contact_person)) as contact_info,
        work_location,
        work_time,
        CASE 
            WHEN salary_min IS NOT NULL AND salary_max IS NOT NULL THEN CONCAT(salary_min, "-", salary_max, "元")
            WHEN salary_min IS NOT NULL THEN CONCAT(salary_min, "元起")
            ELSE "面议"
        END as salary,
        requirements,
        welfare as benefits,
        CASE job_type 
            WHEN 1 THEN "校内兼职"
            WHEN 2 THEN "校外兼职" 
            ELSE "其他"
        END as category,
        CASE 
            WHEN status = 0 THEN 3  -- 已下架 -> 已结束
            WHEN status = 1 THEN 1  -- 招聘中 -> 招聘中
            WHEN status = 2 THEN 3  -- 已结束 -> 已结束
            ELSE 1
        END as status,
        view_count,
        apply_count as current_applicants,
        publisher_id,
        created_at as publish_time,
        created_at,
        updated_at,
        deleted
    FROM jobs_temp', 
    'SELECT "No data to migrate" as message');
PREPARE stmt FROM @migrate_data;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 删除临时表
SET @drop_temp = IF(@temp_table_exists > 0, 
    'DROP TABLE jobs_temp', 
    'SELECT "No temp table to drop" as message');
PREPARE stmt FROM @drop_temp;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 更新job_applications表的外键引用（如果存在的话）
SET @update_fk_exists = 0;
SELECT COUNT(*) INTO @update_fk_exists 
FROM information_schema.tables 
WHERE table_schema = DATABASE() 
AND table_name = 'job_applications';

SET @update_applications = IF(@update_fk_exists > 0 AND @temp_table_exists > 0, 
    'ALTER TABLE job_applications 
     DROP FOREIGN KEY job_applications_ibfk_1,
     ADD FOREIGN KEY (job_id) REFERENCES jobs(id)', 
    'SELECT "No job_applications table to update" as message');
PREPARE stmt FROM @update_applications;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

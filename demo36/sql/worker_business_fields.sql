-- Add sanitation operation fields to existing worker table.
ALTER TABLE worker
    ADD COLUMN toilet_name VARCHAR(100) NULL COMMENT '保洁公厕' AFTER address,
    ADD COLUMN cleaning_time VARCHAR(50) NULL COMMENT '清洁时间' AFTER toilet_name,
    ADD COLUMN attendance_today TINYINT DEFAULT 0 COMMENT '今日考勤: 1-已考勤, 0-未考勤' AFTER cleaning_time,
    MODIFY COLUMN status TINYINT DEFAULT 1 COMMENT '状态: 1-在职, 2-假期中, 0-离职';

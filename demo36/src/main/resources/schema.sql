-- ============================================
-- 环卫管理系统 数据库建表脚本
-- 数据库: hw
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS hw DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE hw;

-- ============================================
-- 系统用户表
-- ============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色: ADMIN-管理员, USER-普通用户',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 0-禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ============================================
-- 环卫工人表
-- ============================================
DROP TABLE IF EXISTS worker;
CREATE TABLE worker (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '工人ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    age INT COMMENT '年龄',
    gender VARCHAR(10) COMMENT '性别: 男/女',
    phone VARCHAR(20) COMMENT '电话',
    id_card VARCHAR(18) COMMENT '身份证号',
    address VARCHAR(200) COMMENT '地址',
    toilet_name VARCHAR(100) COMMENT '保洁公厕',
    cleaning_time VARCHAR(50) COMMENT '清洁时间',
    attendance_today TINYINT DEFAULT 0 COMMENT '今日考勤: 1-已考勤, 0-未考勤',
    entry_date DATETIME COMMENT '入职日期',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-在职, 2-假期中, 0-离职',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_status (status),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='环卫工人表';

-- ============================================
-- 考勤记录表
-- ============================================
DROP TABLE IF EXISTS attendance_record;
CREATE TABLE attendance_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '考勤ID',
    worker_id BIGINT NOT NULL COMMENT '工人ID',
    work_date DATE NOT NULL COMMENT '考勤日期',
    check_in_time DATETIME NULL COMMENT '签到时间',
    check_out_time DATETIME NULL COMMENT '签退时间',
    status VARCHAR(20) DEFAULT 'NORMAL' COMMENT '状态: NORMAL-正常, LATE-迟到, ABSENT-缺勤',
    location VARCHAR(200) NULL COMMENT '位置',
    note VARCHAR(500) NULL COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_worker_date (worker_id, work_date),
    INDEX idx_work_date (work_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入默认管理员用户 (密码: admin123)
-- MD5加密: e10adc3949ba59abbe56e057f20f883e
INSERT INTO sys_user (username, password, role, status) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'ADMIN', 1),
('test', 'e10adc3949ba59abbe56e057f20f883e', 'USER', 1);

-- 插入测试工人数据
INSERT INTO worker (name, age, gender, phone, id_card, address, toilet_name, cleaning_time, attendance_today, entry_date, status) VALUES
('张三', 35, '男', '13800138001', '110101198501011234', '朝阳区建国路责任段', '建国路1号公厕', '06:30-08:30', 1, '2020-01-15', 1),
('李四', 28, '女', '13800138002', '110101199301012345', '朝阳区东三环中路责任段', '东三环2号公厕', '09:00-11:00', 1, '2021-03-20', 1),
('王五', 45, '男', '13800138003', '110101197601013456', '海淀区中关村大街责任段', '中关村3号公厕', '13:30-15:30', 0, '2018-06-10', 2),
('赵六', 32, '女', '13800138004', '110101198901014567', '朝阳区西大望路责任段', '西大望路4号公厕', '16:00-18:00', 1, '2022-09-01', 1),
('钱七', 38, '男', '13800138005', '110101198301015678', '海淀区五道口责任段', '五道口5号公厕', '06:30-08:30', 0, '2019-11-25', 0);

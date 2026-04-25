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
    entry_date DATETIME COMMENT '入职日期',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-在职, 0-离职',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_status (status),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='环卫工人表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入默认管理员用户 (密码: admin123)
-- MD5加密: e10adc3949ba59abbe56e057f20f883e
INSERT INTO sys_user (username, password, role, status) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'ADMIN', 1),
('test', 'e10adc3949ba59abbe56e057f20f883e', 'USER', 1);

-- 插入测试工人数据
INSERT INTO worker (name, age, gender, phone, id_card, address, entry_date, status) VALUES
('张三', 35, '男', '13800138001', '110101198501011234', '北京市朝阳区建国路88号', '2020-01-15', 1),
('李四', 28, '女', '13800138002', '110101199301012345', '北京市朝阳区东三环中路', '2021-03-20', 1),
('王五', 45, '男', '13800138003', '110101197601013456', '北京市海淀区中关村大街', '2018-06-10', 1),
('赵六', 32, '女', '13800138004', '110101198901014567', '北京市朝阳区西大望路', '2022-09-01', 1),
('钱七', 38, '男', '13800138005', '110101198301015678', '北京市海淀区五道口', '2019-11-25', 0);

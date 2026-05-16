-- 用户表 SQL 脚本
-- 在 MySQL 中执行以下 SQL 创建用户表

-- 创建用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(MD5加密)',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色',
    status INT DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 插入测试用户 (密码: admin123 的 MD5 值为 e10adc3949ba59abbe56e057f20f883e)
INSERT INTO sys_user (username, password, role, status) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'ADMIN', 1),
('user', 'e10adc3949ba59abbe56e057f20f883e', 'USER', 1);

-- 注意: 如果需要手动计算其他密码的 MD5 值
-- MD5('admin123') = e10adc3949ba59abbe56e057f20f883e
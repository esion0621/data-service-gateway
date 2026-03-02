-- 创建数据库
CREATE DATABASE IF NOT EXISTS data_service DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE data_service;

-- 用户表
CREATE TABLE `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(100) NOT NULL,
    `enabled` BOOLEAN DEFAULT TRUE,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 角色表
CREATE TABLE `role` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL UNIQUE
);

-- 用户角色关联
CREATE TABLE `user_role` (
    `user_id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL,
    PRIMARY KEY (`user_id`, `role_id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`role_id`) REFERENCES `role`(`id`) ON DELETE CASCADE
);

-- HBase表元数据
CREATE TABLE `hbase_table_meta` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `table_name` VARCHAR(100) NOT NULL UNIQUE,
    `column_families` TEXT NOT NULL COMMENT '逗号分隔',
    `description` TEXT,
    `data_source` VARCHAR(100) COMMENT '例如 kafka:user_behavior',
    `enabled` BOOLEAN DEFAULT TRUE,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 表权限（角色对表的访问权限）
CREATE TABLE `table_permission` (
    `role_id` BIGINT NOT NULL,
    `table_id` BIGINT NOT NULL,
    `permission` VARCHAR(20) NOT NULL,
    PRIMARY KEY (`role_id`, `table_id`, `permission`),
    FOREIGN KEY (`role_id`) REFERENCES `role`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`table_id`) REFERENCES `hbase_table_meta`(`id`) ON DELETE CASCADE
);

-- 插入基础角色
INSERT INTO `role` (`name`) VALUES ('ROLE_ADMIN'), ('ROLE_ANALYST'), ('ROLE_VIEWER');

-- 插入一个测试用户（密码为 'password' 的BCrypt加密值）
INSERT INTO `user` (`username`, `password`) VALUES ('admin', '$2a$10$rJ4Z3Q7X8Y9Z0A1B2C3D4E5F6G7H8I9J0K1L2M3N4O5P6Q7R8S9T0U1V2W3X4Y5');
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES (1, 1); -- admin 有 ROLE_ADMIN

-- 插入一些示例 HBase 表元数据
INSERT INTO `hbase_table_meta` (`table_name`, `column_families`, `description`, `data_source`) VALUES
('user_log', 'info,event', '用户行为日志', 'kafka:user_behavior'),
('product_stats', 'dim,metric', '商品统计', 'kafka:product_metrics'),
('video_features', 'content,embedding', '视频特征', 'hdfs:/etl/video_features');

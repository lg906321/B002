CREATE DATABASE IF NOT EXISTS shortlink DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE shortlink;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志(0:未删除,1:已删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `short_link` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '短链接ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `original_url` TEXT NOT NULL COMMENT '原始URL',
    `short_code` VARCHAR(20) NOT NULL COMMENT '短链接码',
    `short_url` VARCHAR(255) NOT NULL COMMENT '短链接完整URL',
    `title` VARCHAR(255) DEFAULT NULL COMMENT '标题',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `visit_count` BIGINT DEFAULT 0 COMMENT '访问次数',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志(0:未删除,1:已删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_short_code` (`short_code`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='短链接表';

CREATE TABLE IF NOT EXISTS `access_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '访问日志ID',
    `short_link_id` BIGINT NOT NULL COMMENT '短链接ID',
    `short_code` VARCHAR(20) NOT NULL COMMENT '短链接码',
    `user_id` BIGINT DEFAULT NULL COMMENT '访问用户ID(未登录为空)',
    `ip_address` VARCHAR(64) DEFAULT NULL COMMENT '访问IP',
    `ip_region` VARCHAR(100) DEFAULT NULL COMMENT 'IP归属地区',
    `browser` VARCHAR(100) DEFAULT NULL COMMENT '浏览器',
    `browser_version` VARCHAR(50) DEFAULT NULL COMMENT '浏览器版本',
    `os` VARCHAR(100) DEFAULT NULL COMMENT '操作系统',
    `device_type` VARCHAR(50) DEFAULT NULL COMMENT '设备类型',
    `referer` VARCHAR(500) DEFAULT NULL COMMENT '来源页面',
    `user_agent` TEXT DEFAULT NULL COMMENT '完整User-Agent',
    `access_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
    `access_date` DATE DEFAULT NULL COMMENT '访问日期(便于统计)',
    PRIMARY KEY (`id`),
    KEY `idx_short_code` (`short_code`),
    KEY `idx_access_time` (`access_time`),
    KEY `idx_access_date` (`access_date`),
    KEY `idx_short_link_id` (`short_link_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='访问日志表';

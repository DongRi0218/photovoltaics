-- =====================================================================
-- 基于 Mamba-2 的光伏功率预测与可视化系统 —— 数据库初始化脚本
-- 数据库：MySQL 8.4
-- 字符集：utf8mb4
-- 采样间隔：15 分钟（历史功率与预测结果统一粒度）
-- 功率单位：kW（全系统统一，禁止 W/kW/MW 混用）
-- =====================================================================

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS `pv_power_system`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE `pv_power_system`;

-- ---------------------------------------------------------------------
-- 2. 用户表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`    VARCHAR(50)  NOT NULL COMMENT '用户名（登录账号）',
  `password`    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 加密存储，禁止明文）',
  `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------------------------------------------------------------------
-- 3. 角色表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_role` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name`   VARCHAR(50)  NOT NULL COMMENT '角色名称',
  `role_code`   VARCHAR(50)  NOT NULL COMMENT '角色编码：USER普通用户 ADMIN管理员',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色说明',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 角色初始数据：普通用户、管理员
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`) VALUES
  (1, '普通用户', 'USER',  '查看电站信息、功率曲线、预测结果与统计报表，查看并处理告警'),
  (2, '管理员',   'ADMIN', '用户管理、电站信息维护、数据管理、模型版本与状态管理')
ON DUPLICATE KEY UPDATE `role_name` = VALUES(`role_name`);

-- ---------------------------------------------------------------------
-- 4. 用户-角色关联表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ---------------------------------------------------------------------
-- 5. 电站信息表（支持多个电站）
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `station` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '电站ID',
  `station_name` VARCHAR(100)  NOT NULL COMMENT '电站名称',
  `capacity_kw`  DECIMAL(12,2) NOT NULL COMMENT '装机容量（kW，单位统一）',
  `location`     VARCHAR(200)  DEFAULT NULL COMMENT '电站地址/位置描述',
  `longitude`    DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
  `latitude`     DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
  `status`       TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `create_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_station_name` (`station_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电站信息表';

-- ---------------------------------------------------------------------
-- 6. 历史发电功率表（15 分钟粒度，分钟数为 0/15/30/45）
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `power_history` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '数据ID',
  `station_id`  BIGINT        NOT NULL COMMENT '电站ID',
  `data_time`   DATETIME      NOT NULL COMMENT '数据时间（15分钟粒度）',
  `power_kw`    DECIMAL(12,3) NOT NULL COMMENT '发电功率（kW）',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_station_time` (`station_id`, `data_time`),
  KEY `idx_station_time` (`station_id`, `data_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='历史发电功率表';

-- ---------------------------------------------------------------------
-- 7. 气象数据表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `weather_data` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '数据ID',
  `station_id`   BIGINT        NOT NULL COMMENT '电站ID',
  `data_time`    DATETIME      NOT NULL COMMENT '数据时间（15分钟粒度）',
  `irradiance`   DECIMAL(10,2) DEFAULT NULL COMMENT '太阳辐照度（W/m²）',
  `temperature`  DECIMAL(6,2)  DEFAULT NULL COMMENT '环境温度（℃）',
  `humidity`     DECIMAL(6,2)  DEFAULT NULL COMMENT '相对湿度（%）',
  `cloud_cover`  DECIMAL(6,2)  DEFAULT NULL COMMENT '云量（%）',
  `create_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_station_time` (`station_id`, `data_time`),
  KEY `idx_station_time` (`station_id`, `data_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='气象数据表';

-- ---------------------------------------------------------------------
-- 8. 预测结果表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `prediction_result` (
  `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '预测ID',
  `station_id`       BIGINT        NOT NULL COMMENT '电站ID',
  `predict_type`     VARCHAR(20)   NOT NULL COMMENT '预测类型：ULTRA_SHORT超短期(4h) SHORT短期/日前(24h)',
  `predict_time`     DATETIME      NOT NULL COMMENT '预测发起时间',
  `target_time`      DATETIME      NOT NULL COMMENT '预测点对应的目标时间',
  `predict_power_kw` DECIMAL(12,3) NOT NULL COMMENT '预测功率（kW）',
  `model_version`    VARCHAR(50)   DEFAULT NULL COMMENT '产生该预测的模型版本',
  `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  PRIMARY KEY (`id`),
  KEY `idx_station_predict` (`station_id`, `predict_type`, `predict_time`),
  KEY `idx_station_target` (`station_id`, `target_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预测结果表';

-- ---------------------------------------------------------------------
-- 9. 模型信息表（支持多模型注册与切换）
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `model_info` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '模型ID',
  `model_version` VARCHAR(50)   NOT NULL COMMENT '模型版本号',
  `model_name`    VARCHAR(100)  NOT NULL COMMENT '模型名称',
  `status`        TINYINT       NOT NULL DEFAULT 2 COMMENT '状态：1训练中 2在线 3下线',
  `trained_at`    DATETIME      DEFAULT NULL COMMENT '训练完成时间',
  `mae`           DECIMAL(12,4) DEFAULT NULL COMMENT '平均绝对误差（真实测试数据计算）',
  `rmse`          DECIMAL(12,4) DEFAULT NULL COMMENT '均方根误差（真实测试数据计算）',
  `mape`          DECIMAL(12,4) DEFAULT NULL COMMENT '平均绝对百分比误差（真实测试数据计算）',
  `weight_path`   VARCHAR(255)  DEFAULT NULL COMMENT '模型权重文件路径',
  `description`   VARCHAR(500)  DEFAULT NULL COMMENT '模型说明',
  `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_model_version` (`model_version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模型信息表';

-- ---------------------------------------------------------------------
-- 10. 告警信息表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `alarm_info` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '告警ID',
  `station_id`  BIGINT       DEFAULT NULL COMMENT '电站ID（可为空表示系统级告警）',
  `alarm_type`  VARCHAR(50)  NOT NULL COMMENT '告警类型：POWER_ABNORMAL功率异常 DATA_ABNORMAL数据异常 SYSTEM系统异常',
  `level`       TINYINT      NOT NULL DEFAULT 1 COMMENT '级别：1提示 2警告 3严重',
  `content`     VARCHAR(500) NOT NULL COMMENT '告警内容',
  `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0未处理 1已处理',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '产生时间',
  `handle_time` DATETIME     DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`),
  KEY `idx_station` (`station_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警信息表';

-- ---------------------------------------------------------------------
-- 11. 系统日志表
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id`     BIGINT       DEFAULT NULL COMMENT '操作用户ID',
  `username`    VARCHAR(50)  DEFAULT NULL COMMENT '操作用户名',
  `operation`   VARCHAR(200) DEFAULT NULL COMMENT '操作内容',
  `method`      VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
  `params`      TEXT         DEFAULT NULL COMMENT '请求参数',
  `ip`          VARCHAR(50)  DEFAULT NULL COMMENT '客户端IP',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

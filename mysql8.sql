-- 工业级风控系统 MySQL 8 初始化脚本
-- 用途：
-- 1. 初始化 dev 环境数据库 riskcontrol
-- 2. 创建当前系统运行所需核心表
-- 3. 提供租户、合作方、策略、规则、模型、名单等打底数据
-- 4. 提供一套可用于联调和演示的历史决策/告警/案件样例数据

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `riskcontrol`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `riskcontrol`;

CREATE TABLE IF NOT EXISTS `rc_tenant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `tenant_name` VARCHAR(128) NOT NULL COMMENT '租户名称',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
    `contact_name` VARCHAR(64) DEFAULT NULL COMMENT '联系人',
    `contact_phone` VARCHAR(32) DEFAULT NULL COMMENT '联系方式',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_tenant_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='租户主表';

CREATE TABLE IF NOT EXISTS `rc_partner_app` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `partner_code` VARCHAR(64) NOT NULL COMMENT '合作方编码',
    `app_id` VARCHAR(64) NOT NULL COMMENT '应用ID',
    `app_secret` VARCHAR(256) NOT NULL COMMENT '密钥密文',
    `sign_type` VARCHAR(32) NOT NULL DEFAULT 'HMAC_SHA256' COMMENT '签名算法',
    `ip_whitelist` TEXT DEFAULT NULL COMMENT 'IP白名单',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_partner_app_partner_code` (`partner_code`),
    UNIQUE KEY `uk_rc_partner_app_app_id` (`app_id`),
    KEY `idx_rc_partner_app_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='第三方接入方配置';

CREATE TABLE IF NOT EXISTS `rc_decision_request` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `request_id` VARCHAR(64) NOT NULL COMMENT '平台请求号',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `partner_code` VARCHAR(64) NOT NULL COMMENT '合作方编码',
    `partner_request_id` VARCHAR(128) NOT NULL COMMENT '第三方请求号',
    `scene_code` VARCHAR(64) NOT NULL COMMENT '场景编码',
    `product_code` VARCHAR(64) DEFAULT NULL COMMENT '产品编码',
    `event_type` VARCHAR(64) DEFAULT NULL COMMENT '事件类型',
    `subject_type` VARCHAR(32) DEFAULT NULL COMMENT '主体类型',
    `subject_id` VARCHAR(64) DEFAULT NULL COMMENT '主体ID',
    `account_id` VARCHAR(64) DEFAULT NULL COMMENT '账户ID',
    `order_id` VARCHAR(64) DEFAULT NULL COMMENT '订单ID',
    `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '交易ID',
    `amount` DECIMAL(18,2) DEFAULT NULL COMMENT '金额',
    `currency` VARCHAR(16) DEFAULT NULL COMMENT '币种',
    `ip` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `device_id` VARCHAR(128) DEFAULT NULL COMMENT '设备ID',
    `occur_time` DATETIME DEFAULT NULL COMMENT '事件发生时间',
    `request_status` VARCHAR(32) NOT NULL COMMENT '请求状态',
    `raw_payload` JSON DEFAULT NULL COMMENT '原始请求报文',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_decision_request_request_id` (`request_id`),
    UNIQUE KEY `uk_rc_decision_request_partner` (`tenant_id`, `partner_code`, `scene_code`, `partner_request_id`),
    KEY `idx_rc_decision_request_tenant_partner_scene` (`tenant_id`, `partner_code`, `scene_code`),
    KEY `idx_rc_decision_request_subject_id` (`subject_id`),
    KEY `idx_rc_decision_request_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='在线决策请求主表';

CREATE TABLE IF NOT EXISTS `rc_decision_result` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `request_id` VARCHAR(64) NOT NULL COMMENT '平台请求号',
    `trace_id` VARCHAR(64) NOT NULL COMMENT '链路追踪号',
    `decision_id` VARCHAR(64) NOT NULL COMMENT '决策号',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `scene_code` VARCHAR(64) NOT NULL COMMENT '场景编码',
    `policy_set_code` VARCHAR(64) DEFAULT NULL COMMENT '策略集编码',
    `policy_version` VARCHAR(64) NOT NULL COMMENT '策略版本',
    `final_decision` VARCHAR(32) NOT NULL COMMENT '最终决策',
    `risk_level` VARCHAR(32) NOT NULL COMMENT '风险等级',
    `total_score` DECIMAL(10,4) NOT NULL COMMENT '综合风险分',
    `hit_rule_count` INT NOT NULL DEFAULT 0 COMMENT '命中规则数',
    `hit_model_count` INT NOT NULL DEFAULT 0 COMMENT '命中模型数',
    `suggestion_actions` JSON DEFAULT NULL COMMENT '建议动作',
    `reason_summary` VARCHAR(512) DEFAULT NULL COMMENT '决策摘要',
    `cost_ms` INT NOT NULL DEFAULT 0 COMMENT '耗时',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_decision_result_request_id` (`request_id`),
    KEY `idx_rc_decision_result_tenant_scene` (`tenant_id`, `scene_code`),
    KEY `idx_rc_decision_result_decision` (`final_decision`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='最终决策结果表';

CREATE TABLE IF NOT EXISTS `rc_feature_snapshot` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `request_id` VARCHAR(64) NOT NULL COMMENT '请求号',
    `feature_version` VARCHAR(32) NOT NULL COMMENT '特征版本',
    `subject_id` VARCHAR(64) DEFAULT NULL COMMENT '主体ID',
    `feature_json` JSON DEFAULT NULL COMMENT '特征快照',
    `hash_value` VARCHAR(64) DEFAULT NULL COMMENT '快照哈希',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_rc_feature_snapshot_request_id` (`request_id`),
    KEY `idx_rc_feature_snapshot_subject_id` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='在线特征快照表';

CREATE TABLE IF NOT EXISTS `rc_rule_hit_detail` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `request_id` VARCHAR(64) NOT NULL COMMENT '请求号',
    `rule_code` VARCHAR(64) NOT NULL COMMENT '规则编码',
    `rule_version` VARCHAR(32) DEFAULT NULL COMMENT '规则版本',
    `rule_name` VARCHAR(128) NOT NULL COMMENT '规则名称',
    `hit_flag` TINYINT NOT NULL COMMENT '是否命中',
    `hit_score` DECIMAL(10,4) NOT NULL COMMENT '规则贡献分',
    `priority` INT NOT NULL COMMENT '优先级',
    `action_code` VARCHAR(64) NOT NULL COMMENT '动作编码',
    `hit_detail` JSON DEFAULT NULL COMMENT '命中明细',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_rc_rule_hit_detail_request_id` (`request_id`),
    KEY `idx_rc_rule_hit_detail_rule_code` (`rule_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='规则命中明细表';

CREATE TABLE IF NOT EXISTS `rc_model_result` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `request_id` VARCHAR(64) NOT NULL COMMENT '请求号',
    `model_code` VARCHAR(64) NOT NULL COMMENT '模型编码',
    `model_version` VARCHAR(32) NOT NULL COMMENT '模型版本',
    `score` DECIMAL(10,4) NOT NULL COMMENT '模型分',
    `probability` DECIMAL(10,4) NOT NULL COMMENT '概率',
    `decision_suggestion` VARCHAR(32) NOT NULL COMMENT '模型建议',
    `explanation_json` JSON DEFAULT NULL COMMENT '解释信息',
    `latency_ms` INT NOT NULL DEFAULT 0 COMMENT '耗时',
    `status` VARCHAR(32) NOT NULL COMMENT '调用状态',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_rc_model_result_request_id` (`request_id`),
    KEY `idx_rc_model_result_model_code` (`model_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='模型调用结果明细表';

CREATE TABLE IF NOT EXISTS `rc_policy_set` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `scene_code` VARCHAR(64) NOT NULL COMMENT '场景编码',
    `policy_set_code` VARCHAR(64) NOT NULL COMMENT '策略集编码',
    `policy_set_name` VARCHAR(128) NOT NULL COMMENT '策略集名称',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
    `current_version` VARCHAR(32) DEFAULT NULL COMMENT '当前版本',
    `description` VARCHAR(512) DEFAULT NULL COMMENT '描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_policy_set_code` (`policy_set_code`),
    KEY `idx_rc_policy_set_tenant_scene` (`tenant_id`, `scene_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='策略集主表';

CREATE TABLE IF NOT EXISTS `rc_rule_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `rule_code` VARCHAR(64) NOT NULL COMMENT '规则编码',
    `rule_name` VARCHAR(128) NOT NULL COMMENT '规则名称',
    `rule_type` VARCHAR(64) NOT NULL COMMENT '规则类型',
    `scene_code` VARCHAR(64) NOT NULL COMMENT '场景编码',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
    `owner` VARCHAR(64) DEFAULT NULL COMMENT '负责人',
    `description` VARCHAR(512) DEFAULT NULL COMMENT '描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_rule_def_rule_code` (`rule_code`),
    KEY `idx_rc_rule_def_tenant_id` (`tenant_id`),
    KEY `idx_rc_rule_def_rule_type` (`rule_type`),
    KEY `idx_rc_rule_def_scene_code` (`scene_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='规则定义表';

CREATE TABLE IF NOT EXISTS `rc_rule_version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `rule_code` VARCHAR(64) NOT NULL COMMENT '规则编码',
    `version_no` VARCHAR(32) NOT NULL COMMENT '版本号',
    `expression` TEXT DEFAULT NULL COMMENT '规则表达式',
    `params_json` JSON DEFAULT NULL COMMENT '参数配置',
    `action_json` JSON DEFAULT NULL COMMENT '动作配置',
    `priority` INT NOT NULL DEFAULT 100 COMMENT '优先级',
    `effect_status` VARCHAR(32) NOT NULL DEFAULT 'DRAFT' COMMENT '生效状态',
    `checksum` VARCHAR(64) DEFAULT NULL COMMENT '校验值',
    `publisher` VARCHAR(64) DEFAULT NULL COMMENT '发布人',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_rule_version` (`rule_code`, `version_no`),
    KEY `idx_rc_rule_version_rule_code` (`rule_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='规则版本表';

CREATE TABLE IF NOT EXISTS `rc_model_registry` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `model_code` VARCHAR(64) NOT NULL COMMENT '模型编码',
    `model_name` VARCHAR(128) NOT NULL COMMENT '模型名称',
    `model_type` VARCHAR(64) NOT NULL COMMENT '模型类型',
    `service_type` VARCHAR(32) NOT NULL COMMENT '服务类型',
    `endpoint` VARCHAR(256) DEFAULT NULL COMMENT '调用地址',
    `timeout_ms` INT NOT NULL DEFAULT 200 COMMENT '超时毫秒',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
    `current_version` VARCHAR(32) DEFAULT NULL COMMENT '当前版本',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_model_registry_model_code` (`model_code`),
    KEY `idx_rc_model_registry_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='模型注册表';

CREATE TABLE IF NOT EXISTS `rc_model_version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `model_code` VARCHAR(64) NOT NULL COMMENT '模型编码',
    `version_no` VARCHAR(32) NOT NULL COMMENT '版本号',
    `feature_schema` JSON DEFAULT NULL COMMENT '特征schema',
    `threshold_json` JSON DEFAULT NULL COMMENT '阈值配置',
    `route_weight` INT NOT NULL DEFAULT 100 COMMENT '路由权重',
    `effect_status` VARCHAR(32) NOT NULL DEFAULT 'DRAFT' COMMENT '生效状态',
    `publisher` VARCHAR(64) DEFAULT NULL COMMENT '发布人',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_model_version` (`model_code`, `version_no`),
    KEY `idx_rc_model_version_model_code` (`model_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='模型版本表';

CREATE TABLE IF NOT EXISTS `rc_list_entry` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `list_type` VARCHAR(32) NOT NULL COMMENT '名单类型',
    `subject_type` VARCHAR(32) NOT NULL COMMENT '主体类型',
    `subject_value` VARCHAR(128) NOT NULL COMMENT '主体值',
    `source` VARCHAR(64) DEFAULT NULL COMMENT '来源',
    `start_time` DATETIME DEFAULT NULL COMMENT '生效开始',
    `end_time` DATETIME DEFAULT NULL COMMENT '生效结束',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
    `reason` VARCHAR(512) DEFAULT NULL COMMENT '原因',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_list_entry_unique` (`tenant_id`, `list_type`, `subject_type`, `subject_value`),
    KEY `idx_rc_list_entry_subject_value` (`subject_value`),
    KEY `idx_rc_list_entry_list_type` (`list_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='统一名单表';

CREATE TABLE IF NOT EXISTS `rc_action_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `request_id` VARCHAR(64) NOT NULL COMMENT '请求号',
    `action_type` VARCHAR(64) NOT NULL COMMENT '动作类型',
    `action_payload` JSON DEFAULT NULL COMMENT '动作参数',
    `execute_status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '执行状态',
    `retry_count` INT NOT NULL DEFAULT 0 COMMENT '重试次数',
    `next_retry_time` DATETIME DEFAULT NULL COMMENT '下次重试时间',
    `result_msg` VARCHAR(512) DEFAULT NULL COMMENT '结果信息',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_rc_action_task_request_id` (`request_id`),
    KEY `idx_rc_action_task_action_type` (`action_type`),
    KEY `idx_rc_action_task_execute_status` (`execute_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='动作执行任务表';

CREATE TABLE IF NOT EXISTS `rc_alert` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `alert_id` VARCHAR(64) NOT NULL COMMENT '告警号',
    `request_id` VARCHAR(64) NOT NULL COMMENT '请求号',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `scene_code` VARCHAR(64) NOT NULL COMMENT '场景编码',
    `alert_type` VARCHAR(64) NOT NULL COMMENT '告警类型',
    `alert_level` VARCHAR(32) NOT NULL COMMENT '告警等级',
    `subject_id` VARCHAR(64) DEFAULT NULL COMMENT '主体ID',
    `final_decision` VARCHAR(32) NOT NULL COMMENT '决策结果',
    `alert_status` VARCHAR(32) NOT NULL COMMENT '告警状态',
    `title` VARCHAR(256) DEFAULT NULL COMMENT '标题',
    `content` VARCHAR(1024) DEFAULT NULL COMMENT '内容',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_alert_alert_id` (`alert_id`),
    UNIQUE KEY `uk_rc_alert_request_id` (`request_id`),
    KEY `idx_rc_alert_query` (`tenant_id`, `scene_code`, `alert_level`, `alert_status`, `create_time`),
    KEY `idx_rc_alert_subject_id` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='告警主表';

CREATE TABLE IF NOT EXISTS `rc_case` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `case_id` VARCHAR(64) NOT NULL COMMENT '案件号',
    `request_id` VARCHAR(64) NOT NULL COMMENT '请求号',
    `alert_id` VARCHAR(64) DEFAULT NULL COMMENT '关联告警',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `case_type` VARCHAR(64) NOT NULL COMMENT '案件类型',
    `case_status` VARCHAR(32) NOT NULL COMMENT '案件状态',
    `priority` VARCHAR(32) NOT NULL COMMENT '优先级',
    `assignee` VARCHAR(64) DEFAULT NULL COMMENT '当前处理人',
    `sla_deadline` DATETIME DEFAULT NULL COMMENT 'SLA截止时间',
    `review_result` VARCHAR(32) DEFAULT NULL COMMENT '审核结果',
    `review_comment` VARCHAR(1024) DEFAULT NULL COMMENT '审核意见',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_case_case_id` (`case_id`),
    UNIQUE KEY `uk_rc_case_request_id` (`request_id`),
    KEY `idx_rc_case_query` (`tenant_id`, `case_status`, `assignee`, `create_time`),
    KEY `idx_rc_case_alert_id` (`alert_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='人工审核案件表';

CREATE TABLE IF NOT EXISTS `rc_case_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `case_id` VARCHAR(64) NOT NULL COMMENT '案件号',
    `action` VARCHAR(64) NOT NULL COMMENT '操作动作',
    `operator_id` VARCHAR(64) DEFAULT NULL COMMENT '操作人',
    `from_status` VARCHAR(32) DEFAULT NULL COMMENT '原状态',
    `to_status` VARCHAR(32) DEFAULT NULL COMMENT '目标状态',
    `comment` VARCHAR(1024) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_rc_case_log_case_id` (`case_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='案件流转日志';

CREATE TABLE IF NOT EXISTS `rc_feedback_label` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `feedback_id` VARCHAR(64) NOT NULL COMMENT '反馈号',
    `request_id` VARCHAR(64) NOT NULL COMMENT '请求号',
    `case_id` VARCHAR(64) DEFAULT NULL COMMENT '案件号',
    `label_type` VARCHAR(32) NOT NULL COMMENT '标签类型',
    `label_value` VARCHAR(32) NOT NULL COMMENT '标签值',
    `source` VARCHAR(64) NOT NULL COMMENT '来源',
    `feedback_time` DATETIME NOT NULL COMMENT '反馈时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_feedback_label_feedback_id` (`feedback_id`),
    KEY `idx_rc_feedback_label_request_id` (`request_id`),
    KEY `idx_rc_feedback_label_case_id` (`case_id`),
    KEY `idx_rc_feedback_label_query` (`label_type`, `source`, `feedback_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='反馈回流表';

CREATE TABLE IF NOT EXISTS `aml_customer_rating` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `customer_id` VARCHAR(64) NOT NULL COMMENT '客户ID',
    `rating_level` VARCHAR(32) NOT NULL COMMENT '评级等级',
    `rating_score` DECIMAL(10,4) NOT NULL COMMENT '评级分',
    `rating_method` VARCHAR(64) DEFAULT NULL COMMENT '评级方法',
    `factors_json` JSON DEFAULT NULL COMMENT '评级因子',
    `valid_from` DATETIME DEFAULT NULL COMMENT '生效开始',
    `valid_to` DATETIME DEFAULT NULL COMMENT '生效结束',
    `status` VARCHAR(32) NOT NULL DEFAULT 'VALID' COMMENT '状态',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_aml_customer_rating_tenant_id` (`tenant_id`),
    KEY `idx_aml_customer_rating_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AML客户风险评级';

CREATE TABLE IF NOT EXISTS `aml_large_transaction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `report_id` VARCHAR(64) NOT NULL COMMENT '报告号',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `customer_id` VARCHAR(64) NOT NULL COMMENT '客户ID',
    `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '交易ID',
    `capital_flow_id` VARCHAR(64) DEFAULT NULL COMMENT '资金流水ID',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '金额',
    `currency` VARCHAR(16) DEFAULT NULL COMMENT '币种',
    `transaction_type` VARCHAR(64) DEFAULT NULL COMMENT '交易类型',
    `branch_id` VARCHAR(64) DEFAULT NULL COMMENT '营业部',
    `report_status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '报送状态',
    `report_time` DATETIME DEFAULT NULL COMMENT '报送时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_aml_large_transaction_report_id` (`report_id`),
    KEY `idx_aml_large_transaction_tenant_id` (`tenant_id`),
    KEY `idx_aml_large_transaction_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AML大额交易记录';

CREATE TABLE IF NOT EXISTS `aml_suspicious_transaction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `report_id` VARCHAR(64) NOT NULL COMMENT '报告号',
    `tenant_id` VARCHAR(64) NOT NULL COMMENT '租户编码',
    `customer_id` VARCHAR(64) NOT NULL COMMENT '客户ID',
    `suspicious_type` VARCHAR(64) DEFAULT NULL COMMENT '可疑类型',
    `suspicious_level` VARCHAR(32) DEFAULT NULL COMMENT '可疑等级',
    `suspicious_indicators` JSON DEFAULT NULL COMMENT '可疑指标',
    `total_amount` DECIMAL(18,2) DEFAULT NULL COMMENT '总金额',
    `branch_id` VARCHAR(64) DEFAULT NULL COMMENT '营业部',
    `investigate_status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '调查状态',
    `report_status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '报送状态',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_aml_suspicious_transaction_report_id` (`report_id`),
    KEY `idx_aml_suspicious_transaction_tenant_id` (`tenant_id`),
    KEY `idx_aml_suspicious_transaction_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AML可疑交易记录';

CREATE TABLE IF NOT EXISTS `rc_idempotency_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `idem_key` VARCHAR(128) NOT NULL COMMENT '幂等键',
    `request_id` VARCHAR(64) DEFAULT NULL COMMENT '请求号',
    `status` VARCHAR(32) NOT NULL COMMENT '状态',
    `expire_time` DATETIME DEFAULT NULL COMMENT '失效时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_idempotency_record_idem_key` (`idem_key`),
    KEY `idx_rc_idempotency_record_request_id` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='幂等记录表';

CREATE TABLE IF NOT EXISTS `rc_outbox_event` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `event_id` VARCHAR(64) NOT NULL COMMENT '事件号',
    `aggregate_type` VARCHAR(64) DEFAULT NULL COMMENT '聚合类型',
    `aggregate_id` VARCHAR(64) DEFAULT NULL COMMENT '聚合ID',
    `event_type` VARCHAR(64) NOT NULL COMMENT '事件类型',
    `payload` JSON DEFAULT NULL COMMENT '事件内容',
    `publish_status` VARCHAR(32) NOT NULL DEFAULT 'NEW' COMMENT '发布状态',
    `retry_count` INT NOT NULL DEFAULT 0 COMMENT '重试次数',
    `next_retry_time` DATETIME DEFAULT NULL COMMENT '下次重试时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rc_outbox_event_event_id` (`event_id`),
    KEY `idx_rc_outbox_event_event_type` (`event_type`),
    KEY `idx_rc_outbox_event_publish_status` (`publish_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='事务外发事件表';

CREATE TABLE IF NOT EXISTS `rc_audit_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `trace_id` VARCHAR(64) DEFAULT NULL COMMENT '链路ID',
    `request_id` VARCHAR(64) DEFAULT NULL COMMENT '请求号',
    `operator_type` VARCHAR(32) DEFAULT NULL COMMENT '操作人类型',
    `operator_id` VARCHAR(64) DEFAULT NULL COMMENT '操作人',
    `biz_type` VARCHAR(64) DEFAULT NULL COMMENT '业务类型',
    `action` VARCHAR(64) DEFAULT NULL COMMENT '操作动作',
    `before_json` JSON DEFAULT NULL COMMENT '变更前',
    `after_json` JSON DEFAULT NULL COMMENT '变更后',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_rc_audit_log_trace_id` (`trace_id`),
    KEY `idx_rc_audit_log_request_id` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='审计日志表';

INSERT INTO `rc_tenant` (`tenant_id`, `tenant_name`, `status`, `contact_name`, `contact_phone`, `create_time`, `update_time`)
VALUES
    ('tenant-a', '租户A-支付风控联调', 1, 'Alice', '13800000001', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-b', '租户B-运营审核联调', 1, 'Bob', '13800000002', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-dev', '开发默认租户', 1, 'DevOps', '13800000003', '2026-04-23 09:00:00', '2026-04-23 09:00:00')
ON DUPLICATE KEY UPDATE
    `tenant_name` = VALUES(`tenant_name`),
    `status` = VALUES(`status`),
    `contact_name` = VALUES(`contact_name`),
    `contact_phone` = VALUES(`contact_phone`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_partner_app` (`tenant_id`, `partner_code`, `app_id`, `app_secret`, `sign_type`, `ip_whitelist`, `status`, `create_time`, `update_time`)
VALUES
    ('tenant-a', 'partner-a', 'app-partner-a', 'dev-secret-partner-a', 'HMAC_SHA256', '127.0.0.1,10.0.0.0/24', 1, '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-b', 'partner-b', 'app-partner-b', 'dev-secret-partner-b', 'HMAC_SHA256', '127.0.0.1,10.1.0.0/24', 1, '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-dev', 'partner-dev', 'app-partner-dev', 'dev-secret-partner-dev', 'HMAC_SHA256', '127.0.0.1', 1, '2026-04-23 09:00:00', '2026-04-23 09:00:00')
ON DUPLICATE KEY UPDATE
    `tenant_id` = VALUES(`tenant_id`),
    `app_id` = VALUES(`app_id`),
    `app_secret` = VALUES(`app_secret`),
    `sign_type` = VALUES(`sign_type`),
    `ip_whitelist` = VALUES(`ip_whitelist`),
    `status` = VALUES(`status`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_policy_set` (`tenant_id`, `scene_code`, `policy_set_code`, `policy_set_name`, `status`, `current_version`, `description`, `create_time`, `update_time`)
VALUES
    ('tenant-a', 'PAYMENT_PRE', 'PS_PAYMENT_PRE_DEFAULT', '支付前置默认策略集', 1, '20260423-01', '支付前置实时决策策略集', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'WITHDRAWAL', 'PS_WITHDRAWAL_DEFAULT', '提现默认策略集', 1, '20260423-01', '提现风险识别策略集', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-dev', 'LOGIN_REGISTER', 'PS_LOGIN_REGISTER_DEFAULT', '登录注册默认策略集', 1, '20260423-01', '登录注册设备与账户风险识别', '2026-04-23 09:00:00', '2026-04-23 09:00:00')
ON DUPLICATE KEY UPDATE
    `tenant_id` = VALUES(`tenant_id`),
    `scene_code` = VALUES(`scene_code`),
    `policy_set_name` = VALUES(`policy_set_name`),
    `status` = VALUES(`status`),
    `current_version` = VALUES(`current_version`),
    `description` = VALUES(`description`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_rule_def` (`tenant_id`, `rule_code`, `rule_name`, `rule_type`, `scene_code`, `status`, `owner`, `description`, `create_time`, `update_time`)
VALUES
    ('tenant-a', 'BLACKLIST_HIT', '黑名单命中', 'BLACKLIST', 'PAYMENT_PRE', 1, 'risk-team', '命中黑名单直接阻断', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'LARGE_AMOUNT_BLOCK', '超大额交易', 'AMOUNT', 'PAYMENT_PRE', 1, 'risk-team', '单笔交易金额过大时阻断', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'NIGHT_LARGE_REVIEW', '夜间大额交易', 'TIME_AMOUNT', 'PAYMENT_PRE', 1, 'risk-team', '夜间大额交易需人工审核', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'MISSING_DEVICE', '缺少设备标识', 'DEVICE', 'PAYMENT_PRE', 1, 'risk-team', '缺少设备ID时增加风险分', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'RISK_IP', '风险IP命中', 'IP', 'PAYMENT_PRE', 1, 'risk-team', '高风险IP段直接阻断', '2026-04-23 09:00:00', '2026-04-23 09:00:00')
ON DUPLICATE KEY UPDATE
    `tenant_id` = VALUES(`tenant_id`),
    `rule_name` = VALUES(`rule_name`),
    `rule_type` = VALUES(`rule_type`),
    `scene_code` = VALUES(`scene_code`),
    `status` = VALUES(`status`),
    `owner` = VALUES(`owner`),
    `description` = VALUES(`description`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_rule_version` (`rule_code`, `version_no`, `expression`, `params_json`, `action_json`, `priority`, `effect_status`, `checksum`, `publisher`, `publish_time`, `create_time`)
VALUES
    ('BLACKLIST_HIT', '20260423-01', 'ext.blacklistHit == true', '{"source":"ext.blacklistHit"}', '{"action":"BLOCK","score":100,"postActions":["CREATE_ALERT","CREATE_CASE","FREEZE_ACCOUNT"]}', 1, 'ONLINE', 'chk-blacklist-20260423-01', 'system', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('LARGE_AMOUNT_BLOCK', '20260423-01', 'amount >= 100000', '{"threshold":100000}', '{"action":"BLOCK","score":60,"postActions":["CREATE_ALERT","CREATE_CASE","FREEZE_ACCOUNT"]}', 2, 'ONLINE', 'chk-amount-20260423-01', 'system', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('NIGHT_LARGE_REVIEW', '20260423-01', '(hour < 6 || hour >= 22) && amount >= 20000', '{"threshold":20000,"startHour":22,"endHour":6}', '{"action":"REVIEW","score":25,"postActions":["CREATE_ALERT","CREATE_CASE","REQUIRE_OTP"]}', 3, 'ONLINE', 'chk-night-20260423-01', 'system', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('MISSING_DEVICE', '20260423-01', 'deviceId is blank', '{"allowBlank":false}', '{"action":"REVIEW","score":15,"postActions":["CREATE_ALERT"]}', 4, 'ONLINE', 'chk-device-20260423-01', 'system', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('RISK_IP', '20260423-01', 'ip in risk_range or ext.riskIp == true', '{"ranges":["203.0.113.0/24","198.51.100.0/24"]}', '{"action":"BLOCK","score":30,"postActions":["CREATE_ALERT","CREATE_CASE"]}', 2, 'ONLINE', 'chk-ip-20260423-01', 'system', '2026-04-23 09:00:00', '2026-04-23 09:00:00')
ON DUPLICATE KEY UPDATE
    `expression` = VALUES(`expression`),
    `params_json` = VALUES(`params_json`),
    `action_json` = VALUES(`action_json`),
    `priority` = VALUES(`priority`),
    `effect_status` = VALUES(`effect_status`),
    `checksum` = VALUES(`checksum`),
    `publisher` = VALUES(`publisher`),
    `publish_time` = VALUES(`publish_time`);

INSERT INTO `rc_model_registry` (`tenant_id`, `model_code`, `model_name`, `model_type`, `service_type`, `endpoint`, `timeout_ms`, `status`, `current_version`, `create_time`, `update_time`)
VALUES
    ('tenant-a', 'INTERNAL_HEURISTIC', '内部启发式模型', 'HEURISTIC', 'LOCAL', 'java://heuristic-model', 150, 1, '1.0.0', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'XGB_FRAUD_V1', 'XGBoost欺诈模型', 'XGBOOST', 'PYTHON', 'http://python-model:8000/score', 200, 1, '1.2.0', '2026-04-23 09:00:00', '2026-04-23 09:00:00')
ON DUPLICATE KEY UPDATE
    `tenant_id` = VALUES(`tenant_id`),
    `model_name` = VALUES(`model_name`),
    `model_type` = VALUES(`model_type`),
    `service_type` = VALUES(`service_type`),
    `endpoint` = VALUES(`endpoint`),
    `timeout_ms` = VALUES(`timeout_ms`),
    `status` = VALUES(`status`),
    `current_version` = VALUES(`current_version`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_model_version` (`model_code`, `version_no`, `feature_schema`, `threshold_json`, `route_weight`, `effect_status`, `publisher`, `publish_time`, `create_time`)
VALUES
    ('INTERNAL_HEURISTIC', '1.0.0', '{"features":["amount","isNight","hasDevice","riskyIp","amountBucket"]}', '{"review":0.60,"reject":0.85}', 100, 'ONLINE', 'system', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('XGB_FRAUD_V1', '1.2.0', '{"features":["merchantId","channelCode","deviceId","ip","amount"]}', '{"review":0.70,"reject":0.90}', 100, 'ONLINE', 'system', '2026-04-23 09:00:00', '2026-04-23 09:00:00')
ON DUPLICATE KEY UPDATE
    `feature_schema` = VALUES(`feature_schema`),
    `threshold_json` = VALUES(`threshold_json`),
    `route_weight` = VALUES(`route_weight`),
    `effect_status` = VALUES(`effect_status`),
    `publisher` = VALUES(`publisher`),
    `publish_time` = VALUES(`publish_time`);

INSERT INTO `rc_list_entry` (`tenant_id`, `list_type`, `subject_type`, `subject_value`, `source`, `start_time`, `end_time`, `status`, `reason`, `create_time`, `update_time`)
VALUES
    ('tenant-a', 'BLACK', 'USER', 'user-black-001', 'MANUAL_IMPORT', '2026-01-01 00:00:00', '2036-01-01 00:00:00', 1, '历史确认欺诈用户', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'BLACK', 'IP', '198.51.100.77', 'RISK_INTEL', '2026-01-01 00:00:00', '2036-01-01 00:00:00', 1, '情报系统高危IP', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'WHITE', 'USER', 'vip-user-001', 'OPS', '2026-01-01 00:00:00', '2036-01-01 00:00:00', 1, '高价值白名单客户', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-a', 'GREY', 'DEVICE', 'device-grey-001', 'RULE_ENGINE', '2026-01-01 00:00:00', '2036-01-01 00:00:00', 1, '设备风险待观察', '2026-04-23 09:00:00', '2026-04-23 09:00:00')
ON DUPLICATE KEY UPDATE
    `source` = VALUES(`source`),
    `start_time` = VALUES(`start_time`),
    `end_time` = VALUES(`end_time`),
    `status` = VALUES(`status`),
    `reason` = VALUES(`reason`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `aml_customer_rating` (`tenant_id`, `customer_id`, `rating_level`, `rating_score`, `rating_method`, `factors_json`, `valid_from`, `valid_to`, `status`, `create_time`, `update_time`)
VALUES
    ('tenant-a', 'cust-aml-001', 'HIGH', 88.5000, 'RULE_AND_MODEL', '{"pep":true,"crossBorder":true,"cashIntensity":"HIGH"}', '2026-04-01 00:00:00', '2027-04-01 00:00:00', 'VALID', '2026-04-23 09:00:00', '2026-04-23 09:00:00'),
    ('tenant-b', 'cust-aml-002', 'MEDIUM', 61.3000, 'RULE_AND_MODEL', '{"pep":false,"crossBorder":false,"cashIntensity":"MEDIUM"}', '2026-04-01 00:00:00', '2027-04-01 00:00:00', 'VALID', '2026-04-23 09:00:00', '2026-04-23 09:00:00');

INSERT INTO `aml_large_transaction` (`report_id`, `tenant_id`, `customer_id`, `transaction_id`, `capital_flow_id`, `amount`, `currency`, `transaction_type`, `branch_id`, `report_status`, `report_time`, `create_time`, `update_time`)
VALUES
    ('LTR202604230001', 'tenant-a', 'cust-aml-001', 'txn-lt-001', 'flow-lt-001', 680000.00, 'CNY', 'BANK_TRANSFER', 'branch-sh-001', 'PENDING', NULL, '2026-04-23 09:10:00', '2026-04-23 09:10:00'),
    ('LTR202604230002', 'tenant-b', 'cust-aml-002', 'txn-lt-002', 'flow-lt-002', 520000.00, 'CNY', 'SECURITIES_REDEMPTION', 'branch-bj-001', 'REPORTED', '2026-04-23 10:10:00', '2026-04-23 09:20:00', '2026-04-23 10:10:00')
ON DUPLICATE KEY UPDATE
    `tenant_id` = VALUES(`tenant_id`),
    `customer_id` = VALUES(`customer_id`),
    `transaction_id` = VALUES(`transaction_id`),
    `capital_flow_id` = VALUES(`capital_flow_id`),
    `amount` = VALUES(`amount`),
    `currency` = VALUES(`currency`),
    `transaction_type` = VALUES(`transaction_type`),
    `branch_id` = VALUES(`branch_id`),
    `report_status` = VALUES(`report_status`),
    `report_time` = VALUES(`report_time`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `aml_suspicious_transaction` (`report_id`, `tenant_id`, `customer_id`, `suspicious_type`, `suspicious_level`, `suspicious_indicators`, `total_amount`, `branch_id`, `investigate_status`, `report_status`, `create_time`, `update_time`)
VALUES
    ('STR202604230001', 'tenant-a', 'cust-aml-001', 'SMURFING', 'HIGH', '{"multiAccounts":true,"frequentCashIn":true}', 980000.00, 'branch-sh-001', 'PENDING', 'PENDING', '2026-04-23 09:15:00', '2026-04-23 09:15:00'),
    ('STR202604230002', 'tenant-b', 'cust-aml-002', 'ABNORMAL_SECURITIES_FLOW', 'MEDIUM', '{"rapidTurnover":true,"sameBeneficiary":true}', 350000.00, 'branch-bj-001', 'COMPLETED', 'REPORTED', '2026-04-23 09:30:00', '2026-04-23 10:30:00')
ON DUPLICATE KEY UPDATE
    `tenant_id` = VALUES(`tenant_id`),
    `customer_id` = VALUES(`customer_id`),
    `suspicious_type` = VALUES(`suspicious_type`),
    `suspicious_level` = VALUES(`suspicious_level`),
    `suspicious_indicators` = VALUES(`suspicious_indicators`),
    `total_amount` = VALUES(`total_amount`),
    `branch_id` = VALUES(`branch_id`),
    `investigate_status` = VALUES(`investigate_status`),
    `report_status` = VALUES(`report_status`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_decision_request` (`request_id`, `tenant_id`, `partner_code`, `partner_request_id`, `scene_code`, `product_code`, `event_type`, `subject_type`, `subject_id`, `account_id`, `order_id`, `transaction_id`, `amount`, `currency`, `ip`, `device_id`, `occur_time`, `request_status`, `raw_payload`, `create_time`, `update_time`)
VALUES
    (
        'RCDEV202604230001',
        'tenant-a',
        'partner-a',
        'partner-req-dev-001',
        'PAYMENT_PRE',
        'AGG_PAY',
        'PAYMENT',
        'USER',
        'user-dev-001',
        'acc-dev-001',
        'order-dev-001',
        'txn-dev-001',
        128888.50,
        'CNY',
        '198.51.100.77',
        '',
        '2026-04-23 23:45:00',
        'PROCESSED',
        '{"tenantId":"tenant-a","partnerCode":"partner-a","partnerRequestId":"partner-req-dev-001","sceneCode":"PAYMENT_PRE","productCode":"AGG_PAY","eventType":"PAYMENT","subjectType":"USER","subjectId":"user-dev-001","accountId":"acc-dev-001","orderId":"order-dev-001","transactionId":"txn-dev-001","amount":128888.50,"currency":"CNY","ip":"198.51.100.77","deviceId":"","occurTime":"2026-04-23T23:45:00+08:00","ext":{"riskIp":true,"merchantId":"M10001","channelCode":"APP"}}',
        '2026-04-23 23:45:01',
        '2026-04-23 23:45:01'
    )
ON DUPLICATE KEY UPDATE
    `tenant_id` = VALUES(`tenant_id`),
    `partner_code` = VALUES(`partner_code`),
    `partner_request_id` = VALUES(`partner_request_id`),
    `scene_code` = VALUES(`scene_code`),
    `product_code` = VALUES(`product_code`),
    `event_type` = VALUES(`event_type`),
    `subject_type` = VALUES(`subject_type`),
    `subject_id` = VALUES(`subject_id`),
    `account_id` = VALUES(`account_id`),
    `order_id` = VALUES(`order_id`),
    `transaction_id` = VALUES(`transaction_id`),
    `amount` = VALUES(`amount`),
    `currency` = VALUES(`currency`),
    `ip` = VALUES(`ip`),
    `device_id` = VALUES(`device_id`),
    `occur_time` = VALUES(`occur_time`),
    `request_status` = VALUES(`request_status`),
    `raw_payload` = VALUES(`raw_payload`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_decision_result` (`request_id`, `trace_id`, `decision_id`, `tenant_id`, `scene_code`, `policy_set_code`, `policy_version`, `final_decision`, `risk_level`, `total_score`, `hit_rule_count`, `hit_model_count`, `suggestion_actions`, `reason_summary`, `cost_ms`, `create_time`, `update_time`)
VALUES
    (
        'RCDEV202604230001',
        'trace-dev-0001',
        'DECDEV202604230001',
        'tenant-a',
        'PAYMENT_PRE',
        'PS_PAYMENT_PRE_DEFAULT',
        'PAYMENT_PRE-20260423-01',
        'BLOCK',
        'CRITICAL',
        100.0000,
        3,
        1,
        '["CREATE_ALERT","CREATE_CASE","FREEZE_ACCOUNT"]',
        'Blocking rules triggered',
        18,
        '2026-04-23 23:45:01',
        '2026-04-23 23:45:01'
    )
ON DUPLICATE KEY UPDATE
    `trace_id` = VALUES(`trace_id`),
    `decision_id` = VALUES(`decision_id`),
    `tenant_id` = VALUES(`tenant_id`),
    `scene_code` = VALUES(`scene_code`),
    `policy_set_code` = VALUES(`policy_set_code`),
    `policy_version` = VALUES(`policy_version`),
    `final_decision` = VALUES(`final_decision`),
    `risk_level` = VALUES(`risk_level`),
    `total_score` = VALUES(`total_score`),
    `hit_rule_count` = VALUES(`hit_rule_count`),
    `hit_model_count` = VALUES(`hit_model_count`),
    `suggestion_actions` = VALUES(`suggestion_actions`),
    `reason_summary` = VALUES(`reason_summary`),
    `cost_ms` = VALUES(`cost_ms`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_feature_snapshot` (`request_id`, `feature_version`, `subject_id`, `feature_json`, `hash_value`, `create_time`)
SELECT
    'RCDEV202604230001',
    'online-v1',
    'user-dev-001',
    '{"amount":128888.50,"isNight":true,"hasDevice":false,"riskyIp":true,"amountBucket":"LARGE","sceneCode":"PAYMENT_PRE"}',
    'hash-dev-0001',
    '2026-04-23 23:45:01'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_feature_snapshot`
    WHERE `request_id` = 'RCDEV202604230001'
      AND `feature_version` = 'online-v1'
);

INSERT INTO `rc_rule_hit_detail` (`request_id`, `rule_code`, `rule_version`, `rule_name`, `hit_flag`, `hit_score`, `priority`, `action_code`, `hit_detail`, `create_time`)
SELECT 'RCDEV202604230001', 'LARGE_AMOUNT_BLOCK', '20260423-01', '超大额交易', 1, 60.0000, 2, 'BLOCK', '{"amount":128888.50}', '2026-04-23 23:45:01'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_rule_hit_detail`
    WHERE `request_id` = 'RCDEV202604230001' AND `rule_code` = 'LARGE_AMOUNT_BLOCK'
)
UNION ALL
SELECT 'RCDEV202604230001', 'MISSING_DEVICE', '20260423-01', '缺少设备标识', 1, 15.0000, 4, 'REVIEW', '{"deviceId":""}', '2026-04-23 23:45:01'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_rule_hit_detail`
    WHERE `request_id` = 'RCDEV202604230001' AND `rule_code` = 'MISSING_DEVICE'
)
UNION ALL
SELECT 'RCDEV202604230001', 'RISK_IP', '20260423-01', '风险IP命中', 1, 30.0000, 2, 'BLOCK', '{"ip":"198.51.100.77"}', '2026-04-23 23:45:01'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_rule_hit_detail`
    WHERE `request_id` = 'RCDEV202604230001' AND `rule_code` = 'RISK_IP'
);

INSERT INTO `rc_model_result` (`request_id`, `model_code`, `model_version`, `score`, `probability`, `decision_suggestion`, `explanation_json`, `latency_ms`, `status`, `create_time`)
SELECT
    'RCDEV202604230001',
    'INTERNAL_HEURISTIC',
    '1.0.0',
    99.0000,
    0.9900,
    'REJECT',
    '{"amountWeight":0.45,"nightBoost":0.15,"devicePenalty":0.10,"ipPenalty":0.20}',
    6,
    'SUCCESS',
    '2026-04-23 23:45:01'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_model_result`
    WHERE `request_id` = 'RCDEV202604230001'
      AND `model_code` = 'INTERNAL_HEURISTIC'
      AND `model_version` = '1.0.0'
);

INSERT INTO `rc_alert` (`alert_id`, `request_id`, `tenant_id`, `scene_code`, `alert_type`, `alert_level`, `subject_id`, `final_decision`, `alert_status`, `title`, `content`, `create_time`, `update_time`)
VALUES
    (
        'ALTDEV202604230001',
        'RCDEV202604230001',
        'tenant-a',
        'PAYMENT_PRE',
        'RISK_DECISION',
        'CRITICAL',
        'user-dev-001',
        'BLOCK',
        'HANDLED',
        'PAYMENT_PRE BLOCK CRITICAL alert',
        'Blocking rules triggered',
        '2026-04-23 23:45:02',
        '2026-04-24 00:10:00'
    )
ON DUPLICATE KEY UPDATE
    `tenant_id` = VALUES(`tenant_id`),
    `scene_code` = VALUES(`scene_code`),
    `alert_type` = VALUES(`alert_type`),
    `alert_level` = VALUES(`alert_level`),
    `subject_id` = VALUES(`subject_id`),
    `final_decision` = VALUES(`final_decision`),
    `alert_status` = VALUES(`alert_status`),
    `title` = VALUES(`title`),
    `content` = VALUES(`content`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_case` (`case_id`, `request_id`, `alert_id`, `tenant_id`, `case_type`, `case_status`, `priority`, `assignee`, `sla_deadline`, `review_result`, `review_comment`, `create_time`, `update_time`)
VALUES
    (
        'CASDEV202604230001',
        'RCDEV202604230001',
        'ALTDEV202604230001',
        'tenant-a',
        'MANUAL_REVIEW',
        'REVIEWED',
        'P1',
        'reviewer-1',
        '2026-04-24 03:45:00',
        'CONFIRMED_FRAUD',
        'confirmed by analyst',
        '2026-04-23 23:45:02',
        '2026-04-24 00:10:00'
    )
ON DUPLICATE KEY UPDATE
    `alert_id` = VALUES(`alert_id`),
    `tenant_id` = VALUES(`tenant_id`),
    `case_type` = VALUES(`case_type`),
    `case_status` = VALUES(`case_status`),
    `priority` = VALUES(`priority`),
    `assignee` = VALUES(`assignee`),
    `sla_deadline` = VALUES(`sla_deadline`),
    `review_result` = VALUES(`review_result`),
    `review_comment` = VALUES(`review_comment`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_case_log` (`case_id`, `action`, `operator_id`, `from_status`, `to_status`, `comment`, `create_time`)
SELECT 'CASDEV202604230001', 'CREATE_AUTO', 'system', NULL, 'NEW', 'auto create case by decision', '2026-04-23 23:45:02'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_case_log`
    WHERE `case_id` = 'CASDEV202604230001'
      AND `action` = 'CREATE_AUTO'
      AND `to_status` = 'NEW'
)
UNION ALL
SELECT 'CASDEV202604230001', 'ASSIGN', 'manager-1', 'NEW', 'ASSIGNED', 'assign for manual review', '2026-04-23 23:50:00'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_case_log`
    WHERE `case_id` = 'CASDEV202604230001'
      AND `action` = 'ASSIGN'
      AND `to_status` = 'ASSIGNED'
)
UNION ALL
SELECT 'CASDEV202604230001', 'REVIEW', 'reviewer-1', 'ASSIGNED', 'REVIEWED', 'confirmed by analyst', '2026-04-24 00:10:00'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_case_log`
    WHERE `case_id` = 'CASDEV202604230001'
      AND `action` = 'REVIEW'
      AND `to_status` = 'REVIEWED'
);

INSERT INTO `rc_feedback_label` (`feedback_id`, `request_id`, `case_id`, `label_type`, `label_value`, `source`, `feedback_time`, `create_time`)
VALUES
    ('FBKDEV202604230001', 'RCDEV202604230001', 'CASDEV202604230001', 'FRAUD', 'POSITIVE', 'CASE_REVIEW', '2026-04-24 00:10:00', '2026-04-24 00:10:00'),
    ('FBKDEV202604230002', 'RCDEV202604230001', 'CASDEV202604230001', 'FRAUD', 'CONFIRMED', 'PARTNER_CALLBACK', '2026-04-24 00:20:00', '2026-04-24 00:20:00')
ON DUPLICATE KEY UPDATE
    `request_id` = VALUES(`request_id`),
    `case_id` = VALUES(`case_id`),
    `label_type` = VALUES(`label_type`),
    `label_value` = VALUES(`label_value`),
    `source` = VALUES(`source`),
    `feedback_time` = VALUES(`feedback_time`);

INSERT INTO `rc_action_task` (`request_id`, `action_type`, `action_payload`, `execute_status`, `retry_count`, `next_retry_time`, `result_msg`, `create_time`, `update_time`)
SELECT
    'RCDEV202604230001',
    'FREEZE_ACCOUNT',
    '{"subjectId":"user-dev-001","accountId":"acc-dev-001"}',
    'SUCCESS',
    0,
    NULL,
    'freeze account dispatched in dev',
    '2026-04-23 23:45:03',
    '2026-04-23 23:45:05'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_action_task`
    WHERE `request_id` = 'RCDEV202604230001'
      AND `action_type` = 'FREEZE_ACCOUNT'
);

INSERT INTO `rc_idempotency_record` (`idem_key`, `request_id`, `status`, `expire_time`, `create_time`, `update_time`)
VALUES
    ('tenant-a|partner-a|PAYMENT_PRE|partner-req-dev-001', 'RCDEV202604230001', 'SUCCESS', '2026-04-24 23:45:00', '2026-04-23 23:45:01', '2026-04-23 23:45:01')
ON DUPLICATE KEY UPDATE
    `request_id` = VALUES(`request_id`),
    `status` = VALUES(`status`),
    `expire_time` = VALUES(`expire_time`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_outbox_event` (`event_id`, `aggregate_type`, `aggregate_id`, `event_type`, `payload`, `publish_status`, `retry_count`, `next_retry_time`, `create_time`, `update_time`)
VALUES
    (
        'EVTDEV202604230001',
        'DECISION',
        'DECDEV202604230001',
        'RISK_DECISION_CREATED',
        '{"requestId":"RCDEV202604230001","decision":"BLOCK","alertId":"ALTDEV202604230001","caseId":"CASDEV202604230001"}',
        'NEW',
        0,
        NULL,
        '2026-04-23 23:45:02',
        '2026-04-23 23:45:02'
    )
ON DUPLICATE KEY UPDATE
    `aggregate_type` = VALUES(`aggregate_type`),
    `aggregate_id` = VALUES(`aggregate_id`),
    `event_type` = VALUES(`event_type`),
    `payload` = VALUES(`payload`),
    `publish_status` = VALUES(`publish_status`),
    `retry_count` = VALUES(`retry_count`),
    `next_retry_time` = VALUES(`next_retry_time`),
    `update_time` = VALUES(`update_time`);

INSERT INTO `rc_audit_log` (`trace_id`, `request_id`, `operator_type`, `operator_id`, `biz_type`, `action`, `before_json`, `after_json`, `create_time`)
SELECT
    'trace-dev-0001',
    'RCDEV202604230001',
    'SYSTEM',
    'system',
    'RISK_DECISION',
    'CREATE_DECISION',
    NULL,
    '{"decision":"BLOCK","riskLevel":"CRITICAL","caseId":"CASDEV202604230001"}',
    '2026-04-23 23:45:02'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rc_audit_log`
    WHERE `trace_id` = 'trace-dev-0001'
      AND `request_id` = 'RCDEV202604230001'
      AND `action` = 'CREATE_DECISION'
);

SET FOREIGN_KEY_CHECKS = 1;

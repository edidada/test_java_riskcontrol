CREATE TABLE IF NOT EXISTS rc_decision_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    partner_code VARCHAR(64) NOT NULL,
    partner_request_id VARCHAR(128) NOT NULL,
    scene_code VARCHAR(64) NOT NULL,
    product_code VARCHAR(64),
    event_type VARCHAR(64),
    subject_type VARCHAR(32),
    subject_id VARCHAR(64),
    account_id VARCHAR(64),
    order_id VARCHAR(64),
    transaction_id VARCHAR(64),
    amount DECIMAL(18, 2),
    currency VARCHAR(16),
    ip VARCHAR(64),
    device_id VARCHAR(128),
    occur_time DATETIME,
    request_status VARCHAR(32) NOT NULL,
    raw_payload TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_rc_decision_request_request_id
    ON rc_decision_request (request_id);

CREATE UNIQUE INDEX IF NOT EXISTS uk_rc_decision_request_partner
    ON rc_decision_request (tenant_id, partner_code, scene_code, partner_request_id);

CREATE INDEX IF NOT EXISTS idx_rc_decision_request_subject
    ON rc_decision_request (subject_id);

CREATE TABLE IF NOT EXISTS rc_decision_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(64) NOT NULL,
    trace_id VARCHAR(64) NOT NULL,
    decision_id VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    scene_code VARCHAR(64) NOT NULL,
    policy_version VARCHAR(64) NOT NULL,
    final_decision VARCHAR(32) NOT NULL,
    risk_level VARCHAR(32) NOT NULL,
    total_score DECIMAL(10, 4) NOT NULL,
    hit_rule_count INT NOT NULL,
    hit_model_count INT NOT NULL,
    suggestion_actions TEXT,
    reason_summary VARCHAR(512),
    cost_ms INT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_rc_decision_result_request_id
    ON rc_decision_result (request_id);

CREATE TABLE IF NOT EXISTS rc_feature_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(64) NOT NULL,
    feature_version VARCHAR(32) NOT NULL,
    subject_id VARCHAR(64),
    feature_json TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_rc_feature_snapshot_request_id
    ON rc_feature_snapshot (request_id);

CREATE TABLE IF NOT EXISTS rc_rule_hit_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(64) NOT NULL,
    rule_code VARCHAR(64) NOT NULL,
    rule_name VARCHAR(128) NOT NULL,
    hit_flag TINYINT NOT NULL,
    hit_score DECIMAL(10, 4) NOT NULL,
    priority INT NOT NULL,
    action_code VARCHAR(64) NOT NULL,
    hit_detail TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_rc_rule_hit_detail_request_id
    ON rc_rule_hit_detail (request_id);

CREATE TABLE IF NOT EXISTS rc_model_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(64) NOT NULL,
    model_code VARCHAR(64) NOT NULL,
    model_version VARCHAR(32) NOT NULL,
    score DECIMAL(10, 4) NOT NULL,
    probability DECIMAL(10, 4) NOT NULL,
    decision_suggestion VARCHAR(32) NOT NULL,
    explanation_json TEXT,
    latency_ms INT NOT NULL,
    status VARCHAR(32) NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_rc_model_result_request_id
    ON rc_model_result (request_id);

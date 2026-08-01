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

CREATE TABLE IF NOT EXISTS rc_list_entry (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id VARCHAR(64) NOT NULL,
    list_type VARCHAR(32) NOT NULL,
    subject_type VARCHAR(32) NOT NULL,
    subject_value VARCHAR(128) NOT NULL,
    source VARCHAR(64),
    start_time DATETIME,
    end_time DATETIME,
    status TINYINT NOT NULL DEFAULT 1,
    reason VARCHAR(512),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_rc_list_entry UNIQUE (tenant_id, list_type, subject_type, subject_value)
);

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

CREATE TABLE IF NOT EXISTS rc_alert (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    alert_id VARCHAR(64) NOT NULL,
    request_id VARCHAR(64) NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    scene_code VARCHAR(64) NOT NULL,
    alert_type VARCHAR(64) NOT NULL,
    alert_level VARCHAR(32) NOT NULL,
    subject_id VARCHAR(64),
    final_decision VARCHAR(32) NOT NULL,
    alert_status VARCHAR(32) NOT NULL,
    title VARCHAR(256),
    content VARCHAR(1024),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_rc_alert_alert_id
    ON rc_alert (alert_id);

CREATE UNIQUE INDEX IF NOT EXISTS uk_rc_alert_request_id
    ON rc_alert (request_id);

CREATE INDEX IF NOT EXISTS idx_rc_alert_query
    ON rc_alert (tenant_id, scene_code, alert_level, alert_status, create_time);

CREATE INDEX IF NOT EXISTS idx_rc_alert_subject_id
    ON rc_alert (subject_id);

CREATE TABLE IF NOT EXISTS rc_case (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    case_id VARCHAR(64) NOT NULL,
    request_id VARCHAR(64) NOT NULL,
    alert_id VARCHAR(64),
    tenant_id VARCHAR(64) NOT NULL,
    case_type VARCHAR(64) NOT NULL,
    case_status VARCHAR(32) NOT NULL,
    priority VARCHAR(32) NOT NULL,
    assignee VARCHAR(64),
    sla_deadline DATETIME,
    review_result VARCHAR(32),
    review_comment VARCHAR(1024),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_rc_case_case_id
    ON rc_case (case_id);

CREATE UNIQUE INDEX IF NOT EXISTS uk_rc_case_request_id
    ON rc_case (request_id);

CREATE INDEX IF NOT EXISTS idx_rc_case_query
    ON rc_case (tenant_id, case_status, assignee, create_time);

CREATE INDEX IF NOT EXISTS idx_rc_case_alert_id
    ON rc_case (alert_id);

CREATE TABLE IF NOT EXISTS rc_case_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    case_id VARCHAR(64) NOT NULL,
    action VARCHAR(64) NOT NULL,
    operator_id VARCHAR(64),
    from_status VARCHAR(32),
    to_status VARCHAR(32),
    comment VARCHAR(1024),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_rc_case_log_case_id
    ON rc_case_log (case_id, create_time);

CREATE TABLE IF NOT EXISTS rc_feedback_label (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    feedback_id VARCHAR(64) NOT NULL,
    request_id VARCHAR(64) NOT NULL,
    case_id VARCHAR(64),
    label_type VARCHAR(32) NOT NULL,
    label_value VARCHAR(32) NOT NULL,
    source VARCHAR(64) NOT NULL,
    feedback_time DATETIME NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_rc_feedback_label_feedback_id
    ON rc_feedback_label (feedback_id);

CREATE INDEX IF NOT EXISTS idx_rc_feedback_label_request_id
    ON rc_feedback_label (request_id);

CREATE INDEX IF NOT EXISTS idx_rc_feedback_label_case_id
    ON rc_feedback_label (case_id);

CREATE INDEX IF NOT EXISTS idx_rc_feedback_label_query
    ON rc_feedback_label (label_type, source, feedback_time);

CREATE TABLE IF NOT EXISTS rc_outbox_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id VARCHAR(64) NOT NULL,
    aggregate_type VARCHAR(64) NOT NULL,
    aggregate_id VARCHAR(64) NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    payload TEXT NOT NULL,
    publish_status VARCHAR(32) NOT NULL,
    retry_count INT NOT NULL DEFAULT 0,
    next_retry_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_rc_outbox_event_id UNIQUE (event_id)
);

CREATE INDEX IF NOT EXISTS idx_rc_outbox_event_status
    ON rc_outbox_event (publish_status, next_retry_time, create_time);

CREATE TABLE IF NOT EXISTS rc_audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trace_id VARCHAR(64),
    request_id VARCHAR(64),
    operator_type VARCHAR(32) NOT NULL,
    operator_id VARCHAR(64) NOT NULL,
    biz_type VARCHAR(64) NOT NULL,
    action VARCHAR(64) NOT NULL,
    before_json TEXT,
    after_json TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_rc_audit_log_request_id
    ON rc_audit_log (request_id, create_time);

CREATE TABLE IF NOT EXISTS rc_partner_app (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id VARCHAR(64) NOT NULL,
    partner_code VARCHAR(64) NOT NULL,
    app_id VARCHAR(64) NOT NULL,
    app_secret VARCHAR(256) NOT NULL,
    sign_type VARCHAR(32) NOT NULL,
    ip_whitelist TEXT,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_rc_partner_app_id UNIQUE (app_id)
);

CREATE TABLE IF NOT EXISTS rc_api_nonce (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    app_id VARCHAR(64) NOT NULL,
    nonce VARCHAR(128) NOT NULL,
    expire_time DATETIME NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_rc_api_nonce UNIQUE (app_id, nonce)
);

package com.riskcontrol.decision.service.impl;

import com.riskcontrol.common.util.IdUtils;
import com.riskcontrol.common.util.JsonUtils;
import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.decision.service.DecisionAuditService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JdbcDecisionAuditService implements DecisionAuditService {

    private final JdbcTemplate jdbcTemplate;

    public JdbcDecisionAuditService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void recordDecisionCreated(DecisionCommand command, DecisionOutcome outcome) {
        Map<String, Object> auditAfter = new LinkedHashMap<String, Object>();
        auditAfter.put("decisionId", outcome.getDecisionId());
        auditAfter.put("decision", outcome.getDecision());
        auditAfter.put("riskLevel", outcome.getRiskLevel().name());
        auditAfter.put("actions", outcome.getActions());
        jdbcTemplate.update("insert into rc_audit_log (trace_id, request_id, operator_type, operator_id, biz_type, action, after_json) values (?, ?, ?, ?, ?, ?, ?)",
                outcome.getTraceId(), outcome.getRequestId(), "SYSTEM", "risk-decision", "RISK_DECISION", "CREATE_DECISION", JsonUtils.toJson(auditAfter));

        Map<String, Object> event = new LinkedHashMap<String, Object>();
        event.put("eventId", IdUtils.generateId("EVT"));
        event.put("requestId", outcome.getRequestId());
        event.put("decisionId", outcome.getDecisionId());
        event.put("tenantId", outcome.getTenantId());
        event.put("decision", outcome.getDecision());
        event.put("actions", outcome.getActions());
        jdbcTemplate.update("insert into rc_outbox_event (event_id, aggregate_type, aggregate_id, event_type, payload, publish_status, retry_count) values (?, ?, ?, ?, ?, ?, ?)",
                event.get("eventId"), "DECISION", outcome.getDecisionId(), "RISK_DECISION_CREATED", JsonUtils.toJson(event), "NEW", 0);
    }
}

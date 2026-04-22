package com.riskcontrol.decision.repository;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.riskcontrol.common.enums.RiskLevel;
import com.riskcontrol.common.util.JsonUtils;
import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.model.ModelDecision;
import com.riskcontrol.decision.model.RuleHit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcDecisionRepository implements DecisionRepository {

    private static final String REQUEST_LOOKUP_SQL =
            "select request_id from rc_decision_request where tenant_id = ? and partner_code = ? and scene_code = ? and partner_request_id = ?";

    private static final String RESULT_SQL =
            "select request_id, trace_id, decision_id, tenant_id, scene_code, policy_version, final_decision, " +
                    "risk_level, total_score, hit_rule_count, hit_model_count, suggestion_actions, reason_summary, cost_ms " +
                    "from rc_decision_result where request_id = ?";

    private final JdbcTemplate jdbcTemplate;

    public JdbcDecisionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<DecisionOutcome> findByPartnerRequest(String tenantId, String partnerCode, String sceneCode, String partnerRequestId) {
        List<String> requestIds = jdbcTemplate.query(REQUEST_LOOKUP_SQL,
                (rs, rowNum) -> rs.getString("request_id"),
                tenantId, partnerCode, sceneCode, partnerRequestId);
        if (requestIds.isEmpty()) {
            return Optional.empty();
        }
        return findByRequestId(requestIds.get(0));
    }

    @Override
    public Optional<DecisionOutcome> findByRequestId(String requestId) {
        List<DecisionOutcome> rows = jdbcTemplate.query(RESULT_SQL, new DecisionOutcomeRowMapper(), requestId);
        if (rows.isEmpty()) {
            return Optional.empty();
        }

        DecisionOutcome outcome = rows.get(0);
        outcome.setHitRules(loadRuleHits(requestId));
        outcome.setModelResults(loadModelResults(requestId));
        return Optional.of(outcome);
    }

    @Override
    public void save(DecisionCommand command,
                     FeatureSnapshot featureSnapshot,
                     List<RuleHit> ruleHits,
                     List<ModelDecision> modelResults,
                     DecisionOutcome outcome) {
        jdbcTemplate.update(
                "insert into rc_decision_request (request_id, tenant_id, partner_code, partner_request_id, scene_code, product_code, event_type, " +
                        "subject_type, subject_id, account_id, order_id, transaction_id, amount, currency, ip, device_id, occur_time, request_status, raw_payload) " +
                        "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                command.getRequestId(),
                command.getTenantId(),
                command.getPartnerCode(),
                command.getPartnerRequestId(),
                command.getSceneCode(),
                command.getProductCode(),
                command.getEventType(),
                command.getSubjectType(),
                command.getSubjectId(),
                command.getAccountId(),
                command.getOrderId(),
                command.getTransactionId(),
                command.getAmount(),
                command.getCurrency(),
                command.getIp(),
                command.getDeviceId(),
                toTimestamp(command.getOccurTime()),
                "PROCESSED",
                JsonUtils.toJson(command)
        );

        jdbcTemplate.update(
                "insert into rc_decision_result (request_id, trace_id, decision_id, tenant_id, scene_code, policy_version, final_decision, risk_level, " +
                        "total_score, hit_rule_count, hit_model_count, suggestion_actions, reason_summary, cost_ms) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                outcome.getRequestId(),
                outcome.getTraceId(),
                outcome.getDecisionId(),
                outcome.getTenantId(),
                outcome.getSceneCode(),
                outcome.getPolicyVersion(),
                outcome.getDecision(),
                outcome.getRiskLevel().name(),
                outcome.getTotalScore(),
                outcome.getHitRules().size(),
                outcome.getModelResults().size(),
                JsonUtils.toJson(outcome.getActions()),
                outcome.getReasonSummary(),
                outcome.getCostMs()
        );

        jdbcTemplate.update(
                "insert into rc_feature_snapshot (request_id, feature_version, subject_id, feature_json) values (?, ?, ?, ?)",
                outcome.getRequestId(),
                featureSnapshot.getFeatureVersion(),
                command.getSubjectId(),
                JsonUtils.toJson(featureSnapshot.getFeatures())
        );

        for (RuleHit ruleHit : ruleHits) {
            jdbcTemplate.update(
                    "insert into rc_rule_hit_detail (request_id, rule_code, rule_name, hit_flag, hit_score, priority, action_code, hit_detail) " +
                            "values (?, ?, ?, ?, ?, ?, ?, ?)",
                    outcome.getRequestId(),
                    ruleHit.getRuleCode(),
                    ruleHit.getRuleName(),
                    ruleHit.isHit() ? 1 : 0,
                    ruleHit.getScore(),
                    ruleHit.getPriority(),
                    ruleHit.getActionCode(),
                    JsonUtils.toJson(ruleHit.getHitDetail())
            );
        }

        for (ModelDecision modelResult : modelResults) {
            jdbcTemplate.update(
                    "insert into rc_model_result (request_id, model_code, model_version, score, probability, decision_suggestion, explanation_json, latency_ms, status) " +
                            "values (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    outcome.getRequestId(),
                    modelResult.getModelCode(),
                    modelResult.getModelVersion(),
                    modelResult.getScore(),
                    modelResult.getProbability(),
                    modelResult.getDecisionSuggestion(),
                    JsonUtils.toJson(modelResult.getExplanation()),
                    modelResult.getLatencyMs(),
                    modelResult.getStatus()
            );
        }
    }

    private List<RuleHit> loadRuleHits(String requestId) {
        return jdbcTemplate.query(
                "select rule_code, rule_name, hit_flag, hit_score, priority, action_code, hit_detail from rc_rule_hit_detail where request_id = ? order by priority asc",
                (rs, rowNum) -> {
                    RuleHit ruleHit = new RuleHit();
                    ruleHit.setRuleCode(rs.getString("rule_code"));
                    ruleHit.setRuleName(rs.getString("rule_name"));
                    ruleHit.setHit(rs.getInt("hit_flag") == 1);
                    ruleHit.setScore(rs.getDouble("hit_score"));
                    ruleHit.setPriority(rs.getInt("priority"));
                    ruleHit.setActionCode(rs.getString("action_code"));
                    String detail = rs.getString("hit_detail");
                    if (detail != null) {
                        ruleHit.setHitDetail(JSON.parseObject(detail, new TypeReference<java.util.Map<String, Object>>() {}));
                    }
                    return ruleHit;
                },
                requestId
        );
    }

    private List<ModelDecision> loadModelResults(String requestId) {
        return jdbcTemplate.query(
                "select model_code, model_version, score, probability, decision_suggestion, explanation_json, latency_ms, status from rc_model_result where request_id = ?",
                (rs, rowNum) -> {
                    ModelDecision modelDecision = new ModelDecision();
                    modelDecision.setModelCode(rs.getString("model_code"));
                    modelDecision.setModelVersion(rs.getString("model_version"));
                    modelDecision.setScore(rs.getDouble("score"));
                    modelDecision.setProbability(rs.getDouble("probability"));
                    modelDecision.setDecisionSuggestion(rs.getString("decision_suggestion"));
                    String explanation = rs.getString("explanation_json");
                    if (explanation != null) {
                        modelDecision.setExplanation(JSON.parseObject(explanation, new TypeReference<java.util.Map<String, Object>>() {}));
                    }
                    modelDecision.setLatencyMs(rs.getInt("latency_ms"));
                    modelDecision.setStatus(rs.getString("status"));
                    return modelDecision;
                },
                requestId
        );
    }

    private Timestamp toTimestamp(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return Timestamp.from(dateTime.toInstant());
    }

    private static class DecisionOutcomeRowMapper implements RowMapper<DecisionOutcome> {
        @Override
        public DecisionOutcome mapRow(ResultSet rs, int rowNum) throws SQLException {
            DecisionOutcome outcome = new DecisionOutcome();
            outcome.setRequestId(rs.getString("request_id"));
            outcome.setTraceId(rs.getString("trace_id"));
            outcome.setDecisionId(rs.getString("decision_id"));
            outcome.setTenantId(rs.getString("tenant_id"));
            outcome.setSceneCode(rs.getString("scene_code"));
            outcome.setPolicyVersion(rs.getString("policy_version"));
            outcome.setDecision(rs.getString("final_decision"));
            outcome.setRiskLevel(RiskLevel.valueOf(rs.getString("risk_level")));
            outcome.setTotalScore(rs.getDouble("total_score"));
            String actions = rs.getString("suggestion_actions");
            if (actions != null) {
                outcome.setActions(JSON.parseArray(actions, String.class));
            } else {
                outcome.setActions(Collections.<String>emptyList());
            }
            outcome.setReasonSummary(rs.getString("reason_summary"));
            outcome.setCostMs(rs.getInt("cost_ms"));
            return outcome;
        }
    }
}

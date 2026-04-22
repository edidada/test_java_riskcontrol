package com.riskcontrol.ops.repository;

import com.riskcontrol.ops.model.AlertQuery;
import com.riskcontrol.ops.model.AlertRecord;
import com.riskcontrol.ops.model.CaseLogRecord;
import com.riskcontrol.ops.model.CaseQuery;
import com.riskcontrol.ops.model.CaseRecord;
import com.riskcontrol.ops.model.CreateFeedbackCommand;
import com.riskcontrol.ops.model.FeedbackLabelRecord;
import com.riskcontrol.ops.model.FeedbackQuery;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcRiskOpsRepository implements RiskOpsRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcRiskOpsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<AlertRecord> findAlertById(String alertId) {
        return findOneAlert("select alert_id, request_id, tenant_id, scene_code, alert_type, alert_level, subject_id, " +
                "final_decision, alert_status, title, content, create_time, update_time from rc_alert where alert_id = ?", alertId);
    }

    @Override
    public Optional<AlertRecord> findAlertByRequestId(String requestId) {
        return findOneAlert("select alert_id, request_id, tenant_id, scene_code, alert_type, alert_level, subject_id, " +
                "final_decision, alert_status, title, content, create_time, update_time from rc_alert where request_id = ?", requestId);
    }

    @Override
    public long countAlerts(AlertQuery query) {
        QueryBundle bundle = buildAlertWhereClause(query, "select count(1) from rc_alert where 1 = 1");
        Long total = jdbcTemplate.queryForObject(bundle.getSql(), Long.class, bundle.getArgs().toArray());
        return total == null ? 0L : total.longValue();
    }

    @Override
    public List<AlertRecord> queryAlerts(AlertQuery query) {
        QueryBundle bundle = buildAlertWhereClause(query,
                "select alert_id, request_id, tenant_id, scene_code, alert_type, alert_level, subject_id, final_decision, " +
                        "alert_status, title, content, create_time, update_time from rc_alert where 1 = 1");
        bundle.append(" order by create_time desc limit ? offset ?");
        bundle.addArg(query.getPageSize());
        bundle.addArg((query.getPageNo() - 1) * query.getPageSize());
        return jdbcTemplate.query(bundle.getSql(), (rs, rowNum) -> mapAlert(rs), bundle.getArgs().toArray());
    }

    @Override
    public AlertRecord createAlert(AlertRecord alertRecord) {
        jdbcTemplate.update("insert into rc_alert (alert_id, request_id, tenant_id, scene_code, alert_type, alert_level, subject_id, " +
                        "final_decision, alert_status, title, content) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                alertRecord.getAlertId(),
                alertRecord.getRequestId(),
                alertRecord.getTenantId(),
                alertRecord.getSceneCode(),
                alertRecord.getAlertType(),
                alertRecord.getAlertLevel(),
                alertRecord.getSubjectId(),
                alertRecord.getFinalDecision(),
                alertRecord.getAlertStatus(),
                alertRecord.getTitle(),
                alertRecord.getContent());
        return findAlertById(alertRecord.getAlertId()).get();
    }

    @Override
    public void updateAlertStatus(String alertId, String alertStatus) {
        jdbcTemplate.update("update rc_alert set alert_status = ?, update_time = CURRENT_TIMESTAMP where alert_id = ?",
                alertStatus, alertId);
    }

    @Override
    public Optional<CaseRecord> findCaseById(String caseId) {
        List<CaseRecord> rows = jdbcTemplate.query(
                "select case_id, request_id, alert_id, tenant_id, case_type, case_status, priority, assignee, sla_deadline, " +
                        "review_result, review_comment, create_time, update_time from rc_case where case_id = ?",
                (rs, rowNum) -> mapCase(rs),
                caseId
        );
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
    }

    @Override
    public Optional<CaseRecord> findCaseByRequestId(String requestId) {
        List<CaseRecord> rows = jdbcTemplate.query(
                "select case_id, request_id, alert_id, tenant_id, case_type, case_status, priority, assignee, sla_deadline, " +
                        "review_result, review_comment, create_time, update_time from rc_case where request_id = ?",
                (rs, rowNum) -> mapCase(rs),
                requestId
        );
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
    }

    @Override
    public long countCases(CaseQuery query) {
        QueryBundle bundle = buildCaseWhereClause(query, "select count(1) from rc_case where 1 = 1");
        Long total = jdbcTemplate.queryForObject(bundle.getSql(), Long.class, bundle.getArgs().toArray());
        return total == null ? 0L : total.longValue();
    }

    @Override
    public List<CaseRecord> queryCases(CaseQuery query) {
        QueryBundle bundle = buildCaseWhereClause(query,
                "select case_id, request_id, alert_id, tenant_id, case_type, case_status, priority, assignee, sla_deadline, " +
                        "review_result, review_comment, create_time, update_time from rc_case where 1 = 1");
        bundle.append(" order by create_time desc limit ? offset ?");
        bundle.addArg(query.getPageSize());
        bundle.addArg((query.getPageNo() - 1) * query.getPageSize());
        return jdbcTemplate.query(bundle.getSql(), (rs, rowNum) -> mapCase(rs), bundle.getArgs().toArray());
    }

    @Override
    public CaseRecord createCase(CaseRecord caseRecord) {
        jdbcTemplate.update("insert into rc_case (case_id, request_id, alert_id, tenant_id, case_type, case_status, priority, assignee, " +
                        "sla_deadline, review_result, review_comment) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                caseRecord.getCaseId(),
                caseRecord.getRequestId(),
                caseRecord.getAlertId(),
                caseRecord.getTenantId(),
                caseRecord.getCaseType(),
                caseRecord.getCaseStatus(),
                caseRecord.getPriority(),
                caseRecord.getAssignee(),
                toTimestamp(caseRecord.getSlaDeadline()),
                caseRecord.getReviewResult(),
                caseRecord.getReviewComment());
        return findCaseById(caseRecord.getCaseId()).get();
    }

    @Override
    public void updateCaseAssignment(String caseId, String caseStatus, String assignee) {
        jdbcTemplate.update("update rc_case set case_status = ?, assignee = ?, update_time = CURRENT_TIMESTAMP where case_id = ?",
                caseStatus, assignee, caseId);
    }

    @Override
    public void updateCaseReview(String caseId, String caseStatus, String reviewResult, String reviewComment) {
        jdbcTemplate.update("update rc_case set case_status = ?, review_result = ?, review_comment = ?, update_time = CURRENT_TIMESTAMP where case_id = ?",
                caseStatus, reviewResult, reviewComment, caseId);
    }

    @Override
    public List<CaseLogRecord> findCaseLogs(String caseId) {
        return jdbcTemplate.query(
                "select case_id, action, operator_id, from_status, to_status, comment, create_time from rc_case_log where case_id = ? order by create_time asc",
                (rs, rowNum) -> {
                    CaseLogRecord record = new CaseLogRecord();
                    record.setCaseId(rs.getString("case_id"));
                    record.setAction(rs.getString("action"));
                    record.setOperatorId(rs.getString("operator_id"));
                    record.setFromStatus(rs.getString("from_status"));
                    record.setToStatus(rs.getString("to_status"));
                    record.setComment(rs.getString("comment"));
                    record.setCreateTime(toLocalDateTime(rs.getTimestamp("create_time")));
                    return record;
                },
                caseId
        );
    }

    @Override
    public void insertCaseLog(CaseLogRecord caseLogRecord) {
        jdbcTemplate.update("insert into rc_case_log (case_id, action, operator_id, from_status, to_status, comment) values (?, ?, ?, ?, ?, ?)",
                caseLogRecord.getCaseId(),
                caseLogRecord.getAction(),
                caseLogRecord.getOperatorId(),
                caseLogRecord.getFromStatus(),
                caseLogRecord.getToStatus(),
                caseLogRecord.getComment());
    }

    @Override
    public FeedbackLabelRecord createFeedback(CreateFeedbackCommand command, String feedbackId) {
        jdbcTemplate.update("insert into rc_feedback_label (feedback_id, request_id, case_id, label_type, label_value, source, feedback_time) " +
                        "values (?, ?, ?, ?, ?, ?, ?)",
                feedbackId,
                command.getRequestId(),
                command.getCaseId(),
                command.getLabelType(),
                command.getLabelValue(),
                command.getSource(),
                toTimestamp(command.getFeedbackTime()));
        List<FeedbackLabelRecord> rows = jdbcTemplate.query(
                "select feedback_id, request_id, case_id, label_type, label_value, source, feedback_time, create_time from rc_feedback_label where feedback_id = ?",
                (rs, rowNum) -> mapFeedback(rs),
                feedbackId
        );
        return rows.get(0);
    }

    @Override
    public long countFeedbacks(FeedbackQuery query) {
        QueryBundle bundle = buildFeedbackWhereClause(query, "select count(1) from rc_feedback_label where 1 = 1");
        Long total = jdbcTemplate.queryForObject(bundle.getSql(), Long.class, bundle.getArgs().toArray());
        return total == null ? 0L : total.longValue();
    }

    @Override
    public List<FeedbackLabelRecord> queryFeedbacks(FeedbackQuery query) {
        QueryBundle bundle = buildFeedbackWhereClause(query,
                "select feedback_id, request_id, case_id, label_type, label_value, source, feedback_time, create_time " +
                        "from rc_feedback_label where 1 = 1");
        bundle.append(" order by feedback_time desc, create_time desc limit ? offset ?");
        bundle.addArg(query.getPageSize());
        bundle.addArg((query.getPageNo() - 1) * query.getPageSize());
        return jdbcTemplate.query(bundle.getSql(), (rs, rowNum) -> mapFeedback(rs), bundle.getArgs().toArray());
    }

    private Optional<AlertRecord> findOneAlert(String sql, String value) {
        List<AlertRecord> rows = jdbcTemplate.query(sql, (rs, rowNum) -> mapAlert(rs), value);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
    }

    private AlertRecord mapAlert(java.sql.ResultSet rs) throws java.sql.SQLException {
        AlertRecord record = new AlertRecord();
        record.setAlertId(rs.getString("alert_id"));
        record.setRequestId(rs.getString("request_id"));
        record.setTenantId(rs.getString("tenant_id"));
        record.setSceneCode(rs.getString("scene_code"));
        record.setAlertType(rs.getString("alert_type"));
        record.setAlertLevel(rs.getString("alert_level"));
        record.setSubjectId(rs.getString("subject_id"));
        record.setFinalDecision(rs.getString("final_decision"));
        record.setAlertStatus(rs.getString("alert_status"));
        record.setTitle(rs.getString("title"));
        record.setContent(rs.getString("content"));
        record.setCreateTime(toLocalDateTime(rs.getTimestamp("create_time")));
        record.setUpdateTime(toLocalDateTime(rs.getTimestamp("update_time")));
        return record;
    }

    private CaseRecord mapCase(java.sql.ResultSet rs) throws java.sql.SQLException {
        CaseRecord record = new CaseRecord();
        record.setCaseId(rs.getString("case_id"));
        record.setRequestId(rs.getString("request_id"));
        record.setAlertId(rs.getString("alert_id"));
        record.setTenantId(rs.getString("tenant_id"));
        record.setCaseType(rs.getString("case_type"));
        record.setCaseStatus(rs.getString("case_status"));
        record.setPriority(rs.getString("priority"));
        record.setAssignee(rs.getString("assignee"));
        record.setSlaDeadline(toLocalDateTime(rs.getTimestamp("sla_deadline")));
        record.setReviewResult(rs.getString("review_result"));
        record.setReviewComment(rs.getString("review_comment"));
        record.setCreateTime(toLocalDateTime(rs.getTimestamp("create_time")));
        record.setUpdateTime(toLocalDateTime(rs.getTimestamp("update_time")));
        return record;
    }

    private FeedbackLabelRecord mapFeedback(java.sql.ResultSet rs) throws java.sql.SQLException {
        FeedbackLabelRecord record = new FeedbackLabelRecord();
        record.setFeedbackId(rs.getString("feedback_id"));
        record.setRequestId(rs.getString("request_id"));
        record.setCaseId(rs.getString("case_id"));
        record.setLabelType(rs.getString("label_type"));
        record.setLabelValue(rs.getString("label_value"));
        record.setSource(rs.getString("source"));
        record.setFeedbackTime(toLocalDateTime(rs.getTimestamp("feedback_time")));
        record.setCreateTime(toLocalDateTime(rs.getTimestamp("create_time")));
        return record;
    }

    private QueryBundle buildAlertWhereClause(AlertQuery query, String baseSql) {
        QueryBundle bundle = new QueryBundle(baseSql);
        if (hasText(query.getRequestId())) {
            bundle.append(" and request_id = ?");
            bundle.addArg(query.getRequestId().trim());
        }
        if (hasText(query.getTenantId())) {
            bundle.append(" and tenant_id = ?");
            bundle.addArg(query.getTenantId().trim());
        }
        if (hasText(query.getSceneCode())) {
            bundle.append(" and scene_code = ?");
            bundle.addArg(query.getSceneCode().trim());
        }
        if (hasText(query.getAlertLevel())) {
            bundle.append(" and alert_level = ?");
            bundle.addArg(query.getAlertLevel().trim());
        }
        if (hasText(query.getAlertStatus())) {
            bundle.append(" and alert_status = ?");
            bundle.addArg(query.getAlertStatus().trim());
        }
        if (hasText(query.getSubjectId())) {
            bundle.append(" and subject_id = ?");
            bundle.addArg(query.getSubjectId().trim());
        }
        if (query.getStartTime() != null) {
            bundle.append(" and create_time >= ?");
            bundle.addArg(toTimestamp(query.getStartTime()));
        }
        if (query.getEndTime() != null) {
            bundle.append(" and create_time <= ?");
            bundle.addArg(toTimestamp(query.getEndTime()));
        }
        return bundle;
    }

    private QueryBundle buildCaseWhereClause(CaseQuery query, String baseSql) {
        QueryBundle bundle = new QueryBundle(baseSql);
        if (hasText(query.getRequestId())) {
            bundle.append(" and request_id = ?");
            bundle.addArg(query.getRequestId().trim());
        }
        if (hasText(query.getAlertId())) {
            bundle.append(" and alert_id = ?");
            bundle.addArg(query.getAlertId().trim());
        }
        if (hasText(query.getTenantId())) {
            bundle.append(" and tenant_id = ?");
            bundle.addArg(query.getTenantId().trim());
        }
        if (hasText(query.getCaseStatus())) {
            bundle.append(" and case_status = ?");
            bundle.addArg(query.getCaseStatus().trim());
        }
        if (hasText(query.getAssignee())) {
            bundle.append(" and assignee = ?");
            bundle.addArg(query.getAssignee().trim());
        }
        if (query.getStartTime() != null) {
            bundle.append(" and create_time >= ?");
            bundle.addArg(toTimestamp(query.getStartTime()));
        }
        if (query.getEndTime() != null) {
            bundle.append(" and create_time <= ?");
            bundle.addArg(toTimestamp(query.getEndTime()));
        }
        return bundle;
    }

    private QueryBundle buildFeedbackWhereClause(FeedbackQuery query, String baseSql) {
        QueryBundle bundle = new QueryBundle(baseSql);
        if (hasText(query.getRequestId())) {
            bundle.append(" and request_id = ?");
            bundle.addArg(query.getRequestId().trim());
        }
        if (hasText(query.getCaseId())) {
            bundle.append(" and case_id = ?");
            bundle.addArg(query.getCaseId().trim());
        }
        if (hasText(query.getLabelType())) {
            bundle.append(" and label_type = ?");
            bundle.addArg(query.getLabelType().trim());
        }
        if (hasText(query.getSource())) {
            bundle.append(" and source = ?");
            bundle.addArg(query.getSource().trim());
        }
        if (query.getStartTime() != null) {
            bundle.append(" and feedback_time >= ?");
            bundle.addArg(toTimestamp(query.getStartTime()));
        }
        if (query.getEndTime() != null) {
            bundle.append(" and feedback_time <= ?");
            bundle.addArg(toTimestamp(query.getEndTime()));
        }
        return bundle;
    }

    private Timestamp toTimestamp(LocalDateTime value) {
        if (value == null) {
            return null;
        }
        return Timestamp.valueOf(value);
    }

    private LocalDateTime toLocalDateTime(Timestamp value) {
        if (value == null) {
            return null;
        }
        return value.toLocalDateTime();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static class QueryBundle {

        private final StringBuilder sql;

        private final List<Object> args = new ArrayList<Object>();

        private QueryBundle(String sql) {
            this.sql = new StringBuilder(sql);
        }

        private void append(String value) {
            this.sql.append(value);
        }

        private void addArg(Object value) {
            this.args.add(value);
        }

        private String getSql() {
            return sql.toString();
        }

        private List<Object> getArgs() {
            return args;
        }
    }
}

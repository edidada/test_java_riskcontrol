package com.riskcontrol.ops.service.impl;

import com.riskcontrol.common.enums.RiskLevel;
import com.riskcontrol.common.response.PageResponse;
import com.riskcontrol.common.util.IdUtils;
import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.ops.model.AlertQuery;
import com.riskcontrol.ops.model.AlertRecord;
import com.riskcontrol.ops.model.CaseAssignCommand;
import com.riskcontrol.ops.model.CaseLogRecord;
import com.riskcontrol.ops.model.CaseQuery;
import com.riskcontrol.ops.model.CaseRecord;
import com.riskcontrol.ops.model.CaseReviewCommand;
import com.riskcontrol.ops.model.CreateCaseCommand;
import com.riskcontrol.ops.model.CreateFeedbackCommand;
import com.riskcontrol.ops.model.FeedbackLabelRecord;
import com.riskcontrol.ops.model.FeedbackQuery;
import com.riskcontrol.ops.repository.RiskOpsRepository;
import com.riskcontrol.ops.service.RiskOpsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class RiskOpsServiceImpl implements RiskOpsService {

    private final RiskOpsRepository riskOpsRepository;

    public RiskOpsServiceImpl(RiskOpsRepository riskOpsRepository) {
        this.riskOpsRepository = riskOpsRepository;
    }

    @Override
    @Transactional
    public void createPostDecisionArtifacts(DecisionCommand command, DecisionOutcome outcome) {
        if (outcome.getActions() == null || outcome.getActions().isEmpty()) {
            return;
        }

        AlertRecord alertRecord = null;
        if (outcome.getActions().contains("CREATE_ALERT")) {
            alertRecord = riskOpsRepository.findAlertByRequestId(outcome.getRequestId()).orElseGet(() -> {
                AlertRecord record = new AlertRecord();
                record.setAlertId(IdUtils.generateId("ALT"));
                record.setRequestId(outcome.getRequestId());
                record.setTenantId(outcome.getTenantId());
                record.setSceneCode(outcome.getSceneCode());
                record.setAlertType("RISK_DECISION");
                record.setAlertLevel(outcome.getRiskLevel().name());
                record.setSubjectId(command.getSubjectId());
                record.setFinalDecision(outcome.getDecision());
                record.setAlertStatus("NEW");
                record.setTitle(buildAlertTitle(command, outcome));
                record.setContent(outcome.getReasonSummary());
                return riskOpsRepository.createAlert(record);
            });
        }

        if (outcome.getActions().contains("CREATE_CASE") && !riskOpsRepository.findCaseByRequestId(outcome.getRequestId()).isPresent()) {
            CaseRecord caseRecord = new CaseRecord();
            caseRecord.setCaseId(IdUtils.generateId("CAS"));
            caseRecord.setRequestId(outcome.getRequestId());
            caseRecord.setAlertId(alertRecord == null ? null : alertRecord.getAlertId());
            caseRecord.setTenantId(outcome.getTenantId());
            caseRecord.setCaseType("MANUAL_REVIEW");
            caseRecord.setCaseStatus("NEW");
            caseRecord.setPriority(mapPriority(outcome.getRiskLevel()));
            caseRecord.setSlaDeadline(resolveSlaDeadline(command.getOccurTime(), outcome.getRiskLevel()));
            CaseRecord created = riskOpsRepository.createCase(caseRecord);
            insertCaseLog(created.getCaseId(), "CREATE_AUTO", "system", null, created.getCaseStatus(), "auto create case by decision");
        }
    }

    @Override
    public Optional<AlertRecord> getAlert(String alertId) {
        return riskOpsRepository.findAlertById(alertId);
    }

    @Override
    public PageResponse<List<AlertRecord>> queryAlerts(AlertQuery query) {
        normalizePage(query);
        long total = riskOpsRepository.countAlerts(query);
        List<AlertRecord> rows = total == 0L ? Collections.<AlertRecord>emptyList() : riskOpsRepository.queryAlerts(query);
        return PageResponse.of(query.getPageNo(), query.getPageSize(), total, rows);
    }

    @Override
    public Optional<CaseRecord> getCase(String caseId) {
        return riskOpsRepository.findCaseById(caseId);
    }

    @Override
    public List<CaseLogRecord> getCaseLogs(String caseId) {
        return riskOpsRepository.findCaseLogs(caseId);
    }

    @Override
    public PageResponse<List<CaseRecord>> queryCases(CaseQuery query) {
        normalizePage(query);
        long total = riskOpsRepository.countCases(query);
        List<CaseRecord> rows = total == 0L ? Collections.<CaseRecord>emptyList() : riskOpsRepository.queryCases(query);
        return PageResponse.of(query.getPageNo(), query.getPageSize(), total, rows);
    }

    @Override
    @Transactional
    public CaseRecord createCase(CreateCaseCommand command) {
        validateManualCase(command);
        if (riskOpsRepository.findCaseByRequestId(command.getRequestId()).isPresent()) {
            return riskOpsRepository.findCaseByRequestId(command.getRequestId()).get();
        }

        CaseRecord record = new CaseRecord();
        record.setCaseId(IdUtils.generateId("CAS"));
        record.setRequestId(command.getRequestId());
        record.setAlertId(command.getAlertId());
        record.setTenantId(command.getTenantId());
        record.setCaseType(hasText(command.getCaseType()) ? command.getCaseType().trim() : "MANUAL_REVIEW");
        record.setCaseStatus(hasText(command.getAssignee()) ? "ASSIGNED" : "NEW");
        record.setPriority(hasText(command.getPriority()) ? command.getPriority().trim() : "P2");
        record.setAssignee(trimToNull(command.getAssignee()));
        record.setSlaDeadline(LocalDateTime.now().plusHours(24));
        CaseRecord created = riskOpsRepository.createCase(record);
        insertCaseLog(created.getCaseId(), "CREATE_MANUAL", operator(command.getOperatorId()), null, created.getCaseStatus(), command.getComment());
        if (hasText(created.getAlertId()) && hasText(created.getAssignee())) {
            riskOpsRepository.updateAlertStatus(created.getAlertId(), "ASSIGNED");
        }
        return created;
    }

    @Override
    @Transactional
    public CaseRecord assignCase(CaseAssignCommand command) {
        if (!hasText(command.getCaseId()) || !hasText(command.getAssignee())) {
            throw new IllegalArgumentException("caseId and assignee are required");
        }

        CaseRecord existing = riskOpsRepository.findCaseById(command.getCaseId())
                .orElseThrow(() -> new IllegalArgumentException("case not found"));
        String fromStatus = existing.getCaseStatus();
        riskOpsRepository.updateCaseAssignment(existing.getCaseId(), "ASSIGNED", command.getAssignee().trim());
        insertCaseLog(existing.getCaseId(), "ASSIGN", operator(command.getOperatorId()), fromStatus, "ASSIGNED", command.getComment());
        if (hasText(existing.getAlertId())) {
            riskOpsRepository.updateAlertStatus(existing.getAlertId(), "ASSIGNED");
        }
        return riskOpsRepository.findCaseById(existing.getCaseId()).get();
    }

    @Override
    @Transactional
    public CaseRecord reviewCase(CaseReviewCommand command) {
        if (!hasText(command.getCaseId()) ||
                !hasText(command.getReviewResult()) ||
                !hasText(command.getLabelType()) ||
                !hasText(command.getLabelValue())) {
            throw new IllegalArgumentException("caseId, reviewResult, labelType, labelValue are required");
        }

        CaseRecord existing = riskOpsRepository.findCaseById(command.getCaseId())
                .orElseThrow(() -> new IllegalArgumentException("case not found"));
        if ("REVIEWED".equals(existing.getCaseStatus()) || "CLOSED".equals(existing.getCaseStatus())) {
            throw new IllegalStateException("case already reviewed");
        }

        riskOpsRepository.updateCaseReview(existing.getCaseId(), "REVIEWED", command.getReviewResult().trim(), command.getReviewComment());
        insertCaseLog(existing.getCaseId(), "REVIEW", operator(command.getOperatorId()), existing.getCaseStatus(), "REVIEWED", command.getReviewComment());
        if (hasText(existing.getAlertId())) {
            riskOpsRepository.updateAlertStatus(existing.getAlertId(), "HANDLED");
        }

        CreateFeedbackCommand feedbackCommand = new CreateFeedbackCommand();
        feedbackCommand.setRequestId(existing.getRequestId());
        feedbackCommand.setCaseId(existing.getCaseId());
        feedbackCommand.setLabelType(command.getLabelType().trim());
        feedbackCommand.setLabelValue(command.getLabelValue().trim());
        feedbackCommand.setSource("CASE_REVIEW");
        feedbackCommand.setFeedbackTime(LocalDateTime.now());
        createFeedback(feedbackCommand);

        return riskOpsRepository.findCaseById(existing.getCaseId()).get();
    }

    @Override
    @Transactional
    public FeedbackLabelRecord createFeedback(CreateFeedbackCommand command) {
        if (!hasText(command.getRequestId()) ||
                !hasText(command.getLabelType()) ||
                !hasText(command.getLabelValue()) ||
                !hasText(command.getSource())) {
            throw new IllegalArgumentException("requestId, labelType, labelValue, source are required");
        }

        if (!hasText(command.getCaseId())) {
            command.setCaseId(null);
        }
        if (command.getFeedbackTime() == null) {
            command.setFeedbackTime(LocalDateTime.now());
        }
        return riskOpsRepository.createFeedback(command, IdUtils.generateId("FBK"));
    }

    @Override
    public PageResponse<List<FeedbackLabelRecord>> queryFeedbacks(FeedbackQuery query) {
        normalizePage(query);
        long total = riskOpsRepository.countFeedbacks(query);
        List<FeedbackLabelRecord> rows = total == 0L ? Collections.<FeedbackLabelRecord>emptyList() : riskOpsRepository.queryFeedbacks(query);
        return PageResponse.of(query.getPageNo(), query.getPageSize(), total, rows);
    }

    private void validateManualCase(CreateCaseCommand command) {
        if (!hasText(command.getRequestId()) || !hasText(command.getTenantId())) {
            throw new IllegalArgumentException("requestId and tenantId are required");
        }
    }

    private void insertCaseLog(String caseId, String action, String operatorId, String fromStatus, String toStatus, String comment) {
        CaseLogRecord logRecord = new CaseLogRecord();
        logRecord.setCaseId(caseId);
        logRecord.setAction(action);
        logRecord.setOperatorId(operatorId);
        logRecord.setFromStatus(fromStatus);
        logRecord.setToStatus(toStatus);
        logRecord.setComment(comment);
        riskOpsRepository.insertCaseLog(logRecord);
    }

    private String buildAlertTitle(DecisionCommand command, DecisionOutcome outcome) {
        return command.getSceneCode() + " " + outcome.getDecision() + " " + outcome.getRiskLevel().name() + " alert";
    }

    private String mapPriority(RiskLevel riskLevel) {
        if (riskLevel == RiskLevel.CRITICAL) {
            return "P1";
        }
        if (riskLevel == RiskLevel.HIGH) {
            return "P1";
        }
        if (riskLevel == RiskLevel.MEDIUM) {
            return "P2";
        }
        return "P3";
    }

    private LocalDateTime resolveSlaDeadline(OffsetDateTime occurTime, RiskLevel riskLevel) {
        LocalDateTime base = occurTime == null ? LocalDateTime.now() : occurTime.toLocalDateTime();
        if (riskLevel == RiskLevel.CRITICAL) {
            return base.plusHours(1);
        }
        if (riskLevel == RiskLevel.HIGH) {
            return base.plusHours(4);
        }
        if (riskLevel == RiskLevel.MEDIUM) {
            return base.plusHours(12);
        }
        return base.plusHours(24);
    }

    private void normalizePage(AlertQuery query) {
        query.setPageNo(normalizePageNo(query.getPageNo()));
        query.setPageSize(normalizePageSize(query.getPageSize()));
    }

    private void normalizePage(CaseQuery query) {
        query.setPageNo(normalizePageNo(query.getPageNo()));
        query.setPageSize(normalizePageSize(query.getPageSize()));
    }

    private void normalizePage(FeedbackQuery query) {
        query.setPageNo(normalizePageNo(query.getPageNo()));
        query.setPageSize(normalizePageSize(query.getPageSize()));
    }

    private int normalizePageNo(int pageNo) {
        return pageNo <= 0 ? 1 : pageNo;
    }

    private int normalizePageSize(int pageSize) {
        if (pageSize <= 0) {
            return 20;
        }
        return Math.min(pageSize, 200);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }

    private String operator(String operatorId) {
        return hasText(operatorId) ? operatorId.trim() : "system";
    }
}

package com.riskcontrol.ops.repository;

import com.riskcontrol.ops.model.AlertQuery;
import com.riskcontrol.ops.model.AlertRecord;
import com.riskcontrol.ops.model.CaseLogRecord;
import com.riskcontrol.ops.model.CaseQuery;
import com.riskcontrol.ops.model.CaseRecord;
import com.riskcontrol.ops.model.CreateFeedbackCommand;
import com.riskcontrol.ops.model.FeedbackLabelRecord;
import com.riskcontrol.ops.model.FeedbackQuery;

import java.util.List;
import java.util.Optional;

public interface RiskOpsRepository {

    Optional<AlertRecord> findAlertById(String alertId);

    Optional<AlertRecord> findAlertByRequestId(String requestId);

    long countAlerts(AlertQuery query);

    List<AlertRecord> queryAlerts(AlertQuery query);

    AlertRecord createAlert(AlertRecord alertRecord);

    void updateAlertStatus(String alertId, String alertStatus);

    Optional<CaseRecord> findCaseById(String caseId);

    Optional<CaseRecord> findCaseByRequestId(String requestId);

    long countCases(CaseQuery query);

    List<CaseRecord> queryCases(CaseQuery query);

    CaseRecord createCase(CaseRecord caseRecord);

    void updateCaseAssignment(String caseId, String caseStatus, String assignee);

    void updateCaseReview(String caseId, String caseStatus, String reviewResult, String reviewComment);

    List<CaseLogRecord> findCaseLogs(String caseId);

    void insertCaseLog(CaseLogRecord caseLogRecord);

    FeedbackLabelRecord createFeedback(CreateFeedbackCommand command, String feedbackId);

    long countFeedbacks(FeedbackQuery query);

    List<FeedbackLabelRecord> queryFeedbacks(FeedbackQuery query);
}

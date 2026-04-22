package com.riskcontrol.ops.service;

import com.riskcontrol.common.response.PageResponse;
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

import java.util.List;
import java.util.Optional;

public interface RiskOpsService {

    void createPostDecisionArtifacts(DecisionCommand command, DecisionOutcome outcome);

    Optional<AlertRecord> getAlert(String alertId);

    PageResponse<List<AlertRecord>> queryAlerts(AlertQuery query);

    Optional<CaseRecord> getCase(String caseId);

    List<CaseLogRecord> getCaseLogs(String caseId);

    PageResponse<List<CaseRecord>> queryCases(CaseQuery query);

    CaseRecord createCase(CreateCaseCommand command);

    CaseRecord assignCase(CaseAssignCommand command);

    CaseRecord reviewCase(CaseReviewCommand command);

    FeedbackLabelRecord createFeedback(CreateFeedbackCommand command);

    PageResponse<List<FeedbackLabelRecord>> queryFeedbacks(FeedbackQuery query);
}

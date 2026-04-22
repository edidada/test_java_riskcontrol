package com.riskcontrol.api.controller;

import com.riskcontrol.api.dto.CaseAssignRequest;
import com.riskcontrol.api.dto.CaseCreateRequest;
import com.riskcontrol.api.dto.CaseLogResponse;
import com.riskcontrol.api.dto.CaseResponse;
import com.riskcontrol.api.dto.CaseReviewRequest;
import com.riskcontrol.common.response.BaseResponse;
import com.riskcontrol.common.response.PageResponse;
import com.riskcontrol.ops.model.CaseAssignCommand;
import com.riskcontrol.ops.model.CaseLogRecord;
import com.riskcontrol.ops.model.CaseQuery;
import com.riskcontrol.ops.model.CaseRecord;
import com.riskcontrol.ops.model.CaseReviewCommand;
import com.riskcontrol.ops.model.CreateCaseCommand;
import com.riskcontrol.ops.service.RiskOpsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/cases")
public class CaseApiController {

    private final RiskOpsService riskOpsService;

    public CaseApiController(RiskOpsService riskOpsService) {
        this.riskOpsService = riskOpsService;
    }

    @PostMapping
    public BaseResponse<CaseResponse> create(@RequestBody CaseCreateRequest request) {
        CreateCaseCommand command = new CreateCaseCommand();
        command.setRequestId(request.getRequestId());
        command.setAlertId(request.getAlertId());
        command.setTenantId(request.getTenantId());
        command.setCaseType(request.getCaseType());
        command.setPriority(request.getPriority());
        command.setAssignee(request.getAssignee());
        command.setOperatorId(request.getOperatorId());
        command.setComment(request.getComment());
        CaseRecord record = riskOpsService.createCase(command);
        return BaseResponse.success("案件创建成功", toCase(record, riskOpsService.getCaseLogs(record.getCaseId())));
    }

    @GetMapping
    public BaseResponse<PageResponse<List<CaseResponse>>> query(
            @RequestParam(required = false) String requestId,
            @RequestParam(required = false) String alertId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) String caseStatus,
            @RequestParam(required = false) String assignee,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "20") int pageSize) {
        CaseQuery query = new CaseQuery();
        query.setRequestId(requestId);
        query.setAlertId(alertId);
        query.setTenantId(tenantId);
        query.setCaseStatus(caseStatus);
        query.setAssignee(assignee);
        query.setStartTime(parseTime(startTime));
        query.setEndTime(parseTime(endTime));
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);

        PageResponse<List<CaseRecord>> page = riskOpsService.queryCases(query);
        List<CaseResponse> rows = new ArrayList<CaseResponse>();
        for (CaseRecord record : page.getData()) {
            rows.add(toCase(record, new ArrayList<CaseLogRecord>()));
        }
        return BaseResponse.success("查询成功", PageResponse.of(page.getPageNum(), page.getPageSize(), page.getTotal(), rows));
    }

    @GetMapping("/{caseId}")
    public BaseResponse<CaseResponse> detail(@PathVariable String caseId) {
        Optional<CaseRecord> record = riskOpsService.getCase(caseId);
        if (!record.isPresent()) {
            return BaseResponse.fail(404, "case not found");
        }
        return BaseResponse.success("查询成功", toCase(record.get(), riskOpsService.getCaseLogs(caseId)));
    }

    @PostMapping("/{caseId}/assign")
    public BaseResponse<CaseResponse> assign(@PathVariable String caseId, @RequestBody CaseAssignRequest request) {
        CaseAssignCommand command = new CaseAssignCommand();
        command.setCaseId(caseId);
        command.setAssignee(request.getAssignee());
        command.setOperatorId(request.getOperatorId());
        command.setComment(request.getComment());
        CaseRecord record = riskOpsService.assignCase(command);
        return BaseResponse.success("案件分派成功", toCase(record, riskOpsService.getCaseLogs(caseId)));
    }

    @PostMapping("/{caseId}/review")
    public BaseResponse<CaseResponse> review(@PathVariable String caseId, @RequestBody CaseReviewRequest request) {
        CaseReviewCommand command = new CaseReviewCommand();
        command.setCaseId(caseId);
        command.setOperatorId(request.getOperatorId());
        command.setReviewResult(request.getReviewResult());
        command.setReviewComment(request.getReviewComment());
        command.setLabelType(request.getLabelType());
        command.setLabelValue(request.getLabelValue());
        CaseRecord record = riskOpsService.reviewCase(command);
        return BaseResponse.success("案件审核成功", toCase(record, riskOpsService.getCaseLogs(caseId)));
    }

    private CaseResponse toCase(CaseRecord record, List<CaseLogRecord> logs) {
        CaseResponse response = new CaseResponse();
        response.setCaseId(record.getCaseId());
        response.setRequestId(record.getRequestId());
        response.setAlertId(record.getAlertId());
        response.setTenantId(record.getTenantId());
        response.setCaseType(record.getCaseType());
        response.setCaseStatus(record.getCaseStatus());
        response.setPriority(record.getPriority());
        response.setAssignee(record.getAssignee());
        response.setSlaDeadline(record.getSlaDeadline());
        response.setReviewResult(record.getReviewResult());
        response.setReviewComment(record.getReviewComment());
        response.setCreateTime(record.getCreateTime());
        response.setUpdateTime(record.getUpdateTime());
        for (CaseLogRecord log : logs) {
            CaseLogResponse item = new CaseLogResponse();
            item.setCaseId(log.getCaseId());
            item.setAction(log.getAction());
            item.setOperatorId(log.getOperatorId());
            item.setFromStatus(log.getFromStatus());
            item.setToStatus(log.getToStatus());
            item.setComment(log.getComment());
            item.setCreateTime(log.getCreateTime());
            response.getLogs().add(item);
        }
        return response;
    }

    private LocalDateTime parseTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return OffsetDateTime.parse(value).toLocalDateTime();
    }
}

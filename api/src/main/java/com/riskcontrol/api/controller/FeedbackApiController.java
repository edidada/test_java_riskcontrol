package com.riskcontrol.api.controller;

import com.riskcontrol.api.dto.FeedbackCreateRequest;
import com.riskcontrol.api.dto.FeedbackResponse;
import com.riskcontrol.common.response.BaseResponse;
import com.riskcontrol.common.response.PageResponse;
import com.riskcontrol.ops.model.CreateFeedbackCommand;
import com.riskcontrol.ops.model.FeedbackLabelRecord;
import com.riskcontrol.ops.model.FeedbackQuery;
import com.riskcontrol.ops.service.RiskOpsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/feedback")
public class FeedbackApiController {

    private final RiskOpsService riskOpsService;

    public FeedbackApiController(RiskOpsService riskOpsService) {
        this.riskOpsService = riskOpsService;
    }

    @PostMapping
    public BaseResponse<FeedbackResponse> create(@RequestBody FeedbackCreateRequest request) {
        CreateFeedbackCommand command = new CreateFeedbackCommand();
        command.setRequestId(request.getRequestId());
        command.setCaseId(request.getCaseId());
        command.setLabelType(request.getLabelType());
        command.setLabelValue(request.getLabelValue());
        command.setSource(request.getSource());
        command.setFeedbackTime(parseTime(request.getFeedbackTime()));
        FeedbackLabelRecord record = riskOpsService.createFeedback(command);
        return BaseResponse.success("反馈回流成功", toFeedback(record));
    }

    @GetMapping
    public BaseResponse<PageResponse<List<FeedbackResponse>>> query(
            @RequestParam(required = false) String requestId,
            @RequestParam(required = false) String caseId,
            @RequestParam(required = false) String labelType,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "20") int pageSize) {
        FeedbackQuery query = new FeedbackQuery();
        query.setRequestId(requestId);
        query.setCaseId(caseId);
        query.setLabelType(labelType);
        query.setSource(source);
        query.setStartTime(parseTime(startTime));
        query.setEndTime(parseTime(endTime));
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);

        PageResponse<List<FeedbackLabelRecord>> page = riskOpsService.queryFeedbacks(query);
        List<FeedbackResponse> rows = new ArrayList<FeedbackResponse>();
        for (FeedbackLabelRecord record : page.getData()) {
            rows.add(toFeedback(record));
        }
        return BaseResponse.success("查询成功", PageResponse.of(page.getPageNum(), page.getPageSize(), page.getTotal(), rows));
    }

    private FeedbackResponse toFeedback(FeedbackLabelRecord record) {
        FeedbackResponse response = new FeedbackResponse();
        response.setFeedbackId(record.getFeedbackId());
        response.setRequestId(record.getRequestId());
        response.setCaseId(record.getCaseId());
        response.setLabelType(record.getLabelType());
        response.setLabelValue(record.getLabelValue());
        response.setSource(record.getSource());
        response.setFeedbackTime(record.getFeedbackTime());
        response.setCreateTime(record.getCreateTime());
        return response;
    }

    private LocalDateTime parseTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return OffsetDateTime.parse(value).toLocalDateTime();
    }
}

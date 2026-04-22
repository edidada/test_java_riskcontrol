package com.riskcontrol.api.controller;

import com.riskcontrol.api.dto.AlertResponse;
import com.riskcontrol.common.response.BaseResponse;
import com.riskcontrol.common.response.PageResponse;
import com.riskcontrol.ops.model.AlertQuery;
import com.riskcontrol.ops.model.AlertRecord;
import com.riskcontrol.ops.service.RiskOpsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertApiController {

    private final RiskOpsService riskOpsService;

    public AlertApiController(RiskOpsService riskOpsService) {
        this.riskOpsService = riskOpsService;
    }

    @GetMapping
    public BaseResponse<PageResponse<List<AlertResponse>>> query(
            @RequestParam(required = false) String requestId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) String sceneCode,
            @RequestParam(required = false) String alertLevel,
            @RequestParam(required = false) String alertStatus,
            @RequestParam(required = false) String subjectId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "20") int pageSize) {
        AlertQuery query = new AlertQuery();
        query.setRequestId(requestId);
        query.setTenantId(tenantId);
        query.setSceneCode(sceneCode);
        query.setAlertLevel(alertLevel);
        query.setAlertStatus(alertStatus);
        query.setSubjectId(subjectId);
        query.setStartTime(parseTime(startTime));
        query.setEndTime(parseTime(endTime));
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);

        PageResponse<List<AlertRecord>> page = riskOpsService.queryAlerts(query);
        return BaseResponse.success("查询成功", toAlertPage(page));
    }

    @GetMapping("/{alertId}")
    public BaseResponse<AlertResponse> detail(@PathVariable String alertId) {
        Optional<AlertRecord> alert = riskOpsService.getAlert(alertId);
        if (!alert.isPresent()) {
            return BaseResponse.fail(404, "alert not found");
        }
        return BaseResponse.success("查询成功", toAlert(alert.get()));
    }

    private PageResponse<List<AlertResponse>> toAlertPage(PageResponse<List<AlertRecord>> page) {
        List<AlertResponse> rows = new ArrayList<AlertResponse>();
        for (AlertRecord record : page.getData()) {
            rows.add(toAlert(record));
        }
        return PageResponse.of(page.getPageNum(), page.getPageSize(), page.getTotal(), rows);
    }

    private AlertResponse toAlert(AlertRecord record) {
        AlertResponse response = new AlertResponse();
        response.setAlertId(record.getAlertId());
        response.setRequestId(record.getRequestId());
        response.setTenantId(record.getTenantId());
        response.setSceneCode(record.getSceneCode());
        response.setAlertType(record.getAlertType());
        response.setAlertLevel(record.getAlertLevel());
        response.setSubjectId(record.getSubjectId());
        response.setFinalDecision(record.getFinalDecision());
        response.setAlertStatus(record.getAlertStatus());
        response.setTitle(record.getTitle());
        response.setContent(record.getContent());
        response.setCreateTime(record.getCreateTime());
        response.setUpdateTime(record.getUpdateTime());
        return response;
    }

    private LocalDateTime parseTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return OffsetDateTime.parse(value).toLocalDateTime();
    }
}

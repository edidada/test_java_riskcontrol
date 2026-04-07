package com.riskcontrol.api.controller;

import com.riskcontrol.common.enums.BusinessType;
import com.riskcontrol.common.response.BaseResponse;
import com.riskcontrol.securities.model.*;
import com.riskcontrol.securities.model.aml.*;
import com.riskcontrol.securities.service.AmlMonitorService;
import com.riskcontrol.securities.service.RiskMonitorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/securities")
@Api(tags = "证券公司风险管控系统")
public class SecuritiesRiskController {

    @Autowired
    private RiskMonitorService riskMonitorService;

    @Autowired
    private AmlMonitorService amlMonitorService;

    @PostMapping("/monitor/transaction")
    @ApiOperation("监控交易")
    public BaseResponse<RiskMonitorResult> monitorTransaction(@RequestBody Transaction transaction) {
        RiskMonitorResult result = riskMonitorService.monitorTransaction(transaction);
        return BaseResponse.success("交易监控完成", result);
    }

    @PostMapping("/monitor/capital-flow")
    @ApiOperation("监控资金流水")
    public BaseResponse<RiskMonitorResult> monitorCapitalFlow(@RequestBody CapitalFlow capitalFlow) {
        RiskMonitorResult result = riskMonitorService.monitorCapitalFlow(capitalFlow);
        return BaseResponse.success("资金流水监控完成", result);
    }

    @PostMapping("/monitor/customer")
    @ApiOperation("监控客户")
    public BaseResponse<RiskMonitorResult> monitorCustomer(@RequestBody Customer customer) {
        RiskMonitorResult result = riskMonitorService.monitorCustomer(customer);
        return BaseResponse.success("客户监控完成", result);
    }

    @PostMapping("/monitor/account")
    @ApiOperation("监控账户")
    public BaseResponse<RiskMonitorResult> monitorAccount(@RequestBody Account account) {
        RiskMonitorResult result = riskMonitorService.monitorAccount(account);
        return BaseResponse.success("账户监控完成", result);
    }

    @GetMapping("/alerts/active")
    @ApiOperation("获取活跃告警")
    public BaseResponse<List<RiskAlert>> getActiveAlerts(@RequestParam(required = false) String branchId) {
        List<RiskAlert> alerts = riskMonitorService.getActiveAlerts(branchId);
        return BaseResponse.success("获取成功", alerts);
    }

    @GetMapping("/alerts/business-type/{businessType}")
    @ApiOperation("按业务类型获取告警")
    public BaseResponse<List<RiskAlert>> getAlertsByBusinessType(@PathVariable BusinessType businessType) {
        List<RiskAlert> alerts = riskMonitorService.getAlertsByBusinessType(businessType);
        return BaseResponse.success("获取成功", alerts);
    }

    @PostMapping("/alerts/{alertId}/handle")
    @ApiOperation("处理告警")
    public BaseResponse<Void> handleAlert(
            @PathVariable Long alertId,
            @RequestParam String handler,
            @RequestParam String result,
            @RequestParam String comment) {
        riskMonitorService.handleAlert(alertId, handler, result, comment);
        return BaseResponse.success("告警处理成功", null);
    }

    @PostMapping("/aml/customer/rate")
    @ApiOperation("客户风险评级")
    public BaseResponse<AmlCustomerRating> rateCustomer(@RequestBody Customer customer) {
        AmlCustomerRating rating = amlMonitorService.rateCustomer(customer);
        return BaseResponse.success("客户评级完成", rating);
    }

    @GetMapping("/aml/customer/{customerId}/rating")
    @ApiOperation("获取客户评级")
    public BaseResponse<AmlCustomerRating> getCustomerRating(@PathVariable String customerId) {
        AmlCustomerRating rating = amlMonitorService.getCustomerRating(customerId);
        return BaseResponse.success("获取成功", rating);
    }

    @GetMapping("/aml/customer/{customerId}/rating-history")
    @ApiOperation("获取客户评级历史")
    public BaseResponse<List<AmlCustomerRating>> getCustomerRatingHistory(@PathVariable String customerId) {
        List<AmlCustomerRating> ratings = amlMonitorService.getCustomerRatingHistory(customerId);
        return BaseResponse.success("获取成功", ratings);
    }

    @PostMapping("/aml/large-transaction/check-capital-flow")
    @ApiOperation("检查大额资金流水")
    public BaseResponse<AmlLargeTransaction> checkLargeCapitalFlow(@RequestBody CapitalFlow capitalFlow) {
        AmlLargeTransaction result = amlMonitorService.checkLargeTransaction(capitalFlow);
        return BaseResponse.success("检查完成", result);
    }

    @PostMapping("/aml/large-transaction/check-transaction")
    @ApiOperation("检查大额交易")
    public BaseResponse<AmlLargeTransaction> checkLargeTransaction(@RequestBody Transaction transaction) {
        AmlLargeTransaction result = amlMonitorService.checkLargeTransaction(transaction);
        return BaseResponse.success("检查完成", result);
    }

    @GetMapping("/aml/large-transactions")
    @ApiOperation("获取大额交易列表")
    public BaseResponse<List<AmlLargeTransaction>> getLargeTransactions(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String status) {
        List<AmlLargeTransaction> transactions = amlMonitorService.getLargeTransactions(branchId, status);
        return BaseResponse.success("获取成功", transactions);
    }

    @PostMapping("/aml/large-transaction/{id}/report")
    @ApiOperation("上报大额交易")
    public BaseResponse<Void> reportLargeTransaction(
            @PathVariable Long id,
            @RequestParam String reporter) {
        amlMonitorService.reportLargeTransaction(id, reporter);
        return BaseResponse.success("上报成功", null);
    }

    @PostMapping("/aml/suspicious-transaction/analyze")
    @ApiOperation("分析可疑交易")
    public BaseResponse<AmlSuspiciousTransaction> analyzeSuspiciousTransaction(
            @RequestBody(required = false) List<CapitalFlow> capitalFlows,
            @RequestBody(required = false) List<Transaction> transactions) {
        AmlSuspiciousTransaction result = amlMonitorService.analyzeSuspiciousTransaction(capitalFlows, transactions);
        return BaseResponse.success("分析完成", result);
    }

    @GetMapping("/aml/suspicious-transactions")
    @ApiOperation("获取可疑交易列表")
    public BaseResponse<List<AmlSuspiciousTransaction>> getSuspiciousTransactions(
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) String status) {
        List<AmlSuspiciousTransaction> transactions = amlMonitorService.getSuspiciousTransactions(branchId, status);
        return BaseResponse.success("获取成功", transactions);
    }

    @PostMapping("/aml/suspicious-transaction/{id}/investigate")
    @ApiOperation("调查可疑交易")
    public BaseResponse<Void> investigateSuspiciousTransaction(
            @PathVariable Long id,
            @RequestParam String investigator,
            @RequestParam String result,
            @RequestParam String comment) {
        amlMonitorService.investigateSuspiciousTransaction(id, investigator, result, comment);
        return BaseResponse.success("调查完成", null);
    }

    @PostMapping("/aml/suspicious-transaction/{id}/report")
    @ApiOperation("上报可疑交易")
    public BaseResponse<Void> reportSuspiciousTransaction(
            @PathVariable Long id,
            @RequestParam String reporter) {
        amlMonitorService.reportSuspiciousTransaction(id, reporter);
        return BaseResponse.success("上报成功", null);
    }

    @PostMapping("/aml/regulation")
    @ApiOperation("创建反洗钱制度")
    public BaseResponse<AmlRegulation> createRegulation(@RequestBody AmlRegulation regulation) {
        AmlRegulation result = amlMonitorService.createRegulation(regulation);
        return BaseResponse.success("创建成功", result);
    }

    @PutMapping("/aml/regulation")
    @ApiOperation("更新反洗钱制度")
    public BaseResponse<AmlRegulation> updateRegulation(@RequestBody AmlRegulation regulation) {
        AmlRegulation result = amlMonitorService.updateRegulation(regulation);
        return BaseResponse.success("更新成功", result);
    }

    @GetMapping("/aml/regulations")
    @ApiOperation("获取所有反洗钱制度")
    public BaseResponse<List<AmlRegulation>> getAllRegulations() {
        List<AmlRegulation> regulations = amlMonitorService.getAllRegulations();
        return BaseResponse.success("获取成功", regulations);
    }

    @GetMapping("/aml/regulation/{id}")
    @ApiOperation("获取反洗钱制度详情")
    public BaseResponse<AmlRegulation> getRegulationById(@PathVariable Long id) {
        AmlRegulation regulation = amlMonitorService.getRegulationById(id);
        return BaseResponse.success("获取成功", regulation);
    }
}

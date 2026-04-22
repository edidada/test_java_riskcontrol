package com.riskcontrol.securities.service.impl;

import com.riskcontrol.common.enums.BusinessType;
import com.riskcontrol.common.enums.RiskLevel;
import com.riskcontrol.securities.model.*;
import com.riskcontrol.securities.service.RiskMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class RiskMonitorServiceImpl implements RiskMonitorService {

    private final Map<Long, RiskAlert> alertStorage = new ConcurrentHashMap<>();
    private long alertIdCounter = 1;

    private static final BigDecimal LARGE_AMOUNT_THRESHOLD = new BigDecimal("1000000");
    private static final int FREQUENT_TRADE_COUNT = 50;
    private static final int ABNORMAL_PRICE_DEVIATION = 10;

    @Override
    public RiskMonitorResult monitorTransaction(Transaction transaction) {
        log.info("开始监控交易: {}", transaction.getTransactionId());
        RiskMonitorResult result = new RiskMonitorResult();
        result.setResultId(UUID.randomUUID().toString());
        result.setBusinessId(transaction.getTransactionId());
        result.setBusinessType(transaction.getBusinessType().getCode());
        result.setMonitorTime(new Date());

        List<String> riskIndicators = new ArrayList<>();
        Map<String, Object> riskDetails = new HashMap<>();
        int riskScore = 0;

        if (transaction.getAmount().compareTo(LARGE_AMOUNT_THRESHOLD) > 0) {
            riskIndicators.add("大额交易");
            riskDetails.put("交易金额", transaction.getAmount());
            riskScore += 30;
        }

        if (isAbnormalPriceDeviation(transaction)) {
            riskIndicators.add("价格异常偏离");
            riskDetails.put("价格偏差", ABNORMAL_PRICE_DEVIATION + "%");
            riskScore += 40;
        }

        if (isFrequentTrading(transaction.getCustomerId())) {
            riskIndicators.add("频繁交易");
            riskScore += 25;
        }

        if (isOffHoursTrading(transaction)) {
            riskIndicators.add("非交易时段交易");
            riskScore += 20;
        }

        result.setRiskIndicators(riskIndicators);
        result.setRiskDetails(riskDetails);
        result.setRiskScore(riskScore);
        result.setRiskLevel(calculateRiskLevel(riskScore));
        result.setHasRisk(riskScore > 0);
        result.setNeedAlert(riskScore >= 30);
        result.setSuggestedActions(generateSuggestedActions(riskScore));

        if (result.getNeedAlert()) {
            createAlert(transaction, result);
        }

        log.info("交易监控完成，风险等级: {}, 风险分数: {}", result.getRiskLevel(), result.getRiskScore());
        return result;
    }

    @Override
    public RiskMonitorResult monitorCapitalFlow(CapitalFlow capitalFlow) {
        log.info("开始监控资金流水: {}", capitalFlow.getFlowId());
        RiskMonitorResult result = new RiskMonitorResult();
        result.setResultId(UUID.randomUUID().toString());
        result.setBusinessId(capitalFlow.getFlowId());
        result.setBusinessType("CAPITAL_FLOW");
        result.setMonitorTime(new Date());

        List<String> riskIndicators = new ArrayList<>();
        Map<String, Object> riskDetails = new HashMap<>();
        int riskScore = 0;

        if (capitalFlow.getAmount().compareTo(LARGE_AMOUNT_THRESHOLD) > 0) {
            riskIndicators.add("大额资金划转");
            riskDetails.put("划转金额", capitalFlow.getAmount());
            riskScore += 35;
        }

        if (isFrequentCapitalFlow(capitalFlow.getCustomerId())) {
            riskIndicators.add("频繁资金划转");
            riskScore += 25;
        }

        if (isCrossBorderFlow(capitalFlow)) {
            riskIndicators.add("跨境资金划转");
            riskScore += 45;
        }

        result.setRiskIndicators(riskIndicators);
        result.setRiskDetails(riskDetails);
        result.setRiskScore(riskScore);
        result.setRiskLevel(calculateRiskLevel(riskScore));
        result.setHasRisk(riskScore > 0);
        result.setNeedAlert(riskScore >= 30);
        result.setSuggestedActions(generateSuggestedActions(riskScore));

        log.info("资金流水监控完成，风险等级: {}", result.getRiskLevel());
        return result;
    }

    @Override
    public RiskMonitorResult monitorCustomer(Customer customer) {
        log.info("开始监控客户: {}", customer.getCustomerId());
        RiskMonitorResult result = new RiskMonitorResult();
        result.setResultId(UUID.randomUUID().toString());
        result.setBusinessId(customer.getCustomerId());
        result.setBusinessType("CUSTOMER");
        result.setMonitorTime(new Date());

        List<String> riskIndicators = new ArrayList<>();
        Map<String, Object> riskDetails = new HashMap<>();
        int riskScore = 0;

        if (customer.getIsBlacklisted()) {
            riskIndicators.add("黑名单客户");
            riskScore += 100;
        }

        if (customer.getIsPoliticallyExposed()) {
            riskIndicators.add("政治公众人物");
            riskScore += 50;
        }

        if (customer.getRiskLevel() != null && 
            (customer.getRiskLevel().getLevel() >= 4)) {
            riskIndicators.add("高风险等级客户");
            riskScore += 30;
        }

        result.setRiskIndicators(riskIndicators);
        result.setRiskDetails(riskDetails);
        result.setRiskScore(riskScore);
        result.setRiskLevel(calculateRiskLevel(riskScore));
        result.setHasRisk(riskScore > 0);
        result.setNeedAlert(riskScore >= 30);
        result.setSuggestedActions(generateSuggestedActions(riskScore));

        log.info("客户监控完成，风险等级: {}", result.getRiskLevel());
        return result;
    }

    @Override
    public RiskMonitorResult monitorAccount(Account account) {
        log.info("开始监控账户: {}", account.getAccountId());
        RiskMonitorResult result = new RiskMonitorResult();
        result.setResultId(UUID.randomUUID().toString());
        result.setBusinessId(account.getAccountId());
        result.setBusinessType("ACCOUNT");
        result.setMonitorTime(new Date());

        List<String> riskIndicators = new ArrayList<>();
        Map<String, Object> riskDetails = new HashMap<>();
        int riskScore = 0;

        if (account.getMarginRatio() != null && 
            account.getMarginRatio().compareTo(new BigDecimal("1.3")) < 0) {
            riskIndicators.add("维持担保比例过低");
            riskDetails.put("维持担保比例", account.getMarginRatio());
            riskScore += 40;
        }

        if ("FROZEN".equals(account.getAccountStatus())) {
            riskIndicators.add("账户冻结");
            riskScore += 60;
        }

        result.setRiskIndicators(riskIndicators);
        result.setRiskDetails(riskDetails);
        result.setRiskScore(riskScore);
        result.setRiskLevel(calculateRiskLevel(riskScore));
        result.setHasRisk(riskScore > 0);
        result.setNeedAlert(riskScore >= 30);
        result.setSuggestedActions(generateSuggestedActions(riskScore));

        log.info("账户监控完成，风险等级: {}", result.getRiskLevel());
        return result;
    }

    @Override
    public List<RiskAlert> getActiveAlerts(String branchId) {
        List<RiskAlert> alerts = new ArrayList<>();
        for (RiskAlert alert : alertStorage.values()) {
            if ((branchId == null || branchId.equals(alert.getBranchId())) && 
                "PENDING".equals(alert.getStatus())) {
                alerts.add(alert);
            }
        }
        return alerts;
    }

    @Override
    public List<RiskAlert> getAlertsByBusinessType(BusinessType businessType) {
        List<RiskAlert> alerts = new ArrayList<>();
        for (RiskAlert alert : alertStorage.values()) {
            if (alert.getBusinessType() == businessType) {
                alerts.add(alert);
            }
        }
        return alerts;
    }

    @Override
    public void handleAlert(Long alertId, String handler, String result, String comment) {
        RiskAlert alert = alertStorage.get(alertId);
        if (alert != null) {
            alert.setStatus("HANDLED");
            alert.setHandler(handler);
            alert.setHandleTime(new Date());
            alert.setHandleResult(result);
            alert.setHandleComment(comment);
            alert.setUpdateTime(new Date());
            log.info("告警已处理: {}", alertId);
        }
    }

    private RiskLevel calculateRiskLevel(int score) {
        if (score >= 80) return RiskLevel.HIGH;
        if (score >= 50) return RiskLevel.MEDIUM;
        if (score >= 20) return RiskLevel.LOW;
        return RiskLevel.MINIMAL;
    }

    private List<String> generateSuggestedActions(int score) {
        List<String> actions = new ArrayList<>();
        if (score >= 80) {
            actions.add("立即冻结账户");
            actions.add("上报监管部门");
            actions.add("启动全面调查");
        } else if (score >= 50) {
            actions.add("限制交易权限");
            actions.add("人工审核");
            actions.add("联系客户确认");
        } else if (score >= 30) {
            actions.add("加强监控");
            actions.add("记录风险事件");
        }
        return actions;
    }

    private void createAlert(Transaction transaction, RiskMonitorResult result) {
        RiskAlert alert = new RiskAlert();
        alert.setId(alertIdCounter++);
        alert.setAlertId("ALT-" + System.currentTimeMillis());
        alert.setBusinessId(transaction.getTransactionId());
        alert.setBusinessType(transaction.getBusinessType());
        alert.setRiskLevel(result.getRiskLevel());
        alert.setAlertTitle("交易风险告警 - " + transaction.getBusinessType().getDescription());
        alert.setAlertContent(String.join(", ", result.getRiskIndicators()));
        alert.setAlertReasons(result.getRiskIndicators());
        alert.setCustomerId(transaction.getCustomerId());
        alert.setAccountId(transaction.getAccountId());
        alert.setBranchId(transaction.getBranchId());
        alert.setStatus("PENDING");
        alert.setCreateTime(new Date());
        alert.setUpdateTime(new Date());
        
        alertStorage.put(alert.getId(), alert);
        log.warn("创建风险告警: {}", alert.getAlertId());
    }

    private boolean isAbnormalPriceDeviation(Transaction transaction) {
        return false;
    }

    private boolean isFrequentTrading(String customerId) {
        return false;
    }

    private boolean isOffHoursTrading(Transaction transaction) {
        return false;
    }

    private boolean isFrequentCapitalFlow(String customerId) {
        return false;
    }

    private boolean isCrossBorderFlow(CapitalFlow capitalFlow) {
        return false;
    }
}

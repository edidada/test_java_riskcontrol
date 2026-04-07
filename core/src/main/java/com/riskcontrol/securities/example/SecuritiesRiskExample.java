package com.riskcontrol.securities.example;

import com.riskcontrol.common.enums.BusinessType;
import com.riskcontrol.common.enums.CustomerRiskLevel;
import com.riskcontrol.common.enums.TransactionType;
import com.riskcontrol.securities.integration.impl.CounterSystemClient;
import com.riskcontrol.securities.model.*;
import com.riskcontrol.securities.model.aml.*;
import com.riskcontrol.securities.service.AmlMonitorService;
import com.riskcontrol.securities.service.RiskMonitorService;
import com.riskcontrol.securities.service.impl.AmlMonitorServiceImpl;
import com.riskcontrol.securities.service.impl.RiskMonitorServiceImpl;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
public class SecuritiesRiskExample {

    public static void main(String[] args) {
        log.info("===== 证券公司风险管控系统演示 =====");

        RiskMonitorService riskMonitorService = new RiskMonitorServiceImpl();
        AmlMonitorService amlMonitorService = new AmlMonitorServiceImpl();
        CounterSystemClient counterClient = new CounterSystemClient();

        log.info("\n===== 1. 客户风险监控演示 =====");
        Customer customer = counterClient.getCustomerFromCounter("CUST002");
        log.info("客户信息: {}", customer.getCustomerName());
        RiskMonitorResult customerResult = riskMonitorService.monitorCustomer(customer);
        log.info("客户风险监控结果 - 风险等级: {}, 风险分数: {}, 风险指标: {}",
            customerResult.getRiskLevel(),
            customerResult.getRiskScore(),
            customerResult.getRiskIndicators());

        log.info("\n===== 2. 大额交易监控演示 =====");
        Transaction largeTx = createLargeTransaction();
        log.info("大额交易 - 股票: {}, 金额: {}", largeTx.getStockName(), largeTx.getAmount());
        RiskMonitorResult txResult = riskMonitorService.monitorTransaction(largeTx);
        log.info("交易监控结果 - 风险等级: {}, 风险分数: {}, 是否告警: {}",
            txResult.getRiskLevel(),
            txResult.getRiskScore(),
            txResult.getNeedAlert());

        log.info("\n===== 3. 反洗钱 - 客户风险评级演示 =====");
        AmlCustomerRating rating = amlMonitorService.rateCustomer(customer);
        log.info("客户评级结果 - 客户: {}, 风险等级: {}, 评分: {}, 风险因子: {}",
            customer.getCustomerName(),
            rating.getRiskLevel(),
            rating.getRiskScore(),
            rating.getRiskFactors());

        log.info("\n===== 4. 反洗钱 - 大额交易识别演示 =====");
        CapitalFlow largeFlow = createLargeCapitalFlow();
        log.info("大额资金流水 - 金额: {}, 类型: {}", largeFlow.getAmount(), largeFlow.getFlowType());
        AmlLargeTransaction largeTransaction = amlMonitorService.checkLargeTransaction(largeFlow);
        if (largeTransaction != null) {
            log.info("识别到大额交易 - 报告ID: {}, 金额: {}, 状态: {}",
                largeTransaction.getReportId(),
                largeTransaction.getAmount(),
                largeTransaction.getReportStatus());
        }

        log.info("\n===== 5. 反洗钱 - 可疑交易分析演示 =====");
        List<CapitalFlow> suspiciousFlows = createSuspiciousCapitalFlows();
        log.info("可疑资金流水 - 笔数: {}", suspiciousFlows.size());
        AmlSuspiciousTransaction suspiciousTx = amlMonitorService.analyzeSuspiciousTransaction(suspiciousFlows, null);
        if (suspiciousTx != null) {
            log.info("识别到可疑交易 - 报告ID: {}, 总金额: {}, 可疑指标: {}",
                suspiciousTx.getReportId(),
                suspiciousTx.getTotalAmount(),
                suspiciousTx.getSuspiciousIndicators());
        }

        log.info("\n===== 6. 查询活跃告警 =====");
        List<RiskAlert> activeAlerts = riskMonitorService.getActiveAlerts(null);
        log.info("当前活跃告警数量: {}", activeAlerts.size());
        for (RiskAlert alert : activeAlerts) {
            log.info("  - 告警ID: {}, 业务类型: {}, 风险等级: {}, 标题: {}",
                alert.getAlertId(),
                alert.getBusinessType(),
                alert.getRiskLevel(),
                alert.getAlertTitle());
        }

        log.info("\n===== 演示完成 =====");
    }

    private static Transaction createLargeTransaction() {
        Transaction tx = new Transaction();
        tx.setTransactionId("TX" + System.currentTimeMillis());
        tx.setCustomerId("CUST001");
        tx.setAccountId("ACC001");
        tx.setStockCode("600519");
        tx.setStockName("贵州茅台");
        tx.setTransactionType(TransactionType.BUY);
        tx.setBusinessType(BusinessType.BROKERAGE);
        tx.setQuantity(new BigDecimal("10000"));
        tx.setPrice(new BigDecimal("1800"));
        tx.setAmount(new BigDecimal("18000000"));
        tx.setCommission(new BigDecimal("18000"));
        tx.setTradeTime(new Date());
        tx.setBranchId("BRANCH001");
        tx.setCreateTime(new Date());
        return tx;
    }

    private static CapitalFlow createLargeCapitalFlow() {
        CapitalFlow flow = new CapitalFlow();
        flow.setFlowId("FLOW" + System.currentTimeMillis());
        flow.setCustomerId("CUST001");
        flow.setAccountId("ACC001");
        flow.setFlowType(TransactionType.DEPOSIT);
        flow.setAmount(new BigDecimal("500000"));
        flow.setBeforeBalance(new BigDecimal("500000"));
        flow.setAfterBalance(new BigDecimal("1000000"));
        flow.setBankAccount("6222021234567890");
        flow.setBankName("工商银行");
        flow.setFlowDesc("银证转入");
        flow.setBusinessType("NORMAL");
        flow.setOccurTime(new Date());
        flow.setCreateTime(new Date());
        flow.setBranchId("BRANCH001");
        return flow;
    }

    private static List<CapitalFlow> createSuspiciousCapitalFlows() {
        List<CapitalFlow> flows = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            CapitalFlow flow = new CapitalFlow();
            flow.setFlowId("FLOW-SUSP-" + i + "-" + System.currentTimeMillis());
            flow.setCustomerId("CUST001");
            flow.setAccountId("ACC001");
            flow.setFlowType(i % 2 == 0 ? TransactionType.TRANSFER_IN : TransactionType.TRANSFER_OUT);
            flow.setAmount(new BigDecimal("180000"));
            flow.setOccurTime(new Date());
            flow.setCreateTime(new Date());
            flow.setBranchId("BRANCH001");
            flows.add(flow);
        }
        return flows;
    }
}

package com.riskcontrol.securities.service.impl;

import com.riskcontrol.common.enums.CustomerRiskLevel;
import com.riskcontrol.securities.model.CapitalFlow;
import com.riskcontrol.securities.model.Customer;
import com.riskcontrol.securities.model.Transaction;
import com.riskcontrol.securities.model.aml.*;
import com.riskcontrol.securities.service.AmlMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class AmlMonitorServiceImpl implements AmlMonitorService {

    private final Map<String, AmlCustomerRating> customerRatingMap = new ConcurrentHashMap<>();
    private final Map<Long, AmlLargeTransaction> largeTransactionMap = new ConcurrentHashMap<>();
    private final Map<Long, AmlSuspiciousTransaction> suspiciousTransactionMap = new ConcurrentHashMap<>();
    private final Map<Long, AmlRegulation> regulationMap = new ConcurrentHashMap<>();

    private long largeTxIdCounter = 1;
    private long suspiciousTxIdCounter = 1;
    private long regulationIdCounter = 1;

    private static final BigDecimal LARGE_TRANSACTION_THRESHOLD = new BigDecimal("200000");
    private static final BigDecimal LARGE_TRANSACTION_THRESHOLD_CASH = new BigDecimal("50000");

    @Override
    public AmlCustomerRating rateCustomer(Customer customer) {
        log.info("开始客户风险评级: {}", customer.getCustomerId());
        AmlCustomerRating rating = new AmlCustomerRating();
        rating.setId(System.currentTimeMillis());
        rating.setRatingId("RATING-" + System.currentTimeMillis());
        rating.setCustomerId(customer.getCustomerId());

        int score = calculateCustomerRiskScore(customer);
        CustomerRiskLevel riskLevel = determineRiskLevel(score);

        rating.setRiskScore(score);
        rating.setRiskLevel(riskLevel);
        rating.setRiskFactors(generateRiskFactors(customer, score));
        rating.setRatingMethod("综合评分法");
        rating.setRatingDate(new Date());
        rating.setValidFrom(new Date());
        rating.setValidTo(addMonths(new Date(), 6));
        rating.setStatus("ACTIVE");
        rating.setCreateTime(new Date());
        rating.setUpdateTime(new Date());

        customerRatingMap.put(customer.getCustomerId(), rating);
        log.info("客户风险评级完成，客户: {}, 风险等级: {}, 评分: {}", 
            customer.getCustomerId(), riskLevel, score);
        return rating;
    }

    @Override
    public AmlCustomerRating getCustomerRating(String customerId) {
        return customerRatingMap.get(customerId);
    }

    @Override
    public List<AmlCustomerRating> getCustomerRatingHistory(String customerId) {
        AmlCustomerRating current = customerRatingMap.get(customerId);
        return current != null ? Collections.singletonList(current) : Collections.emptyList();
    }

    @Override
    public AmlLargeTransaction checkLargeTransaction(CapitalFlow capitalFlow) {
        log.info("检查大额资金流水: {}", capitalFlow.getFlowId());
        BigDecimal threshold = isCashTransaction(capitalFlow) ? 
            LARGE_TRANSACTION_THRESHOLD_CASH : LARGE_TRANSACTION_THRESHOLD;

        if (capitalFlow.getAmount().compareTo(threshold) >= 0) {
            AmlLargeTransaction largeTx = new AmlLargeTransaction();
            largeTx.setId(largeTxIdCounter++);
            largeTx.setReportId("LARGE-" + System.currentTimeMillis());
            largeTx.setCustomerId(capitalFlow.getCustomerId());
            largeTx.setCapitalFlowId(capitalFlow.getFlowId());
            largeTx.setAmount(capitalFlow.getAmount());
            largeTx.setCurrency("CNY");
            largeTx.setTransactionType(capitalFlow.getFlowType().getCode());
            largeTx.setTransactionDate(capitalFlow.getOccurTime());
            largeTx.setBusinessType(capitalFlow.getBusinessType());
            largeTx.setBranchId(capitalFlow.getBranchId());
            largeTx.setIsReported(false);
            largeTx.setReportStatus("PENDING");
            largeTx.setCreateTime(new Date());
            largeTx.setUpdateTime(new Date());

            largeTransactionMap.put(largeTx.getId(), largeTx);
            log.warn("发现大额交易: {}, 金额: {}", largeTx.getReportId(), largeTx.getAmount());
            return largeTx;
        }
        return null;
    }

    @Override
    public AmlLargeTransaction checkLargeTransaction(Transaction transaction) {
        log.info("检查大额交易: {}", transaction.getTransactionId());
        if (transaction.getAmount().compareTo(LARGE_TRANSACTION_THRESHOLD) >= 0) {
            AmlLargeTransaction largeTx = new AmlLargeTransaction();
            largeTx.setId(largeTxIdCounter++);
            largeTx.setReportId("LARGE-" + System.currentTimeMillis());
            largeTx.setCustomerId(transaction.getCustomerId());
            largeTx.setTransactionId(transaction.getTransactionId());
            largeTx.setAmount(transaction.getAmount());
            largeTx.setCurrency("CNY");
            largeTx.setTransactionType(transaction.getTransactionType().getCode());
            largeTx.setTransactionDate(transaction.getTradeTime());
            largeTx.setBusinessType(transaction.getBusinessType().getCode());
            largeTx.setBranchId(transaction.getBranchId());
            largeTx.setIsReported(false);
            largeTx.setReportStatus("PENDING");
            largeTx.setCreateTime(new Date());
            largeTx.setUpdateTime(new Date());

            largeTransactionMap.put(largeTx.getId(), largeTx);
            log.warn("发现大额交易: {}, 金额: {}", largeTx.getReportId(), largeTx.getAmount());
            return largeTx;
        }
        return null;
    }

    @Override
    public List<AmlLargeTransaction> getLargeTransactions(String branchId, String status) {
        List<AmlLargeTransaction> result = new ArrayList<>();
        for (AmlLargeTransaction tx : largeTransactionMap.values()) {
            boolean branchMatch = branchId == null || branchId.equals(tx.getBranchId());
            boolean statusMatch = status == null || status.equals(tx.getReportStatus());
            if (branchMatch && statusMatch) {
                result.add(tx);
            }
        }
        return result;
    }

    @Override
    public AmlSuspiciousTransaction analyzeSuspiciousTransaction(List<CapitalFlow> capitalFlows, List<Transaction> transactions) {
        log.info("分析可疑交易");
        List<String> suspiciousIndicators = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<String> flowIds = new ArrayList<>();
        List<String> txIds = new ArrayList<>();
        String customerId = null;

        if (capitalFlows != null && !capitalFlows.isEmpty()) {
            customerId = capitalFlows.get(0).getCustomerId();
            for (CapitalFlow flow : capitalFlows) {
                totalAmount = totalAmount.add(flow.getAmount());
                flowIds.add(flow.getFlowId());
            }
        }

        if (transactions != null && !transactions.isEmpty()) {
            if (customerId == null) {
                customerId = transactions.get(0).getCustomerId();
            }
            for (Transaction tx : transactions) {
                totalAmount = totalAmount.add(tx.getAmount());
                txIds.add(tx.getTransactionId());
            }
        }

        if (isStructuredTransaction(capitalFlows, transactions)) {
            suspiciousIndicators.add("拆分交易规避大额监测");
        }

        if (isFrequentTransfers(capitalFlows)) {
            suspiciousIndicators.add("频繁资金划转");
        }

        if (isUnusualTradingPattern(transactions)) {
            suspiciousIndicators.add("异常交易模式");
        }

        if (isQuickTurnover(capitalFlows, transactions)) {
            suspiciousIndicators.add("资金快进快出");
        }

        if (!suspiciousIndicators.isEmpty()) {
            AmlSuspiciousTransaction suspiciousTx = new AmlSuspiciousTransaction();
            suspiciousTx.setId(suspiciousTxIdCounter++);
            suspiciousTx.setReportId("SUSP-" + System.currentTimeMillis());
            suspiciousTx.setCustomerId(customerId);
            suspiciousTx.setCapitalFlowIds(flowIds);
            suspiciousTx.setTransactionIds(txIds);
            suspiciousTx.setTotalAmount(totalAmount);
            suspiciousTx.setSuspiciousType("综合可疑");
            suspiciousTx.setSuspiciousDescription(String.join("; ", suspiciousIndicators));
            suspiciousTx.setSuspiciousIndicators(suspiciousIndicators);
            suspiciousTx.setRiskLevel("HIGH");
            if (capitalFlows != null && !capitalFlows.isEmpty()) {
                suspiciousTx.setBranchId(capitalFlows.get(0).getBranchId());
            } else if (transactions != null && !transactions.isEmpty()) {
                suspiciousTx.setBranchId(transactions.get(0).getBranchId());
            }
            suspiciousTx.setIsReported(false);
            suspiciousTx.setReportStatus("PENDING");
            suspiciousTx.setCreateTime(new Date());
            suspiciousTx.setUpdateTime(new Date());

            suspiciousTransactionMap.put(suspiciousTx.getId(), suspiciousTx);
            log.warn("发现可疑交易: {}, 可疑指标: {}", suspiciousTx.getReportId(), suspiciousIndicators);
            return suspiciousTx;
        }

        return null;
    }

    @Override
    public List<AmlSuspiciousTransaction> getSuspiciousTransactions(String branchId, String status) {
        List<AmlSuspiciousTransaction> result = new ArrayList<>();
        for (AmlSuspiciousTransaction tx : suspiciousTransactionMap.values()) {
            boolean branchMatch = branchId == null || branchId.equals(tx.getBranchId());
            boolean statusMatch = status == null || status.equals(tx.getReportStatus());
            if (branchMatch && statusMatch) {
                result.add(tx);
            }
        }
        return result;
    }

    @Override
    public void reportLargeTransaction(Long id, String reporter) {
        AmlLargeTransaction tx = largeTransactionMap.get(id);
        if (tx != null) {
            tx.setIsReported(true);
            tx.setReportDate(new Date());
            tx.setReportStatus("REPORTED");
            tx.setUpdateTime(new Date());
            log.info("大额交易已上报: {}, 上报人: {}", id, reporter);
        }
    }

    @Override
    public void reportSuspiciousTransaction(Long id, String reporter) {
        AmlSuspiciousTransaction tx = suspiciousTransactionMap.get(id);
        if (tx != null) {
            tx.setIsReported(true);
            tx.setReportDate(new Date());
            tx.setReportStatus("REPORTED");
            tx.setUpdateTime(new Date());
            log.info("可疑交易已上报: {}, 上报人: {}", id, reporter);
        }
    }

    @Override
    public void investigateSuspiciousTransaction(Long id, String investigator, String result, String comment) {
        AmlSuspiciousTransaction tx = suspiciousTransactionMap.get(id);
        if (tx != null) {
            tx.setInvestigator(investigator);
            tx.setInvestigateDate(new Date());
            tx.setInvestigateResult(result);
            tx.setInvestigateComment(comment);
            tx.setReportStatus("INVESTIGATED");
            tx.setUpdateTime(new Date());
            log.info("可疑交易已调查: {}, 调查人: {}, 结果: {}", id, investigator, result);
        }
    }

    @Override
    public AmlRegulation createRegulation(AmlRegulation regulation) {
        regulation.setId(regulationIdCounter++);
        regulation.setRegulationId("REG-" + System.currentTimeMillis());
        regulation.setCreateTime(new Date());
        regulation.setUpdateTime(new Date());
        regulationMap.put(regulation.getId(), regulation);
        log.info("创建反洗钱制度: {}", regulation.getRegulationName());
        return regulation;
    }

    @Override
    public AmlRegulation updateRegulation(AmlRegulation regulation) {
        AmlRegulation existing = regulationMap.get(regulation.getId());
        if (existing != null) {
            regulation.setUpdateTime(new Date());
            regulationMap.put(regulation.getId(), regulation);
            log.info("更新反洗钱制度: {}", regulation.getRegulationName());
        }
        return regulation;
    }

    @Override
    public List<AmlRegulation> getAllRegulations() {
        return new ArrayList<>(regulationMap.values());
    }

    @Override
    public AmlRegulation getRegulationById(Long id) {
        return regulationMap.get(id);
    }

    private int calculateCustomerRiskScore(Customer customer) {
        int score = 0;

        if (customer.getIsPoliticallyExposed()) {
            score += 40;
        }

        if (customer.getIsBlacklisted()) {
            score += 100;
        }

        if (customer.getOccupation() != null && 
            ("金融".equals(customer.getOccupation()) || "政府".equals(customer.getOccupation()))) {
            score += 15;
        }

        if (customer.getCountry() != null && !"中国".equals(customer.getCountry())) {
            score += 20;
        }

        if (customer.getTotalAssets() != null && 
            customer.getTotalAssets().compareTo(new BigDecimal("10000000")) > 0) {
            score += 10;
        }

        return Math.min(score, 100);
    }

    private CustomerRiskLevel determineRiskLevel(int score) {
        if (score >= 70) return CustomerRiskLevel.HIGH;
        if (score >= 50) return CustomerRiskLevel.MEDIUM_HIGH;
        if (score >= 30) return CustomerRiskLevel.MEDIUM;
        if (score >= 15) return CustomerRiskLevel.MEDIUM_LOW;
        return CustomerRiskLevel.LOW;
    }

    private String generateRiskFactors(Customer customer, int score) {
        List<String> factors = new ArrayList<>();
        if (customer.getIsPoliticallyExposed()) factors.add("政治公众人物");
        if (customer.getIsBlacklisted()) factors.add("黑名单");
        if (customer.getCountry() != null && !"中国".equals(customer.getCountry())) 
            factors.add("境外客户");
        return String.join(",", factors);
    }

    private boolean isCashTransaction(CapitalFlow capitalFlow) {
        return "CASH".equals(capitalFlow.getChannel());
    }

    private boolean isStructuredTransaction(List<CapitalFlow> capitalFlows, List<Transaction> transactions) {
        return capitalFlows != null && capitalFlows.size() >= 5;
    }

    private boolean isFrequentTransfers(List<CapitalFlow> capitalFlows) {
        return capitalFlows != null && capitalFlows.size() >= 10;
    }

    private boolean isUnusualTradingPattern(List<Transaction> transactions) {
        return transactions != null && transactions.size() >= 20;
    }

    private boolean isQuickTurnover(List<CapitalFlow> capitalFlows, List<Transaction> transactions) {
        return capitalFlows != null && capitalFlows.size() >= 3;
    }

    private Date addMonths(Date date, int months) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MONTH, months);
        return cal.getTime();
    }
}

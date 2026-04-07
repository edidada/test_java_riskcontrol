package com.riskcontrol.securities.integration.impl;

import com.riskcontrol.common.enums.CustomerRiskLevel;
import com.riskcontrol.common.enums.TransactionType;
import com.riskcontrol.securities.integration.ExternalSystemClient;
import com.riskcontrol.securities.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class CounterSystemClient implements ExternalSystemClient {

    private final Map<String, Customer> customerStorage = new ConcurrentHashMap<>();
    private final Map<String, Account> accountStorage = new ConcurrentHashMap<>();
    private final Map<String, Transaction> transactionStorage = new ConcurrentHashMap<>();
    private final Map<String, CapitalFlow> capitalFlowStorage = new ConcurrentHashMap<>();
    private final Map<String, StockPosition> positionStorage = new ConcurrentHashMap<>();

    public CounterSystemClient() {
        initSampleData();
    }

    private void initSampleData() {
        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setCustomerId("CUST001");
        customer1.setCustomerName("张三");
        customer1.setIdCardNo("110101199001011234");
        customer1.setPhone("13800138000");
        customer1.setOccupation("企业高管");
        customer1.setIndustry("金融");
        customer1.setBranchId("BRANCH001");
        customer1.setBranchName("北京营业部");
        customer1.setAccountManager("客户经理A");
        customer1.setOpenDate(new Date());
        customer1.setRiskLevel(CustomerRiskLevel.MEDIUM);
        customer1.setRiskScore(45);
        customer1.setTotalAssets(new BigDecimal("5000000"));
        customer1.setNetAssets(new BigDecimal("4800000"));
        customer1.setIsBlacklisted(false);
        customer1.setIsPoliticallyExposed(false);
        customer1.setCountry("中国");
        customer1.setProvince("北京");
        customer1.setCity("北京");
        customer1.setCreateTime(new Date());
        customerStorage.put(customer1.getCustomerId(), customer1);

        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setCustomerId("CUST002");
        customer2.setCustomerName("李四");
        customer2.setIdCardNo("310101198505055678");
        customer2.setPhone("13900139000");
        customer2.setOccupation("政府官员");
        customer2.setIndustry("政府");
        customer2.setBranchId("BRANCH002");
        customer2.setBranchName("上海营业部");
        customer2.setAccountManager("客户经理B");
        customer2.setOpenDate(new Date());
        customer2.setRiskLevel(CustomerRiskLevel.HIGH);
        customer2.setRiskScore(75);
        customer2.setTotalAssets(new BigDecimal("20000000"));
        customer2.setNetAssets(new BigDecimal("19500000"));
        customer2.setIsBlacklisted(false);
        customer2.setIsPoliticallyExposed(true);
        customer2.setCountry("中国");
        customer2.setProvince("上海");
        customer2.setCity("上海");
        customer2.setCreateTime(new Date());
        customerStorage.put(customer2.getCustomerId(), customer2);

        Account account1 = new Account();
        account1.setId(1L);
        account1.setAccountId("ACC001");
        account1.setCustomerId("CUST001");
        account1.setAccountType("NORMAL");
        account1.setAccountStatus("NORMAL");
        account1.setTotalBalance(new BigDecimal("1000000"));
        account1.setAvailableBalance(new BigDecimal("800000"));
        account1.setFrozenBalance(new BigDecimal("200000"));
        account1.setSecurityValue(new BigDecimal("3800000"));
        account1.setTotalAssets(new BigDecimal("4800000"));
        account1.setBranchId("BRANCH001");
        account1.setOpenDate(new Date());
        account1.setCreateTime(new Date());
        accountStorage.put(account1.getAccountId(), account1);
    }

    @Override
    public Customer getCustomerFromCounter(String customerId) {
        log.info("从柜台系统获取客户信息: {}", customerId);
        return customerStorage.get(customerId);
    }

    @Override
    public List<Customer> getAllCustomersFromCounter() {
        log.info("从柜台系统获取所有客户信息");
        return new ArrayList<>(customerStorage.values());
    }

    @Override
    public List<CapitalFlow> getCapitalFlowsFromCounter(String customerId, String startDate, String endDate) {
        log.info("从柜台系统获取客户资金流水: {}, {} - {}", customerId, startDate, endDate);
        List<CapitalFlow> result = new ArrayList<>();
        for (CapitalFlow flow : capitalFlowStorage.values()) {
            if (flow.getCustomerId().equals(customerId)) {
                result.add(flow);
            }
        }
        return result;
    }

    @Override
    public List<CapitalFlow> getAllCapitalFlowsFromCounter(String startDate, String endDate) {
        log.info("从柜台系统获取所有资金流水: {} - {}", startDate, endDate);
        return new ArrayList<>(capitalFlowStorage.values());
    }

    @Override
    public List<CustomerModifyRecord> getCustomerModifyRecords(String customerId, String startDate, String endDate) {
        log.info("从柜台系统获取客户修改记录: {}, {} - {}", customerId, startDate, endDate);
        return new ArrayList<>();
    }

    @Override
    public Account getAccountFromCounter(String accountId) {
        log.info("从柜台系统获取账户信息: {}", accountId);
        return accountStorage.get(accountId);
    }

    @Override
    public List<Account> getAccountsFromCounter(String customerId) {
        log.info("从柜台系统获取客户账户列表: {}", customerId);
        List<Account> result = new ArrayList<>();
        for (Account account : accountStorage.values()) {
            if (account.getCustomerId().equals(customerId)) {
                result.add(account);
            }
        }
        return result;
    }

    @Override
    public Transaction getTransactionFromCounter(String transactionId) {
        log.info("从柜台系统获取交易信息: {}", transactionId);
        return transactionStorage.get(transactionId);
    }

    @Override
    public List<Transaction> getTransactionsFromCounter(String customerId, String startDate, String endDate) {
        log.info("从柜台系统获取客户交易记录: {}, {} - {}", customerId, startDate, endDate);
        List<Transaction> result = new ArrayList<>();
        for (Transaction tx : transactionStorage.values()) {
            if (tx.getCustomerId().equals(customerId)) {
                result.add(tx);
            }
        }
        return result;
    }

    @Override
    public List<StockPosition> getStockPositionsFromCounter(String customerId) {
        log.info("从柜台系统获取客户持仓: {}", customerId);
        List<StockPosition> result = new ArrayList<>();
        for (StockPosition pos : positionStorage.values()) {
            if (pos.getCustomerId().equals(customerId)) {
                result.add(pos);
            }
        }
        return result;
    }

    @Override
    public String getSystemName() {
        return "柜台业务系统";
    }

    public void addCapitalFlow(CapitalFlow flow) {
        capitalFlowStorage.put(flow.getFlowId(), flow);
    }

    public void addTransaction(Transaction tx) {
        transactionStorage.put(tx.getTransactionId(), tx);
    }
}

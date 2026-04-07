package com.riskcontrol.securities.integration;

import com.riskcontrol.securities.model.*;

import java.util.List;

public interface ExternalSystemClient {

    Customer getCustomerFromCounter(String customerId);

    List<Customer> getAllCustomersFromCounter();

    List<CapitalFlow> getCapitalFlowsFromCounter(String customerId, String startDate, String endDate);

    List<CapitalFlow> getAllCapitalFlowsFromCounter(String startDate, String endDate);

    List<CustomerModifyRecord> getCustomerModifyRecords(String customerId, String startDate, String endDate);

    Account getAccountFromCounter(String accountId);

    List<Account> getAccountsFromCounter(String customerId);

    Transaction getTransactionFromCounter(String transactionId);

    List<Transaction> getTransactionsFromCounter(String customerId, String startDate, String endDate);

    List<StockPosition> getStockPositionsFromCounter(String customerId);

    String getSystemName();
}

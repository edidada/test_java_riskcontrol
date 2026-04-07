package com.riskcontrol.securities.service;

import com.riskcontrol.securities.model.CapitalFlow;
import com.riskcontrol.securities.model.Customer;
import com.riskcontrol.securities.model.Transaction;
import com.riskcontrol.securities.model.aml.*;

import java.util.List;

public interface AmlMonitorService {

    AmlCustomerRating rateCustomer(Customer customer);

    AmlCustomerRating getCustomerRating(String customerId);

    List<AmlCustomerRating> getCustomerRatingHistory(String customerId);

    AmlLargeTransaction checkLargeTransaction(CapitalFlow capitalFlow);

    AmlLargeTransaction checkLargeTransaction(Transaction transaction);

    List<AmlLargeTransaction> getLargeTransactions(String branchId, String status);

    AmlSuspiciousTransaction analyzeSuspiciousTransaction(List<CapitalFlow> capitalFlows, List<Transaction> transactions);

    List<AmlSuspiciousTransaction> getSuspiciousTransactions(String branchId, String status);

    void reportLargeTransaction(Long id, String reporter);

    void reportSuspiciousTransaction(Long id, String reporter);

    void investigateSuspiciousTransaction(Long id, String investigator, String result, String comment);

    AmlRegulation createRegulation(AmlRegulation regulation);

    AmlRegulation updateRegulation(AmlRegulation regulation);

    List<AmlRegulation> getAllRegulations();

    AmlRegulation getRegulationById(Long id);
}

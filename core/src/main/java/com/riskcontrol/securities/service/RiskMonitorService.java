package com.riskcontrol.securities.service;

import com.riskcontrol.common.enums.BusinessType;
import com.riskcontrol.securities.model.*;

import java.util.List;

public interface RiskMonitorService {

    RiskMonitorResult monitorTransaction(Transaction transaction);

    RiskMonitorResult monitorCapitalFlow(CapitalFlow capitalFlow);

    RiskMonitorResult monitorCustomer(Customer customer);

    RiskMonitorResult monitorAccount(Account account);

    List<RiskAlert> getActiveAlerts(String branchId);

    List<RiskAlert> getAlertsByBusinessType(BusinessType businessType);

    void handleAlert(Long alertId, String handler, String result, String comment);
}

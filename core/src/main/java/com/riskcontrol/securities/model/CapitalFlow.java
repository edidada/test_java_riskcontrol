package com.riskcontrol.securities.model;

import com.riskcontrol.common.enums.TransactionType;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class CapitalFlow implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String flowId;
    private String customerId;
    private String accountId;
    private TransactionType flowType;
    private BigDecimal amount;
    private BigDecimal beforeBalance;
    private BigDecimal afterBalance;
    private BigDecimal beforeAvailable;
    private BigDecimal afterAvailable;
    private String bankAccount;
    private String bankName;
    private String counterpartyAccount;
    private String counterpartyName;
    private String flowDesc;
    private String businessType;
    private String referenceNo;
    private String channel;
    private Date occurTime;
    private Date createTime;
    private String operator;
    private String branchId;
}

package com.riskcontrol.securities.model;

import com.riskcontrol.common.enums.BusinessType;
import com.riskcontrol.common.enums.TransactionType;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String transactionId;
    private String customerId;
    private String accountId;
    private String stockCode;
    private String stockName;
    private TransactionType transactionType;
    private BusinessType businessType;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal amount;
    private BigDecimal commission;
    private BigDecimal tax;
    private String exchange;
    private String orderNo;
    private String batchNo;
    private Date tradeTime;
    private Date settlementDate;
    private String branchId;
    private String ipAddress;
    private String macAddress;
    private String deviceId;
    private String tradeChannel;
    private String counterpartyId;
    private String counterpartyName;
    private String remark;
    private Date createTime;
}

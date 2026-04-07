package com.riskcontrol.securities.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String accountId;
    private String customerId;
    private String accountType;
    private String accountStatus;
    private BigDecimal totalBalance;
    private BigDecimal availableBalance;
    private BigDecimal frozenBalance;
    private BigDecimal securityValue;
    private BigDecimal totalAssets;
    private BigDecimal marginRatio;
    private BigDecimal maintenanceMargin;
    private String branchId;
    private Date openDate;
    private Date lastUpdateDate;
    private Date createTime;
    private Date updateTime;
}

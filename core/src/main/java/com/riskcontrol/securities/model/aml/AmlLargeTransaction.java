package com.riskcontrol.securities.model.aml;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class AmlLargeTransaction implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String reportId;
    private String customerId;
    private String transactionId;
    private String capitalFlowId;
    private BigDecimal amount;
    private String currency;
    private String transactionType;
    private Date transactionDate;
    private String businessType;
    private String branchId;
    private Boolean isReported;
    private Date reportDate;
    private String reportStatus;
    private String remark;
    private Date createTime;
    private Date updateTime;
}

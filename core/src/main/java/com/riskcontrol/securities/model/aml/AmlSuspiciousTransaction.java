package com.riskcontrol.securities.model.aml;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class AmlSuspiciousTransaction implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String reportId;
    private String customerId;
    private List<String> transactionIds;
    private List<String> capitalFlowIds;
    private BigDecimal totalAmount;
    private String suspiciousType;
    private String suspiciousDescription;
    private List<String> suspiciousIndicators;
    private String riskLevel;
    private String branchId;
    private String investigator;
    private Date investigateDate;
    private String investigateResult;
    private String investigateComment;
    private Boolean isReported;
    private Date reportDate;
    private String reportStatus;
    private String remark;
    private Date createTime;
    private Date updateTime;
}

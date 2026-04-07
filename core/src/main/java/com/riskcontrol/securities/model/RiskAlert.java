package com.riskcontrol.securities.model;

import com.riskcontrol.common.enums.BusinessType;
import com.riskcontrol.common.enums.RiskLevel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class RiskAlert implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String alertId;
    private String businessId;
    private BusinessType businessType;
    private RiskLevel riskLevel;
    private String alertTitle;
    private String alertContent;
    private List<String> alertReasons;
    private String customerId;
    private String accountId;
    private String branchId;
    private String status;
    private String handler;
    private Date handleTime;
    private String handleResult;
    private String handleComment;
    private Date createTime;
    private Date updateTime;
}

package com.riskcontrol.securities.model;

import com.riskcontrol.common.enums.CustomerRiskLevel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String customerId;
    private String customerName;
    private String idCardNo;
    private String phone;
    private String email;
    private String address;
    private String occupation;
    private String industry;
    private String customerType;
    private String branchId;
    private String branchName;
    private String accountManager;
    private Date openDate;
    private Date lastTradeDate;
    private CustomerRiskLevel riskLevel;
    private Integer riskScore;
    private BigDecimal totalAssets;
    private BigDecimal netAssets;
    private Boolean isBlacklisted;
    private Boolean isWhitelisted;
    private Boolean isPoliticallyExposed;
    private String country;
    private String province;
    private String city;
    private Date createTime;
    private Date updateTime;
    private List<CustomerModifyRecord> modifyRecords;
}

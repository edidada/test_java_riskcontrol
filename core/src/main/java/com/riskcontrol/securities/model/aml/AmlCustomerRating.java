package com.riskcontrol.securities.model.aml;

import com.riskcontrol.common.enums.CustomerRiskLevel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class AmlCustomerRating implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String customerId;
    private String ratingId;
    private CustomerRiskLevel riskLevel;
    private Integer riskScore;
    private String riskFactors;
    private String ratingMethod;
    private String rater;
    private Date ratingDate;
    private Date validFrom;
    private Date validTo;
    private String status;
    private String remark;
    private Date createTime;
    private Date updateTime;
}

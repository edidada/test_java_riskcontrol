package com.riskcontrol.securities.model;

import com.riskcontrol.common.enums.RiskLevel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
public class RiskMonitorResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String resultId;
    private String businessId;
    private String businessType;
    private RiskLevel riskLevel;
    private Integer riskScore;
    private Boolean hasRisk;
    private Boolean needAlert;
    private List<String> riskIndicators;
    private Map<String, Object> riskDetails;
    private List<String> suggestedActions;
    private String monitorRule;
    private Date monitorTime;
    private String monitorBy;
}

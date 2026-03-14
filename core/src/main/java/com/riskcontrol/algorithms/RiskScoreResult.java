package com.riskcontrol.algorithms;

import lombok.Data;

import java.io.Serializable;

@Data
public class RiskScoreResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;

    private String orderId;

    private Integer totalScore;

    private Integer fraudScore;

    private Integer moneyLaunderingScore;

    private Integer sanctionsScore;

    private Integer reputationScore;

    private Integer behaviorScore;

    private Integer anomalyScore;

    private Integer correlationScore;

    private String level;

    private String reason;

    private String modelVersion;

    private Long calculateTime;
}

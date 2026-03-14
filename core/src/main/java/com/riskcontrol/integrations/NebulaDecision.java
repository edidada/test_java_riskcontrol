package com.riskcontrol.integrations;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class NebulaDecision implements Serializable {

    private static final long serialVersionUID = 1L;

    private String eventId;

    private String decision;

    private String reason;

    private Integer score;

    private List<String> triggeredRules;

    private List<String> actions;

    private Long executeTime;

    private String metadata;
}

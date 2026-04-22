package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CaseAssignRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String assignee;

    private String operatorId;

    private String comment;
}

package com.riskcontrol.rules.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class RuleAction implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;

    private String name;

    private String type;

    private String value;

    private String description;

    private Integer priority;
}

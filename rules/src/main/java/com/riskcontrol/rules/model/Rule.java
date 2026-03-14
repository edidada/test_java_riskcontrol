package com.riskcontrol.rules.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class Rule implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String code;

    private String name;

    private String type;

    private String expression;

    private Integer score;

    private Integer priority;

    private Integer status;

    private String description;

    private String createBy;

    private Date createTime;

    private String updateBy;

    private Date updateTime;

    private List<String> tags;

    private List<String> conditions;

    private List<RuleAction> actions;
}

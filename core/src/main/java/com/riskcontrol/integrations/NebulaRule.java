package com.riskcontrol.integrations;

import lombok.Data;

import java.io.Serializable;

@Data
public class NebulaRule implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String code;

    private String type;

    private String description;

    private String condition;

    private String action;

    private Integer priority;

    private Integer status;

    private String createBy;

    private String updateBy;

    private Long createTime;

    private Long updateTime;

    private String tags;

    private String metadata;
}

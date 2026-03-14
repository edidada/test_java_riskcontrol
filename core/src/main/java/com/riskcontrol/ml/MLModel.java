package com.riskcontrol.ml;

import lombok.Data;

import java.io.Serializable;

@Data
public class MLModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String name;

    private String type;

    private String version;

    private String description;

    private String algorithm;

    private Integer inputFeatures;

    private Integer outputClasses;

    private Double accuracy;

    private Double precision;

    private Double recall;

    private Double f1Score;

    private String status;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;

    private String modelPath;

    private String metadata;
}

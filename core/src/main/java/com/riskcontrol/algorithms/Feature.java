package com.riskcontrol.algorithms;

import lombok.Data;

import java.io.Serializable;

@Data
public class Feature implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private String value;

    private Double weight;

    private String description;
}

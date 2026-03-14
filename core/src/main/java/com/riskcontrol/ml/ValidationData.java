package com.riskcontrol.ml;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ValidationData implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Double> features;

    private String expectedLabel;

    private String actualLabel;

    private Boolean correct;

    private Double confidence;
}

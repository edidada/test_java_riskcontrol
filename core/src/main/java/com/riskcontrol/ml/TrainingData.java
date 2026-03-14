package com.riskcontrol.ml;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class TrainingData implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Double> features;

    private String label;

    private Double weight;

    private String description;
}

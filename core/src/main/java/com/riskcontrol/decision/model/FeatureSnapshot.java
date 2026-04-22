package com.riskcontrol.decision.model;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
public class FeatureSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    private String featureVersion;

    private Map<String, Object> features = new HashMap<>();
}

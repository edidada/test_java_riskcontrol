package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class DecisionBatchEvaluateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<DecisionEvaluateRequest> items = new ArrayList<DecisionEvaluateRequest>();
}

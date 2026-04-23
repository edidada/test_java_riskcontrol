package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class DecisionBatchEvaluateResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private int totalCount;

    private int passCount;

    private int reviewCount;

    private int rejectCount;

    private int blockCount;

    private int freezeCount;

    private List<DecisionBatchEvaluateItemResponse> results = new ArrayList<DecisionBatchEvaluateItemResponse>();
}

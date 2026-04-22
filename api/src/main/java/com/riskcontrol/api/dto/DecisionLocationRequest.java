package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class DecisionLocationRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String country;

    private String province;

    private String city;

    private Double latitude;

    private Double longitude;
}

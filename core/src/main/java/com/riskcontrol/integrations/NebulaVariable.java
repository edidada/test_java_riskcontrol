package com.riskcontrol.integrations;

import lombok.Data;

import java.io.Serializable;

@Data
public class NebulaVariable implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private String value;

    private String type;

    private String description;
}

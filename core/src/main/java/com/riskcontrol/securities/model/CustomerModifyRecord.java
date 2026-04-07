package com.riskcontrol.securities.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class CustomerModifyRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String customerId;
    private String fieldName;
    private String oldValue;
    private String newValue;
    private String operator;
    private Date modifyTime;
    private String modifyReason;
}

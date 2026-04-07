package com.riskcontrol.securities.model.aml;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class AmlRegulation implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String regulationId;
    private String regulationName;
    private String regulationType;
    private String regulationContent;
    private String issuingAuthority;
    private Date issueDate;
    private Date effectiveDate;
    private String status;
    private String version;
    private String operator;
    private Date createTime;
    private Date updateTime;
    private String remark;
}

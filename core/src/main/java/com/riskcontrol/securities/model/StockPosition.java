package com.riskcontrol.securities.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class StockPosition implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String customerId;
    private String accountId;
    private String stockCode;
    private String stockName;
    private String exchange;
    private BigDecimal totalQuantity;
    private BigDecimal availableQuantity;
    private BigDecimal frozenQuantity;
    private BigDecimal costPrice;
    private BigDecimal currentPrice;
    private BigDecimal marketValue;
    private BigDecimal profitLoss;
    private BigDecimal profitLossRatio;
    private Date firstBuyDate;
    private Date lastTradeDate;
    private Date createTime;
    private Date updateTime;
}

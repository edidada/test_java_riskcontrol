package com.riskcontrol.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TransactionType {

    BUY("buy", "买入"),
    SELL("sell", "卖出"),
    DEPOSIT("deposit", "存入"),
    WITHDRAW("withdraw", "取出"),
    TRANSFER_IN("transfer_in", "转入"),
    TRANSFER_OUT("transfer_out", "转出"),
    MARGIN("margin", "融资"),
    SHORT_SELL("short_sell", "融券");

    private final String code;
    private final String description;
}

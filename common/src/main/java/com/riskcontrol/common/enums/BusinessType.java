package com.riskcontrol.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BusinessType {

    BROKERAGE("brokerage", "普通经纪业务"),
    STOCK_OPTION("stock_option", "个股期权"),
    HK_STOCK_CONNECT("hk_stock_connect", "港股通"),
    STOCK_TRANSFER("stock_transfer", "股转"),
    ANTI_MONEY_LAUNDERING("anti_money_laundering", "反洗钱"),
    GEM("gem", "创业板"),
    OTC("otc", "OTC"),
    FINANCIAL_PRODUCT_AGENCY("financial_product_agency", "多金融产品代销"),
    OPEN_END_FUND("open_end_fund", "开放式基金"),
    MARGIN_TRADING("margin_trading", "融资融券"),
    QUOTED_REPO("quoted_repo", "报价回购"),
    AGREED_REPO("agreed_repo", "约定式购回"),
    STOCK_PLEDGE_REPO("stock_pledge_repo", "股票质押回购"),
    ABNORMAL_TRADING("abnormal_trading", "异常交易与大小非"),
    SECURITIES_LENDING("securities_lending", "转融通");

    private final String code;
    private final String description;
}

package com.riskcontrol.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RiskType {

    FRAUD("fraud", "欺诈风险"),
    MONEY_LAUNDERING("money_laundering", "洗钱风险"),
    TERRORISM("terrorism", "恐怖主义风险"),
    CORRUPTION("corruption", "腐败风险"),
    SANCTIONS("sanctions", "制裁风险"),
    EXPLOSIVE("explosive", "爆炸物风险"),
    WEAPONS("weapons", "武器风险"),
    DRUGS("drugs", "毒品风险"),
    HUMAN_TRAFFICKING("human_trafficking", "人口贩卖风险"),
    ILLEGAL_TRADE("illegal_trade", "非法贸易风险"),
    TAX_EVASION("tax_evasion", "逃税风险"),
    BRIBE("bribe", "贿赂风险"),
    EXTORTION("extortion", "勒索风险"),
    KIDNAPPING("kidnapping", "绑架风险"),
    VIOLENCE("violence", "暴力风险"),
    DAMAGE("damage", "损害风险"),
    LOSS("loss", "损失风险"),
    THEFT("theft", "盗窃风险"),
    ROBBERY("robbery", "抢劫风险"),
    ARSON("arson", "纵火风险"),
    EMBEZZLEMENT("embezzlement", "贪污风险"),
    MALPRACTICE("malpractice", "渎职风险"),
    NEGLIGENCE("negligence", "过失风险"),
    BREACH("breach", "违约风险"),
    DEFAULT("default", "违约风险"),
    CREDIT("credit", "信用风险"),
    MARKET("market", "市场风险"),
    OPERATIONAL("operational", "操作风险"),
    STRATEGIC("strategic", "战略风险"),
    REPUTATION("reputation", "声誉风险"),
    COMPLIANCE("compliance", "合规风险"),
    LEGAL("legal", "法律风险"),
    REGULATORY("regulatory", "监管风险"),
    TECHNICAL("technical", "技术风险"),
    SECURITY("security", "安全风险"),
    PHYSICAL("physical", "物理风险"),
    ENVIRONMENTAL("environmental", "环境风险"),
    HEALTH("health", "健康风险"),
    SAFETY("safety", "安全风险"),
    ACCIDENT("accident", "事故风险"),
    DISASTER("disaster", "灾难风险"),
    PANDOMIC("pandemic", "流行病风险"),
    CYBER("cyber", "网络风险"),
    DATA("data", "数据风险"),
    PRIVACY("privacy", "隐私风险"),
    INTELLECTUAL_PROPERTY("intellectual_property", "知识产权风险"),
    SUPPLY_CHAIN("supply_chain", "供应链风险"),
    BUSINESS_CONTINUITY("business_continuity", "业务连续性风险"),
    COUNTERPARTY("counterparty", "交易对手风险"),
    LIQUIDITY("liquidity", "流动性风险"),
    INTEREST_RATE("interest_rate", "利率风险"),
    FX("fx", "外汇风险"),
    COMMODITY("commodity", "商品风险"),
    EQUITY("equity", "股权风险"),
    CREDIT_SPREAD("credit_spread", "信用利差风险"),
    OPTION("option", "期权风险"),
    FUTURE("future", "期货风险"),
    SWAP("swap", "掉期风险"),
    FORWARD("forward", "远期风险");

    private final String code;
    private final String description;
}

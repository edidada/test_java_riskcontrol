package com.riskcontrol.rules.example;

import com.riskcontrol.rules.model.Rule;
import com.riskcontrol.rules.model.RuleAction;
import lombok.Data;

import java.util.Arrays;
import java.util.Date;

@Data
public class ExampleRules {

    public static Rule createLargeAmountRule() {
        Rule rule = new Rule();
        rule.setId(1L);
        rule.setCode("LARGE_AMOUNT_10000");
        rule.setName("大额交易规则");
        rule.setType("AMOUNT");
        rule.setExpression("amount > 10000");
        rule.setScore(50);
        rule.setPriority(1);
        rule.setStatus(1);
        rule.setDescription("交易金额大于10000元触发");
        rule.setCreateBy("system");
        rule.setCreateTime(new Date());
        rule.setTags(Arrays.asList("amount", "high-risk"));
        rule.setConditions(Arrays.asList("amount > 10000"));
        rule.setActions(Arrays.asList(
                createSendAlertAction(),
                createLogAction()
        ));
        return rule;
    }

    public static Rule createHighFrequencyRule() {
        Rule rule = new Rule();
        rule.setId(2L);
        rule.setCode("HIGH_FREQUENCY_5_PER_HOUR");
        rule.setName("高频交易规则");
        rule.setType("FREQUENCY");
        rule.setExpression("frequency > 5");
        rule.setScore(30);
        rule.setPriority(2);
        rule.setStatus(1);
        rule.setDescription("1小时内交易次数超过5次触发");
        rule.setCreateBy("system");
        rule.setCreateTime(new Date());
        rule.setTags(Arrays.asList("frequency", "medium-risk"));
        rule.setConditions(Arrays.asList("frequency > 5"));
        rule.setActions(Arrays.asList(
                createRequireAuthAction(),
                createLogAction()
        ));
        return rule;
    }

    public static Rule createNonWorkHourRule() {
        Rule rule = new Rule();
        rule.setId(3L);
        rule.setCode("NON_WORK_HOUR");
        rule.setName("非工作时间交易规则");
        rule.setType("TIME");
        rule.setExpression("hour not between 9 and 18");
        rule.setScore(40);
        rule.setPriority(3);
        rule.setStatus(1);
        rule.setDescription("非工作时间（9-18点）交易触发");
        rule.setCreateBy("system");
        rule.setCreateTime(new Date());
        rule.setTags(Arrays.asList("time", "medium-risk"));
        rule.setConditions(Arrays.asList("hour not between 9 and 18"));
        rule.setActions(Arrays.asList(
                createSendAlertAction(),
                createLogAction()
        ));
        return rule;
    }

    public static Rule createHighRiskRegionRule() {
        Rule rule = new Rule();
        rule.setId(4L);
        rule.setCode("HIGH_RISK_REGION");
        rule.setName("高风险地区规则");
        rule.setType("ADDRESS");
        rule.setExpression("region == \"high_risk\"");
        rule.setScore(60);
        rule.setPriority(1);
        rule.setStatus(1);
        rule.setDescription("高风险地区交易触发");
        rule.setCreateBy("system");
        rule.setCreateTime(new Date());
        rule.setTags(Arrays.asList("address", "high-risk"));
        rule.setConditions(Arrays.asList("region == \"high_risk\""));
        rule.setActions(Arrays.asList(
                createBlockAction(),
                createSendAlertAction()
        ));
        return rule;
    }

    public static Rule createBlacklistRule() {
        Rule rule = new Rule();
        rule.setId(5L);
        rule.setCode("BLACKLIST");
        rule.setName("黑名单规则");
        rule.setType("CREDIT");
        rule.setExpression("creditScore < 300");
        rule.setScore(80);
        rule.setPriority(1);
        rule.setStatus(1);
        rule.setDescription("用户信用分低于300触发");
        rule.setCreateBy("system");
        rule.setCreateTime(new Date());
        rule.setTags(Arrays.asList("credit", "blacklist", "high-risk"));
        rule.setConditions(Arrays.asList("creditScore < 300"));
        rule.setActions(Arrays.asList(
                createBlockAction(),
                createSendAlertAction(),
                createRequireAuthAction()
        ));
        return rule;
    }

    public static RuleAction createSendAlertAction() {
        RuleAction action = new RuleAction();
        action.setCode("SEND_ALERT_001");
        action.setName("发送告警");
        action.setType("SEND_ALERT");
        action.setValue("交易金额过大");
        action.setDescription("发送告警通知给风控人员");
        action.setPriority(1);
        return action;
    }

    public static RuleAction createBlockAction() {
        RuleAction action = new RuleAction();
        action.setCode("BLOCK_001");
        action.setName("阻断交易");
        action.setType("BLOCK_TRANSACTION");
        action.setValue("交易被阻断");
        action.setDescription("阻断高风险交易");
        action.setPriority(1);
        return action;
    }

    public static RuleAction createRequireAuthAction() {
        RuleAction action = new RuleAction();
        action.setCode("REQUIRE_AUTH_001");
        action.setName("要求认证");
        action.setType("REQUIRE_AUTH");
        action.setValue("需要二次认证");
        action.setDescription("要求用户进行二次身份认证");
        action.setPriority(2);
        return action;
    }

    public static RuleAction createLogAction() {
        RuleAction action = new RuleAction();
        action.setCode("LOG_001");
        action.setName("记录日志");
        action.setType("LOG_EVENT");
        action.setValue("记录交易日志");
        action.setDescription("记录交易日志供后续分析");
        action.setPriority(3);
        return action;
    }
}

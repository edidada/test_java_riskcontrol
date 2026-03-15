import logging
import time
from datetime import datetime

logger = logging.getLogger(__name__)


class NebulaRiskEngine:
    """Nebula风控引擎"""

    def __init__(self):
        self.rules = {}
        self.rule_groups = {}
        self._init_rules()

    def _init_rules(self):
        """初始化风控规则"""
        self.rules = {
            "R001": {
                "id": "R001",
                "name": "单笔大额交易",
                "code": "SINGLE_LARGE_AMOUNT",
                "type": "AMOUNT_RULE",
                "condition": "amount > 100000",
                "threshold": 100000,
                "action": "BLOCK",
                "priority": 1,
                "description": "单笔交易金额超过10万元"
            },
            "R002": {
                "id": "R002",
                "name": "日累计大额交易",
                "code": "DAILY_CUMULATIVE_AMOUNT",
                "type": "AMOUNT_RULE",
                "condition": "daily_amount > 200000",
                "threshold": 200000,
                "action": "REVIEW",
                "priority": 2,
                "description": "当日累计交易金额超过20万元"
            },
            "R003": {
                "id": "R003",
                "name": "高频交易",
                "code": "HIGH_FREQUENCY",
                "type": "FREQUENCY_RULE",
                "condition": "hourly_count > 20",
                "threshold": 20,
                "action": "REVIEW",
                "priority": 3,
                "description": "1小时内交易超过20笔"
            },
            "R004": {
                "id": "R004",
                "name": "异常时间交易",
                "code": "ABNORMAL_TIME",
                "type": "TIME_RULE",
                "condition": "is_night AND amount > 50000",
                "threshold": 50000,
                "action": "REVIEW",
                "priority": 4,
                "description": "夜间(0-6点)单笔超过5万元"
            },
            "R005": {
                "id": "R005",
                "name": "短时间多地交易",
                "code": "MULTI_LOCATION_SHORT_TIME",
                "type": "LOCATION_RULE",
                "condition": "location_count > 3 AND time_gap < 60",
                "threshold": 3,
                "action": "BLOCK",
                "priority": 1,
                "description": "60分钟内超过3个不同地点交易"
            },
            "R006": {
                "id": "R006",
                "name": "新设备大额交易",
                "code": "NEW_DEVICE_LARGE_AMOUNT",
                "type": "DEVICE_RULE",
                "condition": "is_new_device AND amount > 30000",
                "threshold": 30000,
                "action": "REVIEW",
                "priority": 3,
                "description": "新设备首次交易超过3万元"
            },
            "R007": {
                "id": "R007",
                "name": "风险IP交易",
                "code": "RISK_IP_TRANSACTION",
                "type": "IP_RULE",
                "condition": "is_risk_ip = true",
                "threshold": 0,
                "action": "BLOCK",
                "priority": 1,
                "description": "IP被标记为风险IP"
            },
            "R008": {
                "id": "R008",
                "name": "账户刚注册即交易",
                "code": "NEW_ACCOUNT_TRANSACTION",
                "type": "ACCOUNT_RULE",
                "condition": "account_age < 24 AND amount > 10000",
                "threshold": 10000,
                "action": "REVIEW",
                "priority": 2,
                "description": "注册24小时内且交易超过1万元"
            }
        }

        self.rule_groups = {
            "AMOUNT": ["R001", "R002"],
            "FREQUENCY": ["R003"],
            "TIME": ["R004"],
            "LOCATION": ["R005"],
            "DEVICE": ["R006"],
            "IP": ["R007"],
            "ACCOUNT": ["R008"]
        }

        logger.info("Initialized %s rules", len(self.rules))

    def evaluate(self, context):
        """评估事件"""
        logger.info("Evaluating risk event for user: %s", context.get("user_id", "unknown"))

        triggered_rules = []
        actions = []
        total_score = 0

        for rule_id, rule in self.rules.items():
            if self._evaluate_rule(rule, context):
                triggered_rules.append({
                    "rule_id": rule_id,
                    "rule_name": rule["name"],
                    "rule_code": rule["code"],
                    "condition": rule["condition"],
                    "action": rule["action"],
                    "priority": rule["priority"]
                })

                actions.append(rule["action"])

                rule_score = rule["priority"] * 10
                total_score += rule_score

        decision = self._make_decision(triggered_rules, total_score)

        result = {
            "event_id": context.get("event_id", ""),
            "user_id": context.get("user_id", ""),
            "order_id": context.get("order_id", ""),
            "decision": decision,
            "score": min(total_score, 100),
            "triggered_rules": triggered_rules,
            "actions": list(set(actions)),
            "rule_count": len(triggered_rules),
            "timestamp": int(time.time() * 1000)
        }

        logger.info("Risk evaluation result: decision=%s, score=%s", decision, total_score)
        return result

    def _evaluate_rule(self, rule, context):
        """评估单条规则"""
        condition = rule.get("condition", "")

        try:
            amount = context.get("amount", 0)
            hourly_count = context.get("hourly_count", 0)
            daily_amount = context.get("daily_amount", 0)
            location_count = context.get("location_count", 0)
            time_gap = context.get("time_gap", 0)

            timestamp = context.get("timestamp", int(time.time() * 1000))
            hour = datetime.fromtimestamp(timestamp / 1000).hour
            is_night = 0 <= hour <= 6

            is_new_device = context.get("is_new_device", False)
            is_risk_ip = context.get("is_risk_ip", False)
            account_age = context.get("account_age", 100)

            if "amount >" in condition:
                threshold = float(condition.split(">")[1].split()[0])
                if amount <= threshold:
                    return False

            if "daily_amount >" in condition:
                threshold = float(condition.split(">")[1].split()[0])
                if daily_amount <= threshold:
                    return False

            if "hourly_count >" in condition:
                threshold = int(condition.split(">")[1].split()[0])
                if hourly_count <= threshold:
                    return False

            if "location_count >" in condition:
                threshold = int(condition.split(">")[1].split()[0])
                if location_count <= threshold:
                    return False

            if "time_gap <" in condition:
                threshold = int(condition.split("<")[1].split()[0])
                if time_gap >= threshold:
                    return False

            if "is_night AND" in condition:
                if not is_night:
                    return False

            if "is_new_device" in condition:
                if not is_new_device:
                    return False

            if "is_risk_ip" in condition:
                if not is_risk_ip:
                    return False

            if "account_age <" in condition:
                threshold = int(condition.split("<")[1].split()[0])
                if account_age >= threshold:
                    return False

            return True

        except Exception as e:
            logger.error("Error evaluating rule %s: %s", rule.get("id"), str(e))
            return False

    def _make_decision(self, triggered_rules, score):
        """做出决策"""
        if not triggered_rules:
            return "PASS"

        actions = [r["action"] for r in triggered_rules]

        if "BLOCK" in actions:
            return "BLOCK"

        if "REVIEW" in actions:
            return "REVIEW"

        return "PASS"

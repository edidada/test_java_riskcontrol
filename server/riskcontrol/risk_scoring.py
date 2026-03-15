import logging
import math
import time
from datetime import datetime

logger = logging.getLogger(__name__)


class RiskScoringModel:
    """风险评分卡模型"""

    def __init__(self):
        self.scorecard = self._init_scorecard()
        self.base_score = 600

    def _init_scorecard(self):
        """初始化评分卡"""
        return {
            "age_score": {
                (18, 25): -20,
                (25, 35): 10,
                (35, 50): 20,
                (50, 100): 15
            },
            "credit_score": {
                (0, 600): -50,
                (600, 700): 0,
                (700, 800): 30,
                (800, 900): 50,
                (900, 1000): 70
            },
            "income_level": {
                (0, 3000): -20,
                (3000, 8000): 10,
                (8000, 20000): 25,
                (20000, 100000): 40
            },
            "transaction_amount": {
                (0, 1000): 20,
                (1000, 5000): 10,
                (5000, 20000): 0,
                (20000, 100000): -20,
                (100000, float('inf')): -40
            },
            "transaction_frequency": {
                (0, 3): 15,
                (3, 10): 10,
                (10, 30): 0,
                (30, 100): -15,
                (100, float('inf')): -30
            },
            "device_score": {
                (0, 0.3): 20,
                (0.3, 0.6): 10,
                (0.6, 0.8): -10,
                (0.8, 1.0): -25
            },
            "location_score": {
                (0, 10): 15,
                (10, 50): 5,
                (50, 200): -10,
                (200, float('inf')): -25
            },
            "time_score": {
                "night": -15,
                "morning": 10,
                "afternoon": 15,
                "evening": 10
            }
        }

    def calculate_score(self, user_data, transaction_data):
        """计算风险评分"""
        logger.info("Calculating risk score for user: %s", user_data.get("user_id", "unknown"))

        total_score = self.base_score

        total_score += self._calculate_age_score(user_data.get("age", 30))
        total_score += self._calculate_credit_score(user_data.get("credit_score", 700))
        total_score += self._calculate_income_score(user_data.get("monthly_income", 10000))
        total_score += self._calculate_amount_score(transaction_data.get("amount", 1000))
        total_score += self._calculate_frequency_score(transaction_data.get("daily_frequency", 2))
        total_score += self._calculate_device_score(transaction_data.get("device_risk", 0.2))
        total_score += self._calculate_location_score(transaction_data.get("location_change", 5))
        total_score += self._calculate_time_score(transaction_data.get("timestamp", 0))

        total_score = max(300, min(1000, total_score))

        risk_level = self._get_risk_level(total_score)

        result = {
            "user_id": user_data.get("user_id", ""),
            "transaction_id": transaction_data.get("transaction_id", ""),
            "total_score": total_score,
            "risk_level": risk_level,
            "score_breakdown": {
                "base_score": self.base_score,
                "age_score": self._calculate_age_score(user_data.get("age", 30)),
                "credit_score": self._calculate_credit_score(user_data.get("credit_score", 700)),
                "income_score": self._calculate_income_score(user_data.get("monthly_income", 10000)),
                "amount_score": self._calculate_amount_score(transaction_data.get("amount", 1000)),
                "frequency_score": self._calculate_frequency_score(transaction_data.get("daily_frequency", 2)),
                "device_score": self._calculate_device_score(transaction_data.get("device_risk", 0.2)),
                "location_score": self._calculate_location_score(transaction_data.get("location_change", 5)),
                "time_score": self._calculate_time_score(transaction_data.get("timestamp", 0))
            },
            "pd_score": self._calculate_pd(total_score),
            "recommendation": self._get_recommendation(risk_level),
            "timestamp": int(time.time() * 1000)
        }

        logger.info("Risk score calculated: %s, level: %s", total_score, risk_level)
        return result

    def _calculate_age_score(self, age):
        """计算年龄分数"""
        for (low, high), score in self.scorecard["age_score"].items():
            if low <= age < high:
                return score
        return 0

    def _calculate_credit_score(self, credit_score):
        """计算信用分数"""
        for (low, high), score in self.scorecard["credit_score"].items():
            if low <= credit_score < high:
                return score
        return 0

    def _calculate_income_score(self, income):
        """计算收入分数"""
        for (low, high), score in self.scorecard["income_level"].items():
            if low <= income < high:
                return score
        return 0

    def _calculate_amount_score(self, amount):
        """计算交易金额分数"""
        for (low, high), score in self.scorecard["transaction_amount"].items():
            if low <= amount < high:
                return score
        return 0

    def _calculate_frequency_score(self, frequency):
        """计算交易频率分数"""
        for (low, high), score in self.scorecard["transaction_frequency"].items():
            if low <= frequency < high:
                return score
        return 0

    def _calculate_device_score(self, device_risk):
        """计算设备风险分数"""
        for (low, high), score in self.scorecard["device_score"].items():
            if low <= device_risk < high:
                return score
        return 0

    def _calculate_location_score(self, location_change):
        """计算位置变化分数"""
        for (low, high), score in self.scorecard["location_score"].items():
            if low <= location_change < high:
                return score
        return 0

    def _calculate_time_score(self, timestamp):
        """计算时间分数"""
        dt = datetime.fromtimestamp(timestamp / 1000) if timestamp else datetime.now()
        hour = dt.hour

        if 0 <= hour < 6:
            time_type = "night"
        elif 6 <= hour < 12:
            time_type = "morning"
        elif 12 <= hour < 18:
            time_type = "afternoon"
        else:
            time_type = "evening"

        return self.scorecard["time_score"].get(time_type, 0)

    def _calculate_pd(self, score):
        """计算违约概率(PD)"""
        pd = 1 / (1 + math.exp((650 - score) / 50))
        return round(pd * 100, 4)

    def _get_risk_level(self, score):
        """获取风险等级"""
        if score >= 800:
            return "VERY_LOW"
        if score >= 700:
            return "LOW"
        if score >= 600:
            return "MEDIUM"
        if score >= 500:
            return "HIGH"
        return "VERY_HIGH"

    def _get_recommendation(self, risk_level):
        """获取建议"""
        recommendations = {
            "VERY_LOW": "APPROVE",
            "LOW": "APPROVE",
            "MEDIUM": "MANUAL_REVIEW",
            "HIGH": "ADDITIONAL_VERIFICATION",
            "VERY_HIGH": "REJECT"
        }
        return recommendations.get(risk_level, "MANUAL_REVIEW")

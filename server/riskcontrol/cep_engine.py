import logging
import time
from collections import defaultdict
from datetime import datetime

logger = logging.getLogger(__name__)


class CEPEngine:
    """复杂事件处理引擎 - 模拟Flink CEP"""

    def __init__(self):
        self.patterns = {}
        self.event_buffer = defaultdict(list)
        self._init_patterns()

    def _init_patterns(self):
        """初始化CEP模式"""
        self.patterns = {
            "rapid_transaction": {
                "name": "Rapid Transaction Pattern",
                "description": "Multiple transactions within short time window",
                "events": ["transaction", "transaction", "transaction"],
                "time_window": 60,
                "min_count": 3,
                "action": "ALERT",
                "severity": "HIGH"
            },
            "increasing_amount": {
                "name": "Increasing Amount Pattern",
                "description": "Transaction amounts progressively increasing",
                "events": ["transaction"],
                "condition": "amount[i] > amount[i-1] * 1.5",
                "count": 3,
                "action": "REVIEW",
                "severity": "MEDIUM"
            },
            "time_gap_pattern": {
                "name": "Time Gap Pattern",
                "description": "Transactions at regular intervals",
                "events": ["transaction"],
                "condition": "time_gap < 300",
                "count": 5,
                "action": "ALERT",
                "severity": "HIGH"
            },
            "night_big_transaction": {
                "name": "Night Big Transaction",
                "description": "Large transaction during night hours",
                "events": ["transaction"],
                "condition": "amount > 50000 AND hour < 6",
                "action": "BLOCK",
                "severity": "CRITICAL"
            },
            "cross_border_rush": {
                "name": "Cross-border Rush",
                "description": "Multiple cross-border transactions in short time",
                "events": ["cross_border", "cross_border", "cross_border"],
                "time_window": 300,
                "action": "REVIEW",
                "severity": "HIGH"
            }
        }

        logger.info("Initialized %s CEP patterns", len(self.patterns))

    def process_event(self, event):
        """处理事件"""
        logger.info("Processing CEP event: %s", event.get("event_id", "unknown"))

        event_type = event.get("event_type", "")
        timestamp = event.get("timestamp", int(time.time() * 1000))

        self.event_buffer[event_type].append({
            "event": event,
            "timestamp": timestamp
        })

        self._clean_buffer(timestamp)

        results = []

        for pattern_name, pattern in self.patterns.items():
            match_result = self._match_pattern(pattern, event)

            if match_result["matched"]:
                results.append({
                    "pattern_name": pattern_name,
                    "pattern": pattern["name"],
                    "matched": True,
                    "severity": pattern["severity"],
                    "action": pattern["action"],
                    "description": pattern["description"],
                    "match_details": match_result,
                    "timestamp": int(time.time() * 1000)
                })

        return {
            "event_id": event.get("event_id", ""),
            "event_type": event_type,
            "patterns_matched": len(results),
            "matches": results,
            "all_passed": len(results) == 0,
            "timestamp": int(time.time() * 1000)
        }

    def _match_pattern(self, pattern, event):
        """匹配模式"""
        matched = False
        details = {}

        if "condition" in pattern:
            condition = pattern["condition"]

            amount = event.get("amount", 0)
            hour = datetime.fromtimestamp(
                event.get("timestamp", 0) / 1000
            ).hour if event.get("timestamp") else 12

            if "amount >" in condition:
                threshold = float(condition.split(">")[1].split()[0])
                matched = amount > threshold
                details["amount_check"] = {"expected": threshold, "actual": amount}

            if "hour <" in condition:
                hour_threshold = int(condition.split("<")[1].split()[0])
                matched = matched and hour < hour_threshold
                details["hour_check"] = {"expected": f"<{hour_threshold}", "actual": hour}

            if "AND" in condition:
                matched = True
        else:
            matched = True

        return {
            "matched": matched,
            "details": details
        }

    def _clean_buffer(self, current_timestamp):
        """清理过期事件"""
        for event_type in self.event_buffer:
            self.event_buffer[event_type] = [
                e for e in self.event_buffer[event_type]
                if current_timestamp - e["timestamp"] < 300000
            ]

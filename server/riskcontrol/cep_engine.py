"""Complex Event Processing (CEP) over sliding time windows.

State is kept per entity (user_id / account_id / device_id / entity_id) and
protected by a lock. Events older than ``max_window_ms`` are pruned on every
arrival. Each pattern below is matched against the entity's buffered events
using real timestamps, amounts and event types.
"""

import logging
import threading
import time
from collections import defaultdict
from datetime import datetime, timezone

logger = logging.getLogger(__name__)

MAX_WINDOW_MS = 3_600_000
MAX_EVENTS_PER_ENTITY = 500

PATTERNS = {
    "rapid_transaction": {
        "name": "Rapid Transaction Pattern",
        "description": "Multiple transactions within 60 seconds",
        "window_ms": 60_000,
        "min_count": 3,
        "action": "ALERT",
        "severity": "HIGH",
    },
    "increasing_amount": {
        "name": "Increasing Amount Pattern",
        "description": "Three consecutive transactions with each amount > 1.5x the previous one",
        "window_ms": 600_000,
        "min_count": 3,
        "ratio": 1.5,
        "action": "REVIEW",
        "severity": "MEDIUM",
    },
    "regular_interval": {
        "name": "Time Gap Pattern",
        "description": "At least 5 transactions with consecutive gaps under 300 seconds",
        "window_ms": 1_800_000,
        "min_count": 5,
        "max_gap_ms": 300_000,
        "action": "ALERT",
        "severity": "HIGH",
    },
    "night_big_transaction": {
        "name": "Night Big Transaction",
        "description": "Single transaction over 50000 between 00:00 and 06:00",
        "amount_threshold": 50_000,
        "night_hours": [0, 1, 2, 3, 4, 5],
        "action": "BLOCK",
        "severity": "CRITICAL",
    },
    "cross_border_rush": {
        "name": "Cross-border Rush",
        "description": "At least 3 cross-border events within 300 seconds",
        "window_ms": 300_000,
        "min_count": 3,
        "action": "REVIEW",
        "severity": "HIGH",
    },
}


class CEPEngine:
    """Stateful sliding-window pattern engine (single process)."""

    def __init__(self, max_window_ms=MAX_WINDOW_MS):
        self.max_window_ms = max_window_ms
        self._lock = threading.Lock()
        # entity_key -> list of {"event": dict, "timestamp": int, "event_type": str}
        self._buffers = defaultdict(list)
        self.patterns = PATTERNS

    def process_event(self, event):
        event = event or {}
        event_id = event.get("event_id", "")
        event_type = str(event.get("event_type") or "transaction")
        timestamp = self._to_timestamp(event.get("timestamp"))
        entity_key = self._entity_key(event)

        with self._lock:
            buffer = self._buffers[entity_key]
            buffer.append({"event": event, "timestamp": timestamp, "event_type": event_type})
            buffer.sort(key=lambda item: item["timestamp"])
            self._prune(buffer, timestamp)
            snapshot = list(buffer)

        matches = []
        for pattern_name, pattern in self.patterns.items():
            match = self._match_pattern(pattern_name, pattern, snapshot, entity_key)
            if match is not None:
                matches.append({
                    "pattern_name": pattern_name,
                    "pattern": pattern["name"],
                    "matched": True,
                    "severity": pattern["severity"],
                    "action": pattern["action"],
                    "description": pattern["description"],
                    "match_details": match,
                    "timestamp": int(time.time() * 1000),
                })

        return {
            "event_id": event_id,
            "event_type": event_type,
            "entity_key": entity_key,
            "buffer_size": len(snapshot),
            "patterns_matched": len(matches),
            "matches": matches,
            "all_passed": len(matches) == 0,
            "timestamp": int(time.time() * 1000),
        }

    def reset(self):
        with self._lock:
            self._buffers.clear()

    def _prune(self, buffer, now):
        cutoff = now - self.max_window_ms
        buffer[:] = [item for item in buffer if item["timestamp"] >= cutoff]
        if len(buffer) > MAX_EVENTS_PER_ENTITY:
            del buffer[: len(buffer) - MAX_EVENTS_PER_ENTITY]

    def _match_pattern(self, pattern_name, pattern, buffer, entity_key):
        if pattern_name == "rapid_transaction":
            return self._match_count_in_window(
                pattern, self._filter_type(buffer, "transaction"), entity_key
            )
        if pattern_name == "increasing_amount":
            return self._match_increasing_amount(pattern, self._filter_type(buffer, "transaction"))
        if pattern_name == "regular_interval":
            return self._match_regular_interval(pattern, self._filter_type(buffer, "transaction"))
        if pattern_name == "night_big_transaction":
            return self._match_night_big(pattern, buffer)
        if pattern_name == "cross_border_rush":
            return self._match_count_in_window(
                pattern, self._filter_type(buffer, "cross_border"), entity_key
            )
        return None

    def _match_count_in_window(self, pattern, events, entity_key):
        window_ms = pattern["window_ms"]
        min_count = pattern["min_count"]
        if not events:
            return None
        latest_ts = events[-1]["timestamp"]
        window_events = [e for e in events if latest_ts - e["timestamp"] <= window_ms]
        if len(window_events) < min_count:
            return None
        return {
            "entity_key": entity_key,
            "count": len(window_events),
            "min_count": min_count,
            "window_ms": window_ms,
            "event_ids": [e["event"].get("event_id", "") for e in window_events],
            "time_span_ms": latest_ts - window_events[0]["timestamp"],
        }

    def _match_increasing_amount(self, pattern, events):
        window_ms = pattern["window_ms"]
        ratio = pattern["ratio"]
        if len(events) < pattern["min_count"]:
            return None
        latest_ts = events[-1]["timestamp"]
        recent = [e for e in events if latest_ts - e["timestamp"] <= window_ms]
        if len(recent) < pattern["min_count"]:
            return None
        last = recent[-pattern["min_count"]:]
        amounts = [self._to_float(e["event"].get("amount")) for e in last]
        if all(amounts[i] > amounts[i - 1] * ratio for i in range(1, len(amounts))):
            return {
                "amounts": amounts,
                "ratio": ratio,
                "window_ms": window_ms,
                "event_ids": [e["event"].get("event_id", "") for e in last],
            }
        return None

    def _match_regular_interval(self, pattern, events):
        window_ms = pattern["window_ms"]
        min_count = pattern["min_count"]
        max_gap_ms = pattern["max_gap_ms"]
        if len(events) < min_count:
            return None
        latest_ts = events[-1]["timestamp"]
        recent = [e for e in events if latest_ts - e["timestamp"] <= window_ms]
        if len(recent) < min_count:
            return None
        last = recent[-min_count:]
        gaps = [last[i]["timestamp"] - last[i - 1]["timestamp"] for i in range(1, len(last))]
        if all(0 < gap < max_gap_ms for gap in gaps):
            return {
                "count": len(last),
                "gaps_ms": gaps,
                "avg_gap_ms": round(sum(gaps) / len(gaps), 2),
                "max_gap_ms": max_gap_ms,
                "event_ids": [e["event"].get("event_id", "") for e in last],
            }
        return None

    def _match_night_big(self, pattern, buffer):
        if not buffer:
            return None
        item = buffer[-1]
        amount = self._to_float(item["event"].get("amount"))
        hour = self._hour_of_day(item["timestamp"])
        if amount > pattern["amount_threshold"] and hour in pattern["night_hours"]:
            return {
                "amount": amount,
                "threshold": pattern["amount_threshold"],
                "hour": hour,
                "event_id": item["event"].get("event_id", ""),
            }
        return None

    @staticmethod
    def _filter_type(buffer, event_type):
        return [item for item in buffer if item["event_type"] == event_type]

    @staticmethod
    def _entity_key(event):
        for key in ("user_id", "account_id", "device_id", "entity_id"):
            value = event.get(key)
            if value not in (None, ""):
                return "%s:%s" % (key, value)
        return "global"

    @staticmethod
    def _hour_of_day(timestamp_ms):
        return datetime.fromtimestamp(timestamp_ms / 1000.0, tz=timezone.utc).hour

    @staticmethod
    def _to_timestamp(value):
        try:
            number = float(value)
        except (TypeError, ValueError):
            return int(time.time() * 1000)
        if number <= 0:
            return int(time.time() * 1000)
        return int(number if number > 1e11 else number * 1000)

    @staticmethod
    def _to_float(value, default=0.0):
        try:
            return float(value)
        except (TypeError, ValueError):
            return float(default)
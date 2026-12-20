from riskcontrol.cep_engine import CEPEngine

BASE_TS = 1780300800000  # 2026-06-01 08:00:00 UTC


def _tx(event_id, user_id, amount, ts, event_type="transaction"):
    return {
        "event_id": event_id,
        "user_id": user_id,
        "event_type": event_type,
        "amount": amount,
        "timestamp": ts,
    }


def _matched_names(result):
    return {match["pattern_name"] for match in result["matches"]}


def test_rapid_transaction_pattern():
    engine = CEPEngine()
    result = None
    for i in range(3):
        result = engine.process_event(_tx("e%d" % i, "user-1", 1000, BASE_TS + i * 10_000))
    assert "rapid_transaction" in _matched_names(result)
    match = next(m for m in result["matches"] if m["pattern_name"] == "rapid_transaction")
    assert match["match_details"]["count"] == 3
    assert match["action"] == "ALERT"
    assert match["severity"] == "HIGH"


def test_rapid_transaction_does_not_fire_when_sparse_or_other_entity():
    engine = CEPEngine()
    assert "rapid_transaction" not in _matched_names(
        engine.process_event(_tx("e0", "user-a", 1000, BASE_TS))
    )
    result = engine.process_event(_tx("e1", "user-b", 1000, BASE_TS + 1_000))
    assert "rapid_transaction" not in _matched_names(result)
    # spread beyond the 60s window
    spread = CEPEngine()
    last = None
    for i in range(3):
        last = spread.process_event(_tx("s%d" % i, "user-c", 1000, BASE_TS + i * 40_000))
    assert "rapid_transaction" not in _matched_names(last)


def test_increasing_amount_pattern():
    engine = CEPEngine()
    engine.process_event(_tx("i0", "user-inc", 1000, BASE_TS))
    engine.process_event(_tx("i1", "user-inc", 2000, BASE_TS + 120_000))
    result = engine.process_event(_tx("i2", "user-inc", 4000, BASE_TS + 240_000))
    assert "increasing_amount" in _matched_names(result)
    match = next(m for m in result["matches"] if m["pattern_name"] == "increasing_amount")
    assert match["match_details"]["amounts"] == [1000.0, 2000.0, 4000.0]


def test_increasing_amount_not_triggered_by_decreasing_sequence():
    engine = CEPEngine()
    engine.process_event(_tx("d0", "user-dec", 4000, BASE_TS))
    engine.process_event(_tx("d1", "user-dec", 2000, BASE_TS + 120_000))
    result = engine.process_event(_tx("d2", "user-dec", 1000, BASE_TS + 240_000))
    assert "increasing_amount" not in _matched_names(result)


def test_regular_interval_pattern():
    engine = CEPEngine()
    result = None
    for i in range(5):
        result = engine.process_event(_tx("r%d" % i, "user-reg", 1000, BASE_TS + i * 60_000))
    assert "regular_interval" in _matched_names(result)
    match = next(m for m in result["matches"] if m["pattern_name"] == "regular_interval")
    assert match["match_details"]["count"] == 5
    assert match["match_details"]["gaps_ms"] == [60_000, 60_000, 60_000, 60_000]


def test_night_big_transaction():
    night_ts = 1780279200000  # 2026-06-01 02:00 UTC
    engine = CEPEngine()
    result = engine.process_event(_tx("n0", "user-night", 60000, night_ts))
    assert "night_big_transaction" in _matched_names(result)
    match = next(m for m in result["matches"] if m["pattern_name"] == "night_big_transaction")
    assert match["action"] == "BLOCK"
    assert match["match_details"]["amount"] == 60000.0
    assert match["match_details"]["hour"] == 2

    day_engine = CEPEngine()
    day_result = day_engine.process_event(_tx("n1", "user-day", 60000, BASE_TS))
    assert "night_big_transaction" not in _matched_names(day_result)


def test_cross_border_rush_pattern():
    engine = CEPEngine()
    result = None
    for i in range(3):
        result = engine.process_event(
            _tx("cb%d" % i, "user-cb", 1000, BASE_TS + i * 50_000, event_type="cross_border")
        )
    assert "cross_border_rush" in _matched_names(result)


def test_single_event_passes():
    engine = CEPEngine()
    result = engine.process_event(_tx("single", "user-single", 1000, BASE_TS))
    assert result["all_passed"] is True
    assert result["patterns_matched"] == 0
    assert result["buffer_size"] == 1
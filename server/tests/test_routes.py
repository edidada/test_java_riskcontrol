import pytest

from riskcontrol import create_app


@pytest.fixture
def client(trained_models):
    app = create_app(models_dir=str(trained_models))
    app.config["TESTING"] = True
    return app.test_client()


def test_health_reports_loaded_models(client):
    response = client.get("/health")
    assert response.status_code == 200
    payload = response.get_json()
    assert payload["status"] == "UP"
    components = payload["components"]
    assert components["fraud_detection"]["status"] == "SUCCESS"
    assert components["interpretable_classifier"]["status"] == "SUCCESS"
    assert components["fraud_detection"]["backend"] in ("torch", "sklearn")


def test_predict_endpoint(client, normal_tx, fraud_tx):
    normal = client.post("/api/python/predict", json=normal_tx)
    fraud = client.post("/api/python/predict", json=fraud_tx)
    assert normal.status_code == 200
    assert fraud.status_code == 200
    assert fraud.get_json()["fraud_probability"] > normal.get_json()["fraud_probability"]
    assert fraud.get_json()["status"] == "SUCCESS"


def test_classify_endpoint(client, fraud_tx):
    response = client.post("/api/python/classify", json=fraud_tx)
    assert response.status_code == 200
    payload = response.get_json()
    assert "probability" in payload
    assert payload["explanation"]["method"] in ("linear_coefficients", "feature_importance_approx")


def test_graph_endpoint_computes_from_network(client):
    network = {
        "nodes": [{"id": "a"}, {"id": "b"}, {"id": "c"}],
        "edges": [
            {"from": "a", "to": "b"}, {"from": "b", "to": "c"}, {"from": "c", "to": "a"},
        ],
    }
    response = client.post("/api/python/graph", json={"analysis_type": "anomalies", "network": network})
    assert response.status_code == 200
    payload = response.get_json()
    assert payload["total_anomalies"] >= 1
    assert any(a["type"] == "CIRCULAR_TRANSACTION" for a in payload["anomalies"])

    communities = client.post("/api/python/graph", json={"analysis_type": "communities", "network": network})
    assert communities.status_code == 200
    assert communities.get_json()["total_communities"] >= 1


def test_cep_endpoint_matches_pattern(client):
    base_ts = 1780300800000
    last = None
    for i in range(3):
        last = client.post("/api/flink/cep", json={
            "event_id": "route-%d" % i,
            "user_id": "route-user",
            "event_type": "transaction",
            "amount": 1000,
            "timestamp": base_ts + i * 5000,
        })
        assert last.status_code == 200
    names = {m["pattern_name"] for m in last.get_json()["matches"]}
    assert "rapid_transaction" in names


def test_invalid_requests_return_400(client):
    assert client.post("/api/python/predict", data="not-json", content_type="text/plain").status_code == 400
    assert client.post("/api/python/graph", json={"analysis_type": "unknown"}).status_code == 400
    bad_network = client.post("/api/python/graph", json={"analysis_type": "communities", "network": "bad"})
    assert bad_network.status_code in (200, 400)


def test_degraded_service_without_models(tmp_path):
    app = create_app(models_dir=str(tmp_path / "missing"))
    client = app.test_client()
    health = client.get("/health")
    assert health.status_code == 200
    assert health.get_json()["status"] == "DEGRADED"
    predict = client.post("/api/python/predict", json={"amount": 1000, "transaction_id": "x"})
    assert predict.status_code == 200
    assert predict.get_json()["status"] == "DEGRADED"
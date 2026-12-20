from riskcontrol.graph_analytics import GraphAnalytics


def build_network():
    nodes = [
        {"id": "a1"}, {"id": "a2"}, {"id": "a3"},
        {"id": "b1"}, {"id": "b2"}, {"id": "b3"},
        {"id": "hub"},
        {"id": "s1"}, {"id": "t1"}, {"id": "t2"}, {"id": "t3"},
        {"id": "shell1", "features": {"is_shell": True}},
    ]
    edges = [
        # Triangle A (cycle a1 -> a2 -> a3 -> a1)
        {"from": "a1", "to": "a2"}, {"from": "a2", "to": "a3"}, {"from": "a3", "to": "a1"},
        # Triangle B (cycle b1 -> b2 -> b3 -> b1)
        {"from": "b1", "to": "b2"}, {"from": "b2", "to": "b3"}, {"from": "b3", "to": "b1"},
        # Bridge between the two triangles
        {"from": "a1", "to": "b1"},
        # Hub with in/out degree >= 3
        {"from": "hub", "to": "x1"}, {"from": "hub", "to": "x2"}, {"from": "hub", "to": "x3"},
        {"from": "y1", "to": "hub"}, {"from": "y2", "to": "hub"}, {"from": "y3", "to": "hub"},
        # Structuring: three amounts just below 50000 from s1
        {"from": "s1", "to": "t1", "amount": 46000},
        {"from": "s1", "to": "t2", "amount": 47000},
        {"from": "s1", "to": "t3", "amount": 48000},
        # Shell company with an edge
        {"from": "shell1", "to": "a1"},
    ]
    return {"nodes": nodes, "edges": edges}


def test_communities_are_computed_from_input():
    analytics = GraphAnalytics()
    analytics.build_graph(build_network())
    result = analytics.detect_communities()

    assert result["total_communities"] >= 2
    assert -1.0 <= result["modularity"] <= 1.0
    members = [member for community in result["communities"] for member in community["members"]]
    assert sorted(members) == sorted(analytics.nodes)
    for community in result["communities"]:
        assert community["size"] == len(community["members"])
        assert 0.0 <= community["density"] <= 1.0
        assert community["central_nodes"]


def test_communities_change_with_graph():
    small = GraphAnalytics()
    small.build_graph({"nodes": [{"id": "n1"}, {"id": "n2"}], "edges": [{"from": "n1", "to": "n2"}]})
    result = small.detect_communities()
    assert result["total_communities"] == 1
    assert result["communities"][0]["members"] == ["n1", "n2"]


def test_anomalies_detect_cycle_structuring_hub_shell():
    analytics = GraphAnalytics()
    analytics.build_graph(build_network())
    result = analytics.detect_anomalies()
    by_type = {}
    for anomaly in result["anomalies"]:
        by_type.setdefault(anomaly["type"], []).append(anomaly)

    assert "CIRCULAR_TRANSACTION" in by_type
    cycles = by_type["CIRCULAR_TRANSACTION"]
    assert any(set(cycle["nodes_involved"]) == {"a1", "a2", "a3"} for cycle in cycles)
    assert any(set(cycle["nodes_involved"]) == {"b1", "b2", "b3"} for cycle in cycles)

    assert "STRUCTURING" in by_type
    structuring = by_type["STRUCTURING"][0]
    assert structuring["nodes_involved"] == ["s1"]
    assert structuring["transaction_count"] == 3
    assert structuring["total_amount"] == 141000.0

    assert "HUB_LAYERING" in by_type
    assert any(a["nodes_involved"] == ["hub"] for a in by_type["HUB_LAYERING"])

    assert "SHELL_COMPANY" in by_type
    assert any(a["nodes_involved"] == ["shell1"] for a in by_type["SHELL_COMPANY"])
    assert result["total_anomalies"] == len(result["anomalies"])


def test_empty_graph_is_safe():
    analytics = GraphAnalytics()
    analytics.build_graph({})
    assert analytics.detect_communities()["total_communities"] == 0
    assert analytics.detect_anomalies()["total_anomalies"] == 0
    centrality = analytics.calculate_centrality()
    assert centrality["node_count"] == 0
    assert analytics.link_prediction("nope")["predictions"] == []


def test_centrality_values_are_normalised():
    analytics = GraphAnalytics()
    analytics.build_graph(build_network())
    centrality = analytics.calculate_centrality()

    assert centrality["node_count"] == len(analytics.nodes)
    assert centrality["approximation"] is False
    for metric in ("degree_centrality", "betweenness_centrality", "closeness_centrality", "eigenvector_centrality"):
        values = list(centrality[metric].values())
        assert values, metric
        assert all(0.0 <= value <= 1.0 + 1e-6 for value in values), metric
    # hub connects to 6 distinct nodes -> degree centrality 6 / (n - 1)
    expected = 6.0 / (len(analytics.nodes) - 1)
    assert abs(centrality["degree_centrality"]["hub"] - expected) < 1e-4


def test_link_prediction_uses_common_neighbors():
    analytics = GraphAnalytics()
    analytics.build_graph({
        "nodes": [{"id": n} for n in ("u1", "u2", "c", "cand1", "cand2", "isolated")],
        "edges": [
            {"from": "u1", "to": "c"}, {"from": "cand1", "to": "c"},
            {"from": "u1", "to": "u2"}, {"from": "cand1", "to": "cand2"},
            {"from": "cand2", "to": "u2"},
        ],
    })
    result = analytics.link_prediction("u1")
    predictions = {p["predicted_node"]: p for p in result["predictions"]}
    # cand1 shares neighbor c with u1 and has no direct edge to u1
    assert "cand1" in predictions
    assert predictions["cand1"]["common_neighbors"] == 1
    assert "c" not in predictions
    assert "u2" not in predictions
    assert result["candidates_evaluated"] >= 1
    unknown = analytics.link_prediction("missing-node")
    assert unknown["predictions"] == []
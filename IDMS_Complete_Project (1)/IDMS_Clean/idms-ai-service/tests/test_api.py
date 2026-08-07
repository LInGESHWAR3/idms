"""
Flask API integration tests for IDMS AI Service
Run: python -m pytest tests/test_api.py -v
Requires the classifier model to be trained first: python train_model.py
"""
import sys
sys.path.insert(0, "..")

import pytest
import json
from unittest.mock import patch, MagicMock


@pytest.fixture
def client():
    """Create a test Flask client with a mocked classifier."""
    mock_clf = MagicMock()
    mock_clf.is_ready.return_value = True
    mock_clf.predict.return_value = {
        "category":   "Invoice",
        "confidence": 0.94,
        "all_scores": {
            "Invoice": 0.94, "Contract": 0.02,
            "Report": 0.02, "Certificate": 0.01, "Other": 0.01
        }
    }
    mock_clf.get_categories.return_value = [
        "Invoice", "Contract", "Report", "Certificate", "Other"
    ]

    with patch("app.classifier", mock_clf):
        from app import app
        app.config["TESTING"] = True
        with app.test_client() as c:
            yield c, mock_clf


class TestHealthEndpoint:
    def test_health_returns_200(self, client):
        c, _ = client
        resp = c.get("/health")
        assert resp.status_code == 200

    def test_health_returns_up_status(self, client):
        c, _ = client
        data = json.loads(resp := c.get("/health").data)
        assert data["status"] == "UP"
        assert data["model_loaded"] is True


class TestClassifyEndpoint:
    def test_classify_returns_200(self, client):
        c, _ = client
        resp = c.post("/classify",
                      data=json.dumps({"text": "invoice amount payment due", "documentId": 1}),
                      content_type="application/json")
        assert resp.status_code == 200

    def test_classify_returns_category(self, client):
        c, _ = client
        resp = c.post("/classify",
                      data=json.dumps({"text": "invoice amount payment due", "documentId": 1}),
                      content_type="application/json")
        data = json.loads(resp.data)
        assert "category"   in data
        assert "confidence" in data
        assert "allScores"  in data
        assert data["documentId"] == 1

    def test_classify_missing_text_returns_400(self, client):
        c, _ = client
        resp = c.post("/classify",
                      data=json.dumps({"documentId": 1}),
                      content_type="application/json")
        assert resp.status_code == 400

    def test_classify_empty_text_returns_other(self, client):
        c, _ = client
        resp = c.post("/classify",
                      data=json.dumps({"text": "   ", "documentId": 2}),
                      content_type="application/json")
        assert resp.status_code == 200
        data = json.loads(resp.data)
        assert data["category"] == "Other"

    def test_classify_no_body_returns_400(self, client):
        c, _ = client
        resp = c.post("/classify", content_type="application/json")
        assert resp.status_code == 400


class TestCategoriesEndpoint:
    def test_categories_returns_200(self, client):
        c, _ = client
        resp = c.get("/categories")
        assert resp.status_code == 200

    def test_categories_returns_five_items(self, client):
        c, _ = client
        data = json.loads(c.get("/categories").data)
        assert "categories" in data
        assert len(data["categories"]) == 5
        assert "Invoice" in data["categories"]

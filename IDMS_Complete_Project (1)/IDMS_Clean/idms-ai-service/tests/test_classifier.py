"""
Tests for IDMS AI Classification Service
Run: python -m pytest tests/ -v
"""
import sys
sys.path.insert(0, "..")

import pytest
import json
from unittest.mock import MagicMock, patch
from classifier import IDMSClassifier


@pytest.fixture
def trained_classifier(tmp_path):
    """Create a classifier trained on minimal data for testing."""
    import os
    import joblib
    from sklearn.feature_extraction.text import TfidfVectorizer
    from sklearn.naive_bayes import MultinomialNB

    samples = [
        ("invoice amount due payment total billing", "Invoice"),
        ("invoice billing purchase order payment", "Invoice"),
        ("contract agreement terms parties clause", "Contract"),
        ("contract agreement NDA parties signed", "Contract"),
        ("report analysis findings summary recommendation", "Report"),
        ("quarterly report business performance analysis", "Report"),
        ("certificate awarded completed hereby certify", "Certificate"),
        ("certificate degree professional awarded", "Certificate"),
        ("miscellaneous general document form", "Other"),
        ("other general information reference", "Other"),
    ]
    texts  = [t for t, _ in samples]
    labels = [l for _, l in samples]

    vec   = TfidfVectorizer(ngram_range=(1, 2))
    model = MultinomialNB(alpha=0.1)
    X     = vec.fit_transform(texts)
    model.fit(X, labels)

    model_path = str(tmp_path / "model.pkl")
    vec_path   = str(tmp_path / "vec.pkl")
    joblib.dump(model, model_path)
    joblib.dump(vec,   vec_path)

    return IDMSClassifier(model_path=model_path, vectorizer_path=vec_path)


class TestIDMSClassifier:

    def test_is_ready_after_loading(self, trained_classifier):
        assert trained_classifier.is_ready() is True

    def test_predict_invoice(self, trained_classifier):
        result = trained_classifier.predict("invoice amount due payment billing total")
        assert result["category"] == "Invoice"
        assert 0.0 <= result["confidence"] <= 1.0

    def test_predict_contract(self, trained_classifier):
        result = trained_classifier.predict("contract agreement parties terms clause signed")
        assert result["category"] == "Contract"

    def test_predict_report(self, trained_classifier):
        result = trained_classifier.predict("quarterly report analysis findings summary")
        assert result["category"] == "Report"

    def test_predict_certificate(self, trained_classifier):
        result = trained_classifier.predict("certificate awarded completed hereby certified")
        assert result["category"] == "Certificate"

    def test_predict_returns_all_scores(self, trained_classifier):
        result = trained_classifier.predict("some document text")
        assert "all_scores" in result
        assert isinstance(result["all_scores"], dict)
        assert len(result["all_scores"]) == 5

    def test_confidence_between_0_and_1(self, trained_classifier):
        result = trained_classifier.predict("invoice payment amount due")
        assert 0.0 <= result["confidence"] <= 1.0

    def test_not_ready_without_model_files(self, tmp_path):
        clf = IDMSClassifier(
            model_path      = str(tmp_path / "missing.pkl"),
            vectorizer_path = str(tmp_path / "missing2.pkl"),
        )
        assert clf.is_ready() is False

    def test_predict_raises_when_not_ready(self, tmp_path):
        clf = IDMSClassifier(
            model_path      = str(tmp_path / "missing.pkl"),
            vectorizer_path = str(tmp_path / "missing2.pkl"),
        )
        with pytest.raises(RuntimeError, match="Model not loaded"):
            clf.predict("some text")

    def test_get_categories(self, trained_classifier):
        cats = trained_classifier.get_categories()
        assert "Invoice"     in cats
        assert "Contract"    in cats
        assert "Report"      in cats
        assert "Certificate" in cats
        assert "Other"       in cats

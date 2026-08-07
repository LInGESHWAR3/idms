"""
IDMSClassifier — TF-IDF + Multinomial Naive Bayes document classifier
Supports: Invoice, Contract, Report, Certificate, Other
"""

import os
import re
import joblib
import logging
import numpy as np
from typing import Dict, Any, List

logger = logging.getLogger(__name__)

CATEGORIES = ["Invoice", "Contract", "Report", "Certificate", "Other"]


class IDMSClassifier:
    def __init__(self, model_path: str, vectorizer_path: str):
        self.model_path      = model_path
        self.vectorizer_path = vectorizer_path
        self._model          = None
        self._vectorizer     = None
        self._load()

    # ── Public API ───────────────────────────────────────────────
    def predict(self, text: str) -> Dict[str, Any]:
        if not self.is_ready():
            raise RuntimeError("Model not loaded. Run train_model.py first.")

        cleaned   = self._preprocess(text)
        vector    = self._vectorizer.transform([cleaned])
        proba     = self._model.predict_proba(vector)[0]
        class_idx = int(np.argmax(proba))
        category  = self._model.classes_[class_idx]
        confidence = float(proba[class_idx])

        all_scores = {cls: round(float(p), 4)
                      for cls, p in zip(self._model.classes_, proba)}

        return {
            "category":   category,
            "confidence": round(confidence, 4),
            "all_scores": all_scores,
        }

    def is_ready(self) -> bool:
        return self._model is not None and self._vectorizer is not None

    def get_categories(self) -> List[str]:
        return CATEGORIES

    # ── Internal ─────────────────────────────────────────────────
    def _load(self):
        if os.path.exists(self.model_path) and os.path.exists(self.vectorizer_path):
            try:
                self._model      = joblib.load(self.model_path)
                self._vectorizer = joblib.load(self.vectorizer_path)
                logger.info("Model and vectorizer loaded successfully.")
            except Exception as e:
                logger.error("Failed to load model: %s", str(e))
        else:
            logger.warning("Model files not found. Run train_model.py to train.")

    @staticmethod
    def _preprocess(text: str) -> str:
        text = text.lower()
        text = re.sub(r'[^\w\s]', ' ', text)    # remove punctuation
        text = re.sub(r'\d+', ' NUM ', text)     # normalise numbers
        text = re.sub(r'\s+', ' ', text).strip() # collapse whitespace
        return text

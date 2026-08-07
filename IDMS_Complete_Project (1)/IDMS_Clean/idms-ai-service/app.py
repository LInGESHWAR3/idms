"""
IDMS AI Classification Microservice
Trunova Technologies Pvt. Ltd. | Lingeshwar T
Flask REST API wrapping a trained scikit-learn TF-IDF + Naive Bayes classifier
"""

import os
import logging
from flask import Flask, request, jsonify
from flask_cors import CORS
from dotenv import load_dotenv
from classifier import IDMSClassifier

load_dotenv()

app = Flask(__name__)
CORS(app)

logging.basicConfig(level=logging.INFO,
                    format="%(asctime)s  %(levelname)s  %(message)s")
logger = logging.getLogger(__name__)

# Load model once at startup
classifier = IDMSClassifier(
    model_path     = os.getenv("MODEL_PATH",      "./model/classifier_model.pkl"),
    vectorizer_path= os.getenv("VECTORIZER_PATH", "./model/tfidf_vectorizer.pkl"),
)

@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "UP", "model_loaded": classifier.is_ready()}), 200


@app.route("/classify", methods=["POST"])
def classify():
    data = request.get_json(silent=True)
    if not data or "text" not in data:
        return jsonify({"error": "Request body must contain 'text' field"}), 400

    text        = data.get("text", "")
    document_id = data.get("documentId")

    if not text.strip():
        return jsonify({
            "documentId": document_id,
            "category":   "Other",
            "confidence": 0.0,
            "message":    "Empty text — defaulted to Other"
        }), 200

    try:
        result = classifier.predict(text)
        logger.info("Classified doc %s → %s (%.2f%%)",
                    document_id, result["category"], result["confidence"] * 100)
        return jsonify({
            "documentId": document_id,
            "category":   result["category"],
            "confidence": result["confidence"],
            "allScores":  result["all_scores"],
        }), 200
    except Exception as e:
        logger.error("Classification error: %s", str(e))
        return jsonify({"error": str(e)}), 500


@app.route("/categories", methods=["GET"])
def categories():
    return jsonify({"categories": classifier.get_categories()}), 200


if __name__ == "__main__":
    port = int(os.getenv("FLASK_PORT", 5000))
    logger.info("IDMS AI Service starting on port %d", port)
    app.run(host="0.0.0.0", port=port, debug=os.getenv("FLASK_ENV") == "development")

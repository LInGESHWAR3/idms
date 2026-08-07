"""
IDMS AI Model Training Script
Trains a TF-IDF + Multinomial Naive Bayes classifier on labelled document samples.
Run once before starting the Flask service: python train_model.py
"""

import os
import re
import json
import joblib
import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.naive_bayes import MultinomialNB
from sklearn.linear_model import LogisticRegression
from sklearn.pipeline import Pipeline
from sklearn.model_selection import train_test_split, cross_val_score
from sklearn.metrics import classification_report, confusion_matrix

# ── Training samples (expand to 500+ per class in production) ────
SAMPLES = [
    # Invoice
    ("invoice number INV-2024-001 total amount due 5000 rupees payment due date GST billing", "Invoice"),
    ("tax invoice supplier name total amount 12000 GST 18 percent IGST CGST SGST", "Invoice"),
    ("purchase order PO number vendor payment terms net 30 days amount payable", "Invoice"),
    ("bill of supply invoice date items quantity unit price total discount", "Invoice"),
    ("proforma invoice quotation amount freight charges delivery terms", "Invoice"),
    ("commercial invoice export customs value freight insurance", "Invoice"),
    ("debit note credit note adjustment invoice reference number", "Invoice"),
    ("receipt payment received amount cash cheque bank transfer", "Invoice"),
    ("billing statement account number outstanding balance due payment", "Invoice"),
    ("estimate quotation number valid until total cost breakdown", "Invoice"),

    # Contract
    ("this agreement is entered into between the parties terms and conditions clause", "Contract"),
    ("non disclosure agreement NDA confidential information parties agree", "Contract"),
    ("employment contract terms salary benefits notice period probation", "Contract"),
    ("service agreement scope of work deliverables payment schedule penalty", "Contract"),
    ("memorandum of understanding MOU parties agree objectives cooperation", "Contract"),
    ("lease agreement tenant landlord rent deposit premises maintenance", "Contract"),
    ("vendor agreement supplier terms conditions warranty indemnification", "Contract"),
    ("software license agreement intellectual property rights restriction use", "Contract"),
    ("partnership agreement partners profit sharing responsibilities dissolution", "Contract"),
    ("settlement agreement dispute resolution parties agree compensation", "Contract"),

    # Report
    ("quarterly financial report revenue expenses profit loss analysis", "Report"),
    ("project status report progress milestones completed pending issues", "Report"),
    ("annual report company performance shareholders board of directors", "Report"),
    ("technical report findings analysis methodology conclusion recommendations", "Report"),
    ("market research report survey results consumer behavior trends", "Report"),
    ("audit report internal controls compliance findings observations", "Report"),
    ("incident report date time location description root cause corrective action", "Report"),
    ("performance appraisal report employee KPI targets achievements rating", "Report"),
    ("feasibility study report cost benefit analysis risks assumptions", "Report"),
    ("research report literature review data analysis statistical results", "Report"),

    # Certificate
    ("certificate of completion this is to certify that has successfully completed", "Certificate"),
    ("degree certificate bachelor master awarded university graduation", "Certificate"),
    ("professional certification examination passed score certified", "Certificate"),
    ("training certificate attended workshop seminar program hours", "Certificate"),
    ("birth certificate name date place of birth registration number", "Certificate"),
    ("experience certificate employment period designation company", "Certificate"),
    ("NOC no objection certificate issued in favour of", "Certificate"),
    ("ISO certification quality management system standards compliance", "Certificate"),
    ("medical certificate fitness health examination conducted by doctor", "Certificate"),
    ("award certificate recognition achievement excellence performance", "Certificate"),

    # Other
    ("meeting agenda items discussion points attendees minutes", "Other"),
    ("memo internal communication department subject action required", "Other"),
    ("presentation slides overview key points summary", "Other"),
    ("company policy guidelines rules regulations employees", "Other"),
    ("newsletter updates announcements events upcoming", "Other"),
    ("brochure product services features benefits contact", "Other"),
    ("form application name address details submission", "Other"),
    ("manual user guide instructions steps procedure", "Other"),
    ("photograph image scan document reference attached", "Other"),
    ("miscellaneous general information reference document", "Other"),
]

# ── Preprocessing ─────────────────────────────────────────────────
def preprocess(text: str) -> str:
    text = text.lower()
    text = re.sub(r'[^\w\s]', ' ', text)
    text = re.sub(r'\d+', ' NUM ', text)
    text = re.sub(r'\s+', ' ', text).strip()
    return text


def main():
    print("=" * 60)
    print("IDMS AI Model Training")
    print("=" * 60)

    # Load from CSV if exists, else use built-in samples
    data_path = "./data/training_data.csv"
    if os.path.exists(data_path):
        df = pd.read_csv(data_path)
        texts  = df["text"].tolist()
        labels = df["category"].tolist()
        print(f"Loaded {len(texts)} samples from {data_path}")
    else:
        texts  = [preprocess(t) for t, _ in SAMPLES]
        labels = [c for _, c in SAMPLES]
        print(f"Using {len(texts)} built-in training samples")

    texts = [preprocess(t) for t in texts]

    # Split
    X_train, X_test, y_train, y_test = train_test_split(
        texts, labels, test_size=0.2, random_state=42, stratify=labels
    )

    # TF-IDF Vectoriser
    vectorizer = TfidfVectorizer(
        max_features  = 10000,
        ngram_range   = (1, 2),
        sublinear_tf  = True,
        min_df        = 1,
        stop_words    = "english",
    )

    # Model
    model = MultinomialNB(alpha=0.1)

    # Fit
    X_train_vec = vectorizer.fit_transform(X_train)
    X_test_vec  = vectorizer.transform(X_test)
    model.fit(X_train_vec, y_train)

    # Evaluate
    y_pred = model.predict(X_test_vec)
    print("\nClassification Report:")
    print(classification_report(y_test, y_pred, target_names=sorted(set(labels))))

    scores = cross_val_score(
        Pipeline([("vec", vectorizer), ("clf", model)]),
        texts, labels, cv=min(5, len(SAMPLES)//5), scoring="accuracy"
    )
    print(f"\nCross-validation Accuracy: {scores.mean():.3f} ± {scores.std():.3f}")

    # Save
    os.makedirs("./model", exist_ok=True)
    joblib.dump(model,      "./model/classifier_model.pkl",    compress=3)
    joblib.dump(vectorizer, "./model/tfidf_vectorizer.pkl",    compress=3)

    metadata = {
        "categories"    : sorted(set(labels)),
        "training_size" : len(X_train),
        "test_size"     : len(X_test),
        "cv_accuracy"   : round(float(scores.mean()), 4),
        "features"      : vectorizer.max_features,
    }
    with open("./model/model_metadata.json", "w") as f:
        json.dump(metadata, f, indent=2)

    print("\nModel saved to ./model/")
    print(f"  classifier_model.pkl")
    print(f"  tfidf_vectorizer.pkl")
    print(f"  model_metadata.json")
    print("\nTraining complete. Start Flask service: python app.py")


if __name__ == "__main__":
    main()

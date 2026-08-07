# Intelligent Document Management System (IDMS)

> **Company:** Trunova Technologies Pvt. Ltd.  
> **Intern:** Lingeshwar T | Prathyusha Engineering College | B.Tech IT (2023–2027)  
> **Duration:** 56 Days | Level: Advanced | Individual Project

## Architecture
```
Browser (React.js SPA)
    ↕ HTTPS / REST API (JWT)
Spring Boot API (Port 8080)
    ↕ JPA/JDBC          ↕ HTTP POST /classify
MySQL 8.0          Python Flask AI (Port 5000)
```

## Tech Stack
| Layer | Technology |
|---|---|
| Frontend | React.js 18, Tailwind CSS, Axios, Recharts, React Dropzone |
| Backend | Spring Boot 3.2, Java 17, Spring Security, JWT, JPA |
| Database | MySQL 8.0 |
| OCR | Apache Tika 2.9 + Tesseract 4.x (Tess4J 5.8) |
| AI/ML | Python 3.11, Flask, scikit-learn, TF-IDF, Naive Bayes |
| Auth | JWT (HS256, 24h access + 7d refresh) |

## Quick Start
```bash
# 1. Database
mysql -u root -p < idms-database/schema/01_create_tables.sql
mysql -u root -p < idms-database/seed/01_seed_categories.sql

# 2. Backend
cd idms-backend && mvn spring-boot:run

# 3. AI Service
cd idms-ai-service && pip install -r requirements.txt
python train_model.py && python app.py

# 4. Frontend
cd idms-frontend && npm install && npm start
```

## Week Progress
- [x] Week 1 — Project Setup & Planning
- [x] Week 2–3 — Research & Design
- [ ] Week 4 — Backend Foundation
- [ ] Week 5 — OCR & AI Integration
- [ ] Week 6 — Frontend Development
- [ ] Week 7 — Search & Analytics
- [ ] Week 8 — Testing & Submission

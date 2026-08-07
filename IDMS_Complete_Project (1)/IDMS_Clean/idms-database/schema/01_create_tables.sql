-- ============================================================
-- IDMS — Intelligent Document Management System
-- Database Schema v1.0
-- Trunova Technologies Pvt. Ltd. | Lingeshwar T
-- ============================================================

CREATE DATABASE IF NOT EXISTS idms_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE idms_db;

-- ── 1. users ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
  user_id     BIGINT        NOT NULL AUTO_INCREMENT,
  email       VARCHAR(255)  NOT NULL,
  password    VARCHAR(255)  NOT NULL,
  full_name   VARCHAR(100)  NOT NULL,
  role        ENUM('ADMIN','MANAGER','EMPLOYEE') NOT NULL DEFAULT 'EMPLOYEE',
  is_active   BOOLEAN       NOT NULL DEFAULT TRUE,
  profile_pic VARCHAR(500)  NULL,
  created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  TIMESTAMP     NULL ON UPDATE CURRENT_TIMESTAMP,
  last_login  TIMESTAMP     NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY uq_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── 2. categories ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS categories (
  category_id   BIGINT        NOT NULL AUTO_INCREMENT,
  category_name VARCHAR(100)  NOT NULL,
  description   TEXT          NULL,
  color_code    VARCHAR(7)    NULL DEFAULT '#6B7280',
  created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (category_id),
  UNIQUE KEY uq_categories_name (category_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── 3. tags ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS tags (
  tag_id     BIGINT       NOT NULL AUTO_INCREMENT,
  tag_name   VARCHAR(50)  NOT NULL,
  user_id    BIGINT       NOT NULL,
  created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (tag_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── 4. documents ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS documents (
  document_id  BIGINT        NOT NULL AUTO_INCREMENT,
  user_id      BIGINT        NOT NULL,
  category_id  BIGINT        NULL,
  file_name    VARCHAR(255)  NOT NULL,
  file_path    VARCHAR(500)  NOT NULL,
  file_type    VARCHAR(100)  NOT NULL,
  file_size_kb BIGINT        NOT NULL DEFAULT 0,
  status       ENUM('PENDING','PROCESSING','PROCESSED','FAILED') NOT NULL DEFAULT 'PENDING',
  description  TEXT          NULL,
  version      INT           NOT NULL DEFAULT 1,
  is_deleted   BOOLEAN       NOT NULL DEFAULT FALSE,
  deleted_at   TIMESTAMP     NULL,
  uploaded_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP     NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (document_id),
  FOREIGN KEY (user_id)     REFERENCES users(user_id)      ON DELETE CASCADE,
  FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL,
  KEY idx_documents_user    (user_id),
  KEY idx_documents_status  (status),
  KEY idx_documents_deleted (is_deleted),
  KEY idx_documents_date    (uploaded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── 5. document_tags (join) ────────────────────────────────────
CREATE TABLE IF NOT EXISTS document_tags (
  document_id BIGINT NOT NULL,
  tag_id      BIGINT NOT NULL,
  PRIMARY KEY (document_id, tag_id),
  FOREIGN KEY (document_id) REFERENCES documents(document_id) ON DELETE CASCADE,
  FOREIGN KEY (tag_id)      REFERENCES tags(tag_id)           ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── 6. document_versions ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS document_versions (
  version_id   BIGINT       NOT NULL AUTO_INCREMENT,
  document_id  BIGINT       NOT NULL,
  version_num  INT          NOT NULL,
  file_path    VARCHAR(500) NOT NULL,
  file_name    VARCHAR(255) NOT NULL,
  file_size_kb BIGINT       NOT NULL,
  created_by   BIGINT       NOT NULL,
  created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (version_id),
  FOREIGN KEY (document_id) REFERENCES documents(document_id) ON DELETE CASCADE,
  FOREIGN KEY (created_by)  REFERENCES users(user_id)         ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── 7. ocr_data ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS ocr_data (
  ocr_id           BIGINT        NOT NULL AUTO_INCREMENT,
  document_id      BIGINT        NOT NULL,
  extracted_text   LONGTEXT      NULL,
  language         VARCHAR(10)   NOT NULL DEFAULT 'en',
  confidence_score DECIMAL(5,2)  NULL,
  word_count       INT           NULL,
  char_count       INT           NULL,
  processed_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (ocr_id),
  UNIQUE KEY uq_ocr_document (document_id),
  FOREIGN KEY (document_id) REFERENCES documents(document_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── 8. ai_classification ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS ai_classification (
  classification_id    BIGINT       NOT NULL AUTO_INCREMENT,
  document_id          BIGINT       NOT NULL,
  predicted_category_id BIGINT      NOT NULL,
  confidence_score     DECIMAL(5,2) NOT NULL,
  is_overridden        BOOLEAN      NOT NULL DEFAULT FALSE,
  override_category_id BIGINT       NULL,
  overridden_by        BIGINT       NULL,
  overridden_at        TIMESTAMP    NULL,
  classified_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (classification_id),
  UNIQUE KEY uq_ai_document (document_id),
  FOREIGN KEY (document_id)           REFERENCES documents(document_id)   ON DELETE CASCADE,
  FOREIGN KEY (predicted_category_id) REFERENCES categories(category_id) ON DELETE RESTRICT,
  FOREIGN KEY (override_category_id)  REFERENCES categories(category_id) ON DELETE SET NULL,
  FOREIGN KEY (overridden_by)         REFERENCES users(user_id)           ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── 9. audit_log ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS audit_log (
  log_id      BIGINT       NOT NULL AUTO_INCREMENT,
  user_id     BIGINT       NOT NULL,
  action      VARCHAR(50)  NOT NULL,
  entity_type VARCHAR(50)  NULL,
  entity_id   BIGINT       NULL,
  ip_address  VARCHAR(45)  NULL,
  user_agent  VARCHAR(500) NULL,
  description TEXT         NULL,
  created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (log_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
  KEY idx_audit_user   (user_id),
  KEY idx_audit_action (action),
  KEY idx_audit_date   (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

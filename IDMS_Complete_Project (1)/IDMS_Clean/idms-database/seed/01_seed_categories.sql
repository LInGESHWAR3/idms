USE idms_db;

INSERT INTO categories (category_name, description, color_code) VALUES
  ('Invoice',     'Billing documents, purchase orders, payment records',     '#2563EB'),
  ('Contract',    'Legal agreements, NDAs, MOUs, employment contracts',      '#7C3AED'),
  ('Report',      'Business and technical reports, project status updates',  '#059669'),
  ('Certificate', 'Academic certificates, professional certifications',      '#D97706'),
  ('Other',       'Uncategorized or miscellaneous documents',                '#6B7280');

-- Default admin user (password: Admin@1234 BCrypt hash)
INSERT INTO users (email, password, full_name, role, is_active) VALUES (
  'admin@trunova.com',
  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj3oW5Ez2nXe',
  'System Administrator',
  'ADMIN',
  TRUE
);

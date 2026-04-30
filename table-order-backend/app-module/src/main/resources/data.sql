-- Seed Data for Table Order Service

-- Store seed data
INSERT IGNORE INTO stores (id, store_code, name, address, phone, is_active, created_at, updated_at)
VALUES (1, 'STORE001', '테스트 매장', '서울시 강남구 테헤란로 123', '02-1234-5678', TRUE, NOW(), NOW());

-- Owner account (password: Admin123!)
-- bcrypt hash for 'Admin123!' with strength 10
INSERT IGNORE INTO users (id, store_id, username, password, role, is_active, created_at, updated_at)
VALUES (1, 1, 'owner', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'OWNER', TRUE, NOW(), NOW());

-- Language seed data
INSERT IGNORE INTO languages (id, code, name, is_default, is_active)
VALUES (1, 'ko', '한국어', TRUE, TRUE);

INSERT IGNORE INTO languages (id, code, name, is_default, is_active)
VALUES (2, 'en', 'English', FALSE, TRUE);

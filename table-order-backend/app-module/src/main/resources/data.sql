-- Seed Data for Table Order Service

-- Store seed data
MERGE INTO stores (id, store_code, name, address, phone, is_active, created_at, updated_at)
KEY (id)
VALUES (1, 'STORE001', '테스트 매장', '서울시 강남구 테헤란로 123', '02-1234-5678', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Owner account (password: Admin123!)
MERGE INTO users (id, store_id, username, password, role, is_active, created_at, updated_at)
KEY (id)
VALUES (1, 1, 'owner', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'OWNER', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Language seed data
MERGE INTO languages (id, code, name, is_default, is_active)
KEY (id)
VALUES (1, 'ko', '한국어', TRUE, TRUE);

MERGE INTO languages (id, code, name, is_default, is_active)
KEY (id)
VALUES (2, 'en', 'English', FALSE, TRUE);

-- Table seed data
MERGE INTO restaurant_tables (id, store_id, table_number, display_name, status, is_active, created_at, updated_at)
KEY (id)
VALUES (1, 1, 1, '창가석 1', 'AVAILABLE', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO restaurant_tables (id, store_id, table_number, display_name, status, is_active, created_at, updated_at)
KEY (id)
VALUES (2, 1, 2, '창가석 2', 'AVAILABLE', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO restaurant_tables (id, store_id, table_number, display_name, status, is_active, created_at, updated_at)
KEY (id)
VALUES (3, 1, 3, NULL, 'AVAILABLE', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Table credential seed data (password: 1234)
MERGE INTO table_credentials (id, store_id, table_id, table_password, is_configured, created_at, updated_at)
KEY (id)
VALUES (1, 1, 1, '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO table_credentials (id, store_id, table_id, table_password, is_configured, created_at, updated_at)
KEY (id)
VALUES (2, 1, 2, '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

MERGE INTO table_credentials (id, store_id, table_id, table_password, is_configured, created_at, updated_at)
KEY (id)
VALUES (3, 1, 3, '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

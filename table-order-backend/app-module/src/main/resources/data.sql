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

-- Category seed data
INSERT IGNORE INTO categories (id, store_id, name, sort_order, is_active)
VALUES (1, 1, '메인 메뉴', 1, TRUE);

INSERT IGNORE INTO categories (id, store_id, name, sort_order, is_active)
VALUES (2, 1, '사이드', 2, TRUE);

INSERT IGNORE INTO categories (id, store_id, name, sort_order, is_active)
VALUES (3, 1, '음료', 3, TRUE);

-- Category translations
INSERT IGNORE INTO category_translations (id, category_id, language_code, name)
VALUES (1, 1, 'en', 'Main Menu');

INSERT IGNORE INTO category_translations (id, category_id, language_code, name)
VALUES (2, 2, 'en', 'Sides');

INSERT IGNORE INTO category_translations (id, category_id, language_code, name)
VALUES (3, 3, 'en', 'Drinks');

-- Menu seed data
INSERT IGNORE INTO menus (id, store_id, category_id, name, description, price, sort_order, is_active)
VALUES (1, 1, 1, '불고기', '달콤한 양념의 소고기 불고기', 15000, 1, TRUE);

INSERT IGNORE INTO menus (id, store_id, category_id, name, description, price, sort_order, is_active)
VALUES (2, 1, 1, '김치찌개', '돼지고기와 김치로 끓인 찌개', 9000, 2, TRUE);

INSERT IGNORE INTO menus (id, store_id, category_id, name, description, price, sort_order, is_active)
VALUES (3, 1, 2, '계란말이', '부드러운 계란말이', 7000, 1, TRUE);

INSERT IGNORE INTO menus (id, store_id, category_id, name, description, price, sort_order, is_active)
VALUES (4, 1, 3, '콜라', '코카콜라 355ml', 2000, 1, TRUE);

-- Menu translations
INSERT IGNORE INTO menu_translations (id, menu_id, language_code, name, description)
VALUES (1, 1, 'en', 'Bulgogi', 'Sweet marinated beef');

INSERT IGNORE INTO menu_translations (id, menu_id, language_code, name, description)
VALUES (2, 2, 'en', 'Kimchi Stew', 'Stew with pork and kimchi');

INSERT IGNORE INTO menu_translations (id, menu_id, language_code, name, description)
VALUES (3, 3, 'en', 'Egg Roll', 'Soft rolled egg');

INSERT IGNORE INTO menu_translations (id, menu_id, language_code, name, description)
VALUES (4, 4, 'en', 'Cola', 'Coca-Cola 355ml');

# Unit 5 - Domain Entities: 테이블 관리

---

## 1. RestaurantTable (테이블)

매장 내 물리적 테이블을 나타내는 엔티티.

| Field | Type | Constraints | Description |
|---|---|---|---|
| id | Long (PK) | AUTO_INCREMENT | 테이블 고유 ID |
| storeId | Long (FK → stores) | NOT NULL | 소속 매장 ID |
| tableNumber | Integer | NOT NULL, 1~50 | 테이블 번호 |
| displayName | String(50) | NULL 허용 | 표시 이름 (예: "창가석 1") |
| status | Enum | NOT NULL, DEFAULT AVAILABLE | 테이블 상태 |
| isActive | Boolean | NOT NULL, DEFAULT TRUE | 활성 여부 |
| createdAt | LocalDateTime | NOT NULL, AUTO | 생성 시각 |
| updatedAt | LocalDateTime | NOT NULL, AUTO | 수정 시각 |

### TableStatus Enum
| Value | Description |
|---|---|
| AVAILABLE | 사용 가능 (세션 없음) |
| OCCUPIED | 사용 중 (활성 세션 있음) |
| INACTIVE | 비활성화 (리셋 상태, 재설정 필요) |

### Unique Constraint
- `(store_id, table_number)` — 매장 내 테이블 번호 고유

---

## 2. TableSession (테이블 세션)

테이블의 고객 이용 세션을 나타내는 엔티티. 첫 주문 시 생성되고, 이용 완료 시 종료.

| Field | Type | Constraints | Description |
|---|---|---|---|
| id | Long (PK) | AUTO_INCREMENT | 세션 고유 ID |
| sessionUuid | String(36) | NOT NULL, UNIQUE | 세션 UUID (외부 식별자) |
| tableId | Long (FK → restaurant_tables) | NOT NULL | 테이블 ID |
| storeId | Long (FK → stores) | NOT NULL | 매장 ID |
| status | Enum | NOT NULL, DEFAULT ACTIVE | 세션 상태 |
| startedAt | LocalDateTime | NOT NULL | 세션 시작 시각 |
| completedAt | LocalDateTime | NULL | 세션 종료 시각 |
| lastActivityAt | LocalDateTime | NOT NULL | 마지막 활동 시각 (자동 갱신용) |
| createdAt | LocalDateTime | NOT NULL, AUTO | 생성 시각 |

### SessionStatus Enum
| Value | Description |
|---|---|
| ACTIVE | 활성 세션 (고객 이용 중) |
| COMPLETED | 이용 완료 (관리자가 종료) |
| EXPIRED | 만료 (16시간 초과, 활동 없음) |

### Index
- `(table_id, status)` — 테이블별 활성 세션 조회 최적화
- `(store_id, status)` — 매장별 활성 세션 조회

---

## 3. TableCredential (테이블 인증 정보)

태블릿 초기 설정 시 생성되는 테이블 인증 정보. 매장별 공통 비밀번호 사용.

| Field | Type | Constraints | Description |
|---|---|---|---|
| id | Long (PK) | AUTO_INCREMENT | 인증 정보 고유 ID |
| storeId | Long (FK → stores) | NOT NULL | 매장 ID |
| tableId | Long (FK → restaurant_tables) | NOT NULL, UNIQUE | 테이블 ID |
| tablePassword | String(255) | NOT NULL | 매장 공통 비밀번호 (bcrypt 해싱) |
| isConfigured | Boolean | NOT NULL, DEFAULT FALSE | 태블릿 설정 완료 여부 |
| lastLoginAt | LocalDateTime | NULL | 마지막 로그인 시각 |
| createdAt | LocalDateTime | NOT NULL, AUTO | 생성 시각 |
| updatedAt | LocalDateTime | NOT NULL, AUTO | 수정 시각 |

---

## 4. Entity Relationship

```
stores (1) ──── (N) restaurant_tables
                         |
                    (1) ──── (N) table_sessions
                         |
                    (1) ──── (1) table_credentials
```

- Store : RestaurantTable = 1:N (매장당 최대 50개 테이블)
- RestaurantTable : TableSession = 1:N (테이블당 여러 세션 이력)
- RestaurantTable : TableCredential = 1:1 (테이블당 1개 인증 정보)
- TableSession은 Order 엔티티와 연결 (Unit 4 통합 시 session_uuid로 참조)

---

## 5. DB Schema (SQL)

```sql
CREATE TABLE IF NOT EXISTS restaurant_tables (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL,
    table_number INT NOT NULL,
    display_name VARCHAR(50),
    status ENUM('AVAILABLE', 'OCCUPIED', 'INACTIVE') NOT NULL DEFAULT 'AVAILABLE',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_store_table (store_id, table_number),
    FOREIGN KEY (store_id) REFERENCES stores(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS table_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_uuid VARCHAR(36) NOT NULL UNIQUE,
    table_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    status ENUM('ACTIVE', 'COMPLETED', 'EXPIRED') NOT NULL DEFAULT 'ACTIVE',
    started_at DATETIME NOT NULL,
    completed_at DATETIME,
    last_activity_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_table_status (table_id, status),
    INDEX idx_store_status (store_id, status),
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id),
    FOREIGN KEY (store_id) REFERENCES stores(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS table_credentials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL,
    table_id BIGINT NOT NULL UNIQUE,
    table_password VARCHAR(255) NOT NULL,
    is_configured BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (store_id) REFERENCES stores(id),
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

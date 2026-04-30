# Unit 5 - Logical Components: 테이블 관리

---

## 1. Backend Components

### 1.1 table-module 구조

```
table-module/
└── src/main/java/com/tableorder/table/
    ├── controller/
    │   └── TableController.java
    ├── service/
    │   ├── TableService.java
    │   ├── TableSessionService.java
    │   └── TableCacheService.java
    ├── entity/
    │   ├── RestaurantTable.java
    │   ├── TableSession.java
    │   └── TableCredential.java
    ├── repository/
    │   ├── RestaurantTableRepository.java
    │   ├── TableSessionRepository.java
    │   └── TableCredentialRepository.java
    └── dto/
        ├── TableSetupRequest.java
        ├── TableLoginRequest.java
        ├── TableDto.java
        ├── TableDetailDto.java
        ├── SessionDto.java
        ├── SessionSummaryDto.java
        ├── SessionHistoryDto.java
        └── OrderHistoryFilterRequest.java
```

### 1.2 Component 상세

#### TableController
| Method | HTTP | Endpoint | Role | Purpose |
|---|---|---|---|---|
| setupTable() | POST | /api/v1/stores/{storeId}/tables | OWNER | 테이블 초기 설정 |
| getTablesByStore() | GET | /api/v1/stores/{storeId}/tables | OWNER, MANAGER | 테이블 목록 조회 |
| getTableDetail() | GET | /api/v1/stores/{storeId}/tables/{tableId} | OWNER, MANAGER | 테이블 상세 조회 |
| completeTableSession() | POST | /api/v1/stores/{storeId}/tables/{tableId}/complete | OWNER, MANAGER | 이용 완료 |
| resetTable() | POST | /api/v1/stores/{storeId}/tables/{tableId}/reset | OWNER | 테이블 리셋 |
| getOrderHistory() | GET | /api/v1/stores/{storeId}/order-history | OWNER, MANAGER | 과거 주문 내역 |

#### TableService
| Method | Purpose |
|---|---|
| setupTable(storeId, request) | 테이블 생성 + 인증 정보 설정 |
| getTablesByStore(storeId) | 매장 테이블 목록 (캐시 활용) |
| getTableDetail(storeId, tableId) | 테이블 상세 + 활성 세션 정보 |
| resetTable(storeId, tableId) | 테이블 리셋 (설정 초기화) |

#### TableSessionService
| Method | Purpose |
|---|---|
| getOrCreateSession(tableId, storeId) | 세션 조회 또는 생성 |
| getActiveSession(tableId) | 활성 세션 조회 (Lazy 만료 체크) |
| completeSession(storeId, tableId) | 이용 완료 처리 |
| updateActivity(sessionUuid) | 세션 활동 갱신 |
| getSessionHistory(storeId, filter) | 과거 세션 이력 조회 |

#### TableCacheService
| Method | Purpose |
|---|---|
| getTablesByStore(storeId) | 캐시된 테이블 목록 반환 |
| evictStoreCache(storeId) | 매장 캐시 무효화 |
| evictAll() | 전체 캐시 초기화 |

---

## 2. auth-module 확장

### 2.1 추가/수정 파일

| File | Change Type | Description |
|---|---|---|
| AuthController.java | 수정 | tableLogin() 엔드포인트 추가 |
| AuthService.java | 수정 | tableLogin() 메서드 추가 |
| JwtTokenProvider.java | 수정 | generateTableToken(), getTableId() 추가 |
| JwtAuthenticationFilter.java | 수정 | TABLE 역할 토큰 처리 |
| SecurityConfig.java | 수정 | 테이블 관련 URL 패턴 권한 설정 |

### 2.2 추가 DTO

| DTO | Fields |
|---|---|
| TableLoginRequest | storeCode, tableNumber, tablePassword |

---

## 3. common-module 확장

### 3.1 ErrorCode 추가

기존 ErrorCode enum에 테이블 관련 에러 코드 7개 추가

---

## 4. app-module 확장

### 4.1 build.gradle
- `implementation project(':table-module')` 추가

### 4.2 schema.sql
- restaurant_tables, table_sessions, table_credentials 테이블 DDL 추가

### 4.3 data.sql (선택)
- 테스트용 테이블 시드 데이터 추가

---

## 5. Frontend Components

### 5.1 신규 파일

```
table-order-frontend/src/
├── pages/
│   ├── customer/
│   │   └── TableSetupPage.js
│   └── admin/
│       └── OrderHistoryAdminPage.js
├── components/
│   └── admin/
│       ├── TableManagementSection.js
│       ├── TableGrid.js
│       ├── TableCard.js
│       └── TableSetupModal.js
└── services/
    └── TableService.js
```

### 5.2 기존 파일 수정

| File | Change |
|---|---|
| App.js | /table/setup, /admin/order-history 라우트 추가 |
| services/ApiService.js | 테이블 API 엔드포인트 추가 (해당 시) |

---

## 6. DB Schema 추가

### 테이블 3개 추가
1. **restaurant_tables** - 테이블 정보
2. **table_sessions** - 세션 이력
3. **table_credentials** - 테이블 인증 정보

### 인덱스
- `idx_table_status (table_id, status)` - 테이블별 활성 세션 조회
- `idx_store_status (store_id, status)` - 매장별 활성 세션 조회
- `uk_store_table (store_id, table_number)` - 매장 내 테이블 번호 고유

---

## 7. 통합 포인트 (Unit 4 연동 - Mock)

### 개발 중
- 주문 관련 데이터는 Mock 반환
- `getSessionOrderCount()` → 0 반환
- `getSessionTotalAmount()` → BigDecimal.ZERO 반환

### 통합 시
- Order 엔티티에 `session_uuid` 필드 추가
- OrderService에서 세션별 주문 조회 메서드 제공
- TableSessionService에서 OrderService 호출

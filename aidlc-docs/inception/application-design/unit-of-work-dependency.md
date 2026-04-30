# 테이블오더 서비스 - Unit of Work Dependencies

## 1. Unit Dependency Matrix

| Unit | Depends On | Depended By |
|---|---|---|
| **Unit 1** (인프라 + 인증) | (none) | Unit 2, 3, 4 |
| **Unit 2** (메뉴 기능) | Unit 1 | Unit 3 |
| **Unit 3** (주문 기능) | Unit 1, Unit 2 | Unit 4 |
| **Unit 4** (테이블 관리) | Unit 1, Unit 3 | (none) |

## 2. Development Sequence

### Phase 1: Foundation
- **Unit 1** (인프라 + 인증) - 필수 선행

### Phase 2: Menu
- **Unit 2** (메뉴 기능) - Unit 1 완료 후

### Phase 3: Order
- **Unit 3** (주문 기능) - Unit 1, 2 완료 후

### Phase 4: Table
- **Unit 4** (테이블 관리) - Unit 1, 3 완료 후

## 3. Integration Points

| From | To | Integration Type | Description |
|---|---|---|---|
| Unit 2 → Unit 3 | order-module → menu-module | Service Call | 주문 생성 시 메뉴 가격 검증 |
| Unit 3 → Unit 4 | table-module → order-module | Service Call | 이용 완료 시 주문 이력 이동 |
| Unit 3 → Unit 1 | order-module → auth-module | Security Filter | 주문 API 인증/인가 |
| Unit 3 → Unit 3 | order-module → sse-module | Event Publish | 주문 이벤트 실시간 전달 |
| Unit 4 → Unit 3 | table-module → sse-module | Event Publish | 테이블 이벤트 실시간 전달 |

## 4. Testing Checkpoints

| After Unit | Integration Test Scope |
|---|---|
| Unit 1 완료 | 인증 흐름 (로그인 → JWT → API 접근), DB 연결, RBAC, 관리자 로그인 UI |
| Unit 2 완료 | 메뉴 CRUD API + 프론트엔드 메뉴 조회 + 다국어 전환 |
| Unit 3 완료 | 주문 생성 → SSE 알림 → 상태 변경 전체 흐름 |
| Unit 4 완료 | 테이블 세션 라이프사이클 전체 (설정 → 주문 → 이용 완료) |
| 전체 완료 | End-to-End: 고객 주문 → 관리자 모니터링 → 이용 완료 |

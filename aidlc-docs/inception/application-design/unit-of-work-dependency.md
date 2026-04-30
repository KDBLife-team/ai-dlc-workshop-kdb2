# 테이블오더 서비스 - Unit of Work Dependencies

## 1. Unit Dependency Matrix

| Unit | Depends On | Depended By | 병렬 가능 |
|---|---|---|:---:|
| **Unit 1** (공통 인프라) | (none) | Unit 2, 3, 4, 5 | 선행 |
| **Unit 2** (인증/계정) | Unit 1 | (none) | ● |
| **Unit 3** (메뉴) | Unit 1 | (none) | ● |
| **Unit 4** (주문) | Unit 1 | (none) | ● |
| **Unit 5** (테이블) | Unit 1 | (none) | ● |

## 2. Development Sequence

### Phase 1: Foundation (선행)
- **Unit 1** (공통 인프라) — 필수 선행

### Phase 2: Feature Development (병렬)
- **Unit 2** (인증/계정) — Unit 1 완료 후 병렬
- **Unit 3** (메뉴) — Unit 1 완료 후 병렬
- **Unit 4** (주문) — Unit 1 완료 후 병렬
- **Unit 5** (테이블) — Unit 1 완료 후 병렬

### Phase 3: Integration (통합)
- Unit 4 ↔ Unit 3 연결 (주문 시 메뉴 가격 검증)
- Unit 5 ↔ Unit 4 연결 (이용 완료 시 주문 이력 이동)
- Unit 4 ↔ Unit 5 연결 (주문 생성 시 세션 확인)
- End-to-End 통합 테스트

## 3. Integration Points (통합 시 연결)

| From | To | Type | Description | 병렬 개발 전략 |
|---|---|---|---|---|
| Unit 4 → Unit 3 | order → menu | Service Call | 메뉴 가격 검증 | Mock MenuService |
| Unit 5 → Unit 4 | table → order | Service Call | 주문 이력 이동 | Mock OrderService |
| Unit 4 → Unit 5 | order → table | Service Call | 세션 확인/시작 | Mock TableService |
| Unit 4 → Unit 4 | order → sse | Event Publish | 주문 이벤트 전달 | 동일 유닛 내 |
| Unit 5 → Unit 4 | table → sse | Event Publish | 테이블 이벤트 전달 | Mock SseService |

## 4. Testing Checkpoints

| Phase | Test Scope |
|---|---|
| Unit 1 완료 | 인증 흐름, DB 연결, RBAC, 공통 컴포넌트 |
| Unit 2 완료 | 관리자 로그인 UI, 매니저 CRUD |
| Unit 3 완료 | 메뉴 CRUD API + 고객 메뉴 조회 + 다국어 |
| Unit 4 완료 | 주문 생성/상태 변경 + SSE + 대시보드 (Mock 의존성) |
| Unit 5 완료 | 테이블 세션 관리 + 태블릿 설정 (Mock 의존성) |
| 통합 완료 | E2E: 고객 주문 → 관리자 모니터링 → 이용 완료 |

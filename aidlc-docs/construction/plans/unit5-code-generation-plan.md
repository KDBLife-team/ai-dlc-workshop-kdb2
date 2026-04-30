# Code Generation Plan - Unit 5: 테이블 관리

## Unit Context
- **Unit**: Unit 5 - 테이블 관리 (Table Management)
- **Stories**: US-C01, US-C02, US-A06, US-A08, US-A09
- **Backend Module**: table-module (신규) + auth-module, common-module, app-module (확장)
- **Frontend**: TableSetupPage, TableManagementSection, OrderHistoryAdminPage
- **Tech Stack**: Java 21, Spring Boot 3.3.x, Gradle Groovy, React 18, MySQL 8.x

## Code Location
- **Backend**: `table-order-backend/` (workspace root)
- **Frontend**: `table-order-frontend/` (workspace root)
- **Documentation**: `aidlc-docs/construction/unit5-table/code/`

---

## Generation Steps

### Phase 1: common-module 확장
- [x] Step 1: ErrorCode enum에 테이블 관련 에러 코드 7개 추가

### Phase 2: table-module 프로젝트 설정
- [x] Step 2: table-module/build.gradle 생성
- [x] Step 3: 엔티티 생성 (RestaurantTable, TableSession, TableCredential)

### Phase 3: table-module Repository 레이어
- [x] Step 4: Repository 생성 (RestaurantTableRepository, TableSessionRepository, TableCredentialRepository)

### Phase 4: table-module DTO
- [x] Step 5: DTO 생성 (TableSetupRequest, TableDto, TableDetailDto, SessionDto, SessionSummaryDto, SessionHistoryDto, OrderHistoryFilterRequest)

### Phase 5: table-module Service 레이어
- [x] Step 6: TableCacheService 생성
- [x] Step 7: TableSessionService 생성
- [x] Step 8: TableService 생성

### Phase 6: table-module Controller 레이어
- [x] Step 9: TableController 생성

### Phase 7: auth-module 확장 (테이블 인증)
- [x] Step 10: TableLoginRequest DTO 추가
- [x] Step 11: JwtTokenProvider 확장 (generateTableToken, getTableId)
- [x] Step 12: AuthService 확장 (tableLogin 메서드)
- [x] Step 13: AuthController 확장 (tableLogin 엔드포인트)
- [x] Step 14: JwtAuthenticationFilter 확장 (TABLE 역할 처리)
- [x] Step 15: SecurityConfig 확장 (테이블 URL 패턴 권한)

### Phase 8: app-module 확장
- [x] Step 16: app-module/build.gradle에 table-module 의존성 추가
- [x] Step 17: schema.sql에 테이블 관련 DDL 추가
- [x] Step 18: data.sql에 테이블 시드 데이터 추가

### Phase 9: 백엔드 단위 테스트
- [x] Step 19: TableCacheService 단위 테스트
- [x] Step 20: TableSessionService 단위 테스트
- [x] Step 21: TableService 단위 테스트
- [x] Step 22: AuthService (tableLogin) 단위 테스트
- [x] Step 23: JwtTokenProvider (테이블 토큰) 단위 테스트
- [x] Step 24: 엔티티 단위 테스트 (RestaurantTable, TableSession)

### Phase 10: Frontend 코드 생성
- [x] Step 25: TableService (API 호출) 생성
- [x] Step 26: TableSetupPage 생성
- [x] Step 27: TableCard 컴포넌트 생성
- [x] Step 28: TableGrid 컴포넌트 생성
- [x] Step 29: TableSetupModal 컴포넌트 생성
- [x] Step 30: TableManagementSection 컴포넌트 생성
- [x] Step 31: OrderHistoryAdminPage 생성
- [x] Step 32: App.js 라우트 추가

### Phase 11: Frontend 단위 테스트
- [ ] Step 33: TableSetupPage 단위 테스트
- [ ] Step 34: TableManagementSection 단위 테스트

### Phase 12: Documentation
- [ ] Step 35: Unit 5 코드 생성 요약 문서

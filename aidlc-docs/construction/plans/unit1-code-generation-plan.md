# Code Generation Plan - Unit 1: 공통 인프라

## Unit Context
- **Unit**: Unit 1 - 공통 인프라 (Infrastructure & Auth)
- **Stories**: US-X02 (RBAC), US-X03 (보안 인증)
- **Backend Modules**: common, auth, store, user, i18n, app
- **Frontend**: 프로젝트 초기 설정, AuthContext, ApiService, 공통 컴포넌트
- **Tech Stack**: Java 21, Spring Boot 3.3.x, Gradle Groovy, React 18 CRA, MySQL 8.x

## Code Location
- **Backend**: `table-order-backend/` (workspace root)
- **Frontend**: `table-order-frontend/` (workspace root)
- **Documentation**: `aidlc-docs/construction/unit1-infra-auth/code/`

---

## Generation Steps

### Phase 1: Backend Project Structure
- [x] Step 1: Gradle 루트 프로젝트 설정
- [x] Step 2~7: 각 모듈 build.gradle
- [x] Step 8: application.yml 설정

### Phase 2: Common Module 코드 생성
- [x] Step 9: ApiResponse, PageResponse
- [x] Step 10: BusinessException 및 ErrorCode
- [x] Step 11: GlobalExceptionHandler
- [x] Step 12: AuditableEntity
- [ ] Step 13: Common Module 단위 테스트

### Phase 3: Store Module 코드 생성
- [x] Step 14: Store 엔티티, Repository, Service, Controller, DTO
- [ ] Step 15: Store Module 단위 테스트

### Phase 4: Auth Module 코드 생성
- [x] Step 16: JwtTokenProvider
- [x] Step 17: JwtAuthenticationFilter
- [x] Step 18: StoreAccessFilter → SecurityConfig에 통합
- [x] Step 19: SecurityConfig
- [x] Step 20: SecurityHeaderConfig → SecurityConfig에 통합
- [x] Step 21: LoginAttempt 엔티티, Repository, Service
- [x] Step 22: RefreshToken 엔티티, Repository
- [x] Step 23: AuthController, AuthService, DTO
- [x] Step 24: JwtUserDetails
- [ ] Step 25: Auth Module 단위 테스트

### Phase 5: User Module 코드 생성
- [x] Step 26: User 엔티티, Repository, Service, Controller, DTO
- [ ] Step 27: User Module 단위 테스트

### Phase 6: I18n Module 코드 생성
- [x] Step 28: Language 엔티티, Repository
- [ ] Step 29: I18n Module 단위 테스트

### Phase 7: App Module 및 DB
- [x] Step 30: Spring Boot Application 메인 클래스
- [x] Step 31: CorsConfig → SecurityConfig에 통합
- [x] Step 32: DB 스키마 마이그레이션 (schema.sql)
- [x] Step 33: 시드 데이터 (data.sql)

### Phase 8: Frontend 프로젝트 설정
- [ ] Step 34: React CRA 프로젝트 초기 설정 (package.json, 의존성)
- [ ] Step 35: 프로젝트 구조 생성 (pages, components, contexts, services, i18n, utils)
- [ ] Step 36: Axios ApiService (Interceptor 포함)
- [ ] Step 37: AuthContext (인증 상태 관리)
- [ ] Step 38: AuthService (로그인/로그아웃/토큰 갱신)
- [ ] Step 39: ProtectedRoute 컴포넌트
- [ ] Step 40: App.js 라우팅 설정
- [ ] Step 41: 공통 컴포넌트 (Header, ConfirmDialog, ErrorMessage, LoadingSpinner)
- [ ] Step 42: i18n 기본 설정 (ko.json, en.json)
- [ ] Step 43: Frontend 단위 테스트 (AuthContext, ApiService, ProtectedRoute)

### Phase 9: Documentation
- [ ] Step 44: Unit 1 코드 생성 요약 문서

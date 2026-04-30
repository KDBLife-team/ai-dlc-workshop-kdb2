# 테이블오더 서비스 - Units of Work

> **개발 전략**: Unit 1 공통 인프라 선행 → Unit 2~5 병렬 개발
> **유닛 수**: 5개 (1 공통 + 4 병렬)

---

## Unit 1: 공통 인프라 (Common Infrastructure) — 선행 필수

### 범위
Spring Boot 프로젝트 초기 설정, 공통 모듈, 인증/인가, DB 스키마, React 프로젝트 초기 설정

### 책임
- 프로젝트 구조 생성 (Multi-Module Gradle + React CRA)
- common-module: 글로벌 예외 처리, 공통 응답 포맷, 유효성 검증, 로깅, CORS, 보안 헤더
- auth-module: JWT 인증/인가, 로그인/로그아웃, 로그인 시도 제한, RBAC
- store-module: 매장 정보 조회
- i18n-module: 다국어 지원 인프라
- MySQL 전체 데이터베이스 스키마 생성 및 시드 데이터
- React 프로젝트 초기 설정: 라우팅, AuthContext, ApiService (Axios Interceptor), i18n 기본 설정
- Frontend 공통 컴포넌트: Header/Navigation, ConfirmDialog, ErrorMessage, LoadingSpinner

### 모듈 구성
```
Backend:  common-module/, auth-module/, store-module/, i18n-module/, app-module/
Frontend: 프로젝트 초기 설정, contexts/AuthContext, services/ApiService
          components/shared/Header, ConfirmDialog, ErrorMessage, LoadingSpinner
          i18n/ 기본 설정
```

### 관련 User Stories
- US-X02 (역할 기반 접근 제어)
- US-X03 (보안 인증 및 세션 관리)

---

## Unit 2: 인증/계정 관리 (Auth & Account) — 병렬

### 범위
관리자 로그인 UI, 매니저 계정 관리 백엔드 API + UI

### 책임
- user-module: 매니저 계정 CRUD
- Frontend: AdminLoginPage, ManagerAccountPage

### 모듈 구성
```
Backend:  user-module/
Frontend: pages/admin/AdminLoginPage, pages/admin/ManagerAccountPage
```

### 관련 User Stories
- US-A01 (관리자 로그인)
- US-A14, US-A15 (매니저 계정 관리)

---

## Unit 3: 메뉴 기능 (Menu Feature) — 병렬

### 범위
메뉴 관리 백엔드 API + 고객 메뉴 조회 프론트엔드 + 관리자 메뉴 관리 프론트엔드

### 책임
- menu-module: 메뉴 CRUD, 카테고리 관리, 순서 조정, 이미지 자동 검색, 다국어 메뉴 데이터
- Frontend 고객: MenuPage (카테고리별 메뉴 조회, 다국어 전환)
- Frontend 관리자: MenuManagementPage (메뉴 CRUD, 드래그앤드롭 순서)
- Frontend 공통: MenuCard, LanguageSwitcher, LanguageContext

### 모듈 구성
```
Backend:  menu-module/
Frontend: pages/customer/MenuPage, pages/admin/MenuManagementPage
          components/shared/MenuCard, LanguageSwitcher
          contexts/LanguageContext
```

### 관련 User Stories
- US-C03, US-C04, US-C05 (메뉴 조회, 카테고리 이동, 다국어)
- US-A10, US-A11, US-A12, US-A13 (메뉴 등록/수정/삭제/순서)
- US-X01 (다국어 UI 전환)

---

## Unit 4: 주문 기능 (Order Feature) — 병렬

### 범위
주문 생성/관리 백엔드 API + 고객 장바구니/주문 프론트엔드 + 관리자 주문 모니터링 프론트엔드

### 책임
- order-module: 주문 생성, 상태 변경, 삭제, 세션별 조회, 이력 조회, 금액 계산
- sse-module: SSE 연결 관리, 주문 이벤트 브로드캐스트
- Frontend 고객: CartPage, OrderConfirmPage, OrderHistoryPage
- Frontend 관리자: DashboardPage (실시간 주문 모니터링), TableDetailPage
- Frontend 공통: OrderCard, TableCard, CartContext, SSEService

### 모듈 구성
```
Backend:  order-module/, sse-module/
Frontend: pages/customer/CartPage, OrderConfirmPage, OrderHistoryPage
          pages/admin/DashboardPage, TableDetailPage
          components/shared/OrderCard, TableCard
          contexts/CartContext, services/SSEService
```

### 관련 User Stories
- US-C06~C11 (장바구니, 주문 생성, 주문 내역)
- US-A02~A05 (실시간 모니터링, 상세 보기, 상태 변경, 필터링)
- US-A07 (주문 삭제)

### 통합 시 의존성
- menu-module의 Menu 엔티티 참조 (주문 생성 시 메뉴 가격 검증)
- 개발 중에는 Menu ID + 가격을 요청에 포함하여 독립 개발 가능, 통합 시 검증 로직 연결

---

## Unit 5: 테이블 관리 기능 (Table Management) — 병렬

### 범위
테이블/세션 관리 백엔드 API + 태블릿 초기 설정 + 관리자 테이블 관리 프론트엔드

### 책임
- table-module: 테이블 초기 설정, 세션 시작/종료, 이용 완료, 리셋
- Frontend 고객: TableSetupPage (태블릿 초기 설정)
- Frontend 관리자: OrderHistoryAdminPage (과거 주문 내역)

### 모듈 구성
```
Backend:  table-module/
Frontend: pages/customer/TableSetupPage
          pages/admin/OrderHistoryAdminPage
```

### 관련 User Stories
- US-C01, US-C02 (태블릿 초기 설정, 자동 로그인)
- US-A06 (테이블 태블릿 초기 설정)
- US-A08 (이용 완료)
- US-A09 (과거 주문 내역)

### 통합 시 의존성
- order-module의 Order 엔티티 참조 (이용 완료 시 주문 이력 이동)
- 개발 중에는 테이블 세션 관리만 독립 구현, 통합 시 주문 이력 이동 로직 연결

---

## 개발 순서

```
                    Unit 1 (공통 인프라) — 선행 필수
                           |
          +----------------+----------------+----------------+
          |                |                |                |
     Unit 2 (인증)    Unit 3 (메뉴)    Unit 4 (주문)    Unit 5 (테이블)
       병렬              병렬              병렬              병렬
          |                |                |                |
          +----------------+----------------+----------------+
                           |
                    통합 테스트 (Integration)
```

### 병렬 개발 전략
- **Unit 1 완료 후** Unit 2~5를 동시에 개발 가능
- 각 유닛은 Unit 1의 공통 모듈(auth, common, store, i18n)만 의존
- **유닛 간 의존성은 인터페이스로 분리**: 개발 중에는 Mock/Stub 사용, 통합 시 실제 구현 연결
- **통합 포인트**:
  - Unit 4 (주문) ↔ Unit 3 (메뉴): 주문 생성 시 메뉴 가격 검증
  - Unit 5 (테이블) ↔ Unit 4 (주문): 이용 완료 시 주문 이력 이동
  - Unit 4 (주문) ↔ Unit 5 (테이블): 주문 생성 시 세션 확인/시작

---

## Code Organization Strategy (Greenfield)

### Backend
```
table-order-backend/
+-- build.gradle (root)
+-- settings.gradle
+-- common-module/
+-- auth-module/
+-- store-module/
+-- i18n-module/
+-- user-module/
+-- menu-module/
+-- order-module/
+-- table-module/
+-- sse-module/
+-- app-module/
```

### Frontend
```
table-order-frontend/
+-- package.json
+-- src/
    +-- App.js
    +-- index.js
    +-- pages/
    |   +-- customer/
    |   +-- admin/
    +-- components/
    |   +-- shared/
    |   +-- customer/
    |   +-- admin/
    +-- contexts/
    +-- services/
    +-- hooks/
    +-- i18n/
    +-- utils/
```

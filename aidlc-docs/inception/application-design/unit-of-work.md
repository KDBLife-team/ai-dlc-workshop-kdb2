# 테이블오더 서비스 - Units of Work

> **개발 전략**: 기능 단위로 백엔드+프론트엔드 함께 개발
> **백엔드 모듈 우선순위**: 인프라 모듈 먼저 → 비즈니스 모듈
> **유닛 수**: 4개

---

## Unit 1: 인프라 기반 + 인증/계정 관리 (Infrastructure & Auth)

### 범위
Spring Boot 프로젝트 초기 설정, 인프라 모듈, 인증/인가, 관리자 로그인 UI, 매니저 계정 관리 UI

### 책임
- 프로젝트 구조 생성 (Multi-Module Gradle)
- common-module: 글로벌 예외 처리, 공통 응답 포맷, 유효성 검증, 로깅, CORS, 보안 헤더
- store-module: 매장 정보 조회
- auth-module: JWT 인증/인가, 로그인/로그아웃, 로그인 시도 제한, RBAC
- user-module: 매니저 계정 CRUD
- i18n-module: 다국어 지원 인프라
- MySQL 데이터베이스 스키마 생성 및 시드 데이터
- React 프로젝트 초기 설정, 라우팅, 공통 레이아웃
- Frontend: AdminLoginPage, ManagerAccountPage, AuthContext, Header/Navigation

### 모듈 구성
```
Backend:  common-module/, auth-module/, store-module/, user-module/, i18n-module/, app-module/
Frontend: 프로젝트 초기 설정, pages/admin/AdminLoginPage, ManagerAccountPage
          contexts/AuthContext, components/shared/Header, ConfirmDialog, ErrorMessage
```

### 관련 User Stories
- US-A01 (관리자 로그인)
- US-A14, US-A15 (매니저 계정 관리)
- US-X02 (역할 기반 접근 제어)
- US-X03 (보안 인증 및 세션 관리)

---

## Unit 2: 메뉴 기능 (Menu Feature)

### 범위
메뉴 관리 백엔드 API + 고객 메뉴 조회 프론트엔드 + 관리자 메뉴 관리 프론트엔드

### 책임
- menu-module: 메뉴 CRUD, 카테고리 관리, 순서 조정, 이미지 자동 검색, 다국어 메뉴 데이터
- Frontend 고객: MenuPage (카테고리별 메뉴 조회, 다국어 전환)
- Frontend 관리자: MenuManagementPage (메뉴 CRUD, 드래그앤드롭 순서)
- Frontend 공통: MenuCard, LanguageSwitcher, i18n 설정

### 모듈 구성
```
Backend:  menu-module/
Frontend: pages/customer/MenuPage, pages/admin/MenuManagementPage
          components/shared/MenuCard, LanguageSwitcher
          i18n/, contexts/LanguageContext
```

### 관련 User Stories
- US-C03, US-C04, US-C05 (메뉴 조회, 카테고리 이동, 다국어)
- US-A10, US-A11, US-A12, US-A13 (메뉴 등록/수정/삭제/순서)
- US-X01 (다국어 UI 전환)

---

## Unit 3: 주문 기능 (Order Feature)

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

---

## Unit 4: 테이블 관리 기능 (Table Management Feature)

### 범위
테이블/세션 관리 백엔드 API + 태블릿 초기 설정 + 관리자 테이블 관리 프론트엔드

### 책임
- table-module: 테이블 초기 설정, 세션 시작/종료, 이용 완료, 리셋
- Frontend 고객: TableSetupPage (태블릿 초기 설정)
- Frontend 관리자: OrderHistoryAdminPage (과거 주문 내역)
- Frontend 공통: AuthContext (태블릿 자동 로그인 부분)

### 모듈 구성
```
Backend:  table-module/
Frontend: pages/customer/TableSetupPage
          pages/admin/OrderHistoryAdminPage
          contexts/AuthContext (태블릿 인증 부분)
```

### 관련 User Stories
- US-C01, US-C02 (태블릿 초기 설정, 자동 로그인)
- US-A06 (테이블 태블릿 초기 설정)
- US-A08 (이용 완료)
- US-A09 (과거 주문 내역)

---

## 개발 순서

```
Unit 1 (인프라 + 인증)
  |
  +---> Unit 2 (메뉴 기능) ---> Unit 3 (주문 기능) ---> Unit 4 (테이블 관리)
```

1. **Unit 1**: 인프라 + 인증 (프로젝트 설정, DB, 인증, 공통 모듈, 관리자 로그인 UI)
2. **Unit 2**: 메뉴 기능 (메뉴 CRUD + 고객 메뉴 조회 + 다국어)
3. **Unit 3**: 주문 기능 (장바구니 + 주문 + 실시간 대시보드 + SSE)
4. **Unit 4**: 테이블 관리 (태블릿 설정 + 세션 관리 + 과거 이력)

---

## Code Organization Strategy (Greenfield)

### Backend
```
table-order-backend/
+-- build.gradle (root)
+-- settings.gradle
+-- common-module/
|   +-- src/main/java/com/tableorder/common/
+-- auth-module/
|   +-- src/main/java/com/tableorder/auth/
+-- store-module/
|   +-- src/main/java/com/tableorder/store/
+-- menu-module/
|   +-- src/main/java/com/tableorder/menu/
+-- order-module/
|   +-- src/main/java/com/tableorder/order/
+-- table-module/
|   +-- src/main/java/com/tableorder/table/
+-- sse-module/
|   +-- src/main/java/com/tableorder/sse/
+-- user-module/
|   +-- src/main/java/com/tableorder/user/
+-- i18n-module/
|   +-- src/main/java/com/tableorder/i18n/
+-- app-module/
    +-- src/main/java/com/tableorder/app/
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

# 테이블오더 서비스 - Application Design (통합)

## 1. System Architecture Overview

### 1.1 기술 스택
| Layer | Technology |
|---|---|
| Backend | Spring Boot (Java), Multi-Module |
| Frontend | React (JavaScript), 단일 프로젝트 (라우팅 분리) |
| Database | MySQL |
| Real-time | SSE (Server-Sent Events) |
| Auth | JWT + bcrypt |
| API Style | RESTful + 버전 관리 (/api/v1/...) |

### 1.2 시스템 구성도

```
+-------------------+     +-------------------+
|   Customer App    |     |    Admin App      |
|   (React - 태블릿)|     |    (React - PC)   |
+--------+----------+     +--------+----------+
         |  REST API               |  REST API + SSE
         v                         v
+------------------------------------------+
|        Spring Boot API Server            |
|  +------+ +------+ +------+ +------+    |
|  | auth | | menu | | order| | table|    |
|  +------+ +------+ +------+ +------+    |
|  +------+ +------+ +------+ +------+    |
|  | user | | i18n | |  sse | | store|    |
|  +------+ +------+ +------+ +------+    |
|  +--------------------------------------+|
|  |           common-module              ||
|  +--------------------------------------+|
+------------------------------------------+
         |
         v
+-------------------+
|      MySQL        |
+-------------------+
```

---

## 2. Backend Architecture (Spring Boot Multi-Module)

### 2.1 Module Structure
```
table-order-backend/
+-- common-module/          # 공통 유틸, 예외처리, 설정
+-- auth-module/            # 인증/인가, JWT, RBAC
+-- store-module/           # 매장 정보 관리
+-- menu-module/            # 메뉴/카테고리 CRUD, 이미지 검색
+-- order-module/           # 주문 생성/상태/이력 관리
+-- table-module/           # 테이블/세션 라이프사이클
+-- sse-module/             # SSE 실시간 이벤트
+-- user-module/            # 관리자 계정 관리
+-- i18n-module/            # 다국어 지원
+-- app-module/             # Spring Boot Application (진입점)
```

### 2.2 Layer Architecture (각 모듈 내부)
```
Controller (REST API) → Service (Business Logic) → Repository (Data Access)
```

---

## 3. Frontend Architecture (React 단일 프로젝트)

### 3.1 Project Structure
```
table-order-frontend/
+-- src/
    +-- pages/
    |   +-- customer/       # 고객용 페이지
    |   +-- admin/          # 관리자용 페이지
    +-- components/
    |   +-- shared/         # 공통 컴포넌트
    |   +-- customer/       # 고객 전용 컴포넌트
    |   +-- admin/          # 관리자 전용 컴포넌트
    +-- contexts/           # React Context (Auth, Cart, Language)
    +-- services/           # API 호출, SSE 서비스
    +-- i18n/               # 다국어 리소스
    +-- hooks/              # Custom Hooks
    +-- utils/              # 유틸리티
```

### 3.2 Routing Structure
- `/` → 고객 메뉴 화면 (기본)
- `/cart` → 장바구니
- `/order-confirm` → 주문 확인
- `/orders` → 주문 내역
- `/setup` → 태블릿 초기 설정
- `/admin/login` → 관리자 로그인
- `/admin/dashboard` → 주문 대시보드
- `/admin/menus` → 메뉴 관리
- `/admin/managers` → 매니저 계정 관리

---

## 4. API Design (RESTful + v1)

### 4.1 API Endpoint Summary

| Domain | Endpoints | Auth Required |
|---|---|---|
| Auth | `/api/v1/auth/**` | No (login), Yes (logout/refresh) |
| Store | `/api/v1/stores/**` | Yes |
| Menu | `/api/v1/stores/{id}/menus/**` | Read: Table/Admin, Write: Owner |
| Order | `/api/v1/stores/{id}/orders/**` | Table (create), Admin (manage) |
| Table | `/api/v1/stores/{id}/tables/**` | Admin |
| SSE | `/api/v1/stores/{id}/sse/**` | Admin |
| User | `/api/v1/stores/{id}/managers/**` | Owner |
| Category | `/api/v1/stores/{id}/categories/**` | Read: All, Write: Owner |

### 4.2 Authentication Flow
1. Admin: POST `/api/v1/auth/admin/login` → JWT 발급 → Authorization: Bearer {token}
2. Table: POST `/api/v1/auth/table/login` → JWT 발급 → 로컬 저장 → 자동 인증

### 4.3 Role-Based Access Control
| Endpoint | Owner | Manager | Table |
|---|:---:|:---:|:---:|
| Menu Read | ● | ● | ● |
| Menu Write | ● | - | - |
| Order Create | - | - | ● |
| Order Status Change | ● | ● | - |
| Order Delete | ● | ● | - |
| Table Setup | ● | - | - |
| Table Complete | ● | ● | - |
| Manager CRUD | ● | - | - |
| SSE Subscribe | ● | ● | - |

---

## 5. Real-time Communication (SSE)

### 5.1 Event Types
| Event | Trigger | Data |
|---|---|---|
| `NEW_ORDER` | 고객 주문 생성 | OrderDTO |
| `ORDER_STATUS_CHANGED` | 관리자 상태 변경 | OrderDTO |
| `ORDER_DELETED` | 관리자 주문 삭제 | orderId, tableId |
| `TABLE_SESSION_COMPLETED` | 이용 완료 처리 | tableId |

### 5.2 SSE Architecture
- 매장별 SseEmitter 목록 관리
- 연결 timeout: 16시간 (관리자 세션과 동일)
- 자동 재연결: 클라이언트 EventSource 기본 동작 활용
- Heartbeat: 30초 간격 ping 이벤트

---

## 6. Security Design

### 6.1 Authentication
- JWT 토큰 (Access Token + Refresh Token)
- Access Token 만료: 1시간
- Refresh Token 만료: 16시간
- bcrypt 비밀번호 해싱

### 6.2 Authorization
- Spring Security Filter Chain
- Role-based: OWNER, MANAGER, TABLE
- Method-level security (@PreAuthorize)

### 6.3 Security Headers
- Content-Security-Policy
- Strict-Transport-Security
- X-Content-Type-Options
- X-Frame-Options
- Referrer-Policy

---

## 7. Internationalization (i18n)

### 7.1 Frontend
- react-i18next 라이브러리
- 언어 리소스 파일: ko.json, en.json
- LanguageContext로 전역 언어 상태 관리

### 7.2 Backend (메뉴 데이터)
- MenuTranslation 테이블: menuId, languageCode, name, description
- API 파라미터: `?lang=ko` 또는 `?lang=en`
- 기본 언어: ko (번역 없을 시 fallback)

---

## 8. Cross-Reference

| Design Artifact | File |
|---|---|
| Components | components.md |
| Component Methods | component-methods.md |
| Services | services.md |
| Dependencies | component-dependency.md |

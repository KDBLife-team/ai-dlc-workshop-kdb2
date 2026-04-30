# 테이블오더 서비스 - Components

## 1. Backend Components (Spring Boot Multi-Module)

### 1.1 auth-module (인증/인가 모듈)
**Purpose**: 사용자 인증, JWT 토큰 관리, 역할 기반 접근 제어
**Responsibilities**:
- 관리자(점주/매니저) 로그인/로그아웃
- 테이블 태블릿 인증
- JWT 토큰 발급/검증/갱신
- 역할 기반 접근 제어 (RBAC)
- 로그인 시도 제한 (brute-force 방지)
- 비밀번호 bcrypt 해싱

### 1.2 store-module (매장 모듈)
**Purpose**: 매장 정보 관리
**Responsibilities**:
- 매장 정보 조회
- 매장 데이터 관리 (시드 데이터 기반)

### 1.3 menu-module (메뉴 모듈)
**Purpose**: 메뉴 및 카테고리 관리
**Responsibilities**:
- 메뉴 CRUD (등록/조회/수정/삭제)
- 카테고리 관리
- 메뉴 노출 순서 관리
- 메뉴 이미지 자동 검색 (외부 API 연동)
- 다국어 메뉴 데이터 관리

### 1.4 order-module (주문 모듈)
**Purpose**: 주문 생성, 상태 관리, 이력 관리
**Responsibilities**:
- 주문 생성 (고객 → 서버)
- 주문 상태 변경 (대기중 → 준비중 → 완료)
- 주문 삭제 (관리자 직권)
- 현재 세션 주문 조회
- 과거 주문 이력 조회
- 주문 금액 계산

### 1.5 table-module (테이블 모듈)
**Purpose**: 테이블 및 세션 라이프사이클 관리
**Responsibilities**:
- 테이블 초기 설정 (태블릿 매핑)
- 테이블 세션 시작/종료
- 이용 완료 처리 (세션 종료 → 이력 이동)
- 테이블 상태 관리

### 1.6 sse-module (실시간 통신 모듈)
**Purpose**: SSE 기반 실시간 이벤트 전달
**Responsibilities**:
- SSE 연결 관리
- 주문 이벤트 브로드캐스트 (신규 주문, 상태 변경, 주문 삭제)
- 매장별 이벤트 채널 관리
- 연결 상태 모니터링

### 1.7 user-module (사용자 모듈)
**Purpose**: 관리자 계정 관리
**Responsibilities**:
- 매니저 계정 CRUD
- 사용자 역할 관리 (Owner/Manager)
- 사용자 정보 조회

### 1.8 i18n-module (다국어 모듈)
**Purpose**: 다국어 지원 인프라
**Responsibilities**:
- 지원 언어 관리
- 메뉴 번역 데이터 관리
- 언어별 데이터 조회 지원

### 1.9 common-module (공통 모듈)
**Purpose**: 공통 유틸리티, 설정, 예외 처리
**Responsibilities**:
- 글로벌 예외 처리
- 공통 응답 포맷
- 유효성 검증 유틸리티
- 로깅 설정
- CORS 설정
- 보안 헤더 설정

---

## 2. Frontend Components (React 단일 프로젝트)

### 2.1 Customer Pages
- **MenuPage**: 카테고리별 메뉴 조회 (기본 화면)
- **CartPage**: 장바구니 관리
- **OrderConfirmPage**: 주문 확인 및 확정
- **OrderHistoryPage**: 주문 내역 조회
- **TableSetupPage**: 태블릿 초기 설정 (점주용)

### 2.2 Admin Pages
- **AdminLoginPage**: 관리자 로그인
- **DashboardPage**: 실시간 주문 모니터링 대시보드
- **TableDetailPage**: 테이블 상세 주문 보기
- **OrderHistoryAdminPage**: 과거 주문 내역 조회
- **MenuManagementPage**: 메뉴 관리 (CRUD + 순서 조정)
- **ManagerAccountPage**: 매니저 계정 관리

### 2.3 Shared Components
- **Header/Navigation**: 네비게이션 바
- **LanguageSwitcher**: 언어 전환 컴포넌트
- **MenuCard**: 메뉴 카드 컴포넌트
- **OrderCard**: 주문 카드 컴포넌트
- **TableCard**: 테이블 카드 컴포넌트
- **ConfirmDialog**: 확인 팝업
- **ErrorMessage**: 에러 메시지 표시
- **LoadingSpinner**: 로딩 표시

### 2.4 State Management & Services
- **AuthContext**: 인증 상태 관리
- **CartContext**: 장바구니 상태 관리 (localStorage 연동)
- **LanguageContext**: 다국어 상태 관리
- **SSEService**: SSE 연결 및 이벤트 수신
- **ApiService**: REST API 호출 래퍼

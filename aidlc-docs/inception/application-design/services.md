# 테이블오더 서비스 - Services

## 1. Service Definitions

### 1.1 AuthService
**Responsibility**: 인증/인가 전체 흐름 오케스트레이션
**Interactions**:
- UserRepository → 사용자 조회/검증
- JwtTokenProvider → 토큰 생성/검증
- PasswordEncoder → 비밀번호 해싱/검증
- LoginAttemptService → 로그인 시도 제한 관리

### 1.2 MenuService
**Responsibility**: 메뉴 비즈니스 로직 오케스트레이션
**Interactions**:
- MenuRepository → 메뉴 CRUD
- CategoryRepository → 카테고리 조회
- MenuTranslationRepository → 다국어 메뉴 데이터
- ImageSearchService → 외부 이미지 검색 API 호출

### 1.3 OrderService
**Responsibility**: 주문 생성/관리 비즈니스 로직 오케스트레이션
**Interactions**:
- OrderRepository → 주문 CRUD
- OrderItemRepository → 주문 항목 관리
- TableService → 세션 확인/시작
- SseService → 주문 이벤트 발행
- MenuService → 메뉴 정보 조회 (가격 검증)

### 1.4 TableService
**Responsibility**: 테이블 및 세션 라이프사이클 관리
**Interactions**:
- TableRepository → 테이블 CRUD
- TableSessionRepository → 세션 관리
- OrderService → 세션 종료 시 주문 이력 이동
- SseService → 테이블 상태 변경 이벤트 발행

### 1.5 SseService
**Responsibility**: SSE 실시간 이벤트 관리
**Interactions**:
- SseEmitter 관리 (매장별 연결 풀)
- OrderService → 주문 이벤트 수신
- TableService → 테이블 이벤트 수신

### 1.6 UserService
**Responsibility**: 관리자 계정 관리
**Interactions**:
- UserRepository → 사용자 CRUD
- PasswordEncoder → 비밀번호 해싱

### 1.7 ImageSearchService
**Responsibility**: 외부 이미지 검색 API 연동
**Interactions**:
- 외부 이미지 검색 API → 메뉴명 기반 이미지 URL 조회

---

## 2. Service Orchestration Patterns

### 2.1 주문 생성 흐름
```
Customer → OrderController.createOrder()
  → OrderService.createOrder()
    → MenuService.getMenuDetail() [가격 검증]
    → TableService.getActiveSession() [세션 확인]
    → TableService.startSession() [첫 주문 시 세션 시작]
    → OrderRepository.save() [주문 저장]
    → SseService.publishOrderEvent() [실시간 알림]
  → Response: OrderDTO (주문 번호 포함)
```

### 2.2 주문 상태 변경 흐름
```
Admin → OrderController.updateOrderStatus()
  → OrderService.updateOrderStatus()
    → OrderRepository.findById() [주문 조회]
    → OrderRepository.save() [상태 변경 저장]
    → SseService.publishOrderEvent() [실시간 알림]
  → Response: OrderDTO
```

### 2.3 테이블 이용 완료 흐름
```
Admin → TableController.completeTableSession()
  → TableService.completeSession()
    → TableSessionRepository.findActiveSession() [활성 세션 조회]
    → OrderService.moveOrdersToHistory() [주문 이력 이동]
    → TableSessionRepository.closeSession() [세션 종료]
    → SseService.publishTableEvent() [실시간 알림]
  → Response: success
```

### 2.4 관리자 인증 흐름
```
Admin → AuthController.adminLogin()
  → AuthService.authenticateAdmin()
    → AuthService.checkLoginAttempts() [시도 제한 확인]
    → UserRepository.findByUsername() [사용자 조회]
    → PasswordEncoder.matches() [비밀번호 검증]
    → JwtTokenProvider.generateToken() [토큰 발급]
  → Response: TokenResponse (JWT + 역할 정보)
```

### 2.5 SSE 구독 흐름
```
Admin → SseController.subscribe()
  → SseService.subscribe()
    → SseEmitter 생성 (timeout: 16시간)
    → 매장별 emitter 목록에 추가
    → 연결 해제 콜백 등록
  → Response: SseEmitter (스트림)
```

# Unit 5 - Business Logic Model: 테이블 관리

---

## 1. 테이블 초기 설정 (Table Setup)

### 1.1 테이블 생성/설정 (점주 - US-A06)

**Flow**: 점주가 관리자 화면에서 테이블 번호와 비밀번호를 입력하여 테이블을 설정

```
점주 → [테이블 번호 + 비밀번호 입력]
     → 유효성 검증 (번호 범위 1~50, 비밀번호 규칙)
     → 테이블 번호 중복 확인 (매장 내)
     → RestaurantTable 생성/업데이트
     → TableCredential 생성/업데이트 (비밀번호 bcrypt 해싱)
     → 테이블 상태: AVAILABLE
     → 설정 완료 응답 (tableId, tableNumber)
```

**재설정 시**: 기존 테이블이 있으면 덮어쓰기 확인 후 업데이트

### 1.2 태블릿 초기 설정 (점주 - US-C01)

**Flow**: 태블릿에서 매장코드 + 테이블번호 + 비밀번호 입력하여 인증

```
태블릿 → [매장코드 + 테이블번호 + 비밀번호 입력]
       → POST /api/v1/auth/table/login
       → 매장코드로 Store 조회
       → 테이블번호로 RestaurantTable 조회
       → TableCredential에서 비밀번호 검증 (bcrypt)
       → 테이블 전용 JWT 토큰 발급 (role: TABLE, storeId, tableId, tableNumber)
       → 태블릿 localStorage에 토큰 + 매장코드 + 테이블번호 저장
       → TableCredential.isConfigured = true
       → TableCredential.lastLoginAt 업데이트
```

### 1.3 태블릿 자동 로그인 (US-C02)

**Flow**: 태블릿 브라우저 열 때 저장된 정보로 자동 인증

```
태블릿 브라우저 오픈
  → localStorage에서 토큰 확인
  → 토큰 유효? → 메뉴 화면으로 이동
  → 토큰 만료? → 저장된 매장코드 + 테이블번호 + 비밀번호로 재인증
                → POST /api/v1/auth/table/login
                → 새 토큰 발급 → 메뉴 화면 이동
  → 서버 연결 불가? → 오류 메시지 + 수동 재시도 버튼 표시
```

---

## 2. 세션 라이프사이클 (Session Lifecycle)

### 2.1 세션 시작 (첫 주문 시 - Q2: B)

**Trigger**: 고객이 첫 주문을 생성할 때

```
고객 → [주문 확정]
     → 현재 테이블에 ACTIVE 세션 존재 확인
     → 없으면:
        → TableSession 생성 (sessionUuid = UUID.randomUUID())
        → status = ACTIVE
        → startedAt = now()
        → lastActivityAt = now()
        → RestaurantTable.status = OCCUPIED
     → 있으면:
        → 기존 세션 사용
        → lastActivityAt 업데이트
     → 주문 생성 진행 (Unit 4 연동)
```

### 2.2 세션 활동 갱신 (Q3: C - 자동 갱신)

**Trigger**: 테이블에서 활동 발생 시 (주문 생성, 주문 조회 등)

```
테이블 활동 발생
  → 현재 ACTIVE 세션 조회
  → lastActivityAt = now()
  → 세션 유효 기간: lastActivityAt + 16시간
```

**세션 만료 판단**: `lastActivityAt + 16시간 < now()` 이면 만료
- 만료된 세션은 다음 접근 시 자동 감지
- 만료 시 세션 상태를 EXPIRED로 변경
- 새 주문 시 새 세션 자동 생성

### 2.3 이용 완료 (US-A08)

**Trigger**: 관리자가 이용 완료 버튼 클릭

```
관리자 → [이용 완료 클릭] → 확인 팝업
       → POST /api/v1/stores/{storeId}/tables/{tableId}/complete
       → ACTIVE 세션 조회
       → 세션 없으면 → 에러 (활성 세션 없음)
       → TableSession.status = COMPLETED
       → TableSession.completedAt = now()
       → RestaurantTable.status = AVAILABLE
       → 응답: 완료된 세션 정보 (총 주문 수, 총 금액)
```

### 2.4 테이블 리셋 (점주만)

**Trigger**: 점주가 테이블 설정 자체를 초기화

```
점주 → [테이블 리셋 클릭] → 확인 팝업
     → POST /api/v1/stores/{storeId}/tables/{tableId}/reset
     → 활성 세션 있으면 → 먼저 이용 완료 처리
     → TableCredential.isConfigured = false
     → RestaurantTable.status = INACTIVE
     → 응답: 리셋 완료 (태블릿 재설정 필요 안내)
```

---

## 3. 과거 주문 내역 조회 (US-A09)

### 3.1 조회 로직

```
관리자 → [과거 내역 조회]
       → GET /api/v1/stores/{storeId}/tables/{tableId}/history
       → 필터: 날짜 범위 (from, to), 테이블 번호, 주문 상태
       → COMPLETED/EXPIRED 세션의 주문 조회
       → 세션별 그룹핑 (세션 시작/종료 시각, 주문 목록, 총 금액)
       → 시간 역순 정렬
       → 페이지네이션 적용
```

### 3.2 데이터 구분 방식 (Q5: A)

- 주문 데이터는 이동하지 않음 (같은 테이블에 유지)
- `table_sessions.session_uuid`로 현재/과거 세션 구분
- 현재 세션: `status = ACTIVE`인 세션의 주문
- 과거 세션: `status = COMPLETED` 또는 `EXPIRED`인 세션의 주문

---

## 4. 테이블 목록 조회

### 4.1 매장 테이블 목록 (관리자)

```
관리자 → GET /api/v1/stores/{storeId}/tables
       → 매장의 모든 활성 테이블 조회
       → 각 테이블의 현재 상태, 활성 세션 정보 포함
       → 테이블 번호 순 정렬
```

### 4.2 테이블 상세 조회

```
관리자 → GET /api/v1/stores/{storeId}/tables/{tableId}
       → 테이블 기본 정보
       → 현재 활성 세션 정보 (있으면)
       → 현재 세션의 주문 목록 (Unit 4 통합 시)
       → 총 주문 금액
```

---

## 5. 테이블 전용 JWT 토큰 구조

### Claims
| Claim | Type | Description |
|---|---|---|
| sub | String | "table:{tableId}" |
| storeId | Long | 매장 ID |
| tableId | Long | 테이블 ID |
| tableNumber | Integer | 테이블 번호 |
| role | String | "TABLE" |
| iat | Date | 발급 시각 |
| exp | Date | 만료 시각 (16시간) |

### 토큰 갱신
- 태블릿 활성 상태에서 토큰 만료 시 저장된 인증 정보로 자동 재발급
- 서버 연결 불가 시 수동 재시도 버튼 표시

---

## 6. Unit 4 통합 포인트 (Mock 전략)

### 개발 중 (독립 개발)
- 세션 시작은 table-module 내에서 독립적으로 관리
- 주문 관련 데이터는 Mock으로 처리
- `getSessionOrderCount()`, `getSessionTotalAmount()` → Mock 반환

### 통합 시
- Order 엔티티가 `session_uuid` 필드를 가짐
- 주문 생성 시 table-module의 `getOrCreateSession()` 호출
- 이용 완료 시 order-module의 주문 데이터 조회
- 과거 내역 조회 시 order-module의 세션별 주문 조회

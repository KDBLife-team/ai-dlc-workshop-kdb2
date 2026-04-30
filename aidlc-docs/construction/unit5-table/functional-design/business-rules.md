# Unit 5 - Business Rules: 테이블 관리

---

## 1. 테이블 설정 규칙

### BR-T01: 테이블 번호 범위
- 테이블 번호는 1~50 범위의 정수
- 매장 내 테이블 번호는 고유해야 함
- 테이블 번호 변경 불가 (삭제 후 재생성)

### BR-T02: 테이블 비밀번호
- 매장별 공통 비밀번호 1개 사용
- 최소 4자 이상
- bcrypt로 해싱하여 저장
- 점주만 비밀번호 설정/변경 가능

### BR-T03: 테이블 재설정
- 이미 설정된 테이블에 재설정 시 확인 필요
- 재설정 시 기존 인증 정보 덮어쓰기
- 활성 세션이 있는 테이블은 재설정 전 이용 완료 필요

### BR-T04: 테이블 표시 이름
- 선택 사항 (NULL 허용)
- 최대 50자
- 미설정 시 "테이블 {번호}"로 표시

---

## 2. 세션 규칙

### BR-S01: 세션 시작 조건
- 첫 주문 생성 시 자동으로 세션 시작
- 테이블당 동시에 1개의 ACTIVE 세션만 허용
- 세션 UUID는 UUID v4로 생성

### BR-S02: 세션 자동 갱신
- 테이블 활동 시 lastActivityAt 자동 업데이트
- 활동 종류: 주문 생성, 주문 조회, 메뉴 조회
- 세션 유효 기간: lastActivityAt + 16시간

### BR-S03: 세션 만료 판단
- `lastActivityAt + 16시간 < 현재 시각` 이면 만료
- 만료된 세션은 다음 접근 시 자동 감지하여 EXPIRED로 변경
- 만료 후 새 주문 시 새 세션 자동 생성

### BR-S04: 이용 완료 규칙
- 관리자(점주/매니저)만 이용 완료 처리 가능
- ACTIVE 세션이 있는 테이블만 이용 완료 가능
- 이용 완료 시: 세션 상태 → COMPLETED, 테이블 상태 → AVAILABLE
- 이용 완료 후 해당 세션의 주문은 과거 이력으로 분류

### BR-S05: 테이블 리셋 규칙
- 점주만 리셋 가능
- 활성 세션이 있으면 먼저 이용 완료 처리 후 리셋
- 리셋 시: 인증 설정 해제 (isConfigured = false), 테이블 상태 → INACTIVE
- 리셋 후 태블릿 재설정 필요

---

## 3. 인증 규칙

### BR-A01: 테이블 로그인
- 매장코드 + 테이블번호 + 비밀번호로 인증
- 인증 성공 시 테이블 전용 JWT 토큰 발급 (role: TABLE)
- 토큰 만료: 16시간
- 테이블 토큰으로는 고객 기능만 접근 가능 (메뉴 조회, 주문 생성, 주문 내역)

### BR-A02: 자동 로그인
- 태블릿 localStorage에 토큰 저장
- 브라우저 오픈 시 저장된 토큰 유효성 확인
- 토큰 만료 시 저장된 인증 정보로 자동 재인증
- 서버 연결 불가 시 오류 메시지 + 수동 재시도 버튼

### BR-A03: 테이블 토큰 권한
- TABLE 역할은 다음 API만 접근 가능:
  - GET /api/v1/stores/{storeId}/menus (메뉴 조회)
  - POST /api/v1/stores/{storeId}/orders (주문 생성)
  - GET /api/v1/stores/{storeId}/tables/{tableId}/orders (주문 내역)
- 관리자 API 접근 불가

---

## 4. 과거 내역 조회 규칙

### BR-H01: 조회 권한
- 관리자(점주/매니저)만 과거 내역 조회 가능
- 자기 매장의 데이터만 조회 가능

### BR-H02: 필터링
- 날짜 범위: 시작일 ~ 종료일 (필수)
- 테이블 번호: 선택 (미선택 시 전체 테이블)
- 주문 상태: 선택 (미선택 시 전체 상태)
- 기본 정렬: 세션 종료 시각 역순

### BR-H03: 페이지네이션
- 기본 페이지 크기: 20건
- 세션 단위로 그룹핑하여 표시

---

## 5. 유효성 검증 규칙

### VR-T01: 테이블 설정 요청
| Field | Rule |
|---|---|
| tableNumber | 필수, 정수, 1~50 범위 |
| tablePassword | 필수, 최소 4자 |
| displayName | 선택, 최대 50자 |

### VR-T02: 테이블 로그인 요청
| Field | Rule |
|---|---|
| storeCode | 필수, 비어있지 않음 |
| tableNumber | 필수, 정수 |
| tablePassword | 필수, 비어있지 않음 |

### VR-T03: 과거 내역 조회 요청
| Field | Rule |
|---|---|
| from | 필수, 날짜 형식 (yyyy-MM-dd) |
| to | 필수, 날짜 형식, from 이후 |
| tableNumber | 선택, 정수, 1~50 |
| orderStatus | 선택, 유효한 상태값 |

---

## 6. 에러 시나리오

| 시나리오 | ErrorCode | HTTP Status |
|---|---|---|
| 테이블 번호 중복 | DUPLICATE_TABLE_NUMBER | 409 Conflict |
| 테이블 미존재 | TABLE_NOT_FOUND | 404 Not Found |
| 활성 세션 없음 (이용 완료 시) | NO_ACTIVE_SESSION | 400 Bad Request |
| 테이블 인증 실패 | TABLE_AUTH_FAILED | 401 Unauthorized |
| 테이블 미설정 (로그인 시) | TABLE_NOT_CONFIGURED | 400 Bad Request |
| 활성 세션 존재 (리셋 시) | ACTIVE_SESSION_EXISTS | 409 Conflict |
| 날짜 범위 유효하지 않음 | INVALID_DATE_RANGE | 400 Bad Request |

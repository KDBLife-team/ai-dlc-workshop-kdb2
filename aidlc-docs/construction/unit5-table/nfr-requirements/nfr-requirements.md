# Unit 5 - NFR Requirements: 테이블 관리

> **기본 원칙**: Unit 1에서 정의된 NFR 패턴을 기반으로 하며, Unit 5 고유 요구사항만 추가 정의

---

## 1. 성능 요구사항

### NFR-T-P01: 테이블 목록 조회 응답 시간
- 매장 테이블 목록 조회: 200ms 이내
- 서비스 레벨 인메모리 캐시 적용 (테이블 상태 변경 시 캐시 무효화)

### NFR-T-P02: 세션 만료 체크
- Lazy 체크 방식: API 요청 시 세션 만료 여부 확인
- 별도 스케줄러 없음 (로컬 환경 기준)
- 만료 체크 오버헤드: 10ms 이내

### NFR-T-P03: 과거 내역 조회
- 페이지네이션 적용 (기본 20건)
- 날짜 범위 인덱스 활용
- 90일 이내 데이터 조회: 500ms 이내

---

## 2. 보안 요구사항

### NFR-T-S01: 테이블 인증
- 테이블 전용 JWT 토큰 발급 (role: TABLE)
- 토큰 만료: 16시간
- 비밀번호 bcrypt 해싱 (strength 10)
- 매장별 공통 비밀번호

### NFR-T-S02: 테이블 로그인 brute-force 방지
- 관리자 로그인과 동일 수준 적용
- 5회 연속 실패 시 30분 잠금
- 기존 LoginAttemptService 재활용

### NFR-T-S03: 테이블 토큰 권한 제한
- TABLE 역할은 고객 기능만 접근 가능
- 관리자 API 접근 차단 (SecurityConfig에서 역할 기반 필터링)
- 매장 간 데이터 격리 (storeId 기반)

### NFR-T-S04: 입력 유효성 검증
- 모든 API 파라미터 Bean Validation 적용
- 테이블 번호: 1~50 범위 검증
- 날짜 범위: from ≤ to 검증
- SQL Injection 방지: JPA 파라미터 바인딩

---

## 3. 신뢰성 요구사항

### NFR-T-R01: 세션 데이터 일관성
- 테이블당 동시 ACTIVE 세션 1개 제한 (DB 레벨 검증)
- 이용 완료/리셋 시 트랜잭션 보장
- 동시 요청 시 낙관적 잠금 또는 비즈니스 로직 검증

### NFR-T-R02: 데이터 보관
- 과거 주문 내역: 90일 보관
- 보관 기간 초과 데이터: 향후 배치 삭제 고려 (현재는 미구현)

### NFR-T-R03: 에러 복구
- 이용 완료 실패 시 세션 상태 유지 (롤백)
- 테이블 리셋 실패 시 기존 상태 유지
- 글로벌 예외 처리기 활용 (Unit 1 common-module)

---

## 4. 유지보수성 요구사항

### NFR-T-M01: 모듈 독립성
- table-module은 Unit 1 공통 모듈만 의존
- Unit 4 (주문) 연동은 인터페이스로 분리
- 개발 중 Mock 사용, 통합 시 실제 구현 연결

### NFR-T-M02: 캐시 관리
- 서비스 레벨 ConcurrentHashMap 기반 인메모리 캐시
- 테이블 상태 변경 시 캐시 무효화
- 캐시 TTL: 5분 (stale 데이터 방지)

### NFR-T-M03: 로깅
- SLF4J + Logback (Unit 1과 동일)
- 테이블 설정/세션 시작/이용 완료 이벤트 INFO 레벨 로깅
- 인증 실패 WARN 레벨 로깅
- 민감 정보(비밀번호) 로깅 금지

---

## 5. SECURITY Rules 매핑

| SECURITY Rule | 적용 여부 | Unit 5 적용 내용 |
|---|---|---|
| SECURITY-01 | N/A | 로컬 개발 환경 (암호화 미적용) |
| SECURITY-02 | N/A | 로컬 환경 (네트워크 중간자 없음) |
| SECURITY-03 | Compliant | SLF4J 구조화 로깅, 민감 정보 미로깅 |
| SECURITY-04 | Compliant | Unit 1 SecurityConfig 헤더 설정 재활용 |
| SECURITY-05 | Compliant | Bean Validation, JPA 파라미터 바인딩 |
| SECURITY-06 | Compliant | TABLE 역할 최소 권한, 매장 데이터 격리 |
| SECURITY-07 | N/A | 로컬 환경 (네트워크 설정 없음) |
| SECURITY-08 | Compliant | JWT 인증, 역할 기반 접근 제어, storeId 검증 |
| SECURITY-09 | Compliant | 기본 비밀번호 미사용, 에러 메시지 일반화 |
| SECURITY-10 | Compliant | Gradle 의존성 버전 고정 |
| SECURITY-11 | Compliant | auth-module 분리, 입력 검증 + 인증 + 권한 다층 방어 |
| SECURITY-12 | Compliant | bcrypt 해싱, 5회 실패 잠금, JWT 서버 검증 |
| SECURITY-13 | N/A | CDN/CI-CD 미사용 (로컬 환경) |
| SECURITY-14 | Compliant | 인증 실패 로깅, 권한 위반 로깅 |
| SECURITY-15 | Compliant | 글로벌 예외 처리, fail-closed, 트랜잭션 롤백 |

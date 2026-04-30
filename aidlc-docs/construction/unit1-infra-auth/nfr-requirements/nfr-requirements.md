# Unit 1 - NFR Requirements

## 1. Performance Requirements

### PERF-01: 로그인 API 응답 시간
- **목표**: 500ms 이내 (95th percentile)
- **측정 범위**: 클라이언트 요청 → 서버 응답 (네트워크 제외)
- **포함 작업**: DB 조회, bcrypt 검증, JWT 생성

### PERF-02: 토큰 갱신 API 응답 시간
- **목표**: 200ms 이내 (95th percentile)
- **측정 범위**: Refresh Token 검증 → 새 토큰 발급

### PERF-03: 매니저 CRUD API 응답 시간
- **목표**: 300ms 이내 (95th percentile)
- **측정 범위**: 요청 수신 → 응답 반환

### PERF-04: 프론트엔드 초기 로드
- **목표**: 3초 이내 (First Contentful Paint)
- **측정 환경**: 로컬 개발 환경

---

## 2. Security Requirements

### SEC-01: 인증 보안
- JWT 토큰 서명: HS256 알고리즘
- Access Token 만료: 1시간
- Refresh Token 만료: 16시간
- 비밀번호 해싱: bcrypt (strength 10)
- 로그인 시도 제한: 5회 실패 → 30분 잠금

### SEC-02: 인가 보안
- 역할 기반 접근 제어 (RBAC): OWNER, MANAGER, TABLE
- 매장 격리: JWT storeId와 요청 storeId 일치 확인
- Method-level security: @PreAuthorize 어노테이션

### SEC-03: HTTP 보안 헤더 (SECURITY-04)
- Content-Security-Policy: default-src 'self'
- Strict-Transport-Security: max-age=31536000; includeSubDomains
- X-Content-Type-Options: nosniff
- X-Frame-Options: DENY
- Referrer-Policy: strict-origin-when-cross-origin

### SEC-04: 입력 검증 (SECURITY-05)
- 모든 API 파라미터 유효성 검증 (Bean Validation)
- 문자열 최대 길이 제한
- SQL Injection 방지 (JPA Parameterized Query)
- XSS 방지 (입력값 이스케이프)

### SEC-05: CORS 정책 (SECURITY-08)
- 허용 Origin: localhost:3000 (프론트엔드)
- 와일드카드 금지
- Credentials: true

### SEC-06: 에러 응답 보안 (SECURITY-09)
- 프로덕션 에러 응답에 스택 트레이스 미포함
- 내부 경로, 프레임워크 버전 미노출
- 일반적인 에러 메시지만 반환

### SEC-07: 하드코딩 금지 (SECURITY-12)
- 비밀번호, API 키, 시크릿을 소스 코드에 포함하지 않음
- application.yml 또는 환경 변수로 관리

---

## 3. Reliability Requirements

### REL-01: 글로벌 예외 처리
- @ControllerAdvice 기반 글로벌 예외 핸들러
- 모든 예외를 공통 응답 포맷으로 변환
- 예상치 못한 예외도 안전하게 처리 (500 Internal Server Error)

### REL-02: 트랜잭션 관리
- 서비스 레이어에서 @Transactional 적용
- 실패 시 자동 롤백

### REL-03: 리소스 정리
- DB 커넥션 풀 관리 (HikariCP)
- 에러 경로에서 리소스 정리 보장

---

## 4. Maintainability Requirements

### MAINT-01: 로깅 전략
- SLF4J + Logback (Spring Boot 기본)
- 콘솔 출력만 (로컬 개발 환경)
- 로그 포맷: timestamp, level, logger, correlation-id, message
- 민감 정보 로깅 금지 (비밀번호, 토큰)

### MAINT-02: 테스트 전략
- **단위 테스트**: JUnit 5 + Mockito (Service, Repository 레이어)
- **통합 테스트**: @SpringBootTest + TestContainers (MySQL)
- **프론트엔드 테스트**: Jest + React Testing Library
- **커버리지 목표**: 핵심 비즈니스 로직 80% 이상

### MAINT-03: 코드 품질
- 계층형 아키텍처 준수 (Controller → Service → Repository)
- DTO/Entity 분리
- 의미 있는 변수/메서드 명명
- JavaDoc 주요 클래스/메서드에 작성

---

## 5. SECURITY Rules 준수 매핑 (Unit 1)

| SECURITY Rule | 적용 여부 | 구현 방식 |
|---|---|---|
| SECURITY-01 (암호화) | N/A | 로컬 개발 환경, TLS 미적용 |
| SECURITY-02 (접근 로깅) | N/A | 로컬 개발 환경, 네트워크 중간자 없음 |
| SECURITY-03 (앱 로깅) | Compliant | SLF4J + Logback, 구조화된 로깅 |
| SECURITY-04 (보안 헤더) | Compliant | Spring Security 필터로 설정 |
| SECURITY-05 (입력 검증) | Compliant | Bean Validation + JPA |
| SECURITY-06 (최소 권한) | N/A | 로컬 개발 환경, IAM 없음 |
| SECURITY-07 (네트워크) | N/A | 로컬 개발 환경 |
| SECURITY-08 (접근 제어) | Compliant | JWT + RBAC + 매장 격리 |
| SECURITY-09 (보안 강화) | Compliant | 에러 응답 보안, 기본 자격증명 없음 |
| SECURITY-10 (공급망) | Compliant | Gradle lock file, 공식 레지스트리 |
| SECURITY-11 (보안 설계) | Compliant | 인증/인가 모듈 분리, Rate limiting |
| SECURITY-12 (인증 관리) | Compliant | bcrypt, 세션 관리, brute-force 방지 |
| SECURITY-13 (무결성) | Compliant | 안전한 역직렬화 (Jackson) |
| SECURITY-14 (모니터링) | Partial | 로깅 구현, 알림은 로컬 환경 미적용 |
| SECURITY-15 (예외 처리) | Compliant | 글로벌 예외 핸들러, fail-closed |

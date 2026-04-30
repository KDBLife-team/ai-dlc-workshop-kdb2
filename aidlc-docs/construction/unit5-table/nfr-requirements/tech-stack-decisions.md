# Unit 5 - Tech Stack Decisions: 테이블 관리

> Unit 1과 동일한 기술 스택 사용. Unit 5 고유 결정 사항만 기록.

---

## 1. 기본 기술 스택 (Unit 1 동일)

| Category | Technology | Version |
|---|---|---|
| Language | Java | 21 (LTS) |
| Framework | Spring Boot | 3.3.x |
| Build Tool | Gradle | Groovy DSL |
| Database | MySQL | 8.x |
| ORM | Spring Data JPA / Hibernate | - |
| Security | Spring Security + JWT (jjwt 0.12.6) | - |
| Validation | Jakarta Bean Validation | - |
| Logging | SLF4J + Logback | - |
| Frontend | React | 18 (CRA) |
| Test | JUnit 5 + Mockito + AssertJ | - |

---

## 2. Unit 5 고유 결정 사항

### 2.1 세션 만료 체크
- **결정**: Lazy 체크 (요청 시 확인)
- **근거**: 로컬 개발 환경에서 스케줄러 복잡도 불필요. API 호출 시 세션 유효성 확인으로 충분.
- **구현**: TableSessionService에서 세션 조회 시 만료 여부 체크

### 2.2 인메모리 캐시
- **결정**: ConcurrentHashMap 기반 서비스 레벨 캐시
- **근거**: 로컬 환경에서 Redis 등 외부 캐시 불필요. 단일 인스턴스 운영.
- **대상**: 매장별 테이블 목록 (storeId → List<TableDto>)
- **TTL**: 5분
- **무효화**: 테이블 상태 변경 시 해당 매장 캐시 제거

### 2.3 데이터 보관
- **결정**: 90일 보관
- **근거**: 로컬 환경 기준 적절한 보관 기간. 향후 배치 삭제 가능.
- **현재 구현**: 보관 기간 제한 없이 저장, 조회 시 날짜 필터로 제한

### 2.4 Brute-force 방지
- **결정**: 관리자와 동일 (5회/30분)
- **근거**: 일관된 보안 정책 적용. 기존 LoginAttemptService 재활용.
- **구현**: auth-module의 LoginAttemptService를 테이블 로그인에도 적용

---

## 3. 모듈 의존성

```
table-module
├── common-module (공통 DTO, 예외 처리, 엔티티)
├── auth-module (테이블 인증 - tableLogin 엔드포인트 추가)
└── store-module (매장 정보 조회)
```

### app-module 변경
- table-module 의존성 추가
- schema.sql에 테이블 관련 DDL 추가
- data.sql에 테이블 시드 데이터 추가 (선택)

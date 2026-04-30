# Unit 5 - NFR Design Patterns: 테이블 관리

> Unit 1 공통 패턴을 기반으로 하며, Unit 5 고유 패턴만 추가 정의

---

## 1. 재활용 패턴 (Unit 1)

| Pattern | Source | Unit 5 적용 |
|---|---|---|
| JWT 인증 필터 | auth-module JwtAuthenticationFilter | TABLE 역할 토큰 검증 추가 |
| 글로벌 예외 처리 | common-module GlobalExceptionHandler | 테이블 관련 ErrorCode 추가 |
| Bean Validation | common-module | 테이블 DTO 유효성 검증 |
| 트랜잭션 관리 | Spring @Transactional | 세션 생성/종료 트랜잭션 |
| RBAC | Spring Security @PreAuthorize | OWNER/TABLE 역할 분리 |
| 보안 헤더 | auth-module SecurityConfig | 동일 적용 |
| 구조화 로깅 | SLF4J + Logback | 테이블 이벤트 로깅 |

---

## 2. Unit 5 고유 패턴

### Pattern 1: Session Lifecycle Management (세션 라이프사이클 관리)

**목적**: 테이블 세션의 생성, 갱신, 만료, 종료를 일관되게 관리

**구현**:
```
TableSessionService
├── getOrCreateSession(tableId) → SessionDto
│   ├── ACTIVE 세션 존재? → 반환 + lastActivityAt 갱신
│   └── 없으면? → 새 세션 생성 (UUID, ACTIVE, now())
├── updateActivity(sessionUuid) → void
│   └── lastActivityAt = now()
├── completeSession(tableId) → SessionSummaryDto
│   ├── ACTIVE 세션 조회
│   ├── status = COMPLETED, completedAt = now()
│   └── RestaurantTable.status = AVAILABLE
├── checkAndExpireSession(tableId) → boolean
│   ├── ACTIVE 세션의 lastActivityAt + 16h < now()?
│   ├── true → status = EXPIRED
│   └── false → 유효
└── getActiveSession(tableId) → Optional<SessionDto>
    └── Lazy 만료 체크 포함
```

**Lazy 만료 체크 흐름**:
```
API 요청 → getActiveSession(tableId)
         → ACTIVE 세션 조회
         → lastActivityAt + 16h < now()?
            → Yes: status = EXPIRED, return empty
            → No: return session
```

### Pattern 2: Service-Level In-Memory Cache (인메모리 캐시)

**목적**: 테이블 목록 조회 성능 최적화

**구현**:
```
TableCacheService
├── ConcurrentHashMap<Long, CacheEntry<List<TableDto>>> tableCache
├── getTablesByStore(storeId) → List<TableDto>
│   ├── 캐시 히트 + TTL 유효? → 캐시 반환
│   └── 캐시 미스 or TTL 만료? → DB 조회 → 캐시 저장 → 반환
├── evictStoreCache(storeId) → void
│   └── 해당 매장 캐시 제거
└── evictAll() → void
    └── 전체 캐시 제거

CacheEntry<T>
├── data: T
├── cachedAt: Instant
└── isExpired(ttl): boolean → cachedAt + ttl < now()
```

**캐시 무효화 트리거**:
- 테이블 생성/삭제
- 테이블 상태 변경 (AVAILABLE ↔ OCCUPIED ↔ INACTIVE)
- 이용 완료/리셋

**TTL**: 5분

### Pattern 3: Table Authentication (테이블 인증)

**목적**: 태블릿 전용 인증 흐름을 관리자 인증과 분리

**구현**:
```
AuthService (기존 확장)
├── tableLogin(TableLoginRequest) → TokenResponse
│   ├── Store 조회 (storeCode)
│   ├── RestaurantTable 조회 (storeId + tableNumber)
│   ├── TableCredential 조회 (tableId)
│   ├── isConfigured 확인
│   ├── 비밀번호 검증 (bcrypt)
│   ├── LoginAttemptService 연동 (brute-force 방지)
│   ├── 테이블 전용 JWT 발급 (role: TABLE, tableId, tableNumber)
│   └── lastLoginAt 업데이트
└── AuthController.tableLogin() → POST /api/v1/auth/table/login

JwtTokenProvider (기존 확장)
├── generateTableToken(storeId, tableId, tableNumber) → String
│   └── Claims: sub="table:{tableId}", storeId, tableId, tableNumber, role=TABLE
└── getTableId(token) → Long
```

**SecurityConfig 확장**:
```
.requestMatchers("/api/v1/auth/table/login").permitAll()
.requestMatchers("/api/v1/stores/*/menus/**").hasAnyRole("OWNER", "MANAGER", "TABLE")
.requestMatchers("/api/v1/stores/*/orders").hasAnyRole("OWNER", "MANAGER", "TABLE")
.requestMatchers("/api/v1/stores/*/tables/*/orders").hasAnyRole("OWNER", "MANAGER", "TABLE")
.requestMatchers("/api/v1/stores/*/tables/*/complete").hasAnyRole("OWNER", "MANAGER")
.requestMatchers("/api/v1/stores/*/tables/*/reset").hasRole("OWNER")
.requestMatchers("/api/v1/stores/*/tables/**").hasAnyRole("OWNER", "MANAGER")
```

### Pattern 4: Store-Scoped Data Access (매장 범위 데이터 접근)

**목적**: 모든 테이블 데이터 접근 시 매장 ID 기반 격리 보장

**구현**:
```
모든 TableService 메서드:
1. JWT에서 storeId 추출
2. 요청 경로의 storeId와 JWT storeId 비교
3. 불일치 시 STORE_ACCESS_DENIED 에러
4. Repository 쿼리에 storeId 조건 포함
```

### Pattern 5: Error Handling Extension (에러 처리 확장)

**목적**: Unit 5 고유 에러 코드를 기존 ErrorCode enum에 추가

**추가 ErrorCode**:
```java
// Table
DUPLICATE_TABLE_NUMBER("DUPLICATE_TABLE_NUMBER", "이미 존재하는 테이블 번호입니다.", HttpStatus.CONFLICT),
TABLE_NOT_FOUND("TABLE_NOT_FOUND", "테이블을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
NO_ACTIVE_SESSION("NO_ACTIVE_SESSION", "활성 세션이 없습니다.", HttpStatus.BAD_REQUEST),
TABLE_AUTH_FAILED("TABLE_AUTH_FAILED", "테이블 인증에 실패했습니다.", HttpStatus.UNAUTHORIZED),
TABLE_NOT_CONFIGURED("TABLE_NOT_CONFIGURED", "테이블이 설정되지 않았습니다.", HttpStatus.BAD_REQUEST),
ACTIVE_SESSION_EXISTS("ACTIVE_SESSION_EXISTS", "활성 세션이 존재합니다. 먼저 이용 완료 처리해 주세요.", HttpStatus.CONFLICT),
INVALID_DATE_RANGE("INVALID_DATE_RANGE", "유효하지 않은 날짜 범위입니다.", HttpStatus.BAD_REQUEST),
```

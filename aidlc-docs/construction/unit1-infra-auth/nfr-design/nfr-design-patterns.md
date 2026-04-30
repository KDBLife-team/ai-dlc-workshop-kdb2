# Unit 1 - NFR Design Patterns

## 1. Security Patterns

### 1.1 JWT Authentication Pattern
```
Client → Request + JWT → Security Filter Chain
  → JwtAuthenticationFilter
    → JwtTokenProvider.validateToken()
    → JwtTokenProvider.extractClaims()
    → SecurityContext에 Authentication 설정
  → Controller 진입

Token Refresh Flow:
  Client → POST /auth/refresh + refreshToken
    → RefreshToken DB 조회/검증
    → 기존 RefreshToken 삭제
    → 새 AccessToken + RefreshToken 발급
    → Response
```

**구현 패턴**:
- `JwtTokenProvider`: 토큰 생성/검증/파싱 담당 (단일 책임)
- `JwtAuthenticationFilter`: OncePerRequestFilter 확장, 모든 요청에서 토큰 검증
- `SecurityConfig`: SecurityFilterChain 빈으로 필터 체인 구성

### 1.2 Role-Based Access Control Pattern
```
@PreAuthorize("hasRole('OWNER')")
public ResponseEntity<?> createManager(...) { ... }

@PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
public ResponseEntity<?> getOrders(...) { ... }
```

**구현 패턴**:
- Spring Security의 Method Security (@EnableMethodSecurity)
- Custom UserDetails에 role, storeId 포함
- StoreAccessValidator: 요청 URL의 storeId와 JWT의 storeId 일치 확인

### 1.3 Brute-Force Protection Pattern
```
Login Request → LoginAttemptService.check()
  → Locked? → 429 Too Many Requests
  → Not Locked → Authenticate
    → Success → LoginAttemptService.resetAttempts()
    → Failure → LoginAttemptService.recordFailure()
      → 5회 이상? → Lock 30분
```

**구현 패턴**:
- `LoginAttemptService`: DB 기반 시도 추적 (인메모리 캐시 대신 DB로 서버 재시작 시에도 유지)
- 잠금 상태는 `lockedUntil` 필드로 관리 (시간 기반 자동 해제)

---

## 2. Error Handling Patterns

### 2.1 Global Exception Handler Pattern
```
@RestControllerAdvice
public class GlobalExceptionHandler {
    // Business Exceptions → 적절한 HTTP Status + 에러 코드
    // Validation Exceptions → 400 + 필드별 에러 메시지
    // Authentication Exceptions → 401
    // Authorization Exceptions → 403
    // Unexpected Exceptions → 500 + 일반 메시지 (스택 트레이스 미노출)
}
```

**구현 패턴**:
- `BusinessException`: 비즈니스 에러 기본 클래스 (errorCode, message, httpStatus)
- 각 도메인별 구체적 예외 클래스 (예: `InvalidCredentialsException`, `AccountLockedException`)
- `ApiResponse<T>`: 공통 응답 래퍼 (success, data, error)

### 2.2 Fail-Closed Pattern
```
모든 인증/인가 실패 → 접근 거부 (기본값)
예외 발생 시 → 작업 중단 + 트랜잭션 롤백
토큰 검증 실패 → 401 반환 (절대 통과시키지 않음)
```

---

## 3. Data Access Patterns

### 3.1 Repository Pattern (Spring Data JPA)
```
Controller → Service → Repository → Database
                ↑
          @Transactional
```

**구현 패턴**:
- `JpaRepository` 확장으로 기본 CRUD
- Custom Query: `@Query` 어노테이션 또는 QueryDSL
- DTO Projection: Entity → DTO 변환은 Service 레이어에서 수행

### 3.2 Soft Delete Pattern
```
User 삭제 시:
  user.isActive = false (물리 삭제 아님)
  해당 사용자의 RefreshToken 전체 삭제
  이후 조회 시 isActive = true 조건 자동 적용
```

---

## 4. API Design Patterns

### 4.1 RESTful Resource Pattern
```
POST   /api/v1/auth/admin/login     → 로그인
POST   /api/v1/auth/admin/logout    → 로그아웃
POST   /api/v1/auth/refresh         → 토큰 갱신
GET    /api/v1/stores/{id}/managers  → 매니저 목록
POST   /api/v1/stores/{id}/managers → 매니저 생성
PUT    /api/v1/stores/{id}/managers/{id} → 매니저 수정
DELETE /api/v1/stores/{id}/managers/{id} → 매니저 삭제
```

### 4.2 Consistent Response Pattern
```json
// 성공
{ "success": true, "data": { ... }, "message": null }

// 에러
{ "success": false, "data": null, "error": { "code": "ERROR_CODE", "message": "..." } }

// 유효성 검증 에러
{ "success": false, "data": null, "error": { "code": "VALIDATION_ERROR", "message": "...", "details": [...] } }
```

---

## 5. Frontend Patterns

### 5.1 Context + Interceptor Pattern
```
AuthContext (전역 인증 상태)
  → login(): API 호출 → 토큰 저장 → user 설정
  → logout(): API 호출 → 토큰 삭제 → 리다이렉트
  → checkAuth(): 앱 시작 시 토큰 복원

Axios Interceptor:
  Request: Authorization 헤더 자동 추가
  Response 401: refreshToken() 자동 호출 → 재시도
  Response 401 (refresh 실패): logout() → 로그인 화면
```

### 5.2 Protected Route Pattern
```jsx
<Route path="/admin/*" element={<ProtectedRoute roles={['OWNER', 'MANAGER']} />}>
  <Route path="dashboard" element={<DashboardPage />} />
  <Route path="menus" element={<ProtectedRoute roles={['OWNER']}><MenuManagementPage /></ProtectedRoute>} />
  <Route path="managers" element={<ProtectedRoute roles={['OWNER']}><ManagerAccountPage /></ProtectedRoute>} />
</Route>
```

### 5.3 Form Validation Pattern
```
클라이언트 검증 (즉시 피드백) → 서버 검증 (최종 검증)
  → 클라이언트: 필수값, 형식, 길이 체크
  → 서버: 비즈니스 규칙, 중복 확인, 권한 확인
```

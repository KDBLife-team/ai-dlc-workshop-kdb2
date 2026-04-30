# Unit 1 - Business Logic Model

## 1. 관리자 인증 흐름 (Admin Authentication)

### 1.1 로그인 프로세스
```
Input: storeCode, username, password
Output: { accessToken, refreshToken, role, storeId, storeName }

1. storeCode로 Store 조회 → 없으면 STORE_NOT_FOUND 에러
2. LoginAttempt 조회 (storeCode + username)
   → lockedUntil > now 이면 ACCOUNT_LOCKED 에러 (남은 시간 포함)
3. Store.id + username으로 User 조회 → 없으면 INVALID_CREDENTIALS 에러
4. User.isActive 확인 → false이면 ACCOUNT_DISABLED 에러
5. bcrypt.matches(password, user.password) 검증
   → 실패 시:
     a. LoginAttempt.attemptCount++
     b. attemptCount >= 5 이면 lockedUntil = now + 30분
     c. INVALID_CREDENTIALS 에러 (남은 시도 횟수 포함)
   → 성공 시:
     a. LoginAttempt.attemptCount = 0, lockedUntil = null
     b. Access Token 생성 (만료: 1시간)
     c. Refresh Token 생성 및 DB 저장 (만료: 16시간)
     d. 응답 반환
```

### 1.2 토큰 갱신 프로세스
```
Input: refreshToken
Output: { accessToken, refreshToken }

1. DB에서 refreshToken 조회 → 없으면 INVALID_TOKEN 에러
2. expiresAt < now 이면 토큰 삭제 후 TOKEN_EXPIRED 에러
3. userId로 User 조회 → isActive 확인
4. 기존 RefreshToken 삭제
5. 새 Access Token 생성 (만료: 1시간)
6. 새 Refresh Token 생성 및 DB 저장 (만료: 16시간)
7. 응답 반환
```

### 1.3 로그아웃 프로세스
```
Input: userId (JWT에서 추출)
Output: success

1. userId로 RefreshToken 전체 삭제
2. 성공 응답 반환
```

---

## 2. 로그인 시도 제한 로직 (Brute-Force Protection)

### 2.1 정책
- **최대 시도 횟수**: 5회
- **잠금 시간**: 30분
- **추적 단위**: storeCode + username 조합

### 2.2 로직 흐름
```
checkLoginAttempt(storeCode, username):
  1. LoginAttempt 조회 (storeCode + username)
  2. 레코드 없으면 → 통과 (첫 시도)
  3. lockedUntil != null AND lockedUntil > now → ACCOUNT_LOCKED 에러
  4. lockedUntil != null AND lockedUntil <= now → 잠금 해제 (attemptCount = 0, lockedUntil = null)
  5. 통과

recordFailedAttempt(storeCode, username):
  1. LoginAttempt 조회 또는 생성
  2. attemptCount++
  3. lastAttemptAt = now
  4. attemptCount >= 5 → lockedUntil = now + 30분
  5. 저장

recordSuccessfulLogin(storeCode, username):
  1. LoginAttempt 조회
  2. attemptCount = 0, lockedUntil = null
  3. 저장
```

---

## 3. RBAC 비즈니스 로직 (Role-Based Access Control)

### 3.1 역할 정의
| Role | Description |
|---|---|
| OWNER | 매장 전체 관리 권한 |
| MANAGER | 주문/테이블 관리 제한 권한 |

### 3.2 권한 검증 흐름
```
1. 모든 API 요청 → JWT Filter에서 토큰 검증
2. 토큰에서 userId, role, storeId 추출
3. 엔드포인트별 @PreAuthorize 어노테이션으로 역할 확인
4. storeId 일치 여부 확인 (다른 매장 데이터 접근 방지)
```

### 3.3 JWT Token Payload
```json
{
  "sub": "userId",
  "storeId": 1,
  "role": "OWNER",
  "username": "admin",
  "iat": 1714470000,
  "exp": 1714473600
}
```

---

## 4. 매니저 계정 CRUD 비즈니스 로직

### 4.1 매니저 생성
```
Input: storeId (JWT), username, password
Output: UserDTO

1. 요청자 역할 확인 → OWNER만 허용
2. storeId + username 중복 확인 → 중복 시 DUPLICATE_USERNAME 에러
3. username 형식 검증 (영문+숫자, 4~50자)
4. password 정책 검증 (최소 8자, 영문+숫자+특수문자)
5. bcrypt.hash(password) 생성
6. User 엔티티 생성 (role = MANAGER)
7. 저장 및 UserDTO 반환
```

### 4.2 매니저 수정
```
Input: storeId (JWT), managerId, updateFields
Output: UserDTO

1. 요청자 역할 확인 → OWNER만 허용
2. managerId로 User 조회 → 없으면 USER_NOT_FOUND 에러
3. User.storeId == 요청자 storeId 확인 → 불일치 시 FORBIDDEN 에러
4. User.role == MANAGER 확인 → OWNER 수정 불가
5. username 변경 시 중복 확인
6. password 변경 시 정책 검증 후 bcrypt 해싱
7. 업데이트 및 UserDTO 반환
```

### 4.3 매니저 삭제
```
Input: storeId (JWT), managerId
Output: success

1. 요청자 역할 확인 → OWNER만 허용
2. managerId로 User 조회 → 없으면 USER_NOT_FOUND 에러
3. User.storeId == 요청자 storeId 확인
4. User.role == MANAGER 확인 → OWNER 삭제 불가
5. User.isActive = false (소프트 삭제)
6. 해당 매니저의 RefreshToken 전체 삭제 (즉시 로그아웃)
7. 성공 응답 반환
```

### 4.4 매니저 목록 조회
```
Input: storeId (JWT)
Output: List<UserDTO>

1. 요청자 역할 확인 → OWNER만 허용
2. storeId + role=MANAGER + isActive=true 조건으로 조회
3. List<UserDTO> 반환 (password 제외)
```

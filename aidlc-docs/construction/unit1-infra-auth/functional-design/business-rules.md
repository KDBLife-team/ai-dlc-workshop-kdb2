# Unit 1 - Business Rules

## 1. 비밀번호 정책 규칙

### BR-AUTH-01: 비밀번호 복잡도
- **최소 길이**: 8자
- **필수 포함**: 영문자(대소문자 무관) + 숫자 + 특수문자
- **허용 특수문자**: `!@#$%^&*()_+-=[]{}|;:',.<>?/~`
- **최대 길이**: 128자
- **검증 시점**: 계정 생성, 비밀번호 변경

### BR-AUTH-02: 비밀번호 저장
- **해싱 알고리즘**: bcrypt (strength 10)
- **평문 저장 금지**: 비밀번호는 반드시 해싱 후 저장
- **로그 출력 금지**: 비밀번호는 로그에 절대 출력하지 않음

---

## 2. 세션 관리 규칙

### BR-SESSION-01: Access Token
- **만료 시간**: 1시간
- **알고리즘**: HS256
- **Payload**: userId, storeId, role, username
- **전달 방식**: Authorization: Bearer {token}

### BR-SESSION-02: Refresh Token
- **만료 시간**: 16시간
- **저장 위치**: 서버 DB (RefreshToken 테이블)
- **클라이언트 저장**: localStorage
- **갱신 정책**: Access Token 만료 시 Refresh Token으로 갱신
- **무효화**: 로그아웃 시 DB에서 삭제

### BR-SESSION-03: 세션 유지
- **브라우저 새로고침**: localStorage의 토큰으로 세션 복원
- **16시간 후**: Refresh Token 만료 → 자동 로그아웃 → 로그인 화면 이동
- **동시 세션**: 동일 계정 다중 로그인 허용 (각각 별도 RefreshToken)

---

## 3. 로그인 시도 제한 규칙

### BR-LOGIN-01: Brute-Force 방지
- **최대 연속 실패**: 5회
- **잠금 시간**: 30분
- **추적 단위**: storeCode + username 조합
- **잠금 해제**: 30분 경과 후 자동 해제
- **성공 시 리셋**: 로그인 성공 시 실패 카운트 0으로 초기화

### BR-LOGIN-02: 잠금 상태 응답
- **잠금 시**: HTTP 429 Too Many Requests
- **응답 내용**: 잠금 해제까지 남은 시간 (분 단위)
- **잠금 아닌 실패 시**: HTTP 401 Unauthorized + 남은 시도 횟수

---

## 4. 역할별 권한 매트릭스

### BR-RBAC-01: 엔드포인트별 권한

| Endpoint | OWNER | MANAGER | TABLE | Public |
|---|:---:|:---:|:---:|:---:|
| POST /auth/admin/login | - | - | - | ● |
| POST /auth/admin/logout | ● | ● | - | - |
| POST /auth/table/login | - | - | - | ● |
| POST /auth/refresh | ● | ● | ● | - |
| GET /stores/{id} | ● | ● | ● | - |
| GET /stores/{id}/managers | ● | - | - | - |
| POST /stores/{id}/managers | ● | - | - | - |
| PUT /stores/{id}/managers/{id} | ● | - | - | - |
| DELETE /stores/{id}/managers/{id} | ● | - | - | - |

### BR-RBAC-02: 매장 격리
- 모든 인증된 요청에서 JWT의 storeId와 요청 URL의 storeId 일치 확인
- 불일치 시 HTTP 403 Forbidden

### BR-RBAC-03: 역할 계층
- OWNER는 MANAGER의 모든 권한을 포함
- MANAGER는 OWNER 전용 기능에 접근 불가
- TABLE은 고객 전용 기능만 접근 가능

---

## 5. 사용자명 규칙

### BR-USER-01: 사용자명 형식
- **허용 문자**: 영문 소문자 + 숫자
- **길이**: 4~50자
- **유니크 범위**: 동일 매장 내 유니크 (storeId + username)
- **대소문자**: 소문자로 정규화하여 저장

---

## 6. 공통 응답 규칙

### BR-COMMON-01: 성공 응답 포맷
```json
{
  "success": true,
  "data": { ... },
  "message": null
}
```

### BR-COMMON-02: 에러 응답 포맷
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "ERROR_CODE",
    "message": "사용자 친화적 메시지"
  }
}
```

### BR-COMMON-03: 에러 코드 목록 (Unit 1)
| Code | HTTP Status | Description |
|---|---|---|
| STORE_NOT_FOUND | 404 | 매장을 찾을 수 없음 |
| INVALID_CREDENTIALS | 401 | 잘못된 인증 정보 |
| ACCOUNT_LOCKED | 429 | 계정 잠금 상태 |
| ACCOUNT_DISABLED | 403 | 비활성화된 계정 |
| INVALID_TOKEN | 401 | 유효하지 않은 토큰 |
| TOKEN_EXPIRED | 401 | 만료된 토큰 |
| FORBIDDEN | 403 | 권한 없음 |
| DUPLICATE_USERNAME | 409 | 중복된 사용자명 |
| USER_NOT_FOUND | 404 | 사용자를 찾을 수 없음 |
| VALIDATION_ERROR | 400 | 입력값 검증 실패 |

---

## 7. 보안 헤더 규칙

### BR-SECURITY-01: HTTP 보안 헤더
| Header | Value |
|---|---|
| Content-Security-Policy | default-src 'self' |
| Strict-Transport-Security | max-age=31536000; includeSubDomains |
| X-Content-Type-Options | nosniff |
| X-Frame-Options | DENY |
| Referrer-Policy | strict-origin-when-cross-origin |

### BR-SECURITY-02: CORS 정책
- **허용 Origin**: 프론트엔드 도메인만 (localhost:3000 등)
- **허용 Methods**: GET, POST, PUT, DELETE, OPTIONS
- **허용 Headers**: Authorization, Content-Type
- **Credentials**: true
- **와일드카드 금지**: 인증된 엔드포인트에서 `*` 사용 금지

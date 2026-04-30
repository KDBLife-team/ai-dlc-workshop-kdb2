# Unit 1 - Domain Entities

## 1. Store (매장)

| Field | Type | Constraints | Description |
|---|---|---|---|
| id | Long | PK, Auto Increment | 매장 고유 ID |
| storeCode | String(50) | Unique, Not Null | 매장 식별 코드 |
| name | String(100) | Not Null | 매장명 |
| address | String(255) | | 매장 주소 |
| phone | String(20) | | 매장 전화번호 |
| isActive | Boolean | Not Null, Default true | 활성 상태 |
| createdAt | LocalDateTime | Not Null | 생성 시각 |
| updatedAt | LocalDateTime | Not Null | 수정 시각 |

**Relationships**:
- Store 1 : N User (매장에 여러 관리자)
- Store 1 : N Table (매장에 여러 테이블)

---

## 2. User (관리자 - 점주/매니저)

| Field | Type | Constraints | Description |
|---|---|---|---|
| id | Long | PK, Auto Increment | 사용자 고유 ID |
| storeId | Long | FK → Store.id, Not Null | 소속 매장 |
| username | String(50) | Not Null | 사용자명 (매장 내 Unique) |
| password | String(255) | Not Null | bcrypt 해싱된 비밀번호 |
| role | Enum(OWNER, MANAGER) | Not Null | 역할 |
| isActive | Boolean | Not Null, Default true | 활성 상태 |
| createdAt | LocalDateTime | Not Null | 생성 시각 |
| updatedAt | LocalDateTime | Not Null | 수정 시각 |

**Constraints**:
- Unique: (storeId, username) 복합 유니크
- username: 영문+숫자, 4~50자

---

## 3. LoginAttempt (로그인 시도 기록)

| Field | Type | Constraints | Description |
|---|---|---|---|
| id | Long | PK, Auto Increment | 기록 고유 ID |
| username | String(50) | Not Null | 시도한 사용자명 |
| storeCode | String(50) | Not Null | 시도한 매장 코드 |
| attemptCount | Integer | Not Null, Default 0 | 연속 실패 횟수 |
| lastAttemptAt | LocalDateTime | | 마지막 시도 시각 |
| lockedUntil | LocalDateTime | | 잠금 해제 시각 (null이면 잠금 아님) |

**Behavior**:
- 로그인 성공 시: attemptCount = 0, lockedUntil = null
- 로그인 실패 시: attemptCount++
- attemptCount >= 5: lockedUntil = now + 30분

---

## 4. Language (지원 언어)

| Field | Type | Constraints | Description |
|---|---|---|---|
| id | Long | PK, Auto Increment | 언어 고유 ID |
| code | String(10) | Unique, Not Null | 언어 코드 (ko, en 등) |
| name | String(50) | Not Null | 언어명 (한국어, English 등) |
| isDefault | Boolean | Not Null, Default false | 기본 언어 여부 |
| isActive | Boolean | Not Null, Default true | 활성 상태 |

**Seed Data**:
- { code: "ko", name: "한국어", isDefault: true }
- { code: "en", name: "English", isDefault: false }

---

## 5. RefreshToken (리프레시 토큰)

| Field | Type | Constraints | Description |
|---|---|---|---|
| id | Long | PK, Auto Increment | 토큰 고유 ID |
| userId | Long | FK → User.id, Not Null | 사용자 ID |
| token | String(500) | Unique, Not Null | 리프레시 토큰 값 |
| expiresAt | LocalDateTime | Not Null | 만료 시각 |
| createdAt | LocalDateTime | Not Null | 생성 시각 |

**Behavior**:
- 로그인 시 생성, 만료 시간 16시간
- 로그아웃 시 삭제
- 토큰 갱신 시 기존 삭제 후 새로 생성

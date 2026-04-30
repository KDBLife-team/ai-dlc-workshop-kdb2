# Unit 1 - Logical Components

## 1. Backend Logical Components

### 1.1 Security Layer
```
+--------------------------------------------------+
|              Security Filter Chain                |
|                                                  |
|  CorsFilter → SecurityHeaderFilter              |
|    → JwtAuthenticationFilter                     |
|    → StoreAccessFilter                           |
|    → ExceptionTranslationFilter                  |
|    → AuthorizationFilter                         |
+--------------------------------------------------+
```

| Component | Responsibility |
|---|---|
| `CorsFilter` | CORS 정책 적용 (허용 Origin, Methods, Headers) |
| `SecurityHeaderFilter` | HTTP 보안 헤더 설정 (CSP, HSTS, X-Frame-Options 등) |
| `JwtAuthenticationFilter` | JWT 토큰 추출/검증/SecurityContext 설정 |
| `StoreAccessFilter` | URL의 storeId와 JWT의 storeId 일치 확인 |
| `JwtTokenProvider` | 토큰 생성/검증/클레임 추출 |
| `CustomUserDetailsService` | DB에서 사용자 정보 로드 |

### 1.2 Common Layer
```
+--------------------------------------------------+
|              Common Module                        |
|                                                  |
|  GlobalExceptionHandler                          |
|  ApiResponse<T> (공통 응답 래퍼)                  |
|  BusinessException (비즈니스 예외 기본 클래스)     |
|  ValidationUtils (유효성 검증 유틸)               |
|  LoggingConfig (로깅 설정)                        |
+--------------------------------------------------+
```

| Component | Responsibility |
|---|---|
| `GlobalExceptionHandler` | 모든 예외를 ApiResponse 형태로 변환 |
| `ApiResponse<T>` | 성공/실패 공통 응답 포맷 |
| `BusinessException` | 비즈니스 에러 기본 클래스 (code, message, status) |
| `PageResponse<T>` | 페이지네이션 응답 포맷 |
| `AuditableEntity` | createdAt, updatedAt 자동 관리 (JPA Auditing) |

### 1.3 Auth Module Components
```
+--------------------------------------------------+
|              Auth Module                          |
|                                                  |
|  AuthController                                  |
|    +-- AuthService                               |
|    |     +-- LoginAttemptService                  |
|    |     +-- JwtTokenProvider                     |
|    |     +-- PasswordEncoder (bcrypt)             |
|    +-- RefreshTokenRepository                     |
|    +-- LoginAttemptRepository                     |
+--------------------------------------------------+
```

### 1.4 Store Module Components
```
+--------------------------------------------------+
|              Store Module                         |
|                                                  |
|  StoreController                                 |
|    +-- StoreService                              |
|    +-- StoreRepository                           |
+--------------------------------------------------+
```

### 1.5 User Module Components
```
+--------------------------------------------------+
|              User Module                          |
|                                                  |
|  UserController (매니저 CRUD)                     |
|    +-- UserService                               |
|    +-- UserRepository                            |
+--------------------------------------------------+
```

### 1.6 I18n Module Components
```
+--------------------------------------------------+
|              I18n Module                          |
|                                                  |
|  LanguageService                                 |
|    +-- LanguageRepository                        |
+--------------------------------------------------+
```

---

## 2. Frontend Logical Components

### 2.1 App Shell
```
+--------------------------------------------------+
|              App.js                               |
|                                                  |
|  AuthProvider                                    |
|    +-- Router                                    |
|    |   +-- Public Routes (/admin/login)          |
|    |   +-- Protected Routes (/admin/*)           |
|    |       +-- Header + Navigation               |
|    |       +-- Page Content                      |
|    +-- Customer Routes (/)                       |
+--------------------------------------------------+
```

### 2.2 Service Layer
```
+--------------------------------------------------+
|              Services                             |
|                                                  |
|  ApiService (Axios Instance)                     |
|    +-- Request Interceptor (JWT 헤더 추가)        |
|    +-- Response Interceptor (401 → 토큰 갱신)    |
|  AuthService                                     |
|    +-- login(), logout(), refresh(), checkAuth() |
+--------------------------------------------------+
```

### 2.3 State Management
```
+--------------------------------------------------+
|              Contexts                             |
|                                                  |
|  AuthContext                                     |
|    +-- user: { userId, username, role, storeId } |
|    +-- accessToken: string                       |
|    +-- isAuthenticated: boolean                  |
|    +-- login(), logout(), refreshToken()         |
+--------------------------------------------------+
```

---

## 3. Database Schema (Unit 1)

### 3.1 Tables
```sql
-- stores
CREATE TABLE stores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(20),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- users
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('OWNER', 'MANAGER') NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_store_username (store_id, username),
    FOREIGN KEY (store_id) REFERENCES stores(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- login_attempts
CREATE TABLE login_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    store_code VARCHAR(50) NOT NULL,
    attempt_count INT NOT NULL DEFAULT 0,
    last_attempt_at DATETIME,
    locked_until DATETIME,
    UNIQUE KEY uk_store_username (store_code, username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- refresh_tokens
CREATE TABLE refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(500) UNIQUE NOT NULL,
    expires_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- languages
CREATE TABLE languages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(10) UNIQUE NOT NULL,
    name VARCHAR(50) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.2 Seed Data
```sql
-- 매장 시드 데이터
INSERT INTO stores (store_code, name, address, phone, is_active, created_at, updated_at)
VALUES ('STORE001', '테스트 매장', '서울시 강남구', '02-1234-5678', TRUE, NOW(), NOW());

-- 점주 계정 (password: Admin123!)
INSERT INTO users (store_id, username, password, role, is_active, created_at, updated_at)
VALUES (1, 'owner', '$2a$10$...', 'OWNER', TRUE, NOW(), NOW());

-- 언어 시드 데이터
INSERT INTO languages (code, name, is_default, is_active) VALUES ('ko', '한국어', TRUE, TRUE);
INSERT INTO languages (code, name, is_default, is_active) VALUES ('en', 'English', FALSE, TRUE);
```

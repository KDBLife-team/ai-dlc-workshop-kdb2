# Unit 1 - Tech Stack Decisions

## 1. Backend Tech Stack

| Category | Technology | Version | Rationale |
|---|---|---|---|
| **Language** | Java | 21 (LTS) | 최신 LTS, Virtual Threads, Pattern Matching 등 최신 기능 |
| **Framework** | Spring Boot | 3.3.x | 최신 안정 버전, Java 21 완전 지원 |
| **Build Tool** | Gradle | 8.x (Groovy DSL) | 빠른 빌드, 멀티 모듈 지원 |
| **Database** | MySQL | 8.x | 사용자 기존 환경 |
| **ORM** | Spring Data JPA + Hibernate | (Spring Boot 관리) | 표준 JPA, 생산성 |
| **Security** | Spring Security | (Spring Boot 관리) | JWT 인증, RBAC |
| **Validation** | Jakarta Bean Validation | (Spring Boot 관리) | 선언적 입력 검증 |
| **Logging** | SLF4J + Logback | (Spring Boot 기본) | 콘솔 출력, 구조화된 로깅 |
| **Testing** | JUnit 5 + Mockito | (Spring Boot 관리) | 단위/통합 테스트 |

### 1.1 주요 라이브러리

| Library | Purpose | Version Strategy |
|---|---|---|
| `spring-boot-starter-web` | REST API | Spring Boot BOM |
| `spring-boot-starter-data-jpa` | JPA/Hibernate | Spring Boot BOM |
| `spring-boot-starter-security` | Spring Security | Spring Boot BOM |
| `spring-boot-starter-validation` | Bean Validation | Spring Boot BOM |
| `mysql-connector-j` | MySQL JDBC Driver | Spring Boot BOM |
| `jjwt-api` / `jjwt-impl` / `jjwt-jackson` | JWT 토큰 처리 | 0.12.x (최신 안정) |
| `lombok` | 보일러플레이트 코드 감소 | 최신 안정 |
| `spring-boot-starter-test` | 테스트 프레임워크 | Spring Boot BOM |
| `h2` (test scope) | 테스트용 인메모리 DB | Spring Boot BOM |

### 1.2 Gradle Multi-Module 구조
```groovy
// settings.gradle
rootProject.name = 'table-order-backend'
include 'common-module'
include 'auth-module'
include 'store-module'
include 'user-module'
include 'i18n-module'
include 'app-module'
// 이후 유닛에서 추가
include 'menu-module'
include 'order-module'
include 'table-module'
include 'sse-module'
```

---

## 2. Frontend Tech Stack

| Category | Technology | Version | Rationale |
|---|---|---|---|
| **Framework** | React | 18.x | 사용자 선호, 안정적 |
| **Language** | JavaScript | ES2022+ | 사용자 선호 |
| **Build Tool** | Create React App | 5.x | 전통적, 안정적 |
| **Routing** | React Router | 6.x | SPA 라우팅 표준 |
| **HTTP Client** | Axios | 1.x | API 호출, Interceptor 지원 |
| **i18n** | react-i18next | 14.x | 다국어 지원 |
| **State** | React Context API | (React 내장) | 전역 상태 관리 (Auth, Cart, Language) |
| **Testing** | Jest + React Testing Library | (CRA 기본) | 컴포넌트 테스트 |

### 2.1 주요 라이브러리

| Library | Purpose |
|---|---|
| `react-router-dom` | 클라이언트 사이드 라우팅 |
| `axios` | HTTP 클라이언트 + Interceptor |
| `react-i18next` + `i18next` | 다국어 지원 |
| `react-beautiful-dnd` | 드래그 앤 드롭 (메뉴 순서 - Unit 2) |
| `@testing-library/react` | 컴포넌트 테스트 |

---

## 3. Database

| Category | Decision | Rationale |
|---|---|---|
| **RDBMS** | MySQL 8.x | 사용자 기존 환경 |
| **Connection Pool** | HikariCP | Spring Boot 기본, 고성능 |
| **Migration** | Flyway 또는 JPA auto-ddl (개발) | 스키마 버전 관리 |
| **Charset** | utf8mb4 | 다국어 지원 (이모지 포함) |
| **Collation** | utf8mb4_unicode_ci | 대소문자 무시 정렬 |

---

## 4. Development Environment

| Category | Decision |
|---|---|
| **IDE** | IntelliJ IDEA / VS Code |
| **JDK** | OpenJDK 21 |
| **Node.js** | 18.x LTS 이상 |
| **MySQL** | 로컬 설치 또는 Docker |
| **API 테스트** | Postman / curl |

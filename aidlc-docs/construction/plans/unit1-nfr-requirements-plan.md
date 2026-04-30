# NFR Requirements Plan - Unit 1: 인프라 + 인증

## 1. Unit Context
- **Unit Name**: Unit 1 - 인프라 기반 + 인증/계정 관리
- **Backend Modules**: common, auth, store, user, i18n, app
- **Frontend**: AdminLoginPage, ManagerAccountPage, AuthContext, Header
- **Key NFR Areas**: 보안(인증/인가), 성능(로그인 응답), 로깅, 에러 처리

---

## 2. NFR Questions

### Question 1
Spring Boot 빌드 도구는 어떤 것을 사용하시겠습니까?

A) Gradle (Groovy DSL)
B) Gradle (Kotlin DSL)
C) Maven
D) Other (please describe after [Answer]: tag below)

[Answer]: a

### Question 2
Java 버전은 어떤 것을 사용하시겠습니까?

A) Java 17 (LTS, 안정적)
B) Java 21 (최신 LTS, Virtual Threads 등 최신 기능)
C) Other (please describe after [Answer]: tag below)

[Answer]: b - 가장 최신버전으로 만들어줘

### Question 3
Spring Boot 버전은 어떤 것을 사용하시겠습니까?

A) Spring Boot 3.2.x (안정적)
B) Spring Boot 3.3.x (최신)
C) Other (please describe after [Answer]: tag below)

[Answer]:b - 최신 버전으로 만들어줘

### Question 4
로깅 프레임워크 및 수준은 어떻게 하시겠습니까?

A) SLF4J + Logback (Spring Boot 기본) - 콘솔 출력만 (로컬 개발)
B) SLF4J + Logback - 콘솔 + 파일 출력
C) Other (please describe after [Answer]: tag below)

[Answer]: a

### Question 5
React 프로젝트 생성 도구는 어떤 것을 사용하시겠습니까?

A) Vite (빠른 빌드, 최신 트렌드)
B) Create React App (전통적, 안정적)
C) Other (please describe after [Answer]: tag below)

[Answer]: b

---

## 3. NFR Execution Plan

### Phase 1: Performance Requirements
- [x] 3.1 로그인 API 응답 시간 목표 정의 (500ms)
- [x] 3.2 토큰 갱신 API 응답 시간 목표 정의 (200ms)
- [x] 3.3 매니저 CRUD API 응답 시간 목표 정의 (300ms)

### Phase 2: Security Requirements
- [x] 3.4 인증/인가 보안 요구사항 정리
- [x] 3.5 SECURITY rules 준수 항목 매핑 (15개 규칙)

### Phase 3: Tech Stack Decisions
- [x] 3.6 백엔드 기술 스택 확정 (Java 21, Spring Boot 3.3.x, Gradle Groovy)
- [x] 3.7 프론트엔드 기술 스택 확정 (React 18, CRA, Axios, react-i18next)
- [x] 3.8 주요 라이브러리/의존성 선정

### Phase 4: Reliability & Maintainability
- [x] 3.9 에러 처리 전략 정의 (글로벌 예외 핸들러)
- [x] 3.10 로깅 전략 정의 (SLF4J + Logback 콘솔)
- [x] 3.11 테스트 전략 정의 (JUnit 5 + Mockito + Jest + RTL)

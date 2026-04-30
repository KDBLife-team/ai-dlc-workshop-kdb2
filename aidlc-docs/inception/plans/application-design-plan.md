# Application Design Plan - 테이블오더 서비스

## 1. Design Scope

### 1.1 시스템 구성
- **Backend**: Spring Boot (Java) REST API 서버
- **Frontend - Customer**: React 고객용 웹 앱 (태블릿 브라우저)
- **Frontend - Admin**: React 관리자용 웹 앱
- **Database**: MySQL
- **Real-time**: SSE (Server-Sent Events)

---

## 2. Application Design Questions

아래 질문에 대해 [Answer]: 태그 뒤에 선택지 문자를 입력해 주세요.

### Question 1
백엔드 프로젝트 구조는 어떤 방식을 선호하시나요?

A) 단일 모듈 (Single Module) - 하나의 Spring Boot 프로젝트에 모든 기능 포함
B) 멀티 모듈 (Multi Module) - 도메인별로 모듈 분리 (예: order-module, menu-module, auth-module)
C) 레이어 기반 패키지 구조 - 단일 모듈 내에서 controller/service/repository 패키지로 분리
D) Other (please describe after [Answer]: tag below)

[Answer]: b - 도메인 별로 나눠서 관리

### Question 2
프론트엔드 프로젝트 구조는 어떻게 하시겠습니까?

A) 고객용과 관리자용을 하나의 React 프로젝트로 통합 (라우팅으로 분리)
B) 고객용과 관리자용을 별도의 React 프로젝트로 분리
C) Monorepo 구조로 공통 컴포넌트를 공유하면서 별도 앱으로 분리
D) Other (please describe after [Answer]: tag below)

[Answer]: a - 하나로 통합 후 라우팅으로 분리

### Question 3
API 설계 스타일은 어떤 것을 선호하시나요?

A) RESTful API (리소스 기반 URL, HTTP 메서드 활용)
B) RESTful API + API 버전 관리 (예: /api/v1/...)
C) Other (please describe after [Answer]: tag below)

[Answer]: b 

---

## 3. Design Execution Plan

### Phase 1: Component Identification
- [x] 3.1 백엔드 컴포넌트 식별 (도메인별) → 9개 모듈
- [x] 3.2 프론트엔드 컴포넌트 식별 (화면별) → Pages + Shared + Contexts
- [x] 3.3 공통/인프라 컴포넌트 식별 → common-module

### Phase 2: Component Methods
- [x] 3.4 백엔드 Controller 메서드 시그니처 정의
- [x] 3.5 백엔드 Service 메서드 시그니처 정의
- [x] 3.6 백엔드 Repository 메서드 시그니처 정의

### Phase 3: Service Layer Design
- [x] 3.7 서비스 간 의존성 및 오케스트레이션 정의
- [x] 3.8 인증/인가 서비스 흐름 정의
- [x] 3.9 SSE 실시간 통신 서비스 정의

### Phase 4: Component Dependencies
- [x] 3.10 컴포넌트 의존성 매트릭스 생성
- [x] 3.11 데이터 흐름 다이어그램 생성

### Phase 5: Consolidated Design
- [x] 3.12 통합 Application Design 문서 생성
- [x] 3.13 설계 완전성 및 일관성 검증

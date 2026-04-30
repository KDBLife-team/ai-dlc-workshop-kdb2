# Functional Design Plan - Unit 1: 인프라 + 인증

## 1. Unit Context
- **Unit Name**: Unit 1 - 인프라 기반 + 인증/계정 관리
- **Backend Modules**: common, auth, store, user, i18n, app
- **Frontend**: AdminLoginPage, ManagerAccountPage, AuthContext, Header
- **Stories**: US-A01, US-A14, US-A15, US-X02, US-X03

---

## 2. Functional Design Questions

### Question 1
로그인 시도 제한(brute-force 방지)의 구체적인 정책은 어떻게 하시겠습니까?

A) 5회 연속 실패 시 15분 잠금
B) 5회 연속 실패 시 30분 잠금
C) 3회 연속 실패 시 15분 잠금 + 이후 점진적 증가
D) Other (please describe after [Answer]: tag below)

[Answer]: b

### Question 2
JWT Access Token의 만료 시간은 어떻게 설정하시겠습니까?

A) 1시간 (보안 강화, 잦은 갱신)
B) 2시간 (보안과 편의 균형)
C) 4시간 (편의 우선)
D) Other (please describe after [Answer]: tag below)

[Answer]: a

### Question 3
매니저 비밀번호 정책은 어떻게 하시겠습니까?

A) 최소 8자, 영문+숫자 필수
B) 최소 8자, 영문+숫자+특수문자 필수
C) 최소 6자, 제한 없음 (MVP 간소화)
D) Other (please describe after [Answer]: tag below)

[Answer]: b

---

## 3. Design Execution Plan

### Phase 1: Domain Entities
- [x] 3.1 Store 엔티티 설계
- [x] 3.2 User 엔티티 설계 (Owner, Manager 역할)
- [x] 3.3 LoginAttempt 엔티티 설계
- [x] 3.4 Language 엔티티 설계

### Phase 2: Business Logic
- [x] 3.5 인증 흐름 비즈니스 로직 (로그인, 토큰 발급/갱신)
- [x] 3.6 로그인 시도 제한 로직
- [x] 3.7 RBAC 비즈니스 규칙
- [x] 3.8 매니저 계정 CRUD 비즈니스 로직

### Phase 3: Business Rules
- [x] 3.9 비밀번호 정책 규칙
- [x] 3.10 세션 관리 규칙
- [x] 3.11 역할별 권한 매트릭스

### Phase 4: Frontend Components
- [x] 3.12 AdminLoginPage 컴포넌트 설계
- [x] 3.13 ManagerAccountPage 컴포넌트 설계
- [x] 3.14 AuthContext 상태 관리 설계
- [x] 3.15 Header/Navigation 컴포넌트 설계

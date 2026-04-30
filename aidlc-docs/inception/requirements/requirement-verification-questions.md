# 테이블오더 서비스 - 요구사항 명확화 질문

아래 질문에 대해 [Answer]: 태그 뒤에 선택지 문자를 입력해 주세요.
선택지 중 맞는 것이 없으면 마지막 옵션(Other)을 선택하고 설명을 추가해 주세요.

---

## Question 1
프로젝트의 기술 스택(백엔드 프레임워크)으로 어떤 것을 선호하시나요?

A) Node.js + Express (JavaScript/TypeScript)
B) Node.js + NestJS (TypeScript)
C) Spring Boot (Java/Kotlin)
D) Python + FastAPI
E) Other (please describe after [Answer]: tag below)

[Answer]: c - java 환경이 익숙해

## Question 2
프론트엔드 프레임워크로 어떤 것을 선호하시나요?

A) React (JavaScript/TypeScript)
B) Vue.js
C) Next.js (React 기반 풀스택)
D) Angular
E) Other (please describe after [Answer]: tag below)

[Answer]: a - javascript가 익숙해

## Question 3
데이터베이스로 어떤 것을 사용하시겠습니까?

A) PostgreSQL (관계형)
B) MySQL (관계형)
C) MongoDB (NoSQL Document)
D) SQLite (경량 관계형, 개발/소규모 매장용)
E) Other (please describe after [Answer]: tag below)

[Answer]: B - MYSQL을 사용하고 있어

## Question 4
배포 환경은 어떻게 계획하고 계신가요?

A) 클라우드 (AWS)
B) 클라우드 (Azure/GCP)
C) 자체 서버 (On-premises)
D) 로컬 개발 환경만 (MVP 단계에서는 배포 미고려)
E) Other (please describe after [Answer]: tag below)

[Answer]: D - 이번에는 배포는 고려하지 않고 있어

## Question 5
동시 접속 매장 수 및 테이블 수의 예상 규모는 어느 정도인가요?

A) 소규모 - 단일 매장, 테이블 20개 이하
B) 중규모 - 1~10개 매장, 매장당 테이블 50개 이하
C) 대규모 - 10개 이상 매장, 매장당 테이블 100개 이상
D) MVP 단계에서는 규모 미고려 (단일 매장 기준으로 시작)
E) Other (please describe after [Answer]: tag below)

[Answer]: B - 중규모로 시작할께

## Question 6
관리자 계정 관리 방식은 어떻게 하시겠습니까?

A) 매장당 1개의 관리자 계정 (단일 관리자)
B) 매장당 다수의 관리자 계정 (역할 구분 없음)
C) 매장당 다수의 관리자 계정 (역할별 권한 구분: 점주, 매니저 등)
D) MVP에서는 매장당 1개 관리자 계정으로 시작
E) Other (please describe after [Answer]: tag below)

[Answer]: C - 역활별 관리자를 구분해서 관리

## Question 7
메뉴 이미지 관리 방식은 어떻게 하시겠습니까?

A) 외부 이미지 URL 직접 입력 (이미지 호스팅은 별도 관리)
B) 서버에 이미지 파일 업로드 기능 포함
C) 클라우드 스토리지(S3 등) 연동 이미지 업로드
D) MVP에서는 이미지 URL 직접 입력만 지원
E) Other (please describe after [Answer]: tag below)

[Answer]: E - 외부 이미지를 상황에 맞게 자동으로 변경

## Question 8
매장(Store) 데이터는 어떻게 생성/관리되나요?

A) 시스템 관리자(슈퍼 어드민)가 매장을 등록하고 관리자 계정을 생성
B) 매장 관리자가 직접 회원가입하여 매장을 등록
C) 사전에 DB에 시드 데이터로 매장 정보를 입력 (MVP)
D) Other (please describe after [Answer]: tag below)

[Answer]: C - 시드 데이터로 매장마다 일관성 있게 관리

## Question 9
주문 상태 변경 흐름에 대해 확인합니다. 요구사항에 "대기중/준비중/완료" 3단계가 명시되어 있는데, 이 흐름이 맞나요?

A) 맞습니다 - 대기중 → 준비중 → 완료 (3단계)
B) 대기중 → 완료 (2단계로 간소화)
C) 대기중 → 접수 → 준비중 → 완료 (4단계)
D) Other (please describe after [Answer]: tag below)

[Answer]: c - 4단계로 표시

## Question 10
고객용 인터페이스의 다국어 지원이 제외 사항에 포함되어 있습니다. 기본 언어는 한국어만 지원하는 것이 맞나요?

A) 맞습니다 - 한국어만 지원
B) 한국어 + 영어 기본 지원
C) Other (please describe after [Answer]: tag below)

[Answer]: c - 기본은 한국어 + 영어, 그렇지만 다른 언어도 추가할 수 있게 만들어줘 

## Question 11
테이블 태블릿의 자동 로그인에서 "테이블 비밀번호"는 어떤 용도인가요?

A) 태블릿 초기 설정 시 관리자가 입력하는 인증 수단 (태블릿-테이블 매핑 확인용)
B) 고객이 테이블에 앉을 때 입력하는 인증 수단
C) 관리자가 태블릿을 원격으로 관리하기 위한 보안 수단
D) Other (please describe after [Answer]: tag below)

[Answer]: d - a항목과 c항목을 합쳐서 관리, c항목의 경우는 슈퍼어드민 원격 관리

## Question 12
메뉴 관리에서 "메뉴 노출 순서 조정" 기능의 구현 범위는 어느 정도인가요?

A) 드래그 앤 드롭으로 순서 변경 (UI 포함)
B) 숫자 입력으로 순서 지정 (간단한 방식)
C) 카테고리 내 순서만 조정 가능
D) MVP에서는 등록 순서대로 표시 (순서 조정 기능 제외)
E) Other (please describe after [Answer]: tag below)

[Answer]: a - 드래그 앤 드롭이 익숙할 것 같아

## Question 13: Security Extensions
이 프로젝트에 보안 확장 규칙(SECURITY rules)을 적용해야 하나요?

A) Yes — 모든 SECURITY 규칙을 blocking constraint로 적용 (프로덕션 수준 애플리케이션에 권장)
B) No — 모든 SECURITY 규칙 건너뛰기 (PoC, 프로토타입, 실험적 프로젝트에 적합)
X) Other (please describe after [Answer]: tag below)

[Answer]: a - 보안 규칙을 적용

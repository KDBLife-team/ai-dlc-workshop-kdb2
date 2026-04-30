# Unit 5 - Functional Design 질문

Unit 5 (테이블 관리) 기능 설계를 위한 질문입니다.
각 질문의 [Answer]: 태그 뒤에 선택지 문자를 입력해 주세요.

---

## Question 1
테이블 초기 설정 시 태블릿에 저장할 인증 정보의 형태는?

A) 매장코드 + 테이블번호 + 비밀번호를 서버에 전송하여 전용 JWT 토큰 발급 (테이블 전용 토큰)
B) 매장코드 + 테이블번호 + 비밀번호를 로컬에만 저장하고, 매 요청 시 서버에서 검증
C) 매장코드 + 테이블번호만 저장하고, 비밀번호 없이 테이블 인증 (간소화)
D) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 2
테이블 세션의 시작 시점은?

A) 태블릿 초기 설정 완료 시 자동으로 세션 시작 (16시간 유효)
B) 고객의 첫 주문 생성 시 세션 시작
C) 관리자가 수동으로 세션 시작 버튼 클릭
D) Other (please describe after [Answer]: tag below)

[Answer]: B

---

## Question 3
테이블 세션 만료(16시간) 후 동작은?

A) 자동으로 이용 완료 처리 (주문 이력 이동 + 테이블 리셋)
B) 세션만 만료되고, 관리자가 수동으로 이용 완료 처리해야 함
C) 세션 자동 갱신 (태블릿이 활성 상태이면 연장)
D) Other (please describe after [Answer]: tag below)

[Answer]: C

---

## Question 4
테이블 비밀번호의 용도와 관리 방식은?

A) 매장별 공통 비밀번호 1개 (모든 테이블 동일) 
B) 테이블별 개별 비밀번호 (각 테이블마다 다른 비밀번호)
C) 점주가 설정한 매장 비밀번호를 테이블 인증에 공유 사용
D) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 5
이용 완료(세션 종료) 시 주문 이력 처리 방식은?

A) 주문 데이터에 세션 종료 시각만 기록하고, 같은 테이블에서 조회 시 세션 ID로 구분
B) 별도의 주문 이력 테이블로 데이터 이동 (아카이빙)
C) 주문 상태를 "COMPLETED_SESSION"으로 변경하여 현재/과거 구분
D) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 6
과거 주문 내역 조회 시 필터링 범위는?

A) 날짜 범위 필터만 (시작일 ~ 종료일)
B) 날짜 범위 + 테이블 번호 필터
C) 날짜 범위 + 테이블 번호 + 주문 상태 필터
D) Other (please describe after [Answer]: tag below)

[Answer]: C

---

## Question 7
테이블 리셋과 이용 완료의 차이점은?

A) 이용 완료 = 세션 종료 + 이력 보존, 리셋 = 테이블 설정 자체를 초기화 (태블릿 재설정 필요)
B) 이용 완료 = 세션 종료 + 이력 보존, 리셋 = 세션 종료 + 이력 삭제
C) 동일한 기능 (리셋 = 이용 완료의 다른 이름)
D) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 8
태블릿 자동 로그인(US-C02) 시 서버 연결 불가 상태에서의 동작은?

A) 오프라인 모드 지원 (캐시된 메뉴 표시, 주문은 불가)
B) 연결 오류 메시지 + 자동 재시도 (5초 간격)
C) 연결 오류 메시지 + 수동 재시도 버튼만 표시
D) Other (please describe after [Answer]: tag below)

[Answer]: C

---

## Question 9
하나의 매장에서 최대 테이블 수는? (테이블 번호 범위 결정에 필요)

A) 최대 20개 (소규모)
B) 최대 50개 (중규모 - 요구사항 기준)
C) 최대 100개 (대규모)
D) Other (please describe after [Answer]: tag below)

[Answer]: B


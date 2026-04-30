# Unit 5 - NFR Requirements 질문

Unit 5 (테이블 관리) 비기능 요구사항을 위한 질문입니다.
기술 스택은 Unit 1과 동일하므로, Unit 5 고유의 NFR 항목만 질문합니다.

---

## Question 1
테이블 세션 만료 체크 방식은?

A) 요청 시 Lazy 체크 (API 호출 시 세션 만료 여부 확인)
B) 스케줄러로 주기적 체크 (예: 1시간마다 만료 세션 정리)
C) A + B 혼합 (요청 시 체크 + 백그라운드 정리)
D) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 2
과거 주문 내역 데이터 보관 기간은?

A) 30일
B) 90일
C) 1년
D) 무제한 (삭제하지 않음)
E) Other (please describe after [Answer]: tag below)

[Answer]: B

---

## Question 3
테이블 로그인 시 brute-force 방지 수준은?

A) 관리자 로그인과 동일 (5회 실패 시 30분 잠금)
B) 더 관대하게 (10회 실패 시 10분 잠금 - 태블릿 특성 고려)
C) 제한 없음 (태블릿은 물리적으로 매장 내에 있으므로)
D) Other (please describe after [Answer]: tag below)

[Answer]: A

---

## Question 4
테이블 목록/상태 조회 시 캐싱 전략은?

A) 캐싱 없음 (매번 DB 조회 - 로컬 환경이므로 충분)
B) 서비스 레벨 인메모리 캐시 (간단한 HashMap 기반)
C) Spring Cache 추상화 사용 (향후 Redis 전환 가능)
D) Other (please describe after [Answer]: tag below)

[Answer]: B


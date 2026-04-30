# 테이블오더 서비스 - Unit of Work Story Map

## Story → Unit Mapping

| Story ID | Story Title | Unit |
|---|---|---|
| **Unit 1: 공통 인프라** | | |
| US-X02 | 역할 기반 접근 제어 | Unit 1 |
| US-X03 | 보안 인증 및 세션 관리 | Unit 1 |
| **Unit 2: 인증/계정** | | |
| US-A01 | 관리자 로그인 | Unit 2 |
| US-A14 | 매니저 계정 생성 | Unit 2 |
| US-A15 | 매니저 계정 관리 (수정/삭제) | Unit 2 |
| **Unit 3: 메뉴** | | |
| US-C03 | 카테고리별 메뉴 조회 | Unit 3 |
| US-C04 | 카테고리 간 빠른 이동 | Unit 3 |
| US-C05 | 다국어 메뉴 조회 | Unit 3 |
| US-A10 | 메뉴 등록 | Unit 3 |
| US-A11 | 메뉴 수정 | Unit 3 |
| US-A12 | 메뉴 삭제 | Unit 3 |
| US-A13 | 메뉴 노출 순서 조정 | Unit 3 |
| US-X01 | 다국어 UI 전환 | Unit 3 |
| **Unit 4: 주문** | | |
| US-C06 | 메뉴 장바구니 추가 | Unit 4 |
| US-C07 | 장바구니 수량 조절 및 삭제 | Unit 4 |
| US-C08 | 장바구니 총 금액 확인 | Unit 4 |
| US-C09 | 장바구니 로컬 저장 | Unit 4 |
| US-C10 | 주문 확정 | Unit 4 |
| US-C11 | 현재 세션 주문 내역 조회 | Unit 4 |
| US-A02 | 실시간 주문 대시보드 조회 | Unit 4 |
| US-A03 | 주문 상세 보기 | Unit 4 |
| US-A04 | 주문 상태 변경 | Unit 4 |
| US-A05 | 테이블별 필터링 | Unit 4 |
| US-A07 | 주문 삭제 | Unit 4 |
| **Unit 5: 테이블** | | |
| US-C01 | 태블릿 초기 설정 | Unit 5 |
| US-C02 | 태블릿 자동 로그인 | Unit 5 |
| US-A06 | 테이블 태블릿 초기 설정 | Unit 5 |
| US-A08 | 테이블 이용 완료 | Unit 5 |
| US-A09 | 과거 주문 내역 조회 | Unit 5 |

## Coverage Verification

| Total Stories | Mapped Stories | Coverage |
|---|---|---|
| 26 | 26 | 100% |

### Unit별 Story 수
| Unit | Story Count |
|---|---|
| Unit 1 (공통 인프라) | 2 |
| Unit 2 (인증/계정) | 3 |
| Unit 3 (메뉴) | 8 |
| Unit 4 (주문) | 11 |
| Unit 5 (테이블) | 5 |

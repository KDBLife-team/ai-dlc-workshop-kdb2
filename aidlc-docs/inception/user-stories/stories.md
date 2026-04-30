# 테이블오더 서비스 - User Stories

> **세분화 수준**: Feature 수준 (중분류)
> **Acceptance Criteria**: Happy path + 주요 에러 케이스
> **우선순위**: 사용자 여정 순서 기반
> **Story Format**: As a / I want to / So that + Given-When-Then AC

---

## Epic 1: 테이블 태블릿 인증 (FR-C01)

### US-C01: 태블릿 초기 설정
**As a** 점주(Owner),
**I want to** 태블릿에 매장 식별자, 테이블 번호, 테이블 비밀번호를 입력하여 초기 설정을 완료하고 싶다,
**So that** 고객이 별도 로그인 없이 해당 테이블에서 바로 주문할 수 있다.

**Acceptance Criteria:**
- AC1: Given 태블릿이 미설정 상태일 때, When 점주가 매장 식별자, 테이블 번호, 비밀번호를 입력하고 설정 완료를 누르면, Then 인증 정보가 로컬에 저장되고 자동 로그인이 활성화된다.
- AC2: Given 필수 입력값이 누락된 상태일 때, When 설정 완료를 누르면, Then 누락된 필드에 대한 에러 메시지가 표시된다.
- AC3: Given 잘못된 매장 식별자 또는 비밀번호를 입력했을 때, When 설정 완료를 누르면, Then 인증 실패 에러 메시지가 표시된다.

### US-C02: 태블릿 자동 로그인
**As a** 고객(Customer),
**I want to** 태블릿을 켜면 자동으로 로그인되어 메뉴 화면이 표시되길 원한다,
**So that** 별도 조작 없이 바로 주문을 시작할 수 있다.

**Acceptance Criteria:**
- AC1: Given 초기 설정이 완료된 태블릿일 때, When 브라우저를 열면, Then 저장된 정보로 자동 로그인되어 메뉴 화면이 표시된다.
- AC2: Given 자동 로그인 세션이 만료(16시간)되었을 때, When 브라우저를 열면, Then 저장된 정보로 재인증이 자동 수행된다.
- AC3: Given 서버 연결이 불가능할 때, When 자동 로그인을 시도하면, Then 연결 오류 메시지와 재시도 버튼이 표시된다.

---

## Epic 2: 메뉴 조회 및 탐색 (FR-C02)

### US-C03: 카테고리별 메뉴 조회
**As a** 고객(Customer),
**I want to** 카테고리별로 분류된 메뉴를 카드 형태로 보고 싶다,
**So that** 원하는 메뉴를 쉽고 빠르게 찾을 수 있다.

**Acceptance Criteria:**
- AC1: Given 메뉴 화면에 진입했을 때, When 화면이 로드되면, Then 카테고리 탭과 해당 카테고리의 메뉴가 카드 형태로 표시된다.
- AC2: Given 메뉴 카드가 표시될 때, When 카드를 확인하면, Then 메뉴명, 가격, 설명, 이미지가 표시된다.
- AC3: Given 메뉴 데이터 로드에 실패했을 때, When 화면이 로드되면, Then 에러 메시지와 새로고침 버튼이 표시된다.

### US-C04: 카테고리 간 빠른 이동
**As a** 고객(Customer),
**I want to** 카테고리 탭을 터치하여 다른 카테고리로 빠르게 이동하고 싶다,
**So that** 전체 메뉴를 스크롤하지 않고 원하는 카테고리를 바로 볼 수 있다.

**Acceptance Criteria:**
- AC1: Given 메뉴 화면에서, When 다른 카테고리 탭을 터치하면, Then 해당 카테고리의 메뉴 목록으로 즉시 이동한다.
- AC2: Given 카테고리 탭이 표시될 때, When 현재 선택된 카테고리를 확인하면, Then 시각적으로 강조 표시되어 있다.

### US-C05: 다국어 메뉴 조회
**As a** 고객(Customer),
**I want to** 메뉴를 한국어 또는 영어로 볼 수 있길 원한다,
**So that** 내가 이해할 수 있는 언어로 메뉴를 확인하고 주문할 수 있다.

**Acceptance Criteria:**
- AC1: Given 메뉴 화면에서, When 언어 전환 버튼을 터치하면, Then UI 텍스트와 메뉴명/설명이 선택한 언어로 변경된다.
- AC2: Given 특정 메뉴에 선택한 언어의 번역이 없을 때, When 메뉴를 조회하면, Then 기본 언어(한국어)로 표시된다.

---

## Epic 3: 장바구니 관리 (FR-C03)

### US-C06: 메뉴 장바구니 추가
**As a** 고객(Customer),
**I want to** 메뉴 카드에서 원하는 메뉴를 장바구니에 추가하고 싶다,
**So that** 여러 메뉴를 선택한 후 한 번에 주문할 수 있다.

**Acceptance Criteria:**
- AC1: Given 메뉴 화면에서, When 메뉴 카드의 추가 버튼을 터치하면, Then 해당 메뉴가 수량 1로 장바구니에 추가된다.
- AC2: Given 이미 장바구니에 있는 메뉴를 다시 추가할 때, When 추가 버튼을 터치하면, Then 해당 메뉴의 수량이 1 증가한다.

### US-C07: 장바구니 수량 조절 및 삭제
**As a** 고객(Customer),
**I want to** 장바구니에서 메뉴의 수량을 조절하거나 삭제하고 싶다,
**So that** 주문 전에 원하는 대로 수정할 수 있다.

**Acceptance Criteria:**
- AC1: Given 장바구니에 메뉴가 있을 때, When 수량 증가 버튼을 터치하면, Then 수량이 1 증가하고 총 금액이 재계산된다.
- AC2: Given 장바구니에 메뉴가 있을 때, When 수량 감소 버튼을 터치하면, Then 수량이 1 감소하고 총 금액이 재계산된다.
- AC3: Given 수량이 1인 메뉴에서, When 수량 감소 버튼을 터치하면, Then 해당 메뉴가 장바구니에서 삭제된다.
- AC4: Given 장바구니에 메뉴가 있을 때, When 삭제 버튼을 터치하면, Then 해당 메뉴가 장바구니에서 즉시 삭제된다.

### US-C08: 장바구니 총 금액 확인
**As a** 고객(Customer),
**I want to** 장바구니의 총 주문 금액을 실시간으로 확인하고 싶다,
**So that** 주문 전에 총 비용을 파악할 수 있다.

**Acceptance Criteria:**
- AC1: Given 장바구니에 메뉴가 있을 때, When 수량이 변경되면, Then 총 금액이 즉시 재계산되어 표시된다.
- AC2: Given 장바구니가 비어있을 때, When 장바구니를 확인하면, Then 총 금액이 0원으로 표시된다.

### US-C09: 장바구니 로컬 저장
**As a** 고객(Customer),
**I want to** 페이지를 새로고침해도 장바구니 내용이 유지되길 원한다,
**So that** 실수로 새로고침해도 선택한 메뉴를 다시 담지 않아도 된다.

**Acceptance Criteria:**
- AC1: Given 장바구니에 메뉴가 있을 때, When 페이지를 새로고침하면, Then 장바구니 내용이 그대로 유지된다.
- AC2: Given 장바구니 비우기를 실행했을 때, When 비우기를 확인하면, Then 로컬 저장소의 장바구니 데이터도 삭제된다.

---

## Epic 4: 주문 생성 (FR-C04)

### US-C10: 주문 확정
**As a** 고객(Customer),
**I want to** 장바구니의 메뉴를 확인하고 주문을 확정하고 싶다,
**So that** 선택한 메뉴가 매장에 전달되어 준비가 시작된다.

**Acceptance Criteria:**
- AC1: Given 장바구니에 메뉴가 있을 때, When 주문 확정 버튼을 터치하면, Then 주문 내역 확인 화면이 표시된다.
- AC2: Given 주문 확인 화면에서, When 최종 확정 버튼을 터치하면, Then 주문이 서버에 전송되고 주문 번호가 5초간 표시된다.
- AC3: Given 주문이 성공했을 때, When 5초가 경과하면, Then 장바구니가 비워지고 메뉴 화면으로 자동 리다이렉트된다.
- AC4: Given 주문 전송이 실패했을 때, When 에러가 발생하면, Then 에러 메시지가 표시되고 장바구니 내용은 유지된다.
- AC5: Given 장바구니가 비어있을 때, When 주문 확정 버튼을 터치하면, Then 장바구니가 비어있다는 안내 메시지가 표시된다.

---

## Epic 5: 주문 내역 조회 (FR-C05)

### US-C11: 현재 세션 주문 내역 조회
**As a** 고객(Customer),
**I want to** 현재 테이블 세션의 주문 내역을 확인하고 싶다,
**So that** 지금까지 주문한 메뉴와 금액, 상태를 파악할 수 있다.

**Acceptance Criteria:**
- AC1: Given 주문 내역 화면에 진입했을 때, When 화면이 로드되면, Then 현재 세션의 주문 목록이 시간 순으로 표시된다.
- AC2: Given 주문 목록이 표시될 때, When 각 주문을 확인하면, Then 주문 번호, 시각, 메뉴 및 수량, 금액, 상태(대기중/준비중/완료)가 표시된다.
- AC3: Given 현재 세션에 주문이 없을 때, When 주문 내역을 조회하면, Then 주문 내역이 없다는 안내 메시지가 표시된다.
- AC4: Given 이전 세션의 주문이 있을 때, When 주문 내역을 조회하면, Then 이전 세션 주문은 표시되지 않는다.

---

## Epic 6: 매장 인증 (FR-A01)

### US-A01: 관리자 로그인
**As a** 점주(Owner) 또는 매니저(Manager),
**I want to** 매장 식별자, 사용자명, 비밀번호로 로그인하고 싶다,
**So that** 매장 관리 시스템에 접근할 수 있다.

**Acceptance Criteria:**
- AC1: Given 로그인 화면에서, When 올바른 매장 식별자, 사용자명, 비밀번호를 입력하고 로그인하면, Then JWT 토큰이 발급되고 대시보드로 이동한다.
- AC2: Given 잘못된 인증 정보를 입력했을 때, When 로그인을 시도하면, Then 인증 실패 에러 메시지가 표시된다.
- AC3: Given 로그인 시도가 제한 횟수를 초과했을 때, When 로그인을 시도하면, Then 계정 잠금 안내 메시지가 표시된다.
- AC4: Given 로그인 성공 후, When 16시간이 경과하면, Then 자동으로 로그아웃되고 로그인 화면으로 이동한다.
- AC5: Given 로그인 상태에서, When 브라우저를 새로고침하면, Then 세션이 유지되어 재로그인이 필요 없다.

---

## Epic 7: 실시간 주문 모니터링 (FR-A02)

### US-A02: 실시간 주문 대시보드 조회
**As a** 점주(Owner) 또는 매니저(Manager),
**I want to** 테이블별 주문 현황을 그리드 형태의 대시보드로 실시간 확인하고 싶다,
**So that** 매장 전체 주문 상황을 한눈에 파악할 수 있다.

**Acceptance Criteria:**
- AC1: Given 대시보드에 진입했을 때, When 화면이 로드되면, Then 테이블별 카드가 그리드 형태로 표시되고 각 카드에 총 주문액과 최신 주문 미리보기가 표시된다.
- AC2: Given 대시보드가 표시된 상태에서, When 새로운 주문이 들어오면, Then SSE를 통해 2초 이내에 해당 테이블 카드가 업데이트되고 시각적으로 강조된다.
- AC3: Given SSE 연결이 끊어졌을 때, When 연결 오류가 발생하면, Then 연결 상태 표시와 자동 재연결이 수행된다.

### US-A03: 주문 상세 보기
**As a** 점주(Owner) 또는 매니저(Manager),
**I want to** 테이블 카드를 클릭하여 해당 테이블의 전체 주문 목록을 상세히 보고 싶다,
**So that** 각 주문의 메뉴, 수량, 금액을 정확히 확인할 수 있다.

**Acceptance Criteria:**
- AC1: Given 대시보드에서, When 테이블 카드를 클릭하면, Then 해당 테이블의 전체 주문 목록이 상세 보기로 표시된다.
- AC2: Given 상세 보기에서, When 각 주문을 확인하면, Then 주문 번호, 시각, 전체 메뉴 목록, 수량, 금액이 표시된다.

### US-A04: 주문 상태 변경
**As a** 점주(Owner) 또는 매니저(Manager),
**I want to** 주문 상태를 대기중에서 준비중, 준비중에서 완료로 변경하고 싶다,
**So that** 주문 처리 진행 상황을 관리하고 고객에게 알릴 수 있다.

**Acceptance Criteria:**
- AC1: Given 대기중 상태의 주문에서, When 상태 변경 버튼을 클릭하면, Then 상태가 준비중으로 변경된다.
- AC2: Given 준비중 상태의 주문에서, When 상태 변경 버튼을 클릭하면, Then 상태가 완료로 변경된다.
- AC3: Given 상태 변경이 성공했을 때, When 변경이 완료되면, Then 대시보드에 즉시 반영되고 고객 화면에도 업데이트된다.
- AC4: Given 상태 변경이 실패했을 때, When 에러가 발생하면, Then 에러 메시지가 표시되고 이전 상태가 유지된다.

### US-A05: 테이블별 필터링
**As a** 점주(Owner) 또는 매니저(Manager),
**I want to** 특정 테이블의 주문만 필터링하여 보고 싶다,
**So that** 특정 테이블의 주문 상황에 집중할 수 있다.

**Acceptance Criteria:**
- AC1: Given 대시보드에서, When 테이블 필터를 선택하면, Then 선택한 테이블의 카드만 표시된다.
- AC2: Given 필터가 적용된 상태에서, When 필터를 해제하면, Then 전체 테이블 카드가 다시 표시된다.

---

## Epic 8: 테이블 관리 (FR-A03)

### US-A06: 테이블 태블릿 초기 설정 (점주만)
**As a** 점주(Owner),
**I want to** 테이블 번호와 비밀번호를 설정하여 태블릿을 테이블에 매핑하고 싶다,
**So that** 해당 테이블의 고객이 태블릿으로 주문할 수 있다.

**Acceptance Criteria:**
- AC1: Given 테이블 관리 화면에서, When 테이블 번호와 비밀번호를 입력하고 설정을 완료하면, Then 16시간 세션이 생성되고 태블릿 자동 로그인이 활성화된다.
- AC2: Given 이미 설정된 테이블에 대해, When 재설정을 시도하면, Then 기존 설정을 덮어쓸지 확인 팝업이 표시된다.
- AC3: Given 필수 입력값이 누락된 상태에서, When 설정 완료를 누르면, Then 에러 메시지가 표시된다.

### US-A07: 주문 삭제 (직권 수정)
**As a** 점주(Owner) 또는 매니저(Manager),
**I want to** 잘못된 주문을 삭제하고 싶다,
**So that** 테이블의 주문 내역과 총 금액이 정확하게 유지된다.

**Acceptance Criteria:**
- AC1: Given 테이블 상세 보기에서, When 주문 삭제 버튼을 클릭하면, Then 삭제 확인 팝업이 표시된다.
- AC2: Given 삭제 확인 팝업에서, When 확인을 클릭하면, Then 주문이 즉시 삭제되고 테이블 총 주문액이 재계산된다.
- AC3: Given 삭제 확인 팝업에서, When 취소를 클릭하면, Then 팝업이 닫히고 주문이 유지된다.
- AC4: Given 주문 삭제가 실패했을 때, When 에러가 발생하면, Then 에러 메시지가 표시되고 주문이 유지된다.

### US-A08: 테이블 이용 완료 (세션 종료)
**As a** 점주(Owner) 또는 매니저(Manager),
**I want to** 고객이 떠난 테이블의 이용 완료 처리를 하고 싶다,
**So that** 해당 세션의 주문이 과거 이력으로 이동하고 새 고객을 위해 테이블이 리셋된다.

**Acceptance Criteria:**
- AC1: Given 활성 세션이 있는 테이블에서, When 이용 완료 버튼을 클릭하면, Then 확인 팝업이 표시된다.
- AC2: Given 확인 팝업에서, When 확인을 클릭하면, Then 현재 세션의 주문 내역이 과거 이력으로 이동하고 테이블의 현재 주문 목록과 총 주문액이 0으로 리셋된다.
- AC3: Given 이용 완료 처리 후, When 새 고객이 주문하면, Then 새로운 세션이 시작되고 이전 주문 내역은 보이지 않는다.
- AC4: Given 이용 완료 처리가 실패했을 때, When 에러가 발생하면, Then 에러 메시지가 표시되고 세션이 유지된다.

### US-A09: 과거 주문 내역 조회
**As a** 점주(Owner) 또는 매니저(Manager),
**I want to** 테이블별 과거 주문 내역을 조회하고 싶다,
**So that** 이전 고객의 주문 이력을 확인할 수 있다.

**Acceptance Criteria:**
- AC1: Given 테이블 관리 화면에서, When 과거 내역 버튼을 클릭하면, Then 해당 테이블의 과거 주문 목록이 시간 역순으로 표시된다.
- AC2: Given 과거 내역 화면에서, When 각 주문을 확인하면, Then 주문 번호, 시각, 메뉴 목록, 총 금액, 이용 완료 시각이 표시된다.
- AC3: Given 과거 내역 화면에서, When 날짜 필터를 적용하면, Then 선택한 날짜 범위의 주문만 표시된다.
- AC4: Given 과거 내역 화면에서, When 닫기 버튼을 클릭하면, Then 대시보드로 복귀한다.

---

## Epic 9: 메뉴 관리 (FR-A04) - 점주만

### US-A10: 메뉴 등록
**As a** 점주(Owner),
**I want to** 새로운 메뉴를 등록하고 싶다,
**So that** 고객이 새 메뉴를 주문할 수 있다.

**Acceptance Criteria:**
- AC1: Given 메뉴 관리 화면에서, When 메뉴 등록 버튼을 클릭하면, Then 메뉴 등록 폼이 표시된다.
- AC2: Given 메뉴 등록 폼에서, When 메뉴명(다국어), 가격, 설명(다국어), 카테고리를 입력하고 저장하면, Then 메뉴가 등록되고 목록에 표시된다.
- AC3: Given 메뉴 등록 시, When 메뉴명을 입력하면, Then 외부 이미지 검색 API를 통해 자동으로 이미지가 설정된다.
- AC4: Given 필수 필드가 누락된 상태에서, When 저장을 시도하면, Then 누락된 필드에 대한 에러 메시지가 표시된다.
- AC5: Given 가격이 유효 범위를 벗어났을 때, When 저장을 시도하면, Then 가격 범위 에러 메시지가 표시된다.

### US-A11: 메뉴 수정
**As a** 점주(Owner),
**I want to** 기존 메뉴의 정보를 수정하고 싶다,
**So that** 가격 변경이나 설명 업데이트를 반영할 수 있다.

**Acceptance Criteria:**
- AC1: Given 메뉴 목록에서, When 메뉴 수정 버튼을 클릭하면, Then 기존 정보가 채워진 수정 폼이 표시된다.
- AC2: Given 수정 폼에서, When 정보를 변경하고 저장하면, Then 메뉴 정보가 업데이트되고 고객 화면에도 반영된다.
- AC3: Given 수정 중 유효성 검증에 실패했을 때, When 저장을 시도하면, Then 에러 메시지가 표시되고 수정 내용이 유지된다.

### US-A12: 메뉴 삭제
**As a** 점주(Owner),
**I want to** 더 이상 판매하지 않는 메뉴를 삭제하고 싶다,
**So that** 고객에게 불필요한 메뉴가 표시되지 않는다.

**Acceptance Criteria:**
- AC1: Given 메뉴 목록에서, When 메뉴 삭제 버튼을 클릭하면, Then 삭제 확인 팝업이 표시된다.
- AC2: Given 삭제 확인 팝업에서, When 확인을 클릭하면, Then 메뉴가 삭제되고 목록에서 제거된다.
- AC3: Given 삭제 실패 시, When 에러가 발생하면, Then 에러 메시지가 표시되고 메뉴가 유지된다.

### US-A13: 메뉴 노출 순서 조정
**As a** 점주(Owner),
**I want to** 드래그 앤 드롭으로 메뉴의 노출 순서를 조정하고 싶다,
**So that** 인기 메뉴나 추천 메뉴를 상단에 배치할 수 있다.

**Acceptance Criteria:**
- AC1: Given 메뉴 관리 화면에서, When 메뉴 항목을 드래그하여 다른 위치에 드롭하면, Then 메뉴 순서가 변경되고 저장된다.
- AC2: Given 순서 변경 후, When 고객이 메뉴를 조회하면, Then 변경된 순서대로 메뉴가 표시된다.
- AC3: Given 순서 변경 저장이 실패했을 때, When 에러가 발생하면, Then 에러 메시지가 표시되고 이전 순서가 유지된다.

---

## Epic 10: 매니저 계정 관리 (FR-A05) - 점주만

### US-A14: 매니저 계정 생성
**As a** 점주(Owner),
**I want to** 매니저 계정을 생성하고 싶다,
**So that** 매니저가 주문 모니터링과 테이블 관리를 수행할 수 있다.

**Acceptance Criteria:**
- AC1: Given 계정 관리 화면에서, When 매니저 추가 버튼을 클릭하고 사용자명, 비밀번호를 입력하면, Then 매니저 계정이 생성된다.
- AC2: Given 이미 존재하는 사용자명으로 생성을 시도할 때, When 저장을 클릭하면, Then 중복 사용자명 에러 메시지가 표시된다.
- AC3: Given 필수 필드가 누락된 상태에서, When 저장을 시도하면, Then 에러 메시지가 표시된다.

### US-A15: 매니저 계정 관리 (수정/삭제)
**As a** 점주(Owner),
**I want to** 매니저 계정을 수정하거나 삭제하고 싶다,
**So that** 매니저 인력 변동에 대응할 수 있다.

**Acceptance Criteria:**
- AC1: Given 계정 관리 화면에서, When 매니저 목록을 조회하면, Then 모든 매니저 계정이 표시된다.
- AC2: Given 매니저 계정에서, When 수정 버튼을 클릭하고 정보를 변경하면, Then 계정 정보가 업데이트된다.
- AC3: Given 매니저 계정에서, When 삭제 버튼을 클릭하고 확인하면, Then 계정이 삭제되고 해당 매니저는 더 이상 로그인할 수 없다.

---

## Cross-Cutting Stories

### US-X01: 다국어 UI 전환
**As a** 고객(Customer),
**I want to** 인터페이스 언어를 한국어와 영어 사이에서 전환하고 싶다,
**So that** 내가 편한 언어로 서비스를 이용할 수 있다.

**Acceptance Criteria:**
- AC1: Given 어떤 화면에서든, When 언어 전환 버튼을 터치하면, Then 전체 UI 텍스트가 선택한 언어로 변경된다.
- AC2: Given 언어를 변경한 후, When 다른 화면으로 이동하면, Then 선택한 언어 설정이 유지된다.

### US-X02: 역할 기반 접근 제어
**As a** 시스템,
**I want to** 사용자 역할에 따라 기능 접근을 제한하고 싶다,
**So that** 점주만 메뉴 관리와 매니저 계정 관리에 접근할 수 있고, 매니저는 주문 관리와 테이블 관리만 수행할 수 있다.

**Acceptance Criteria:**
- AC1: Given 매니저로 로그인했을 때, When 메뉴 관리 또는 계정 관리에 접근하려 하면, Then 접근 권한 없음 메시지가 표시된다.
- AC2: Given 점주로 로그인했을 때, When 모든 관리 기능에 접근하면, Then 정상적으로 접근이 허용된다.
- AC3: Given 인증되지 않은 사용자가, When API에 직접 접근하려 하면, Then 401 Unauthorized 응답이 반환된다.

### US-X03: 보안 인증 및 세션 관리
**As a** 시스템,
**I want to** JWT 토큰 기반 인증과 안전한 세션 관리를 제공하고 싶다,
**So that** 인증된 사용자만 시스템에 접근하고 세션이 안전하게 관리된다.

**Acceptance Criteria:**
- AC1: Given 로그인 성공 시, When JWT 토큰이 발급되면, Then 토큰에 사용자 역할, 매장 ID, 만료 시간이 포함된다.
- AC2: Given API 요청 시, When 유효하지 않은 토큰이 전송되면, Then 401 Unauthorized 응답이 반환된다.
- AC3: Given 비밀번호 저장 시, When 비밀번호가 저장되면, Then bcrypt로 해싱되어 저장된다.
- AC4: Given 로그인 시도가 연속 실패했을 때, When 제한 횟수를 초과하면, Then 계정이 일시적으로 잠긴다.

---

## Story-Persona 매핑 요약

| Story ID | 고객 | 점주 | 매니저 | 비고 |
|---|:---:|:---:|:---:|---|
| US-C01 | - | ● | - | 초기 설정 |
| US-C02 | ● | - | - | 자동 로그인 |
| US-C03~C05 | ● | - | - | 메뉴 조회 |
| US-C06~C09 | ● | - | - | 장바구니 |
| US-C10 | ● | - | - | 주문 생성 |
| US-C11 | ● | - | - | 주문 내역 |
| US-A01 | - | ● | ● | 매장 인증 |
| US-A02~A05 | - | ● | ● | 주문 모니터링 |
| US-A06 | - | ● | - | 테이블 초기 설정 |
| US-A07~A09 | - | ● | ● | 테이블 관리 |
| US-A10~A13 | - | ● | - | 메뉴 관리 |
| US-A14~A15 | - | ● | - | 매니저 계정 관리 |
| US-X01 | ● | - | - | 다국어 |
| US-X02~X03 | - | ● | ● | 보안/권한 |

---

## INVEST 기준 검증

| 기준 | 충족 여부 | 설명 |
|---|:---:|---|
| **Independent** | ✅ | 각 스토리가 독립적으로 구현 가능 |
| **Negotiable** | ✅ | AC가 구체적이나 구현 방식은 유연 |
| **Valuable** | ✅ | 각 스토리가 사용자에게 명확한 가치 제공 |
| **Estimable** | ✅ | Feature 수준으로 추정 가능한 크기 |
| **Small** | ✅ | 중분류 수준으로 적절한 크기 |
| **Testable** | ✅ | Given-When-Then AC로 테스트 가능 |

## 요구사항 커버리지

| 요구사항 ID | 관련 Story | 커버리지 |
|---|---|:---:|
| FR-C01 | US-C01, US-C02 | ✅ |
| FR-C02 | US-C03, US-C04, US-C05 | ✅ |
| FR-C03 | US-C06, US-C07, US-C08, US-C09 | ✅ |
| FR-C04 | US-C10 | ✅ |
| FR-C05 | US-C11 | ✅ |
| FR-A01 | US-A01 | ✅ |
| FR-A02 | US-A02, US-A03, US-A04, US-A05 | ✅ |
| FR-A03 | US-A06, US-A07, US-A08, US-A09 | ✅ |
| FR-A04 | US-A10, US-A11, US-A12, US-A13 | ✅ |
| FR-A05 | US-A14, US-A15 | ✅ |
| 다국어 | US-X01, US-C05 | ✅ |
| 보안/권한 | US-X02, US-X03 | ✅ |

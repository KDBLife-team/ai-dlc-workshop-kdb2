# Unit 5 - Frontend Components: 테이블 관리

---

## 1. TableSetupPage (고객/점주 - 태블릿 초기 설정)

### 용도
태블릿에서 매장코드, 테이블번호, 비밀번호를 입력하여 초기 설정을 완료하는 페이지.

### 경로
`/table/setup`

### 컴포넌트 구조
```
TableSetupPage
├── TableSetupForm
│   ├── Input: storeCode (매장 식별자)
│   ├── Input: tableNumber (테이블 번호)
│   ├── Input: tablePassword (비밀번호, password type)
│   ├── Button: 설정 완료
│   └── ErrorMessage (에러 표시)
└── LoadingSpinner (설정 처리 중)
```

### Props & State
| State | Type | Description |
|---|---|---|
| storeCode | string | 매장 식별자 입력값 |
| tableNumber | string | 테이블 번호 입력값 |
| tablePassword | string | 비밀번호 입력값 |
| isLoading | boolean | 설정 처리 중 여부 |
| error | string \| null | 에러 메시지 |

### User Interaction Flow
1. 태블릿 브라우저 오픈 → localStorage에 토큰 없으면 설정 페이지 표시
2. 매장코드, 테이블번호, 비밀번호 입력
3. "설정 완료" 버튼 클릭
4. 서버에 POST /api/v1/auth/table/login 요청
5. 성공 → 토큰 + 인증 정보 localStorage 저장 → 메뉴 페이지로 리다이렉트
6. 실패 → 에러 메시지 표시

### Form Validation
| Field | Client-side Rule |
|---|---|
| storeCode | 필수, 비어있지 않음 |
| tableNumber | 필수, 숫자, 1~50 |
| tablePassword | 필수, 최소 4자 |

### API Integration
| Action | Endpoint | Method |
|---|---|---|
| 테이블 로그인 | /api/v1/auth/table/login | POST |

### data-testid
| Element | data-testid |
|---|---|
| 매장코드 입력 | table-setup-store-code-input |
| 테이블번호 입력 | table-setup-table-number-input |
| 비밀번호 입력 | table-setup-password-input |
| 설정 완료 버튼 | table-setup-submit-button |
| 에러 메시지 | table-setup-error-message |

---

## 2. TableManagementSection (관리자 - 대시보드 내 테이블 관리)

### 용도
관리자 대시보드에서 테이블 목록 조회, 이용 완료, 리셋 기능을 제공하는 섹션.
(별도 페이지가 아닌 대시보드 내 기능으로 구현)

### 컴포넌트 구조
```
TableManagementSection
├── TableGrid
│   └── TableCard (반복)
│       ├── 테이블 번호 + 표시 이름
│       ├── 상태 배지 (AVAILABLE/OCCUPIED/INACTIVE)
│       ├── 세션 정보 (활성 세션 시: 시작 시각, 주문 수)
│       ├── Button: 이용 완료 (OCCUPIED일 때만)
│       └── Button: 리셋 (점주만, OCCUPIED/AVAILABLE일 때)
├── TableSetupModal (점주만)
│   ├── Input: tableNumber
│   ├── Input: displayName (선택)
│   ├── Input: tablePassword
│   └── Button: 설정 완료
└── ConfirmDialog (이용 완료/리셋 확인)
```

### Props & State
| State | Type | Description |
|---|---|---|
| tables | TableDto[] | 테이블 목록 |
| selectedTable | TableDto \| null | 선택된 테이블 |
| isSetupModalOpen | boolean | 설정 모달 표시 여부 |
| isConfirmOpen | boolean | 확인 팝업 표시 여부 |
| confirmAction | 'complete' \| 'reset' | 확인 팝업 액션 종류 |
| isLoading | boolean | 로딩 상태 |

### User Interaction Flow

**이용 완료:**
1. OCCUPIED 상태 테이블 카드에서 "이용 완료" 클릭
2. 확인 팝업 표시 ("이용 완료 처리하시겠습니까?")
3. 확인 → POST /api/v1/stores/{storeId}/tables/{tableId}/complete
4. 성공 → 테이블 상태 AVAILABLE로 업데이트
5. 실패 → 에러 메시지 표시

**테이블 리셋 (점주만):**
1. 테이블 카드에서 "리셋" 클릭
2. 확인 팝업 표시 ("테이블을 리셋하시겠습니까? 태블릿 재설정이 필요합니다.")
3. 확인 → POST /api/v1/stores/{storeId}/tables/{tableId}/reset
4. 성공 → 테이블 상태 INACTIVE로 업데이트
5. 실패 → 에러 메시지 표시

**테이블 설정 (점주만):**
1. "테이블 추가" 버튼 클릭 → 설정 모달 표시
2. 테이블 번호, 표시 이름(선택), 비밀번호 입력
3. "설정 완료" 클릭 → POST /api/v1/stores/{storeId}/tables
4. 성공 → 목록 갱신
5. 실패 → 에러 메시지 표시

### API Integration
| Action | Endpoint | Method |
|---|---|---|
| 테이블 목록 조회 | /api/v1/stores/{storeId}/tables | GET |
| 테이블 설정 | /api/v1/stores/{storeId}/tables | POST |
| 이용 완료 | /api/v1/stores/{storeId}/tables/{tableId}/complete | POST |
| 테이블 리셋 | /api/v1/stores/{storeId}/tables/{tableId}/reset | POST |

### data-testid
| Element | data-testid |
|---|---|
| 테이블 그리드 | table-management-grid |
| 테이블 카드 | table-card-{tableId} |
| 이용 완료 버튼 | table-complete-button-{tableId} |
| 리셋 버튼 | table-reset-button-{tableId} |
| 테이블 추가 버튼 | table-add-button |
| 설정 모달 | table-setup-modal |

---

## 3. OrderHistoryAdminPage (관리자 - 과거 주문 내역)

### 용도
관리자가 테이블별 과거 주문 내역을 날짜/테이블/상태 필터로 조회하는 페이지.

### 경로
`/admin/order-history`

### 컴포넌트 구조
```
OrderHistoryAdminPage
├── OrderHistoryFilter
│   ├── DateRangePicker (시작일 ~ 종료일)
│   ├── Select: tableNumber (전체/특정 테이블)
│   ├── Select: orderStatus (전체/대기중/준비중/완료)
│   └── Button: 조회
├── SessionGroupList
│   └── SessionGroup (반복)
│       ├── 세션 정보 (시작/종료 시각, 테이블 번호)
│       ├── OrderCard (반복) - 주문 목록
│       └── 세션 총 금액
├── Pagination
└── EmptyState (결과 없음)
```

### Props & State
| State | Type | Description |
|---|---|---|
| filters | HistoryFilter | 필터 조건 (from, to, tableNumber, orderStatus) |
| sessions | SessionHistoryDto[] | 세션별 주문 이력 |
| currentPage | number | 현재 페이지 |
| totalPages | number | 전체 페이지 수 |
| isLoading | boolean | 로딩 상태 |

### User Interaction Flow
1. 페이지 진입 → 기본 필터 (오늘 날짜, 전체 테이블, 전체 상태)
2. 필터 조건 변경 → "조회" 클릭
3. GET /api/v1/stores/{storeId}/tables/{tableId}/history?from=&to=&status=
4. 세션별 그룹핑된 주문 목록 표시
5. 페이지네이션으로 이전/다음 페이지 이동
6. "닫기" 버튼 → 대시보드로 복귀

### API Integration
| Action | Endpoint | Method |
|---|---|---|
| 과거 내역 조회 | /api/v1/stores/{storeId}/order-history | GET |

### data-testid
| Element | data-testid |
|---|---|
| 날짜 시작 | history-filter-date-from |
| 날짜 종료 | history-filter-date-to |
| 테이블 필터 | history-filter-table |
| 상태 필터 | history-filter-status |
| 조회 버튼 | history-filter-search-button |
| 세션 그룹 | history-session-{sessionId} |
| 닫기 버튼 | history-close-button |
| 페이지네이션 | history-pagination |

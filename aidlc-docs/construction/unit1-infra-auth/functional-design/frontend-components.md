# Unit 1 - Frontend Components Design

## 1. AdminLoginPage

### 1.1 Component Structure
```
AdminLoginPage
+-- LoginForm
    +-- StoreCodeInput
    +-- UsernameInput
    +-- PasswordInput
    +-- LoginButton
    +-- ErrorMessage
    +-- LockoutMessage
```

### 1.2 State
| State | Type | Default | Description |
|---|---|---|---|
| storeCode | string | "" | 매장 식별 코드 |
| username | string | "" | 사용자명 |
| password | string | "" | 비밀번호 |
| isLoading | boolean | false | 로그인 요청 중 |
| error | object/null | null | 에러 정보 {code, message} |
| remainingAttempts | number/null | null | 남은 시도 횟수 |
| lockoutMinutes | number/null | null | 잠금 남은 시간(분) |

### 1.3 User Interactions
| Action | Handler | API Call | Result |
|---|---|---|---|
| 폼 입력 | onChange | - | state 업데이트 |
| 로그인 클릭 | onSubmit | POST /api/v1/auth/admin/login | 성공: 대시보드 이동, 실패: 에러 표시 |
| Enter 키 | onSubmit | POST /api/v1/auth/admin/login | 동일 |

### 1.4 Form Validation (클라이언트)
| Field | Rule | Error Message |
|---|---|---|
| storeCode | 필수, 1자 이상 | 매장 코드를 입력해 주세요 |
| username | 필수, 4자 이상 | 사용자명을 입력해 주세요 (4자 이상) |
| password | 필수, 8자 이상 | 비밀번호를 입력해 주세요 (8자 이상) |

### 1.5 Error Display
| Error Code | Display |
|---|---|
| INVALID_CREDENTIALS | "아이디 또는 비밀번호가 올바르지 않습니다. (남은 시도: N회)" |
| ACCOUNT_LOCKED | "계정이 잠겼습니다. N분 후 다시 시도해 주세요." |
| STORE_NOT_FOUND | "존재하지 않는 매장 코드입니다." |
| ACCOUNT_DISABLED | "비활성화된 계정입니다. 점주에게 문의하세요." |
| Network Error | "서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요." |

---

## 2. ManagerAccountPage

### 2.1 Component Structure
```
ManagerAccountPage
+-- ManagerList
|   +-- ManagerCard (반복)
|       +-- ManagerInfo (username, role, createdAt)
|       +-- EditButton
|       +-- DeleteButton
+-- AddManagerButton
+-- ManagerFormModal
|   +-- UsernameInput
|   +-- PasswordInput
|   +-- PasswordConfirmInput
|   +-- SaveButton
|   +-- CancelButton
+-- ConfirmDialog (삭제 확인)
```

### 2.2 State
| State | Type | Default | Description |
|---|---|---|---|
| managers | array | [] | 매니저 목록 |
| isLoading | boolean | false | 데이터 로딩 중 |
| isModalOpen | boolean | false | 폼 모달 열림 상태 |
| editingManager | object/null | null | 수정 중인 매니저 (null이면 신규) |
| formData | object | {username, password, passwordConfirm} | 폼 입력 데이터 |
| formErrors | object | {} | 폼 검증 에러 |
| deleteTarget | object/null | null | 삭제 대상 매니저 |
| error | object/null | null | API 에러 |

### 2.3 User Interactions
| Action | Handler | API Call | Result |
|---|---|---|---|
| 페이지 진입 | useEffect | GET /api/v1/stores/{id}/managers | 매니저 목록 로드 |
| 추가 클릭 | openModal(null) | - | 빈 폼 모달 열기 |
| 수정 클릭 | openModal(manager) | - | 기존 정보 채운 폼 모달 열기 |
| 저장 클릭 | onSave | POST 또는 PUT | 성공: 목록 갱신, 모달 닫기 |
| 삭제 클릭 | onDeleteClick | - | 확인 다이얼로그 표시 |
| 삭제 확인 | onDeleteConfirm | DELETE /api/v1/stores/{id}/managers/{id} | 성공: 목록에서 제거 |

### 2.4 Form Validation (클라이언트)
| Field | Rule | Error Message |
|---|---|---|
| username | 필수, 영문+숫자, 4~50자 | 사용자명은 영문+숫자 4~50자로 입력해 주세요 |
| password | 필수(신규), 8자 이상, 영문+숫자+특수문자 | 비밀번호는 8자 이상, 영문+숫자+특수문자를 포함해야 합니다 |
| passwordConfirm | password와 일치 | 비밀번호가 일치하지 않습니다 |

---

## 3. AuthContext (인증 상태 관리)

### 3.1 Context State
| State | Type | Description |
|---|---|---|
| user | object/null | 현재 로그인 사용자 {userId, username, role, storeId, storeName} |
| accessToken | string/null | JWT Access Token |
| isAuthenticated | boolean | 인증 여부 |
| isLoading | boolean | 인증 상태 확인 중 |

### 3.2 Context Actions
| Action | Description |
|---|---|
| login(storeCode, username, password) | 로그인 → 토큰 저장 → user 설정 |
| logout() | 로그아웃 API 호출 → 토큰 삭제 → user null |
| refreshToken() | Access Token 갱신 |
| checkAuth() | 앱 시작 시 localStorage에서 토큰 복원 및 검증 |

### 3.3 Token Storage
- **accessToken**: 메모리 (Context state)
- **refreshToken**: localStorage
- **앱 시작 시**: localStorage에서 refreshToken 확인 → 유효하면 accessToken 갱신 → user 설정

### 3.4 API Interceptor
- 모든 API 요청에 Authorization: Bearer {accessToken} 헤더 추가
- 401 응답 시 자동으로 refreshToken() 호출 → 재시도
- refreshToken 갱신도 실패 시 → logout() 호출 → 로그인 화면 이동

---

## 4. Header/Navigation

### 4.1 Component Structure
```
Header
+-- Logo/StoreName
+-- Navigation
|   +-- NavItem (대시보드) - OWNER, MANAGER
|   +-- NavItem (메뉴 관리) - OWNER only
|   +-- NavItem (매니저 관리) - OWNER only
+-- UserInfo
    +-- Username + Role 표시
    +-- LogoutButton
```

### 4.2 Props
| Prop | Type | Description |
|---|---|---|
| user | object | AuthContext의 user 객체 |

### 4.3 Role-Based Navigation
| Nav Item | OWNER | MANAGER |
|---|:---:|:---:|
| 대시보드 | ● | ● |
| 메뉴 관리 | ● | - |
| 매니저 관리 | ● | - |

### 4.4 Behavior
- MANAGER 역할일 때 메뉴 관리, 매니저 관리 네비게이션 항목 숨김
- 로그아웃 클릭 시 AuthContext.logout() 호출
- 매장명은 AuthContext.user.storeName에서 표시

---

## 5. Shared Components

### 5.1 ConfirmDialog
| Prop | Type | Description |
|---|---|---|
| isOpen | boolean | 다이얼로그 표시 여부 |
| title | string | 제목 |
| message | string | 확인 메시지 |
| onConfirm | function | 확인 콜백 |
| onCancel | function | 취소 콜백 |
| confirmText | string | 확인 버튼 텍스트 (기본: "확인") |
| cancelText | string | 취소 버튼 텍스트 (기본: "취소") |

### 5.2 ErrorMessage
| Prop | Type | Description |
|---|---|---|
| error | object/null | {code, message} |
| onDismiss | function | 닫기 콜백 |

### 5.3 LoadingSpinner
| Prop | Type | Description |
|---|---|---|
| size | string | "small" / "medium" / "large" |
| message | string | 로딩 메시지 (선택) |

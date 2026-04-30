# 테이블오더 서비스 - Component Methods

> **Note**: 상세 비즈니스 로직은 Functional Design (CONSTRUCTION phase)에서 정의됩니다.
> 여기서는 메서드 시그니처와 고수준 목적만 정의합니다.

---

## 1. auth-module

### AuthController
| Method | HTTP | Endpoint | Purpose |
|---|---|---|---|
| `adminLogin()` | POST | `/api/v1/auth/admin/login` | 관리자 로그인 |
| `adminLogout()` | POST | `/api/v1/auth/admin/logout` | 관리자 로그아웃 |
| `tableLogin()` | POST | `/api/v1/auth/table/login` | 테이블 태블릿 인증 |
| `refreshToken()` | POST | `/api/v1/auth/refresh` | JWT 토큰 갱신 |

### AuthService
| Method | Input | Output | Purpose |
|---|---|---|---|
| `authenticateAdmin()` | LoginRequest | TokenResponse | 관리자 인증 및 토큰 발급 |
| `authenticateTable()` | TableLoginRequest | TokenResponse | 테이블 인증 및 토큰 발급 |
| `validateToken()` | String token | UserDetails | 토큰 검증 |
| `refreshToken()` | String refreshToken | TokenResponse | 토큰 갱신 |
| `checkLoginAttempts()` | String username | boolean | 로그인 시도 제한 확인 |

---

## 2. store-module

### StoreController
| Method | HTTP | Endpoint | Purpose |
|---|---|---|---|
| `getStore()` | GET | `/api/v1/stores/{storeId}` | 매장 정보 조회 |

### StoreService
| Method | Input | Output | Purpose |
|---|---|---|---|
| `getStoreById()` | Long storeId | StoreDTO | 매장 정보 조회 |
| `validateStoreExists()` | Long storeId | boolean | 매장 존재 여부 확인 |

---

## 3. menu-module

### MenuController
| Method | HTTP | Endpoint | Purpose |
|---|---|---|---|
| `getMenusByCategory()` | GET | `/api/v1/stores/{storeId}/menus` | 카테고리별 메뉴 조회 |
| `getMenuDetail()` | GET | `/api/v1/stores/{storeId}/menus/{menuId}` | 메뉴 상세 조회 |
| `createMenu()` | POST | `/api/v1/stores/{storeId}/menus` | 메뉴 등록 (Owner) |
| `updateMenu()` | PUT | `/api/v1/stores/{storeId}/menus/{menuId}` | 메뉴 수정 (Owner) |
| `deleteMenu()` | DELETE | `/api/v1/stores/{storeId}/menus/{menuId}` | 메뉴 삭제 (Owner) |
| `updateMenuOrder()` | PUT | `/api/v1/stores/{storeId}/menus/order` | 메뉴 순서 변경 (Owner) |
| `getCategories()` | GET | `/api/v1/stores/{storeId}/categories` | 카테고리 목록 조회 |

### MenuService
| Method | Input | Output | Purpose |
|---|---|---|---|
| `getMenusByStoreAndCategory()` | Long storeId, Long categoryId, String lang | List MenuDTO | 카테고리별 메뉴 조회 |
| `getMenuDetail()` | Long menuId, String lang | MenuDTO | 메뉴 상세 조회 |
| `createMenu()` | MenuCreateRequest | MenuDTO | 메뉴 등록 |
| `updateMenu()` | Long menuId, MenuUpdateRequest | MenuDTO | 메뉴 수정 |
| `deleteMenu()` | Long menuId | void | 메뉴 삭제 |
| `updateMenuOrder()` | List MenuOrderRequest | void | 메뉴 순서 변경 |
| `searchMenuImage()` | String menuName | String imageUrl | 외부 API로 이미지 자동 검색 |

---

## 4. order-module

### OrderController
| Method | HTTP | Endpoint | Purpose |
|---|---|---|---|
| `createOrder()` | POST | `/api/v1/stores/{storeId}/orders` | 주문 생성 (Customer) |
| `getOrdersBySession()` | GET | `/api/v1/stores/{storeId}/tables/{tableId}/orders` | 현재 세션 주문 조회 |
| `getOrdersByStore()` | GET | `/api/v1/stores/{storeId}/orders` | 매장 전체 주문 조회 (Admin) |
| `updateOrderStatus()` | PUT | `/api/v1/stores/{storeId}/orders/{orderId}/status` | 주문 상태 변경 (Admin) |
| `deleteOrder()` | DELETE | `/api/v1/stores/{storeId}/orders/{orderId}` | 주문 삭제 (Admin) |
| `getOrderHistory()` | GET | `/api/v1/stores/{storeId}/tables/{tableId}/history` | 과거 주문 이력 조회 (Admin) |

### OrderService
| Method | Input | Output | Purpose |
|---|---|---|---|
| `createOrder()` | OrderCreateRequest | OrderDTO | 주문 생성 |
| `getOrdersByTableSession()` | Long tableId, String sessionId | List OrderDTO | 현재 세션 주문 조회 |
| `getActiveOrdersByStore()` | Long storeId | List OrderDTO | 매장 활성 주문 조회 |
| `updateOrderStatus()` | Long orderId, OrderStatus status | OrderDTO | 주문 상태 변경 |
| `deleteOrder()` | Long orderId | void | 주문 삭제 |
| `getOrderHistory()` | Long tableId, LocalDate from, LocalDate to | List OrderHistoryDTO | 과거 이력 조회 |
| `calculateTableTotal()` | Long tableId, String sessionId | BigDecimal | 테이블 총 주문액 계산 |

---

## 5. table-module

### TableController
| Method | HTTP | Endpoint | Purpose |
|---|---|---|---|
| `setupTable()` | POST | `/api/v1/stores/{storeId}/tables` | 테이블 초기 설정 (Owner) |
| `getTablesByStore()` | GET | `/api/v1/stores/{storeId}/tables` | 매장 테이블 목록 조회 |
| `getTableDetail()` | GET | `/api/v1/stores/{storeId}/tables/{tableId}` | 테이블 상세 조회 |
| `completeTableSession()` | POST | `/api/v1/stores/{storeId}/tables/{tableId}/complete` | 이용 완료 처리 (Admin) |
| `resetTable()` | POST | `/api/v1/stores/{storeId}/tables/{tableId}/reset` | 테이블 리셋 (Owner) |

### TableService
| Method | Input | Output | Purpose |
|---|---|---|---|
| `setupTable()` | TableSetupRequest | TableDTO | 테이블 초기 설정 |
| `getTablesByStore()` | Long storeId | List TableDTO | 매장 테이블 목록 |
| `getTableDetail()` | Long tableId | TableDTO | 테이블 상세 정보 |
| `startSession()` | Long tableId | String sessionId | 세션 시작 (첫 주문 시) |
| `completeSession()` | Long tableId | void | 이용 완료 (세션 종료) |
| `resetTable()` | Long tableId | void | 테이블 리셋 |

---

## 6. sse-module

### SseController
| Method | HTTP | Endpoint | Purpose |
|---|---|---|---|
| `subscribe()` | GET | `/api/v1/stores/{storeId}/sse/orders` | SSE 주문 이벤트 구독 (Admin) |

### SseService
| Method | Input | Output | Purpose |
|---|---|---|---|
| `subscribe()` | Long storeId | SseEmitter | SSE 연결 생성 |
| `publishOrderEvent()` | Long storeId, OrderEvent event | void | 주문 이벤트 발행 |
| `removeEmitter()` | SseEmitter emitter | void | 연결 해제 |

---

## 7. user-module

### UserController
| Method | HTTP | Endpoint | Purpose |
|---|---|---|---|
| `getManagers()` | GET | `/api/v1/stores/{storeId}/managers` | 매니저 목록 조회 (Owner) |
| `createManager()` | POST | `/api/v1/stores/{storeId}/managers` | 매니저 생성 (Owner) |
| `updateManager()` | PUT | `/api/v1/stores/{storeId}/managers/{managerId}` | 매니저 수정 (Owner) |
| `deleteManager()` | DELETE | `/api/v1/stores/{storeId}/managers/{managerId}` | 매니저 삭제 (Owner) |

### UserService
| Method | Input | Output | Purpose |
|---|---|---|---|
| `getManagersByStore()` | Long storeId | List UserDTO | 매니저 목록 조회 |
| `createManager()` | ManagerCreateRequest | UserDTO | 매니저 생성 |
| `updateManager()` | Long managerId, ManagerUpdateRequest | UserDTO | 매니저 수정 |
| `deleteManager()` | Long managerId | void | 매니저 삭제 |

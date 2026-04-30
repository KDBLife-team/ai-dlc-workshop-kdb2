# 테이블오더 서비스 - Component Dependencies

## 1. Backend Module Dependency Matrix

| Module | Depends On | Depended By |
|---|---|---|
| **common-module** | (none) | 모든 모듈 |
| **auth-module** | common, user-module | (Spring Security Filter) |
| **store-module** | common | menu, order, table, user |
| **menu-module** | common, i18n-module | order-module |
| **order-module** | common, menu, table, sse-module | (none) |
| **table-module** | common, order-module | order-module |
| **sse-module** | common | order, table |
| **user-module** | common | auth-module |
| **i18n-module** | common | menu-module |

### Circular Dependency Resolution
- order-module ↔ table-module: 이벤트 기반 또는 인터페이스 추상화로 해결
  - OrderService → TableService (세션 확인)
  - TableService → OrderService (이력 이동) → 이벤트 발행으로 분리

---

## 2. Data Flow Diagram

### Text Alternative

```
+-------------------+     +-------------------+     +-------------------+
|   Customer App    |     |    Admin App      |     |   SSE Stream      |
|   (React)         |     |    (React)        |     |   (EventSource)   |
+--------+----------+     +--------+----------+     +--------+----------+
         |                         |                          ^
         | REST API                | REST API                 | SSE
         v                         v                          |
+--------+-------------------------+----------+               |
|              Spring Boot API Server         +---------------+
|                                             |
|  +----------+  +----------+  +----------+  |
|  |   Auth   |  |   Menu   |  |  Order   |  |
|  |  Module  |  |  Module  |  |  Module  |  |
|  +----+-----+  +----+-----+  +----+-----+  |
|       |              |              |        |
|  +----+-----+  +----+-----+  +----+-----+  |
|  |   User   |  |   i18n   |  |  Table   |  |
|  |  Module  |  |  Module  |  |  Module  |  |
|  +----------+  +----------+  +----+-----+  |
|                                    |        |
|  +----------+  +----------+       |        |
|  |  Store   |  |   SSE    +-------+        |
|  |  Module  |  |  Module  |                |
|  +----------+  +----------+                |
|                                             |
|  +------------------------------------------+
|  |         common-module                    |
|  +------------------------------------------+
+---------------------------------------------+
         |
         v
+--------+----------+
|      MySQL        |
|   Database        |
+-------------------+
```

---

## 3. Frontend Component Dependencies

### Page → Component Dependencies
| Page | Shared Components Used |
|---|---|
| MenuPage | MenuCard, Header, LanguageSwitcher, LoadingSpinner |
| CartPage | Header, ConfirmDialog, ErrorMessage |
| OrderConfirmPage | ConfirmDialog, ErrorMessage |
| OrderHistoryPage | OrderCard, Header, LoadingSpinner |
| AdminLoginPage | ErrorMessage |
| DashboardPage | TableCard, OrderCard, Header, LoadingSpinner |
| MenuManagementPage | MenuCard, ConfirmDialog, ErrorMessage |
| ManagerAccountPage | ConfirmDialog, ErrorMessage |

### Context Dependencies
| Context | Used By |
|---|---|
| AuthContext | 모든 Admin Pages, TableSetupPage |
| CartContext | MenuPage, CartPage, OrderConfirmPage |
| LanguageContext | 모든 Customer Pages |
| SSEService | DashboardPage |
| ApiService | 모든 Pages |

---

## 4. Communication Patterns

### 4.1 Client → Server
- **REST API**: 모든 CRUD 작업, 인증, 데이터 조회
- **Protocol**: HTTP/HTTPS
- **Format**: JSON
- **Auth**: JWT Bearer Token (Authorization header)

### 4.2 Server → Client (Real-time)
- **SSE**: 주문 이벤트 실시간 전달 (Admin only)
- **Events**: NEW_ORDER, ORDER_STATUS_CHANGED, ORDER_DELETED, TABLE_SESSION_COMPLETED
- **Scope**: 매장별 이벤트 채널

### 4.3 Server → External
- **Image Search API**: 메뉴 이미지 자동 검색
- **Protocol**: HTTP/HTTPS
- **Format**: JSON

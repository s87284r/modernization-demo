# .NET Core 到 Java 遷移設計文件

## 專案概述

**專案名稱**: modernization-demo  
**遷移目標**: 將 .NET Core Account API 遷移至 Java Spring Boot  
**文件版本**: 1.0  
**建立日期**: 2026-03-31  
**相關 Issue**: [#1 將專案從.netcore 轉換為java 程式碼](https://github.com/s87284r/modernization-demo/issues/1)

---

## 驗收標準 (Acceptance Criteria)

### 功能性需求

#### AC-1: 帳戶餘額查詢 API
- **Given**: 系統中存在帳戶 ACC001, ACC002, ACC003
- **When**: 使用 GET `/api/account/{accountId}/balance` 查詢帳戶餘額
- **Then**: 
  - 回傳 JSON 格式包含 `accountId`, `balance`, `currency` 欄位
  - 幣別固定為 "TWD"
  - HTTP 狀態碼為 200 OK
  
- **Given**: 查詢不存在的帳戶
- **When**: 使用 GET `/api/account/{accountId}/balance`
- **Then**:
  - 回傳錯誤訊息 "帳戶不存在"
  - HTTP 狀態碼為 404 Not Found

#### AC-2: 交易記錄查詢 API
- **Given**: 系統中存在帳戶且有交易記錄
- **When**: 使用 GET `/api/account/{accountId}/transactions` 查詢交易記錄
- **Then**:
  - 回傳交易記錄陣列，包含 `date`, `amount`, `description`, `balance` 欄位
  - 交易記錄按日期由新到舊排序
  - HTTP 狀態碼為 200 OK

- **Given**: 查詢不存在的帳戶
- **When**: 使用 GET `/api/account/{accountId}/transactions`
- **Then**:
  - 回傳錯誤訊息 "帳戶不存在"
  - HTTP 狀態碼為 404 Not Found

### 非功能性需求

#### AC-3: API 相容性
- Java API 必須與原 .NET API 保持完全相同的 endpoint 路徑
- 回應格式必須與原 .NET API 一致
- 錯誤處理行為必須相同

#### AC-4: 資料一致性
- 初始帳戶資料必須與 .NET 版本相同：
  - ACC001: 50,000.00 TWD
  - ACC002: 120,000.00 TWD
  - ACC003: 8,500.50 TWD

#### AC-5: 程式碼品質
- 遵循 Java 編碼規範 (Google Java Style Guide)
- 使用 Spring Boot 最佳實踐
- 包含適當的註解和文件
- 程式碼結構清晰，易於維護

#### AC-6: 測試覆蓋率
- 單元測試覆蓋率達 80% 以上
- 包含 Controller 和 Service 層的測試
- 包含正常流程和異常流程的測試案例

---

## 技術架構

### 技術堆疊

| 層級 | .NET Core | Java |
|------|-----------|------|
| 框架 | ASP.NET Core | Spring Boot 3.x |
| 語言版本 | C# 10+ | Java 17+ |
| Web 框架 | ASP.NET MVC | Spring Web MVC |
| 依賴注入 | Built-in DI | Spring IoC Container |
| JSON 序列化 | System.Text.Json | Jackson |
| 建置工具 | .NET CLI | Maven / Gradle |

### 架構設計

```
┌─────────────────────────────────────┐
│         Controller Layer            │
│    (AccountController.java)         │
│  - REST API Endpoints               │
│  - Request/Response Handling        │
│  - HTTP Status Management           │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│         Service Layer               │
│     (AccountService.java)           │
│  - Business Logic                   │
│  - Data Validation                  │
│  - Transaction Processing           │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│         Model Layer                 │
│  - Transaction.java                 │
│  - BalanceResponse.java             │
│  - ErrorResponse.java               │
└─────────────────────────────────────┘
```

---

## API 規格

### 1. 查詢帳戶餘額

**Endpoint**: `GET /api/account/{accountId}/balance`

**路徑參數**:
- `accountId` (String, required): 帳戶編號

**成功回應** (200 OK):
```json
{
  "accountId": "ACC001",
  "balance": 50000.00,
  "currency": "TWD"
}
```

**錯誤回應** (404 Not Found):
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

### 2. 查詢交易記錄

**Endpoint**: `GET /api/account/{accountId}/transactions`

**路徑參數**:
- `accountId` (String, required): 帳戶編號

**成功回應** (200 OK):
```json
[
  {
    "date": "2026-03-30T08:16:33.897Z",
    "amount": -500,
    "description": "ATM 提款",
    "balance": 50000.00
  },
  {
    "date": "2026-03-29T08:16:33.897Z",
    "amount": 3000,
    "description": "薪資入帳",
    "balance": 50500.00
  },
  {
    "date": "2026-03-26T08:16:33.897Z",
    "amount": -1200,
    "description": "信用卡繳費",
    "balance": 47500.00
  }
]
```

**錯誤回應** (404 Not Found):
```json
{
  "error": "帳戶不存在",
  "accountId": "ACC999"
}
```

---

## 實作對應表

### Controller 層對應

| .NET Core | Java Spring Boot |
|-----------|------------------|
| `[ApiController]` | `@RestController` |
| `[Route("api/account")]` | `@RequestMapping("/api/account")` |
| `[HttpGet("{accountId}/balance")]` | `@GetMapping("/{accountId}/balance")` |
| `IActionResult` | `ResponseEntity<?>` |
| `Ok(object)` | `ResponseEntity.ok(object)` |
| `NotFound(object)` | `ResponseEntity.status(HttpStatus.NOT_FOUND).body(object)` |
| Constructor Injection | `@Autowired` or Constructor Injection |

### Service 層對應

| .NET Core | Java |
|-----------|------|
| `Dictionary<string, decimal>` | `Map<String, BigDecimal>` |
| `GetValueOrDefault()` | `getOrDefault()` |
| `ContainsKey()` | `containsKey()` |
| `List<Transaction>` | `List<Transaction>` |
| `DateTime.Now` | `LocalDateTime.now()` |
| `AddDays()` | `minusDays()` |

### 資料型別對應

| .NET Core | Java |
|-----------|------|
| `string` | `String` |
| `decimal` | `BigDecimal` |
| `DateTime` | `LocalDateTime` |
| `List<T>` | `List<T>` |
| `Dictionary<K,V>` | `Map<K,V>` |

---

## 實作計畫

### Phase 1: 專案初始化 (預估 2 小時)
- [ ] 建立 Spring Boot 專案結構
- [ ] 設定 Maven/Gradle 依賴
- [ ] 配置 application.properties
- [ ] 建立基礎套件結構 (controller, service, model)

### Phase 2: Model 層實作 (預估 1 小時)
- [ ] 實作 `Transaction.java` 模型
- [ ] 實作 `BalanceResponse.java` DTO
- [ ] 實作 `ErrorResponse.java` DTO
- [ ] 實作 `TransactionListResponse.java` DTO

### Phase 3: Service 層實作 (預估 2 小時)
- [ ] 實作 `AccountService.java`
- [ ] 實作 `getBalance()` 方法
- [ ] 實作 `accountExists()` 方法
- [ ] 實作 `getRecentTransactions()` 方法
- [ ] 初始化模擬帳戶資料

### Phase 4: Controller 層實作 (預估 2 小時)
- [ ] 實作 `AccountController.java`
- [ ] 實作 `getBalance()` endpoint
- [ ] 實作 `getTransactions()` endpoint
- [ ] 實作錯誤處理邏輯
- [ ] 配置 CORS (如需要)

### Phase 5: 測試實作 (預估 3 小時)
- [ ] 撰寫 `AccountServiceTest.java`
- [ ] 撰寫 `AccountControllerTest.java`
- [ ] 實作整合測試
- [ ] 驗證 API 回應格式
- [ ] 驗證錯誤處理

### Phase 6: 文件與部署 (預估 1 小時)
- [ ] 更新 README.md
- [ ] 撰寫 API 使用說明
- [ ] 建立 Dockerfile (選用)
- [ ] 準備部署腳本

**總預估時間**: 11 小時

---

## 風險與挑戰

### 技術風險

1. **資料型別精度問題**
   - **風險**: Java 的 `BigDecimal` 與 .NET 的 `decimal` 在精度處理上可能有差異
   - **緩解措施**: 使用 `BigDecimal` 並明確設定精度和捨入模式

2. **日期時間格式**
   - **風險**: Java 和 .NET 的日期時間序列化格式可能不同
   - **緩解措施**: 使用 Jackson 配置統一的日期格式，確保與 .NET 輸出一致

3. **依賴注入差異**
   - **風險**: Spring 的依賴注入機制與 .NET Core 有所不同
   - **緩解措施**: 遵循 Spring Boot 最佳實踐，使用建構子注入

### 遷移風險

1. **API 相容性**
   - **風險**: 可能無法完全複製 .NET API 的行為
   - **緩解措施**: 進行詳細的對比測試，確保回應格式完全一致

2. **效能差異**
   - **風險**: Java 和 .NET 的執行效能可能有差異
   - **緩解措施**: 進行效能測試，必要時進行優化

---

## 測試策略

### 單元測試

```java
// AccountServiceTest 範例
@Test
void testGetBalance_ExistingAccount() {
    BigDecimal balance = accountService.getBalance("ACC001");
    assertEquals(new BigDecimal("50000.00"), balance);
}

@Test
void testGetBalance_NonExistingAccount() {
    BigDecimal balance = accountService.getBalance("ACC999");
    assertEquals(BigDecimal.ZERO, balance);
}

@Test
void testAccountExists_ExistingAccount() {
    assertTrue(accountService.accountExists("ACC001"));
}

@Test
void testAccountExists_NonExistingAccount() {
    assertFalse(accountService.accountExists("ACC999"));
}
```

### 整合測試

```java
// AccountControllerTest 範例
@Test
void testGetBalance_Success() throws Exception {
    mockMvc.perform(get("/api/account/ACC001/balance"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountId").value("ACC001"))
        .andExpect(jsonPath("$.balance").value(50000.00))
        .andExpect(jsonPath("$.currency").value("TWD"));
}

@Test
void testGetBalance_NotFound() throws Exception {
    mockMvc.perform(get("/api/account/ACC999/balance"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("帳戶不存在"))
        .andExpect(jsonPath("$.accountId").value("ACC999"));
}
```

---

## 最佳化建議

### 程式碼品質

1. **使用 Lombok**: 減少 boilerplate 程式碼
2. **使用 Spring Validation**: 加入輸入驗證
3. **使用 Spring Boot Actuator**: 提供健康檢查和監控端點
4. **使用 SLF4J**: 統一日誌記錄

### 架構改進

1. **引入 Repository 層**: 為未來資料庫整合做準備
2. **使用 DTO Pattern**: 分離內部模型和 API 回應
3. **實作全域異常處理**: 使用 `@ControllerAdvice`
4. **加入 API 版本控制**: 為未來 API 演進做準備

### 安全性

1. **加入 Spring Security**: 實作認證和授權
2. **使用 HTTPS**: 加密傳輸
3. **實作 Rate Limiting**: 防止 API 濫用
4. **加入輸入驗證**: 防止注入攻擊

### 效能優化

1. **使用快取**: 對頻繁查詢的資料使用 Spring Cache
2. **實作連線池**: 為未來資料庫連線優化
3. **使用非同步處理**: 對耗時操作使用 `@Async`

---

## 交付清單

### 程式碼交付物
- [ ] `AccountController.java` - REST API 控制器
- [ ] `AccountService.java` - 業務邏輯服務
- [ ] `Transaction.java` - 交易模型
- [ ] `BalanceResponse.java` - 餘額回應 DTO
- [ ] `ErrorResponse.java` - 錯誤回應 DTO
- [ ] `AccountServiceTest.java` - 服務層測試
- [ ] `AccountControllerTest.java` - 控制器層測試
- [ ] `pom.xml` 或 `build.gradle` - 專案依賴配置
- [ ] `application.properties` - 應用程式配置

### 文件交付物
- [x] 本設計文件 (MIGRATION_DESIGN.md)
- [ ] API 使用說明 (README.md 更新)
- [ ] 測試報告
- [ ] 部署指南

---

## 參考資源

### 官方文件
- [Spring Boot 官方文件](https://spring.io/projects/spring-boot)
- [Spring Web MVC 文件](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Java 17 文件](https://docs.oracle.com/en/java/javase/17/)

### 最佳實踐
- [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- [Spring Boot Best Practices](https://www.baeldung.com/spring-boot-best-practices)
- [RESTful API Design Best Practices](https://restfulapi.net/)

---

## 版本歷史

| 版本 | 日期 | 作者 | 變更說明 |
|------|------|------|----------|
| 1.0 | 2026-03-31 | Bob Shell | 初始版本建立 |

---

**文件狀態**: ✅ 已完成  
**下一步行動**: 開始 Phase 1 專案初始化

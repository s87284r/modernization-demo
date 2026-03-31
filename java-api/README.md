# Account API - Java Spring Boot Implementation

## 專案概述

這是從 .NET Core 遷移到 Java Spring Boot 的 Account API 實作。提供銀行帳戶餘額查詢和交易記錄查詢功能。

**相關文件**: [遷移設計文件](../MIGRATION_DESIGN.md)  
**相關 Issue**: [#1 將專案從.netcore 轉換為java 程式碼](https://github.com/s87284r/modernization-demo/issues/1)

## 技術堆疊

- **框架**: Spring Boot 3.2.3
- **語言**: Java 17
- **建置工具**: Maven
- **測試框架**: JUnit 5, Spring Boot Test
- **依賴管理**: Lombok, Jackson

## 專案結構

```
java-api/
├── src/
│   ├── main/
│   │   ├── java/com/modernization/account/
│   │   │   ├── AccountApiApplication.java      # 應用程式入口
│   │   │   ├── controller/
│   │   │   │   └── AccountController.java      # REST API 控制器
│   │   │   ├── service/
│   │   │   │   └── AccountService.java         # 業務邏輯服務
│   │   │   └── model/
│   │   │       ├── Transaction.java            # 交易模型
│   │   │       ├── BalanceResponse.java        # 餘額回應 DTO
│   │   │       └── ErrorResponse.java          # 錯誤回應 DTO
│   │   └── resources/
│   │       └── application.properties          # 應用程式配置
│   └── test/
│       └── java/com/modernization/account/
│           ├── service/
│           │   └── AccountServiceTest.java     # 服務層測試
│           └── controller/
│               └── AccountControllerTest.java  # 控制器層測試
└── pom.xml                                     # Maven 專案配置
```

## API 端點

### 1. 查詢帳戶餘額

**請求**:
```http
GET /api/account/{accountId}/balance
```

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

**請求**:
```http
GET /api/account/{accountId}/transactions
```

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

## 快速開始

### 前置需求

- Java 17 或更高版本
- Maven 3.6 或更高版本

### 安裝與執行

1. **編譯專案**:
```bash
cd java-api
mvn clean install
```

2. **執行應用程式**:
```bash
mvn spring-boot:run
```

應用程式將在 `http://localhost:8080` 啟動。

3. **執行測試**:
```bash
mvn test
```

### 使用 Docker (選用)

建立 Docker 映像:
```bash
docker build -t account-api:1.0.0 .
```

執行容器:
```bash
docker run -p 8080:8080 account-api:1.0.0
```

## 測試 API

### 使用 curl

**查詢帳戶餘額**:
```bash
curl http://localhost:8080/api/account/ACC001/balance
```

**查詢交易記錄**:
```bash
curl http://localhost:8080/api/account/ACC001/transactions
```

**查詢不存在的帳戶**:
```bash
curl http://localhost:8080/api/account/ACC999/balance
```

### 使用瀏覽器

直接在瀏覽器中訪問：
- http://localhost:8080/api/account/ACC001/balance
- http://localhost:8080/api/account/ACC001/transactions

## 測試帳戶

系統預設包含以下測試帳戶：

| 帳戶編號 | 餘額 | 說明 |
|---------|------|------|
| ACC001 | 50,000.00 TWD | 張先生的帳戶 |
| ACC002 | 120,000.00 TWD | 李小姐的帳戶 |
| ACC003 | 8,500.50 TWD | 王先生的帳戶 |

## 健康檢查

Spring Boot Actuator 提供健康檢查端點：

```bash
curl http://localhost:8080/actuator/health
```

回應:
```json
{
  "status": "UP"
}
```

## 開發指南

### 程式碼風格

本專案遵循 [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)。

### 新增功能

1. 在 `model` 套件中定義資料模型
2. 在 `service` 套件中實作業務邏輯
3. 在 `controller` 套件中建立 REST API 端點
4. 撰寫對應的單元測試和整合測試

### 測試策略

- **單元測試**: 測試 Service 層的業務邏輯
- **整合測試**: 使用 MockMvc 測試 Controller 層的 HTTP 端點
- **目標覆蓋率**: 80% 以上

執行測試並查看覆蓋率報告:
```bash
mvn clean test jacoco:report
```

報告位置: `target/site/jacoco/index.html`

## 與 .NET Core 版本的差異

| 功能 | .NET Core | Java Spring Boot |
|------|-----------|------------------|
| 框架 | ASP.NET Core | Spring Boot |
| 依賴注入 | Built-in DI | Spring IoC |
| 路由 | `[Route]` 屬性 | `@RequestMapping` 註解 |
| HTTP 方法 | `[HttpGet]` | `@GetMapping` |
| 回應類型 | `IActionResult` | `ResponseEntity<?>` |
| 資料型別 | `decimal` | `BigDecimal` |
| 日期時間 | `DateTime` | `LocalDateTime` |
| 集合 | `Dictionary<K,V>` | `Map<K,V>` |

## 配置

主要配置位於 `src/main/resources/application.properties`:

```properties
# 伺服器埠號
server.port=8080

# JSON 序列化設定
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.serialization.indent-output=true

# 日誌層級
logging.level.com.modernization=DEBUG
```

## 故障排除

### 常見問題

**Q: 應用程式無法啟動，顯示埠號已被佔用**  
A: 修改 `application.properties` 中的 `server.port` 設定，或停止佔用 8080 埠的其他應用程式。

**Q: 測試失敗**  
A: 確保 Java 版本為 17 或更高，並執行 `mvn clean install` 重新編譯。

**Q: API 回應格式與 .NET 版本不同**  
A: 檢查 Jackson 配置，確保日期格式和 JSON 序列化設定正確。

## 效能考量

- 目前使用記憶體內的 `HashMap` 儲存帳戶資料
- 適合開發和測試環境
- 生產環境建議整合資料庫（如 PostgreSQL, MySQL）

## 安全性

目前版本為基礎實作，生產環境建議加入：

- Spring Security 進行身份驗證和授權
- HTTPS/TLS 加密傳輸
- Rate Limiting 防止 API 濫用
- 輸入驗證防止注入攻擊

## 未來改進

- [ ] 整合資料庫（JPA/Hibernate）
- [ ] 加入 Spring Security
- [ ] 實作快取機制（Spring Cache）
- [ ] 加入 API 版本控制
- [ ] 實作全域異常處理（@ControllerAdvice）
- [ ] 加入 Swagger/OpenAPI 文件
- [ ] 實作 Docker Compose 部署
- [ ] 加入 CI/CD 流程

## 授權

本專案為教學示範用途。

## 聯絡資訊

如有問題或建議，請在 GitHub Issue 中提出。

---

**最後更新**: 2026-03-31  
**版本**: 1.0.0  
**狀態**: ✅ 已完成基礎實作
# 05 运行与结果

## 1. 实测环境

| 项 | 实测值 |
|---|---|
| 日期 | 2026-12-01 |
| 操作系统 | Windows 11（开发机） |
| JDK | Eclipse Temurin 21.0.12.1+1 LTS（OpenJDK 64-Bit Server VM） |
| 框架 | Spring Boot 4.2.0，Spring Framework 7.1.0 |
| ORM | Hibernate ORM 7.4.15.Final |
| Web 容器 | Tomcat 11.0.27 |
| 数据库 | H2 2.5.252（文件模式，`./data/campusdb`） |
| 构建 | Maven Wrapper 3.3.4（Maven 3.10.2） |

## 2. 构建与启动

```powershell
cd campus-market
.\mvnw.cmd -B -DskipTests compile     # BUILD SUCCESS（首次需下载依赖，约 2-4 分钟）
.\mvnw.cmd spring-boot:run
```

启动日志关键行：

```
Tomcat started on port 8080 (http) with context path '/'
H2 console available at '/h2-console'. Database available at 'jdbc:h2:file:./data/campusdb'
Started CampusMarketApplication in 4.238 seconds
```

冷启动约 4.2 秒；`GET /` 返回 200，页面大小约 12.8 KB。

GitHub Actions：推送 `main` 后自动执行 `./mvnw -B verify`，最近一次运行结论为 **success**（见仓库 Actions 页面）。首次运行曾因 Windows 检出丢失 `mvnw` 可执行位而失败（exit 126），已用 `git update-index --chmod=+x mvnw` 修复并升级 actions 版本。

## 3. 测试结果

```powershell
.\mvnw.cmd -B test
```

执行结果：

```
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time: 8.187 s
```

| 测试类 | 用例数 | 覆盖内容 | 结果 |
|---|---|---|---|
| `TokenServiceTest` | 4 | 签发/校验、篡改签名、过期、畸形输入 | 通过 |
| `PasswordHasherTest` | 3 | 正确口令、错误口令、随机盐、畸形存储串 | 通过 |
| `OrderStatusMachineTest` | 4 | 合法迁移、终态锁定、非法迁移抛 409 | 通过 |
| `MarketFlowTest` | 3 | 注册→发布→下单→确认→收货全流程；自购拦截；重复下单拦截 | 通过 |
| `CampusMarketApplicationTests` | 1 | 应用上下文加载 | 通过 |

> 说明：`MarketFlowTest` 使用 `@Transactional` 回滚，不污染演示数据库；PBKDF2 迭代次数较高，单个用例注册耗时约 0.2–0.4 秒。

## 4. 接口实测（真实请求与响应摘要）

| 请求 | 预期 | 实测 |
|---|---|---|
| `GET /` | 200 | 200，12,782 bytes |
| `POST /api/auth/login`（`stu_li/123456`） | 200 + token | `code=0`，token 长度 83 |
| `GET /api/items` | 200，仅 ON_SALE | `total=6`（种子数据） |
| `POST /api/orders`（itemId=3，买家 stu_li） | 200，CREATED | `code=0`，status=`CREATED` |
| 第二个买家对同一商品下单 | 409 | HTTP 409（`40900 商品已被预订或售出`） |
| `GET /api/users/me`（无令牌） | 401 | HTTP 401（`40100`） |
| `POST /api/orders/3/confirm`（卖家） | 200，CONFIRMED | status=`CONFIRMED` |
| `POST /api/orders/3/complete`（买家） | 200，COMPLETED | status=`COMPLETED` |
| `POST /api/reviews`（rating=5） | 200 | `id=1`，rating=5 |
| 卖家信用分查询 | 104 | 104（完成 +2、评价 +2） |
| `GET /api/orders/mine`（买家） | 含 1 条订单 | 1 条，状态 COMPLETED |

以上数据为 2026-12-01 本地实测记录；删除 `data/` 后重启会重新写入种子数据。

## 5. 页面截图

| 截图 | 文件 | 状态 |
|---|---|---|
| 商品列表页 | `docs/images/ui-home.png` | 待补（D6 拍摄） |
| 发布商品弹窗 | `docs/images/ui-publish.png` | 待补 |
| H2 控制台订单表 | `docs/images/h2-console.png` | 待补 |
| 测试报告 | `docs/images/test-report.png` | 待补 |

## 6. 复现步骤（评分人视角）

1. `git clone <仓库地址>`，确认 `java -version` 为 21。
2. `cd campus-market && .\mvnw.cmd test`（Linux/macOS 用 `./mvnw test`）。
3. `.\mvnw.cmd spring-boot:run`，访问 `http://localhost:8080`。
4. 用种子账号登录，按 §4 的顺序操作即可复现。
5. 若需 MySQL：建库后加 `-Dspring-boot.run.profiles=mysql`。

**干净克隆验证（2026-12-01）**：在独立目录 `git clone` 本仓库后执行 `mvnw.cmd -B test`，结果同样为 `Tests run: 15, Failures: 0, Errors: 0`、`BUILD SUCCESS`，退出码 0——说明仓库内没有遗漏构建所需的文件。

## 7. 结论

- 核心交易闭环在真实 HTTP 请求下可用，鉴权与状态机按设计返回预期状态码。
- 15 个自动化用例覆盖了安全关键路径与业务规则，构建可重复。
- 尚未做压测，性能数据仅为基础观察；Controller 层校验与前端分页仍缺，已在 `docs/06-analysis.md` 列为后续工作。

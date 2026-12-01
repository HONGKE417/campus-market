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

首页和注册页分别位于 `GET /` 和 `GET /register.html`。GitHub Actions 工作流使用 JDK 21 执行 `./mvnw -B verify`。

## 3. 测试结果

```powershell
.\mvnw.cmd -B clean verify
```

在 Windows、Temurin 21.0.12.1 下执行 `mvnw.cmd -B clean verify` 的结果：

```
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

| 测试类 | 用例数 | 覆盖内容 | 结果 |
|---|---|---|---|
| `TokenServiceTest` | 4 | 签发/校验、篡改签名、过期、畸形输入 | 通过 |
| `PasswordHasherTest` | 3 | 正确口令、错误口令、随机盐、畸形存储串 | 通过 |
| `OrderStatusMachineTest` | 4 | 合法迁移、终态锁定、非法迁移抛 409 | 通过 |
| `MarketFlowTest` | 6 | 晓星校区注册默认值、交易流程、自购与顺序重复下单拦截，以及买卖双方取消后的扣分持久化 | 通过 |
| `CampusMarketApplicationTests` | 1 | 应用上下文加载 | 通过 |
| `CreditPolicyTest` | 7 | 完成与取消的分值、评价规则、分数上下界、整数溢出、信用等级阈值 | 通过 |

> `MarketFlowTest` 使用独立的 H2 内存库。取消用例让业务事务真实提交，再重新查询用户信用分。

## 4. 接口实测（真实请求与响应摘要）

| 请求 | 预期 | 实测 |
|---|---|---|
| `GET /` | 200 | 200，显示商品列表 |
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

信用分修复后，使用打包的 JAR 和独立 H2 内存库复测 HTTP 流程。五星评价后，买家信用分为 102，卖家为 104。买家取消另一笔订单后扣至 101。卖家取消一笔已确认的订单后扣至 103，等级为“良好”。两次取消均将订单转换为 `CANCELLED`，商品恢复为 `ON_SALE`。

## 5. 晓星校区注册页

[韩语演示视频（YouTube）](https://youtu.be/jsY5pHbdSlc)展示了注册、商品搜索与发布、下单、卖家确认、买家收货、五星评价及信用分变化。

![晓星校区注册页韩语版](images/register-ko.png)

在 Chrome 的桌面和移动视口检查了注册页。验证项目包括中韩切换时保留表单输入、两次密码不一致、用户名重复、成功后自动登录，以及个人资料保存的晓星校区默认值。[移动端截图](images/register-mobile.png)

## 6. 复现步骤（评分人视角）

1. `git clone <仓库地址>`，确认 `java -version` 为 21。
2. `cd campus-market && .\mvnw.cmd test`（Linux/macOS 用 `./mvnw test`）。
3. `.\mvnw.cmd spring-boot:run`，访问 `http://localhost:8080`。
4. 用种子账号登录，按 §4 的顺序操作即可复现。
5. 若需 MySQL：建库后加 `-Dspring-boot.run.profiles=mysql`。

## 7. 结论

- 核心交易闭环在真实 HTTP 请求下可用，鉴权与状态机按设计返回预期状态码。
- 本地构建的 25 个自动化用例通过，包含默认校区、取消扣分持久化和整数溢出回归用例。
- 性能数据来自本地功能验证。前端分页和压力测试的适用范围见[分析与讨论](06-analysis.md)。

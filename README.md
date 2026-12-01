# 校园二手集市 · Campus Market

> 2026 学年度 第二学期《Java 程序设计》期末项目（选题：**高难度档位**）
> 一个面向校内场景的二手交易平台：实名注册、商品发布、订单状态机、信用分与交易评价。后端 API 与鉴权逻辑均由本人独立实现。

![Java](https://img.shields.io/badge/Java-21-2f6bff)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6db33f)
![Build](https://img.shields.io/badge/build-Maven%20Wrapper-c71a36)
![License](https://img.shields.io/badge/license-MIT-8a8a8a)

演示视频（加分项，公开于 YouTube）：**[待上传后替换为链接]**

---

## 1. 快速开始

环境要求：JDK 21（项目在 Temurin 21.0.12 上验证），无需预装 Maven / MySQL。

```bash
# 克隆后直接启动（首次运行会下载依赖，约 2-4 分钟）
./mvnw spring-boot:run            # Windows: mvnw.cmd spring-boot:run

# 浏览器访问
http://localhost:8080             # 前端页面
http://localhost:8080/h2-console  # H2 控制台（JDBC URL: jdbc:h2:file:./data/campusdb，用户 sa，密码留空）
```

演示账号（数据库为空时自动写入）：`stu_li` / `stu_wang` / `stu_zhao`，口令均为 `123456`。
如需连接 MySQL：先执行 `CREATE DATABASE campus_market DEFAULT CHARACTER SET utf8mb4;`，再用
`./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql` 启动，连接信息见 `src/main/resources/application-mysql.properties`。

> 生产部署请务必通过环境变量 `APP_AUTH_SECRET` 覆盖默认令牌密钥。

## 2. 功能与接口

| 模块 | 主要接口 | 说明 |
|---|---|---|
| 认证 | `POST /api/auth/register`、`POST /api/auth/login` | PBKDF2 口令存储；HMAC-SHA256 令牌签发 |
| 用户 | `GET /api/users/me`、`PATCH /api/users/me` | 个人资料与信用分查询 |
| 商品 | `GET /api/items`、`GET /api/items/{id}`、`POST /api/items`、`PATCH /api/items/{id}`、`POST /api/items/{id}/off-shelf` | 关键词/分类检索、浏览计数、卖家权限校验 |
| 订单 | `POST /api/orders`、`POST /api/orders/{id}/confirm`、`/complete`、`/cancel`、`GET /api/orders/mine` | 状态机约束 + 下单行锁，防超卖 |
| 评价 | `POST /api/reviews`、`GET /api/reviews/user/{userId}` | 订单完成后买家评价卖家，影响信用分 |
| 前端 | `GET /` | 单页演示界面（原生 JS，无构建步骤） |

统一响应格式：`{ "code": 0, "message": "ok", "data": ... }`；失败时 `code` 为业务错误码（见 `docs/03-design.md`）。

## 3. 架构

```mermaid
flowchart LR
    UI[静态前端 index.html] -->|REST + Bearer| F[AuthInterceptor]
    F --> C[Controller 层]
    C --> S[Service 层: 业务规则/状态机]
    S --> R[Repository 层]
    R --> DB[(H2 / MySQL)]
    S -.->|令牌校验| T[TokenService]
    S -.->|口令哈希| P[PasswordHasher]
```

分层与职责边界、状态机设计、并发控制方案见 [docs/03-design.md](docs/03-design.md)。

## 4. 技术难点（对应难度档位说明）

1. **鉴权自研而非套框架**：不引入 Spring Security，令牌由 HMAC-SHA256 签发、`MessageDigest.isEqual` 常量时间比较，令牌格式与失效策略可逐行讲解（`auth/TokenService.java`）。
2. **并发下单**：`SELECT ... FOR UPDATE` 行锁 + `@Version` 乐观锁双保险，避免同一商品被两个买家同时下单（`ItemRepository#findByIdForUpdate`、`OrderService#create`）。
3. **订单状态机**：合法迁移集中在 `OrderStatusMachine`，Service 不写散落的 if-else，状态机可脱离数据库单测。
4. **口令安全**：PBKDF2-HMAC-SHA256 + 16 字节随机盐 + 210000 次迭代，存储格式自带参数，便于日后升级迭代次数。
5. **信用分与评价一致性**：评价、订单完成、取消三类动作对信用分的影响在同一事务内完成，并做上下界钳制。

## 5. 文档索引（对应课程要求的七项内容）

| 文档 | 内容 |
|---|---|
| [01 选题理由](docs/01-topic-rationale.md) | 动机、目标用户、与课程知识点的对应 |
| [02 相关研究](docs/02-related-work.md) | 同类系统、鉴权方案、并发控制方案的调研与对比 |
| [03 程序设计](docs/03-design.md) | 需求、架构、数据模型、状态机、异常与安全设计 |
| [04 程序实现](docs/04-implementation.md) | 关键代码走读、踩坑记录、被否决的方案 |
| [05 运行与结果](docs/05-results.md) | 环境、构建、测试报告、接口实测记录 |
| [06 分析与讨论](docs/06-analysis.md) | 性能与安全分析、局限、后续工作 |
| [07 参考文献](docs/07-references.md) | 规范引用，第三方来源逐条对应 |
| [08 附录](docs/08-appendix.md) | 环境版本、AI 辅助说明、提交记录、答辩预案 |

## 6. 目录结构

```
campus-market/
├─ src/main/java/com/example/campusmarket/
│  ├─ auth/      # 令牌、口令哈希、拦截器、参数解析器
│  ├─ common/    # 统一响应、错误码、全局异常处理
│  ├─ config/    # Web 配置
│  ├─ item/      # 商品领域
│  ├─ order/     # 订单领域与状态机
│  ├─ review/    # 评价领域
│  ├─ seed/      # 演示数据
│  └─ user/      # 用户与认证
├─ src/main/resources/static/index.html   # 演示前端
├─ src/test/java/...                      # 单元测试与业务流程测试
├─ docs/                                  # 课程要求的七项文档
└─ .github/workflows/ci.yml               # 自动构建与测试
```

## 7. 测试

```bash
./mvnw test        # Windows: mvnw.cmd test
```

当前测试覆盖：令牌签发/篡改/过期、口令哈希与盐、订单状态机、端到端交易流程（注册→发布→下单→确认→收货→状态校验）以及并发重复下单拦截。测试结果与接口实测记录写入 `docs/05-results.md`。

## 8. 原创性与第三方说明

- 未复制任何开源项目源码；代码为**本人与 AI 协作完成**：本人独立实现信用分策略模块，其余由 AI 生成初稿、本人逐文件审阅修改。比例与范围见下方“本人编写的部分”。
- 使用的第三方组件仅为构建与运行依赖（Spring Boot / Spring Framework / Hibernate / H2 / MySQL Connector），逐条列在 [THIRD_PARTY.md](THIRD_PARTY.md)，并注明许可证与用途。
- 设计思想参考（未复制代码）：RFC 7519（JWT 结构）、OWASP Password Storage Cheat Sheet、Spring 官方文档。详见 [docs/07-references.md](docs/07-references.md)。

### 本人编写的部分（课程要求）

| 项 | 内容 |
|---|---|
| 本人独立编写 | `src/main/java/com/example/campusmarket/user/CreditPolicy.java`：5 个方法、9 处规则判断，约 36 行有效代码 |
| 本人完成的其他修改 | README 版权署名、`LICENSE` |
| **占代码总量比例** | **约 1.9%**（36 / 1903 行主代码）；按模块计为 38 个 Java 文件中的 1 个 |
| 其余部分 | AI 生成初稿，本人审阅确认；业务规则、技术选型与最终取舍由本人负责 |

完整说明见 [docs/08-appendix.md](docs/08-appendix.md) 第 2 节（含 AI 辅助范围与验证记录）。

## 9. 提交记录说明

仓库按“功能分支 + PR”的方式演进，提交信息遵循 `feat/fix/docs/test` 前缀；关键节点打 tag：`v0.1`（认证与商品）、`v0.5`（订单与评价）、`v1.0`（交付）。完整过程见 GitHub 的 Commits / Pull requests 页面。

## 10. 许可证

[MIT](LICENSE) © 2026 [장위펑]

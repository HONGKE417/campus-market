# 04 程序实现

## 1. 构建与运行

| 项 | 内容 |
|---|---|
| JDK | Temurin 21.0.12（`java -version` 见附录） |
| 构建 | Maven Wrapper（`mvnw`/`mvnw.cmd`），无需预装 Maven |
| 框架 | Spring Boot 4.2.0（Spring Framework 7.1.0、Hibernate ORM、Tomcat） |
| 数据库 | 默认 H2 文件库 `./data/campusdb`；可选 MySQL profile |
| 启动 | `mvnw.cmd spring-boot:run`，默认端口 8080 |

首次构建会自动下载依赖（约 2–4 分钟），之后增量编译在 10 秒内完成。

## 2. 实现顺序与对应提交

按“能演示的最小闭环”推进，每个阶段都可运行：

1. 工程骨架 + 统一响应 + 异常处理（`common/`）
2. 认证：口令哈希、令牌签发/校验、拦截器、参数解析器（`auth/`、`user/`）
3. 商品：发布、检索、详情、修改、下架（`item/`）
4. 订单：状态机、行锁下单、确认/收货/取消（`order/`）
5. 评价与信用分联动（`review/`）
6. 演示前端与种子数据（`static/index.html`、`seed/`）
7. 测试与文档

对应关系见 GitHub 的提交历史；每个阶段合并前都跑过 `mvnw test`。

## 3. 关键代码走读

### 3.1 令牌签发与校验（`auth/TokenService.java`）

```java
public String issue(long userId) {
    long expiresAt = Instant.now().getEpochSecond() + ttlSeconds;
    byte[] nonce = new byte[12];
    random.nextBytes(nonce);
    String payload = userId + "|" + expiresAt + "|" + base64(nonce);
    String encoded = base64url(payload);
    return encoded + "." + sign(encoded);
}
```

要点：
- 载荷里带随机 nonce，避免同一秒签发的两个令牌完全相同。
- `sign` 用 `Mac.getInstance("HmacSHA256")`，密钥来自 `app.auth.secret`，生产环境必须用环境变量覆盖。
- 校验时先重算签名，再用 `MessageDigest.isEqual` 比较（常量时间，避免时序侧信道），最后检查 `exp`。
- 所有失败分支统一抛 `40100`，不向调用方区分“签名错”还是“格式错”。

### 3.2 鉴权链路（`auth/AuthInterceptor.java` + `config/WebConfig.java`）

拦截器只对 `/api/**` 生效，放行规则集中在 `isPublic`：认证接口、`GET /api/items`、`GET /api/items/{数字 id}`。
通过后把 `User` 实体放进 request attribute，再由 `CurrentUserArgumentResolver` 注入 `@CurrentUser` 参数。
这样 Controller 不需要重复解析请求头，也不会在业务代码里散落 `if (token == null)`。

### 3.3 下单与防超卖（`order/OrderService.java`）

```java
Item item = items.findByIdForUpdate(itemId)          // SELECT ... FOR UPDATE
        .orElseThrow(...);
if (item.getStatus() != ItemStatus.ON_SALE) { ... }  // 二次确认状态
item.setStatus(ItemStatus.RESERVED);
TradeOrder order = new TradeOrder(item, buyer, item.getSeller(), item.getPriceCents());
```

- 加锁查询把并发下单串行化，后到的请求读到的已经是 `RESERVED`，直接返回 409。
- 价格在下单时写入订单（快照），卖家之后改价不影响已存在订单。
- 事务边界在 `create` 方法上，锁在事务提交后释放。

### 3.4 状态机（`order/OrderStatusMachine.java`）

合法迁移表用 `EnumMap<OrderStatus, Set<OrderStatus>>` 静态初始化，`assertCanTransit` 不合法就抛 409。
把规则从 Service 里抽出来之后，`OrderStatusMachineTest` 可以在不启动 Spring、不连数据库的情况下覆盖全部迁移组合。

### 3.5 商品检索（`item/ItemService.java`）

用 JPA `Specification` 组合条件（状态、分类、标题模糊匹配），全部通过 Criteria API 参数绑定，不存在字符串拼接 SQL。
分页参数做上限钳制（`size ≤ 50`），避免一次拉全表。

### 3.6 评价与信用分（`review/ReviewService.java`）

- 只有订单买家能评价，且一单一评（数据库唯一约束 + 业务校验双保险）。
- 评价写入与卖家信用调整在同一个事务内完成，`adjustCredit` 把结果钳制在 [0,150]。
- 评分 3 分为中性，不加不减，避免“随手好评”把信用分刷满。

## 4. 实际踩坑记录

1. **Spring Boot 4 的 starter 更名**：`spring-boot-starter-web` 在 4.x 的官方生成器中对应 `spring-boot-starter-webmvc`，测试依赖也拆成了 `*-test` 系列模块。按 3.x 的经验写 pom 会直接编译失败。
2. **版本号不带 `.RELEASE`**：初始化器元数据里显示 `4.2.0.RELEASE`，但 Maven Central 上的构件是 `4.2.0`，父 POM 必须写后者，否则报“Non-resolvable parent POM”。
3. **H2 参数互斥**：`AUTO_SERVER=TRUE` 与 `DB_CLOSE_ON_EXIT=FALSE` 不能同时设置，H2 2.5.252 会抛 `Feature not supported`，导致数据源初始化失败、上下文启动不了。去掉后者即可。
4. **`open-in-view=false` 的后果**：DTO 映射必须在事务内完成，否则访问懒加载的 `seller` 会抛 `LazyInitializationException`。这也是把 `ItemView.from` 放在 Service 事务里的原因。
5. **口令哈希拖慢测试**：PBKDF2 210000 次迭代让每次注册约 0.2–0.4 秒，集成测试里连续注册多个账号会明显变慢；最终通过减少测试中的注册次数（复用账号）控制在可接受范围。

## 5. 被否决的方案

| 方案 | 否决原因 |
|---|---|
| Spring Security + JWT 库 | 项目采用显式的口令散列、令牌签发与拦截器实现，便于观察鉴权流程 |
| H2 内存库 | 重启即丢数据，演示“历史订单”时会翻车 |
| MyBatis + 手写 SQL | 需要额外配置，且本项目查询以简单组合为主，JPA Specification 足够 |
| Vue/React 前端 | 原生页面直接由 Spring Boot 提供，减少独立构建依赖 |
| 分布式锁 | 单机部署，Redis 属于过度设计，已列入后续工作 |

## 6. 代码规模

| 模块 | Java 文件 | 说明 |
|---|---|---|
| auth | 5 | 令牌、口令、拦截器、注解、解析器 |
| common | 4 | 响应、错误码、异常、全局处理 |
| item | 6 | 实体、状态、仓储、服务、控制器、视图 |
| order | 7 | 实体、状态、状态机、仓储、服务、控制器、视图 |
| review | 5 | 实体、仓储、服务、控制器、视图 |
| user | 7 | 实体、仓储、服务、控制器、视图、认证 |
| config/seed/app | 3 | Web 配置、演示数据、启动类 |
| test | 5 | 单测 3 组 + 集成测试 + 上下文测试 |

统计（2026-12-01）：主代码 37 个文件、1812 行；测试 5 个文件、229 行；文档 598 行。
复现命令：`git ls-files '*.java' | xargs wc -l`。

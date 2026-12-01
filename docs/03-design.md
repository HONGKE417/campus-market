# 03 程序设计

## 1. 需求与角色

角色：买家、卖家（同一账号可兼任）；管理员为预留角色，当前版本未开放后台界面。

| 编号 | 用例 | 触发者 | 关键约束 |
|---|---|---|---|
| U1 | 注册 | 任何人 | 使用独立集市账号，用户名唯一，口令 ≥6 位，PBKDF2 存储；未提供校区时默认晓星校区 |
| U2 | 登录 | 已注册用户 | 失败信息统一，不暴露用户名是否存在 |
| U3 | 发布商品 | 登录用户 | 价格 0.01–100000 元，标题 ≤60 字 |
| U4 | 检索商品 | 任何人 | 仅返回 `ON_SALE`，支持关键词与分类 |
| U5 | 查看详情 | 任何人 | 浏览计数 +1 |
| U6 | 修改/下架 | 卖家本人 | 非本人返回 403；已售出不可改 |
| U7 | 下单 | 非卖家 | 商品必须 `ON_SALE`，下单后置 `RESERVED` |
| U8 | 确认订单 | 卖家 | 仅 `CREATED → CONFIRMED` |
| U9 | 确认收货 | 买家 | 仅 `CONFIRMED → COMPLETED`，商品置 `SOLD`，双方信用 +2 |
| U10 | 取消订单 | 买卖双方 | 仅未完成订单；商品回到 `ON_SALE`；取消方信用 -1 |
| U11 | 评价 | 买家 | 订单必须 `COMPLETED`，每单一次，评分 1–5，影响卖家信用 |

## 2. 总体架构

```mermaid
flowchart TB
    subgraph Web[表现层]
        H[index.html 单页]
    end
    subgraph API[接口层]
        AC[AuthController]
        IC[ItemController]
        OC[OrderController]
        RC[ReviewController]
        UC[UserController]
    end
    subgraph Sec[安全层]
        AI[AuthInterceptor]
        CR[CurrentUserArgumentResolver]
        TS[TokenService]
        PH[PasswordHasher]
    end
    subgraph Domain[业务层]
        AS[AuthService]
        IS[ItemService]
        OS[OrderService]
        SM[OrderStatusMachine]
        RS[ReviewService]
    end
    subgraph Data[数据层]
        UR[UserRepository]
        IR[ItemRepository]
        OR[OrderRepository]
        RR[ReviewRepository]
        DB[(H2/MySQL)]
    end
    H --> API
    API --> AI
    AI --> CR
    AI --> TS
    API --> Domain
    Domain --> Data
    Data --> DB
    PH --> AS
```

依赖方向单向向下：接口层不直接碰 Repository，业务层不感知 HTTP。事务边界全部落在 Service 的公有方法上。

## 3. 数据模型

| 表 | 主要字段 | 约束与索引 |
|---|---|---|
| `users` | id, username, password_hash, nickname, campus, contact, credit_score, role, created_at | `username` 唯一；credit_score 默认 100 |
| `items` | id, seller_id, title, description, price_cents, category, condition_grade, status, view_count, created_at, updated_at, version | `seller_id`、`status`、`created_at` 组合索引（检索用）；version 乐观锁 |
| `trade_orders` | id, item_id, buyer_id, seller_id, price_cents, status, cancel_reason, created_at, updated_at | `buyer_id`、`seller_id` 索引；“我的订单”查询 |
| `reviews` | id, order_id, reviewer_id, target_id, rating, comment, created_at | `(order_id, reviewer_id)` 唯一，防重复评价 |

金额使用 `long price_cents`（分）避免浮点误差；时间使用 UTC 存储，前端按 epoch 毫秒展示。

## 4. 鉴权设计

令牌格式：`base64url(uid|exp|nonce) + "." + base64url(HMAC-SHA256(secret, payload))`，TTL 默认 7 天。

```mermaid
sequenceDiagram
    participant U as 客户端
    participant I as AuthInterceptor
    participant T as TokenService
    participant R as UserRepository
    U->>I: Authorization: Bearer <token>
    I->>I: 判定路径是否公开
    I->>T: verify(token)
    T->>T: 拆分 payload/signature，重算 HMAC，常量时间比较
    T->>T: 校验 exp
    T-->>I: userId
    I->>R: findById(userId)
    R-->>I: User
    I->>I: 写入 request attribute currentUser
    I-->>U: 继续执行 Controller
```

放行规则（`AuthInterceptor#isPublic`）：

| 路径 | 方法 | 是否公开 |
|---|---|---|
| `/api/auth/**` | 任意 | 是 |
| `/api/items` | GET | 是 |
| `/api/items/{数字 id}` | GET | 是 |
| 其余 `/api/**` | 任意 | 否 |

失败统一返回 `40100`，不区分“格式错误/签名错误/过期”，仅过期给更友好的文案。

## 5. 口令存储

格式：`pbkdf2$210000$<base64 salt>$<base64 dk>`，盐 16 字节随机，派生 256 bit。
校验用 `MessageDigest.isEqual` 常量时间比较；解析失败按“不匹配”处理而不是抛异常。

## 6. 订单状态机与权限矩阵

```mermaid
stateDiagram-v2
    [*] --> CREATED: 买家下单
    CREATED --> CONFIRMED: 卖家确认
    CREATED --> CANCELLED: 双方取消
    CONFIRMED --> COMPLETED: 买家收货
    CONFIRMED --> CANCELLED: 双方取消
    COMPLETED --> [*]
    CANCELLED --> [*]
```

| 动作 | 允许执行者 | 前置状态 | 副作用 |
|---|---|---|---|
| 下单 | 非卖家 | 商品 ON_SALE | 商品 RESERVED；订单 CREATED |
| 确认 | 卖家 | CREATED | 无 |
| 收货 | 买家 | CONFIRMED | 商品 SOLD；双方信用 +2 |
| 取消 | 买家或卖家 | CREATED/CONFIRMED | 商品回 ON_SALE；取消方信用 -1 |
| 评价 | 买家 | COMPLETED | 卖家信用 += (rating-3)，限 [0,150] |

非法迁移由 `OrderStatusMachine` 抛 `40900`，Service 不自行判断状态合法性。

## 7. 并发控制

```mermaid
sequenceDiagram
    participant B1 as 买家1
    participant B2 as 买家2
    participant S as OrderService
    participant DB as DB
    B1->>S: create(itemId)
    S->>DB: SELECT ... FOR UPDATE（持锁）
    DB-->>S: status=ON_SALE
    S->>DB: UPDATE status=RESERVED
    B2->>S: create(itemId)
    S->>DB: SELECT ... FOR UPDATE（等待）
    DB-->>S: status=RESERVED
    S-->>B2: 409 商品已被预订
```

实现：`ItemRepository#findByIdForUpdate` 使用 `@Lock(PESSIMISTIC_WRITE)`；`Item` 同时保留 `@Version`，在无锁路径写入时兜底。

## 8. 错误码

| code | HTTP | 含义 |
|---|---|---|
| 0 | 200 | 成功 |
| 40001 | 400 | 参数不合法（校验失败） |
| 40100 | 401 | 未登录/令牌无效/过期 |
| 40300 | 403 | 越权（非卖家、非买家、非交易方） |
| 40400 | 404 | 资源不存在 |
| 40900 | 409 | 状态冲突（重复下单、非法迁移、重复评价） |
| 50000 | 500 | 未预期异常（日志记录，响应不含堆栈） |

## 9. 安全设计

| 威胁 | 防护 |
|---|---|
| SQL 注入 | 全部通过 JPA/Criteria 参数绑定，无字符串拼接 SQL |
| 越权修改商品 | `requireOwned` 校验 seller_id |
| 越权操作订单 | confirm/complete/cancel 分别校验角色 |
| 口令泄露 | 只存 PBKDF2 摘要；DTO 不含 passwordHash |
| 令牌伪造 | HMAC-SHA256 签名 + 常量时间比较 |
| XSS | 前端 `escapeHtml` 统一转义后再插入 DOM |
| 错误信息泄露 | 500 响应固定文案，堆栈只进日志 |

未覆盖：登录失败限流、令牌主动撤销（列入后续工作）。

## 10. 关键取舍

| 决策点 | 选择 | 理由 | 代价 |
|---|---|---|---|
| 安全框架 | 自研拦截器 | 代码可解释、原创性明确 | 失去 Spring Security 的现成能力 |
| 令牌 | 自定义 HMAC | 零依赖 | 无黑名单/撤销机制 |
| 数据库 | H2 文件库（默认）+ MySQL profile | 评分环境零配置可跑 | H2 与 MySQL 行为差异需说明 |
| 前端 | 原生 HTML、CSS 和 JavaScript | 和应用同源提供，无独立构建步骤 | 页面状态与本地化由原生 JavaScript 管理 |
| 分页 | 服务端分页 | 真实数据量下必要 | 前端暂未接分页控件（见局限） |

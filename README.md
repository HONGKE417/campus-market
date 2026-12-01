# 河阳校园集市

**简体中文** · [한국어](README.ko.md)

2026 学年度第二学期 Java 程序设计期末项目 · 장위펑（HONGKE417）

面向大邱加图立大学晓星校区（河阳）的校园二手交易项目。学生可以创建集市账号、浏览和发布闲置商品、下单并线下交接。订单确认、收货、取消和评价由后端记录。

[韩语演示视频（YouTube）](https://youtu.be/jsY5pHbdSlc) · [韩语提交正文](SUBMISSION.ko.md)

![晓星校区注册页](docs/images/register-ko.png)

## 运行

需要 JDK 21。仓库自带 Maven Wrapper，默认使用 H2 文件数据库。

```powershell
git clone https://github.com/HONGKE417/campus-market.git
cd campus-market
.\mvnw.cmd spring-boot:run
```

Linux 或 macOS 使用 `./mvnw spring-boot:run`。打开 [集市首页](http://localhost:8080/) 或 [注册页](http://localhost:8080/register.html)。默认演示数据库首次初始化时会创建 `stu_li`、`stu_wang`、`stu_zhao`，密码均为 `123456`。

## 功能与接口

| 功能 | 实现 |
|---|---|
| 注册与登录 | 独立的集市账号。注册页默认韩语，可切换中文，新账号默认关联晓星校区。 |
| 商品 | 浏览、分类和关键词搜索、发布和下单可在网页操作。商品修改与下架通过 API 提供。 |
| 订单 | API 提供卖家确认、买家收货、交易双方取消及订单查询。订单状态机控制合法迁移，下单时锁定商品行。 |
| 信用与评价 | 完成交易、取消和评价会触发信用分调整。个人资料显示分数和等级。 |

主要接口位于 `/api/auth`、`/api/users`、`/api/items`、`/api/orders` 和 `/api/reviews`。可复现的请求和结果见[运行与结果](docs/05-results.md)。校区名称、地址及注册页地标依据[学校官方校园指南](https://dcu.cu.ac.kr/introduction/campus/hyoseong)。

## 架构与测试

浏览器中的 HTML、CSS 和 JavaScript 通过 REST API 访问 Spring Boot 4.2。Java 后端由 Controller、Service 和 Repository 分层，JPA 管理数据持久化。密码使用带随机盐的 PBKDF2 存储，鉴权令牌使用 HMAC-SHA256 签名。

Windows 运行 `.\mvnw.cmd -B clean verify`，Linux 或 macOS 运行 `./mvnw -B clean verify`。测试覆盖账号注册、口令和令牌、订单状态迁移、顺序重复下单拦截、取消后的扣分持久化，以及信用分边界。

## 课程报告

| 文档 | 内容 |
|---|---|
| [01 选题理由](docs/01-topic-rationale.md) | 校园问题、使用场景与课程知识 |
| [02 相关研究](docs/02-related-work.md) | 同类服务和备选方案 |
| [03 程序设计](docs/03-design.md) | 需求、数据结构、订单与事务 |
| [04 程序实现](docs/04-implementation.md) | 主要模块及代码路径 |
| [05 运行与结果](docs/05-results.md) | 运行环境、测试、接口与注册页 |
| [06 分析与讨论](docs/06-analysis.md) | 一致性分析、性能和适用范围 |
| [07 参考文献](docs/07-references.md) | 技术资料与校区信息来源 |
| [08 附录](docs/08-appendix.md) | 个人贡献、AI 协作与行数统计 |

项目作者提交了信用分策略初稿。可运行版本由作者与 AI 协作完成。贡献范围和占比口径见[附录](docs/08-appendix.md)，外部依赖见[第三方说明](THIRD_PARTY.md)。

[MIT 许可证](LICENSE) © 2026 장위펑

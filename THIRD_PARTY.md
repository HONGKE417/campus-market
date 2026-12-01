# 第三方组件与参考来源说明

本项目的业务代码由作者与 AI 协作完成，参与范围见[附录](docs/08-appendix.md)。下表列出构建与运行所依赖的第三方组件和设计参考资料。

## 一、运行时与构建依赖

| 组件 | 版本 | 用途 | 许可证 | 是否修改 |
|---|---|---|---|---|
| Spring Boot | 4.2.0 | 应用框架、自动配置、依赖管理 | Apache-2.0 | 否 |
| Spring Framework（Web MVC / Data JPA） | 随 Spring Boot 4.2.0 | HTTP 路由、依赖注入、事务 | Apache-2.0 | 否 |
| Hibernate ORM | 随 Spring Boot 4.2.0 | JPA 实现 | LGPL-2.1 | 否 |
| H2 Database | 随 Spring Boot 4.2.0 | 本地演示数据库 | MPL-2.0 | 否 |
| MySQL Connector/J | 随 Spring Boot 4.2.0 | 可选 MySQL 驱动 | GPL-2.0 with FOSS exception | 否 |
| Maven Wrapper | 3.x | 构建脚本自举 | Apache-2.0 | 否 |

以上依赖通过 `pom.xml` 声明，未复制其源码进仓库。

## 二、测试依赖

| 组件 | 用途 | 许可证 |
|---|---|---|
| JUnit 5（Jupiter） | 单元测试与集成测试 | EPL-2.0 |
| Spring Boot Test | 测试上下文与断言支持 | Apache-2.0 |

## 三、仅参考设计思想、未复制代码的资料

| 资料 | 参考点 | 对应文档 |
|---|---|---|
| RFC 7519 (JSON Web Token) | 令牌“载荷 + 签名”的结构思路；本项目用 `uid\|exp\|nonce` 自定义载荷，未引入 JWT 库 | docs/03-design.md §4 |
| OWASP Password Storage Cheat Sheet | PBKDF2 参数选择与盐的使用 | docs/03-design.md §5 |
| OWASP Top 10 (2021) | 越权访问、注入、敏感信息泄露的防护检查清单 | docs/06-analysis.md §2 |
| Spring Framework 官方文档 | 拦截器、参数解析器、事务边界的标准用法 | docs/04-implementation.md |
| 《高性能 MySQL》第 6 章 | 行锁与隔离级别对超卖的影响分析 | docs/06-analysis.md §3 |

## 四、代码引用标注规则

若某段代码参考了外部实现，必须在代码上方写明 `// [Ref-n] 参考自 ...`，编号与 `docs/07-references.md` 一致。
当前仓库中带外部源码引用标注的位置：无。

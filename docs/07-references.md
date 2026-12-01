# 07 参考文献

访问日期均为 2026-12-01。标注 `[Ref-n]` 的条目与代码注释中的编号对应；当前业务代码未复制任何外部实现，仅参考设计思想。

1. Spring Boot Reference Documentation, 4.2.x. https://docs.spring.io/spring-boot/ （构建、配置、测试支持）
2. Spring Framework Reference Documentation, 7.1.x. https://docs.spring.io/spring-framework/reference/ （拦截器、参数解析器、事务）
3. Spring Data JPA Reference Documentation. https://docs.spring.io/spring-data/jpa/reference/ （Repository、Specification、锁）
4. Jakarta Persistence 3.2 Specification. https://jakarta.ee/specifications/persistence/3.2/
5. Hibernate ORM User Guide. https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html
6. RFC 7519: JSON Web Token (JWT), IETF, 2015. https://www.rfc-editor.org/rfc/rfc7519 [Ref-1]（令牌“载荷+签名”结构参考）
7. RFC 8018: PKCS #5: Password-Based Cryptography Specification v2.1, IETF, 2017. https://www.rfc-editor.org/rfc/rfc8018 [Ref-2]（PBKDF2 参数）
8. OWASP Password Storage Cheat Sheet. https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html [Ref-3]（迭代次数与盐的建议）
9. OWASP Top 10:2021. https://owasp.org/Top10/ [Ref-4]（安全自查清单）
10. H2 Database Engine Documentation. https://h2database.com/html/main.html （文件库连接串、控制台）
11. MySQL 8.4 Reference Manual, InnoDB Locking. https://dev.mysql.com/doc/refman/8.4/en/innodb-locking.html （行锁与隔离级别）
12. Microsoft. MDN Web Docs: Fetch API. https://developer.mozilla.org/docs/Web/API/Fetch_API （前端请求实现）
13. Fowler, M. Patterns of Enterprise Application Architecture. Addison-Wesley, 2002. （分层、Repository 模式）
14. Gamma, E. et al. Design Patterns: Elements of Reusable Object-Oriented Software. Addison-Wesley, 1994. （状态机、拦截器链的动机）
15. Schwartz, B. et al. 高性能 MySQL（第 4 版）. 电子工业出版社. （锁与索引对并发写入的影响）
16. Oracle. Java Platform, Standard Edition 21 API Specification. https://docs.oracle.com/en/java/javase/21/docs/api/ （`Mac`、`PBEKeySpec`、`MessageDigest`）
17. 大邱加图立大学。[晓星校区官方指南](https://dcu.cu.ac.kr/introduction/campus/hyoseong)（校区名称、地址、建筑编号与河阳站）

## 引用规范说明

- `[Ref-n]` 标记对应的技术参考资料。第三方组件和许可证见[第三方说明](../THIRD_PARTY.md)。

# 规则设计文档

## 设计原则

1. **补生态空白而非重复已有规则**：Semgrep 官方规则已覆盖 JDBC/JPA/Hibernate SQL 注入，但未覆盖 MyBatis/MyBatis-Plus 特定 API。本规则集聚焦于 MyBatis-Plus 生态和国内 Java 项目常见安全问题。

2. **低误报率优先**：每条规则使用具体的 API 名称和方法签名匹配，避免过度泛化导致的误报。

3. **可操作的消息**：每条规则的 message 包含问题描述、风险原因和修复建议。

4. **CWE/OWASP 映射**：每条规则映射到对应的 CWE 编号和 OWASP Top 10 分类。

## 规则覆盖范围

### 与现有规则对比

| 检测场景 | 官方规则覆盖 | 本规则集 |
|---------|------------|---------|
| JDBC SQL 注入 | ✅ `java.lang.security.audit` | - |
| JPA/Hibernate SQL 注入 | ✅ `java.lang.security.audit` | - |
| MyBatis `${}` XML 注入 | ❌ 无覆盖 | ✅ |
| MyBatis-Plus `last()` 注入 | ❌ 无覆盖 | ✅ |
| MyBatis-Plus `apply()` 注入 | ❌ 无覆盖 | ✅ |
| MyBatis-Plus 条件拼接注入 | ❌ 无覆盖 | ✅ |
| CORS wildcard 配置 | ⚠️ 有限覆盖 | ✅（更全面的模式） |
| CSRF 禁用检测 | ✅ `spring-csrf-disabled` | ✅（增强：支持 properties + legacy DSL） |
| TLS 证书校验绕过 | ⚠️ MongoDB 特定规则 | ✅（通用 Java 版本） |
| 控制器权限缺失 | ⚠️ 有限覆盖 | ✅（更精确的注解匹配） |
| 敏感日志输出 | ⚠️ 社区规则 | ✅ |

## 误报分析

### 已知误报场景

1. **`mybatis-plus-last-user-input`**：当 `last()` 参数虽然是变量但来自内部常量（如 `private static final String`），仍会告警。这是有意设计，因为即使内部常量拼接 SQL 也不推荐。

2. **`controller-permission-missing`**：GET 方法不会被标记，但某些 GET 操作也可能是状态变更接口。这是权衡，提供了低误报但可能漏报。

3. **`sensitive-info-logging`**：变量名为 `password` 的字段可能不总是密码（如 `passwordEncoder`），会作为审计告警。

### 漏报分析

1. **`mybatis-dollar-sql-injection`**：使用 `pattern-regex` 跨行匹配可能遗漏复杂 XML 结构。
2. **Taint 追踪**：规则基于模式匹配（pattern matching），不做完整的数据流污点追踪。能检测直接的模式但无法追踪跨函数的数据流。

## 后续改进方向

- 增加 DataFlow/taint 模式规则增强跨函数 SQL 注入检测
- 增加 Spring Cloud Gateway 相关安全规则
- 增加 Shiro/Sa-Token 权限框架的检测
- 提供 SARIF 格式扫描报告输出

# 误报与漏报分析

## 已知误报场景

### 1. `mybatis-plus-apply-user-input` — 安全的 `apply()` 使用

当 `apply()` 参数虽然是变量但经过充分校验时，仍会告警。

```java
// 误报示例：findInSet 内部虽然使用模板替换，但如果有 SQL 转义则是安全的
.apply(MyBatisUtils.findInSet("websites", website))
```

**处理**: 应审查 `findInSet` 是否做了足够的 SQL 转义。若已转义则忽略；若未转义则是真实问题。

### 2. `controller-permission-missing` — 基于会话的访问控制

Controller 方法通过 `getLoginUserId()` 等会话方法获取当前用户身份，而非注解。

```java
// 误报示例：通过会话隐式控制访问
@PutMapping("/update")
public Result updateUser(...) {
    userService.updateUserProfile(getLoginUserId(), reqVO); // 从会话获取用户 ID
}
```

**处理**: 可以添加 `@PreAuthorize("isAuthenticated()")` 作为显式声明。

### 3. `spring-csrf-disabled` — 无状态 JWT API

```java
// 误报示例：JWT 无状态 API 不需要 CSRF
http.csrf().disable() // 关闭跨站请求防护及不使用session
```

**处理**: JWT + 无 Session 架构下 CSRF 关闭是合理设计。有注释说明时判定为误报。

### 4. `sensitive-info-logging` — 非日志上下文

日志变量名包含敏感字段但实际不在日志语句中。

```java
// 误报示例：passwordEncoder.encode(...) 被误匹配为 log.error(...)
passwordEncoder.encode(user.getPassword())
```

**修复**: 已在规则中限制 `$LOGGER` 变量名为 `log|logger|LOG|LOGGER|Log`，大幅降低此类误报。

## 漏报分析

### 1. 跨方法的 SQL 注入

规则基于语法模式匹配，不追踪数据流。以下场景可能漏报：

```java
// 漏报：用户输入通过多层方法调用间接传入
String sql = buildOrderByClause(request.getParameter("order"));
wrapper.last(sql); // 规则能检测 (last 参数不是字面量)，但无法追踪 sql 变量的来源
```

规则会告警（因为 last 参数非字面量），但无法判断是否来自用户输入。

### 2. Lambda 表达式中的敏感日志

```java
// 漏报：Lambda 内部使用敏感字段
list.forEach(user -> log.info("user: {}", user.getPassword()));
```

`$LOGGER.$LEVEL(... + $OBJ.getPassword())` 匹配不到 Lambda 中的字符串模板。

### 3. 非标准 Logger 命名

如果项目使用非标准日志变量名（如 `myLogger`、`auditLog` 等），`sensitive-info-logging` 规则会漏报。

## 误报率评估

| 规则 | 预估误报率 | 说明 |
|------|----------|------|
| mybatis-dollar-sql-injection | 低 | `${}` 在任何情况下都不参数化 |
| mybatis-plus-last-user-input | 中 | 内部常量也会告警 |
| mybatis-plus-apply-user-input | 中 | 需要人工判断变量是否已转义 |
| mybatis-plus-dynamic-sql-concat | 低 | 字符串拼接始终有风险 |
| spring-cors-wildcard | 低 | `"*"` 匹配精确 |
| spring-csrf-disabled | 中 | 需判断是否 JWT 无状态架构 |
| controller-permission-missing | 高 | 很多会话级访问控制无需注解 |
| tls-hostname-verifier-disabled | 低 | 始终返回 true 几乎总是有意的 |
| tls-trust-all-certificates | 低 | 空方法体 X509TrustManager 几乎总是有意的 |
| sensitive-info-logging | 中 | 变量名包含敏感词但不一定是密码 |

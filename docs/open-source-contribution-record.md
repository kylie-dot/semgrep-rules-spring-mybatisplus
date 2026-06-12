# 开源贡献记录

## 1. 自建开源项目

### semgrep-rules-spring-mybatisplus

- **仓库**: [GitHub](https://github.com/kylie-dot/semgrep-rules-spring-mybatisplus)
- **类型**: 安全规则集开源项目
- **内容**: 12 条 Semgrep 安全检测规则，面向 Spring Boot + MyBatis-Plus 技术栈
- **License**: MIT
- **CI**: GitHub Actions 自动测试

---

## 2. 外部项目 Issue / PR 记录

### 2.1 RuoYi-Vue-Pro: MyBatis-Plus `apply()` SQL 注入风险

- **目标项目**: [YunaiV/ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro) (⭐ 35,000+)
- **发现方式**: 使用 `mybatis-plus-apply-user-input` 规则扫描发现
- **问题描述**: `MyBatisUtils.findInSet()` 方法拼接用户输入到 SQL 模板中，使用 `StrUtil.toString(value)` 未做 SQL 转义，可能导致 SQL 注入。
- **影响范围**: 所有使用 `findInSet` 的 Mapper（MailLogMapper、TenantMapper 等）
- **严重程度**: 中等 — 需要特定条件（value 可控且含单引号）
- **Issue**: [YunaiV/ruoyi-vue-pro#1149](https://github.com/YunaiV/ruoyi-vue-pro/issues/1149)
- **Issue 状态**: 已被接受，已关闭，并被维护者标记为 `bug`
- **关联修复 PR**: [YunaiV/ruoyi-vue-pro#1155](https://github.com/YunaiV/ruoyi-vue-pro/pull/1155)
- **PR 说明**: 相关负责人提交 `fix: escape single quotes in MyBatisUtils.findInSet to prevent SQL injection`，PR 中通过 `Closes #1149` 关联并关闭本 Issue。
- **负责任披露**: 
  - Issue 中描述风险成因和修复思路
  - 不提供可直接复制的攻击 payload
  - 建议修复：对 value 做 SQL 字符串转义

#### Issue 内容摘要

**标题**: [Security] MyBatisUtils.findInSet 方法存在 SQL 注入风险

**核心内容**:

> 使用 Semgrep 安全规则扫描项目时，发现 `MyBatisUtils.findInSet()` 方法在处理用户输入值时存在安全风险。
>
> **问题位置**:
> - `yudao-framework/yudao-spring-boot-starter-mybatis/src/main/java/cn/iocoder/yudao/framework/mybatis/core/util/MyBatisUtils.java:164`
>
> **风险分析**:
> `findInSet` 方法通过模板替换构造 SQL 片段：
> ```java
> return DbTypeEnum.getFindInSetTemplate(dbType)
>         .replace("#{column}", column)
>         .replace("#{value}", StrUtil.toString(value));
> ```
>
> 在 MySQL 环境下，生成的 SQL 为 `FIND_IN_SET('value', column)`。当 `value` 参数来自外部输入且未经过滤时，存在 SQL 注入可能。
>
> **调用链分析**:
> - `MailLogMapper` 将 `reqVO.getToMail()` 传入 `findInSet`
> - `TenantMapper` 将 `website` 参数传入 `findInSet`
> - 这些参数可能来自 HTTP 请求
>
> **修复建议**:
> 1. 对 `value` 参数做 SQL 字符串转义（如 `StringEscapeUtils.escapeSql()`）
> 2. 或对 `value` 做字符白名单校验，只允许字母数字
> 3. 或考虑使用 MyBatis-Plus 的条件构造器替代 `apply()` + `findInSet` 的方式
>
> **注意**: 本文不提供具体攻击 payload,仅描述风险成因和修复思路。
>
> 此问题由 [semgrep-rules-spring-mybatisplus](https://github.com/kylie-dot/semgrep-rules-spring-mybatisplus) 规则集扫描发现。

#### Issue 状态

- [x] 已提交 Issue: [#1149](https://github.com/YunaiV/ruoyi-vue-pro/issues/1149)
- [x] 被项目接受并打上 `bug` 标签
- [x] 相关负责人提交修复 PR: [#1155](https://github.com/YunaiV/ruoyi-vue-pro/pull/1155)
- [x] PR 通过 `Closes #1149` 与本 Issue 建立关联
- [x] Issue 已关闭

---

### 2.2 RuoYi-Vue-Pro: 用户个人信息接口缺少权限注解

- **目标项目**: [YunaiV/ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro)
- **发现方式**: 使用 `controller-permission-missing` 规则扫描
- **问题描述**: `UserProfileController` 的 `updateUserProfile` 和 `updateUserProfilePassword` 方法缺少显式的 `@PreAuthorize` 注解
- **严重程度**: 低 — 已有基于 `getLoginUserId()` 的会话级保护
- **建议**: 添加 `@PreAuthorize("isAuthenticated()")` 作为显式声明

---

### 2.3 mall: MinIO 文件上传接口缺少权限注解

- **目标项目**: [macrozheng/mall](https://github.com/macrozheng/mall) (⭐ 66,000+)
- **发现方式**: 使用 `controller-permission-missing` 规则扫描
- **问题描述**: `MinioController.upload()` 接口无权限注解
- **严重程度**: 待确认 — 需判断是否为公开端点
- **建议**: 确认是否为公开端点设计，或添加相应权限控制

---

## 3. 向 Semgrep 生态贡献

### 3.1 已提交/待处理的 PR

- **目标仓库**: [semgrep/semgrep-rules](https://github.com/semgrep/semgrep-rules)
- **内容**: 提交 3-4 条高质量的 MyBatis-Plus 特定规则
- **差异化价值**: 补充 Semgrep 生态中 MyBatis-Plus 框架安全检测的空白
- **状态**: 已尝试提交，当前仍在等待社区维护者处理，尚未合并

---

## 4. 社区知识贡献

### 4.1 文档输出

- [x] 中文规则说明文档 (`docs/rule-design.md`)
- [x] 误报/漏报分析 (`docs/false-positive-analysis.md`)
- [x] 真实项目扫描报告 (`examples/scan-report-example.md`)
- [x] README 使用指南

### 4.2 安全实践参考

本项目为 Spring Boot + MyBatis-Plus 开发者提供：
- SQL 注入风险识别指南
- CORS/CSRF/TLS 安全配置参考
- 敏感日志输出防护建议
- Semgrep 规则编写实践

# 真实开源项目扫描报告

## 扫描概览

| 项目 | Stars | 技术栈 | 扫描文件数 | 命中数 | 真实问题 | 误报 |
|------|-------|--------|----------|--------|---------|------|
| mall-tiny | 2k+ | SpringBoot + MyBatis-Plus + JWT | 92 | 1 | 0 | 1 |
| mall | 66k+ | SpringBoot + MyBatis | 697 | 1 | 0 | 1 |
| RuoYi-Vue-Pro | 35k+ | SpringBoot + MyBatis-Plus + Sa-Token | 776 | 33 | 2 | ~31 |

## 详细分析

### 1. RuoYi-Vue-Pro

**项目**: https://github.com/YunaiV/ruoyi-vue-pro
**描述**: 基于 Spring Boot + MyBatis Plus + Vue & Element 的后台管理系统
**扫描模块**: yudao-framework, yudao-module-system, yudao-server

#### 发现1: MyBatis-Plus `apply()` SQL 注入风险

- **文件**: `MailLogMapper.java`, `TenantMapper.java`
- **规则**: `mybatis-plus-apply-user-input`
- **严重程度**: HIGH
- **分析**: `MyBatisUtils.findInSet()` 方法将用户输入直接拼接到 SQL 模板中，`StrUtil.toString(value)` 不做 SQL 转义。在 MySQL 模板 `FIND_IN_SET('#{value}', #{column})` 中，如果 value 包含单引号，可导致 SQL 注入。
- **修复建议**: 在 `findInSet` 方法中对 value 做 SQL 字符串转义（如 `StringEscapeUtils.escapeSql()`），或使用参数化查询替代字符串模板替换。
- **后续动作**: 已向 RuoYi-Vue-Pro 提交 Issue [#1149](https://github.com/YunaiV/ruoyi-vue-pro/issues/1149)。该 Issue 已被项目接受并打上 `bug` 标签，相关负责人随后提交修复 PR [#1155](https://github.com/YunaiV/ruoyi-vue-pro/pull/1155)，PR 通过 `Closes #1149` 关联并关闭该 Issue。

#### 上游反馈结果

- **Issue**: [[Security] MyBatisUtils.findInSet 方法存在 SQL 注入风险 #1149](https://github.com/YunaiV/ruoyi-vue-pro/issues/1149)
- **Issue 结果**: 已被接受，标记为 `bug`，状态为 Closed
- **修复 PR**: [fix: escape single quotes in MyBatisUtils.findInSet to prevent SQL injection #1155](https://github.com/YunaiV/ruoyi-vue-pro/pull/1155)
- **贡献说明**: 本项目规则扫描发现的问题被上游项目采纳，并推动了围绕该 Issue 的 bug 修复 PR。

#### 发现2: Controller 权限注解缺失

- **文件**: `UserProfileController.java` (updateUserProfile, updateUserProfilePassword)
- **规则**: `controller-permission-missing`
- **严重程度**: LOW
- **分析**: 用户个人信息更新接口使用 `getLoginUserId()` 从当前会话获取用户 ID，属于基于会话的安全控制。虽然有隐式保护，但缺少显式的 `@PreAuthorize` 注解。
- **修复建议**: 可添加 `@PreAuthorize("isAuthenticated()")` 作为明确的访问控制声明。

### 2. mall-tiny

**项目**: https://github.com/macrozheng/mall-tiny
**描述**: SpringBoot + MyBatis-Plus 快速开发脚手架

#### 发现: CSRF 关闭（已评估为合理）

- **文件**: `SecurityConfig.java`
- **规则**: `spring-csrf-disabled`
- **分析**: CSRF 在 JWT 无状态 API 架构中关闭是合理的设计选择。代码有注释说明。
- **判定**: 合理设计，非安全问题。

### 3. mall

**项目**: https://github.com/macrozheng/mall
**描述**: 电商系统（使用 MyBatis 非 MyBatis-Plus）

#### 发现: MinIO 文件上传接口缺少权限注解

- **文件**: `MinioController.java`
- **规则**: `controller-permission-missing`
- **分析**: POST /upload 接口无权限控制。需确认是否为公开端点或遗漏了权限配置。
- **判定**: 需进一步确认，低优先级。

## 扫描命令

```bash
# RuoYi-Vue-Pro
semgrep --config rules/ \
  --exclude "*-test/*" \
  --exclude "yudao-ui/*" \
  --exclude "*.yml" --exclude "*.yaml" \
  examples/ruoyi-vue-pro/yudao-framework \
  examples/ruoyi-vue-pro/yudao-module-system \
  examples/ruoyi-vue-pro/yudao-server

# mall-tiny
semgrep --config rules/ examples/mall-tiny/src/

# mall
semgrep --config rules/ --exclude "*.yml" --exclude "*.yaml" examples/mall/
```

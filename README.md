# Semgrep Rules for Spring Boot + MyBatis-Plus Security

[![Semgrep Rule Test](https://github.com/kylie-dot/semgrep-rules-spring-mybatisplus/actions/workflows/semgrep-test.yml/badge.svg)](https://github.com/kylie-dot/semgrep-rules-spring-mybatisplus/actions/workflows/semgrep-test.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

面向 **Spring Boot + MyBatis-Plus** 技术栈的 Semgrep 安全检测规则集。覆盖 SQL 注入、CORS 配置错误、CSRF 防护缺失、TLS 证书校验绕过、敏感信息日志泄露和权限注解缺失等常见安全问题。

## 规则列表

| 规则 ID | 检测内容 | 严重度 | CWE |
|---------|---------|--------|-----|
| `mybatis-dollar-sql-injection` | MyBatis Mapper XML 中使用 `${}` 字符串替换 | ERROR | CWE-89 |
| `mybatis-plus-last-user-input` | MyBatis-Plus `last()` 方法接收非字面量参数 | ERROR | CWE-89 |
| `mybatis-plus-apply-user-input` | MyBatis-Plus `apply()` 方法接收非字面量参数 | ERROR | CWE-89 |
| `mybatis-plus-dynamic-sql-concat` | QueryWrapper 条件方法中使用字符串拼接 | WARNING | CWE-89 |
| `spring-cors-wildcard` | CORS 配置允许任意来源 `"*"` | WARNING | CWE-942 |
| `spring-csrf-disabled` | Spring Security 禁用 CSRF 保护 | WARNING | CWE-352 |
| `controller-permission-missing` | 管理类 Controller 状态变更方法缺少权限注解 | WARNING | CWE-862 |
| `tls-hostname-verifier-disabled` | TLS HostnameVerifier 始终返回 true | ERROR | CWE-295 |
| `tls-trust-all-certificates` | X509TrustManager 实现为空操作（信任所有证书） | ERROR | CWE-295 |
| `sensitive-info-logging-field` | 日志输出中包含敏感字段 | WARNING | CWE-532 |
| `sensitive-info-logging-getter` | 日志输出中调用敏感字段的 getter 方法 | WARNING | CWE-532 |

## 快速开始

### 前置要求

- Semgrep >= 1.0 (`pipx install semgrep`)

### 运行规则检测

```bash
# 克隆仓库
git clone https://github.com/kylie-dot/semgrep-rules-spring-mybatisplus.git
cd semgrep-rules-spring-mybatisplus

# 扫描测试样例
semgrep --config rules/ tests/

# 扫描你的项目
semgrep --config rules/ /path/to/your/spring-boot-project/
```

### 使用脚本运行

```bash
# Linux / macOS / WSL
bash scripts/run.sh

# 扫描指定项目
bash scripts/run.sh /path/to/target/

# Windows PowerShell
.\scripts\run.ps1

# Docker
bash scripts/run-docker.sh
```

### 使用 Semgrep Registry（推荐）

规则集计划提交到 Semgrep Registry，之后可直接：

```bash
semgrep --config p/spring-mybatisplus-security .
```

## 规则详细说明

### SQL 注入相关

#### `mybatis-dollar-sql-injection`

检测 MyBatis Mapper XML 中使用 `${}` 进行的字符串替换。

```xml
<!-- 危险: ${} 是字符串替换，不做参数化 -->
<select id="getUser" resultType="User">
    SELECT * FROM users WHERE name = '${name}'
</select>

<!-- 安全: #{} 使用 PreparedStatement 参数化 -->
<select id="getUser" resultType="User">
    SELECT * FROM users WHERE name = #{name}
</select>
```

#### `mybatis-plus-last-user-input`

检测 MyBatis-Plus QueryWrapper 的 `last()` 方法接收非字面量参数。

```java
// 危险: last() 参数来自变量，可能包含用户输入
wrapper.last("ORDER BY " + sortField);

// 安全: last() 使用硬编码字面量
wrapper.last("ORDER BY create_time DESC");
```

#### `mybatis-plus-apply-user-input`

检测 `apply()` 方法拼接非字面量参数。

```java
// 危险: apply() 使用变量拼接
wrapper.apply("status = " + userStatus);

// 安全: apply() 使用硬编码 SQL 片段
wrapper.apply("status = 1");
```

#### `mybatis-plus-dynamic-sql-concat`

检测 QueryWrapper 条件方法中动态拼接列名/表名。

```java
// 危险: 列名动态拼接，若来自用户输入可导致注入
wrapper.orderByAsc(userInput + " ASC");

// 安全: 使用固定列名
wrapper.orderByAsc("create_time");
```

### 访问控制相关

#### `controller-permission-missing`

检测 Controller 中 POST/PUT/DELETE/PATCH 方法缺少权限注解。

```java
// 危险: 状态变更接口无权限控制
@PostMapping("/delete")
public String deleteUser(@PathVariable Long id) { ... }

// 安全: 添加了 @PreAuthorize
@PreAuthorize("hasRole('ADMIN')")
@PostMapping("/delete")
public String deleteUser(@PathVariable Long id) { ... }
```

### TLS / 网络安全

#### `tls-hostname-verifier-disabled`

检测 HostnameVerifier 始终返回 true 的实现。

#### `tls-trust-all-certificates`

检测 X509TrustManager 空操作实现。

### 信息泄露

#### `sensitive-info-logging-*`

检测日志输出中包含 password、token、secret、credential 等敏感字段。

## 目录结构

```
.
├── README.md
├── LICENSE
├── CONTRIBUTING.md
├── rules/                  # Semgrep 规则 YAML 文件
├── tests/                  # Java 测试样例
├── scripts/                # 运行脚本 (bash / PowerShell / Docker)
├── docs/                   # 设计文档与贡献记录
├── examples/               # 示例扫描报告
└── .github/workflows/      # GitHub Actions CI
```

## 扫描真实项目

我们使用此规则集扫描了多个真实的 Spring Boot + MyBatis-Plus 开源项目。
详见 `docs/open-source-contribution-record.md`。

### 上游项目反馈

使用 `mybatis-plus-apply-user-input` 规则扫描 RuoYi-Vue-Pro 时，发现 `MyBatisUtils.findInSet()` 在构造 SQL 片段时未对 `value` 做 SQL 字符串转义。该问题已反馈给上游项目：

- Issue: [[Security] MyBatisUtils.findInSet 方法存在 SQL 注入风险 #1149](https://github.com/YunaiV/ruoyi-vue-pro/issues/1149)
- 状态: Issue 已被接受，打上 `bug` 标签并关闭
- 修复 PR: [fix: escape single quotes in MyBatisUtils.findInSet to prevent SQL injection #1155](https://github.com/YunaiV/ruoyi-vue-pro/pull/1155)

该 PR 通过 `Closes #1149` 关联本项目提交的 Issue，说明规则扫描结果推动了上游项目的 bug 修复。

## 开源贡献

本项目本身就是开源贡献的载体。同时我们尝试：

- 向 Semgrep 规则仓库提交 MyBatis-Plus 相关规则 PR（当前仍在等待社区接受）
- 向扫描发现问题的目标项目反馈 Issue，并推动上游修复 PR
- 提供中文安全实践文档

## License

MIT License - 详见 [LICENSE](LICENSE)

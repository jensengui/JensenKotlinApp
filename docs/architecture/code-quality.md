# Code Quality Architecture

本文档描述 JensenKotlinApp 的代码质量体系。

## 1. 工具链

| 工具 | 用途 | 触发方式 |
|------|------|----------|
| ktlint | Kotlin 代码风格检查 | 本地脚本 / CI |
| Android Lint | Android 静态分析 | `lintDebug` / CI |
| R8 | 代码混淆 + 优化 | `assembleRelease` / CI |
| unit tests | 行为正确性 | `test` / CI |

## 2. ktlint

### 为什么选 ktlint

- 专注代码风格（formatting），不涉及语义分析，无 false positive 负担
- 规则基于社区标准（ktlint_official），无需从零配置
- Gradle 插件提供 `ktlintCheck` / `ktlintFormat` 两个清晰任务
- 可通过 `.editorconfig` 统一配置

### 集成方式

`org.jlleitschuh.gradle.ktlint` v14.2.0，通过 root `build.gradle.kts` 的 `subprojects` 统一应用到所有模块。

```bash
# 检查代码风格
./gradlew ktlintCheck

# 自动修复格式问题
./gradlew ktlintFormat
```

### ktlintCheck vs ktlintFormat

| 任务 | 作用 | CI 是否运行 |
|------|------|-------------|
| `ktlintCheck` | 检查代码风格，发现违规时失败 | 是 |
| `ktlintFormat` | 自动修复可修复的格式问题 | 否 |

**CI 只运行 `ktlintCheck`**。`ktlintFormat` 仅在本地使用。

### .editorconfig 配置

```editorconfig
[*.{kt,kts}]
indent_style = space
indent_size = 4
max_line_length = 120
ktlint_standard_function-naming = disabled
```

`function-naming` 已禁用——Compose @Composable 函数使用 PascalCase（如 `AppNavHost()`），与 ktlint_official 的 camelCase 要求冲突。

### 如果 ktlint 报错

1. 运行 `./scripts/quality-format.sh` 自动修复
2. 如果仍有无法自动修复的问题（如 `backing-property-naming`、`no-wildcard-imports`），手动修正
3. 运行 `./scripts/quality-check.sh` 验证通过

### 手动修复的常见问题

| 规则 | 说明 | 修复方式 |
|------|------|----------|
| `no-wildcard-imports` | 禁止 `import org.junit.Assert.*` | 展开为具体 import |
| `backing-property-naming` | `_xxx` 必须有匹配的 `xxx` 属性 | 去掉下划线前缀或添加公开属性 |

## 3. Android Lint

通过 `lintDebug` 运行，已整合在 `ci-check.sh` 中。属于 Android SDK 内置工具，无需额外配置。

## 4. 本地脚本

| 脚本 | 内容 | 用途 |
|------|------|------|
| `quality-check.sh` | `ktlintCheck` | 本地 + CI 代码风格门禁 |
| `quality-format.sh` | `ktlintFormat` | 本地格式修复（CI 不运行） |
| `ci-check.sh` | assembleDebug + test + lintDebug | 本地 + CI 质量门禁 |
| `release-check.sh` | assembleRelease | 本地 + CI R8 编译门禁 |
| `check-forbidden-files.sh` | 禁止文件提交检查 | 本地 + CI 安全门禁 |

## 5. CI 质量门禁顺序

```
check-forbidden-files.sh    # 安全门禁（提交物检查）
  ↓
quality-check.sh            # 代码风格门禁（ktlintCheck）
  ↓
ci-check.sh                 # 编译 + 测试 + lint
  ↓
release-check.sh            # R8 release 编译
```

从快到慢排列：风格检查秒级，编译和测试分钟级，release 构建最长。

## 6. 后续扩展

| 阶段 | 内容 |
|------|------|
| detekt | 语义级静态分析（代码异味、复杂度、潜在 bug） |
| 模块边界检查 | Konsist / ArchUnit 验证分层依赖规则 |
| pre-commit hook | git hook 自动运行 ktlintFormat |
| 自定义 ktlint 规则 | 根据团队风格偏好定制 |
| 代码覆盖率 | JaCoCo + Codecov |

# Stage 20 — Static Analysis / Code Quality

## 目标

接入 ktlint，把 Kotlin 代码风格检查纳入本地脚本和 GitHub Actions CI，形成更完整的工程质量门禁。

## 为什么 Stage 20 先做 ktlint

前 19 个阶段建立了完整的架构、功能、CI 和 release build。但缺少自动化代码风格检查，代码格式依赖开发者自觉和 IDE 设置。ktlint 作为轻量级 Kotlin 代码风格检查工具，接入成本低，规则清晰，适合作为静态分析的第一步。

### 为什么暂不引入 detekt

- detekt 规则集更重，需要逐条评审和定制
- ktlint 只做风格检查，不会产生误报导致开发者困扰
- ktlint 接入完成后，后续阶段可以逐步叠加 detekt 规则

## 文件变更

### 新增（5 个文件）

| 文件 | 说明 |
|------|------|
| `.editorconfig` | ktlint 代码风格配置 |
| `scripts/quality-check.sh` | 本地 ktlintCheck 脚本 |
| `scripts/quality-format.sh` | 本地 ktlintFormat 脚本 |
| `docs/stages/stage-20-static-analysis-code-quality.md` | 本文档 |
| `docs/architecture/code-quality.md` | 代码质量架构文档 |

### 修改（6 个文件）

| 文件 | 说明 |
|------|------|
| `gradle/libs.versions.toml` | 新增 ktlintGradle version + ktlint plugin |
| `build.gradle.kts` | 新增 ktlint plugin alias + subprojects 统一 apply |
| `.github/workflows/android-ci.yml` | CI 加入 quality-check.sh |
| `docs/stages/00-stage-index.md` | 新增 Stage 20 条目和约束 |
| `docs/architecture/ci.md` | 更新 CI 流水线 |
| `README.md` | 小幅更新技术栈和命令章节 |

### 格式化影响（ktlintFormat）

首次运行 ktlintFormat 后，约 110 个文件被重新格式化，变更均为格式调整（缩进、多行表达式换行、尾随逗号、空行）。

受影响的代码分布在所有模块，全部为纯格式变化，不涉及业务逻辑修改。

手动修复的非自动修复问题：
- 3 处 wildcard import 展开为具体 import
- 3 处 test helper 类中的 backing property 重命名（`_session` → `session`）

## 工具选型

采用 `org.jlleitschuh.gradle.ktlint` v14.2.0（Gradle Plugin）。

| 版本 | 说明 |
|------|------|
| ktlint-gradle | 14.2.0 |
| 兼容性 | Gradle 9.x（v14.0.1 适配），Kotlin 2.2.10（最低要求 1.7） |

## Gradle 集成

在 root `build.gradle.kts` 中通过 `subprojects` 统一 apply：

```kotlin
subprojects {
    pluginManager.apply("org.jlleitschuh.gradle.ktlint")
}
```

`build-logic`（included build）不受影响——`subprojects` 不穿越 `includeBuild` 边界。

## .editorconfig 设计

```editorconfig
root = true

[*]
charset = utf-8
end_of_line = lf
insert_final_newline = true
trim_trailing_whitespace = true

[*.{kt,kts}]
indent_style = space
indent_size = 4
max_line_length = 120
ktlint_standard_function-naming = disabled

[*.md]
trim_trailing_whitespace = false
```

`function-naming` 禁用原因：与 Jetpack Compose 的 @Composable PascalCase 命名约定冲突。

`ktlint_code_style = android` 在 ktlint 1.x 中不再是有效值，已移除，使用默认的 `ktlint_official` 风格。

## CI 流程

```
check-forbidden-files.sh    # 提交物检查
  ↓
quality-check.sh            # ktlintCheck（新增）
  ↓
ci-check.sh                 # assembleDebug + test + lintDebug
  ↓
release-check.sh            # assembleRelease
```

## 验证命令

```bash
./scripts/quality-check.sh
./scripts/quality-format.sh  # 仅本地修复格式
./scripts/check-forbidden-files.sh
./scripts/ci-check.sh
./scripts/release-check.sh
```

## 不做什么

- 不引入 detekt
- 不引入复杂自定义 ktlint 规则
- 不修改业务逻辑
- 不修改 Room schema / Mock API
- 不升级 AGP、Gradle、Kotlin、Compose BOM、SDK
- 不新增 Android 业务依赖

## 后续演变

1. **detekt**：逐步引入语义级静态分析（代码异味、复杂度）
2. **模块边界检查**：ArchUnit / Konsist 检查分层依赖规则
3. **pre-commit hook**：本地提交前自动运行 ktlintFormat
4. **ktlint 规则自定义**：根据团队偏好调整具体规则

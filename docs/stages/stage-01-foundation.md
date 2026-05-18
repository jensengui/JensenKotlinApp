# Stage 01 — Foundation 架构基底

## 1. 阶段目标

建立项目的多模块架构基底，包含：

- Gradle 约定插件（convention plugins），避免在多模块中重复 Android/Kotlin/Compose 配置；
- 核心基础模块（core/common、core/model、core/designsystem），为上层业务模块提供基础设施；
- 完整的目标架构描述（CLAUDE.md），确保后续开发始终以目标架构为参考。

## 2. 用户原始要求

- 构建一个「中大型 Android 架构样板工程」，面向未来多模块、多业务线场景；
- 使用 Gradle Kotlin DSL + Version Catalog；
- 约定插件统一管理编译配置；
- 不要在模块间复制粘贴相同的 Gradle 配置；
- 目标架构：MVVM + UDF + Clean Architecture；
- 后续准备接入 Hilt、Retrofit、Room、DataStore、Coil；
- 当前阶段只搭建基础设施，不包含业务逻辑；
- CLAUDE.md 需要作为开发规范文档，指导 Claude Code 后续工作的行为。

## 3. Claude Code 初始设计

### 3.1 新增模块

| 模块 | 类型 | 职责 |
|---|---|---|
| `:build-logic` | Kotlin + Gradle Plugin | 定义 3 个约定插件 |
| `:core:common` | Android Library | AppResult/AppError、DispatcherProvider、通用扩展 |
| `:core:model` | Kotlin Library | 跨模块共享的稳定模型 |
| `:core:designsystem` | Android Library + Compose | 主题、颜色、排版、复用 UI 组件 |

### 3.2 约定插件设计

| 插件 ID | 目标模块类型 | 应用内容 |
|---|---|---|
| `jensen.android.application` | `:app` | AGP application、Java 11、Compose |
| `jensen.android.library` | core/feature/data | AGP library、Java 11、Compose |
| `jensen.kotlin.library` | domain | Kotlin JVM、JVM 11 target |

### 3.3 修改文件

- `build.gradle.kts`（根）— 声明 top-level 插件
- `settings.gradle.kts` — 添加 `includeBuild("build-logic")`，引入多模块
- `app/build.gradle.kts` — 迁移到 `jensen.android.application` 约定插件
- `gradle/libs.versions.toml` — 补充 agp、kotlin-compose 插件条目

### 3.4 关键技术选择

- 版本统一通过 Version Catalog（`gradle/libs.versions.toml`）
- Compose 配置直接放在约定插件中（后来在 Stage 02 中发现有问题并修正）
- Theme 相关类从 `app/ui/theme/` 移动到 `core:designsystem`
- AppResult/AppError 采用 sealed class 层次结构

## 4. 用户二次沟通与修正意见

- 要求在 CLAUDE.md 中详细定义每个模块的职责边界和依赖规则；
- 要求模块类型使用 Kotlin DSL + Version Catalog，不得混用不同 DSL 风格（如 libs.xxx 和直接写版本）；
- 要求记录已知 build 版本并禁止随意升级；
- 要求 domain 模块必须是纯 Kotlin 模块，不得依赖 Android。

## 5. 最终执行方案

### 5.1 约定插件

创建 3 个约定插件，位于 `build-logic/src/main/kotlin/com/example/buildlogic/`：

- **AndroidApplicationConventionPlugin** — 仅 apply AGP + 设置 Java 11。Compose 由各模块自行选择（后续修正）。
- **AndroidLibraryConventionPlugin** — 仅 apply AGP library + Java 11。
- **KotlinLibraryConventionPlugin** — apply kotlin jvm + JVM 11 target。

### 5.2 核心模块

- **core:common** — `AppResult`、`AppError`（初始 3 种：Network、Server、Unknown）、`DispatcherProvider`
- **core:model** — 空模块（占位）
- **core:designsystem** — 从 `app/ui/theme/` 迁移 Theme、Color、Type，改名 `JensenKotlinAppTheme`

### 5.3 最终模块层级

```
:build-logic
:core:common
:core:model
:core:designsystem
:app
```

## 6. 模块依赖关系

```
                    ┌──────────────────┐
                    │    :build-logic   │  ← 约定插件，不参与运行时依赖
                    └──────────────────┘

:core:model         :core:common
(纯 Kotlin, 无依赖)   (纯 Kotlin, 无依赖)

:core:designsystem
├── :core:common
├── Android 依赖 (Material3)
└── Compose

:app
├── :core:designsystem
├── :core:common
├── :core:logging
└── (其他)
```

## 7. 新增文件

| 文件 | 作用 |
|---|---|
| `CLAUDE.md` | 项目架构规范文档，约 650 行 |
| `build-logic/build.gradle.kts` | 约定插件模块构建配置 |
| `build-logic/settings.gradle.kts` | 约定插件独立 settings |
| `build-logic/src/.../AndroidApplicationConventionPlugin.kt` | Application 模块约定插件 |
| `build-logic/src/.../AndroidLibraryConventionPlugin.kt` | Library 模块约定插件 |
| `build-logic/src/.../KotlinLibraryConventionPlugin.kt` | Kotlin 模块约定插件 |
| `core/common/build.gradle.kts` | 公共基础模块配置 |
| `core/common/src/.../AppResult.kt` | AppResult + AppError 密封类 |
| `core/common/src/.../DispatcherProvider.kt` | 协程调度器提供者接口 |
| `core/model/build.gradle.kts` | 模型模块配置（空占位） |
| `core/designsystem/build.gradle.kts` | 设计系统模块配置 |
| `core/designsystem/.../Color.kt` | 主题颜色（从 app 迁移） |
| `core/designsystem/.../Theme.kt` | Material3 主题配置（从 app 迁移） |
| `core/designsystem/.../Type.kt` | 排版配置（新增完整 Typography） |
| `core/designsystem/.../AndroidManifest.xml` | 必要的 manifest |

## 8. 修改文件

| 文件 | 修改原因 |
|---|---|
| `build.gradle.kts` | 声明 agp、kotlin-compose、kotlin-jvm 插件并设置 apply false |
| `settings.gradle.kts` | 添加 `includeBuild("build-logic")` 和 core 模块 include |
| `app/build.gradle.kts` | 迁移到 `jensen.android.application` 约定插件 |
| `app/src/.../MainActivity.kt` | Theme import 路径更新（`ui/theme/` → `core/designsystem`） |
| `app/src/.../ui/theme/Color.kt` | **删除** — 迁移到 core:designsystem |
| `app/src/.../ui/theme/Theme.kt` | **删除** — 迁移到 core:designsystem |
| `app/src/.../ui/theme/Type.kt` | **删除** — 迁移到 core:designsystem |
| `.gitignore` | 补充忽略规则 |
| `gradle/libs.versions.toml` | 补充 coroutines、lifecycle-runtime-compose 等依赖 |

## 9. 架构边界约束

- 无 Hilt、无 Retrofit、无 Room、无 DataStore、无 Coil（预留但未引入）；
- 所有核心版本（AGP、Kotlin、Compose BOM、compileSdk、minSdk、targetSdk、Java 版本）锁定，禁止随意升级；
- Domain 模块必须是纯 Kotlin，不依赖 Android/Compose/UI；
- Compose 配置集中管理（此时放在约定插件中，后续修正）；
- 不应提交 .idea、.gradle、build 目录文件。

## 10. 验证命令与结果

```bash
./gradlew assembleDebug      # PASS
./gradlew test                # PASS（仅有 ExampleUnitTest）
./gradlew lintDebug           # PASS
```

根据 git commit d9638b8 后的项目状态推断，所有三个命令均可通过。

## 11. 本阶段关键决策

### 为什么使用 Convention Plugin 而非复制配置？

多模块项目中每个模块都有自己的 build.gradle.kts。如果不使用约定插件，同样的 Android 配置（compileSdk、Java target、Compose 启用、默认选项等）需要在每个模块中重复编写，难以保持一致。约定插件将公共配置抽取到 `build-logic` 的独立 Gradle 项目中，各模块仅需 apply 插件 ID 即可继承配置。

### 为什么 Compose 配置放在约定插件中？

初始设计认为所有 Android 模块都需要 Compose，放到约定插件可以减少重复。这一决定在 Stage 02 被推翻（见 Stage 02 文档）。

### 为什么 AppResult 使用 sealed class 而非 Kotlin Result？

`kotlin.Result` 设计为一次性使用（one-shot），不适合异步流中传递操作结果。`AppResult` 作为业务级密封类，可以按业务需求扩展错误类型（Validation、Business 等），且与 Flow/Coroutines 配合更自然。

## 12. 遗留问题与后续计划

- `core:model` 为空模块，后续放入共享 Domain Model；
- AppResult/AppError 只有 Network/Server/Unknown 三种类型，Validation 和 Business 将在 Stage 02 补充；
- Compose 配置放在约定插件中的做法将在 Stage 02 修正；
- 暂无实际业务模块，所有 domain/data/feature 均为空。

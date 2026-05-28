# Architecture Project Overview

本文档提供 JensenKotlinApp 架构全景视图，帮助快速理解项目的分层设计、依赖规则和数据流。

## 项目概况

| 指标 | 值 |
|------|----|
| 总模块数 | 19（1 app + 17 library + 1 build-logic） |
| main source 文件 | 104 个 Kotlin 文件 |
| main 代码行数 | ~3,658 行 |
| 测试文件 | 27 个 |
| 测试用例 | 276+ tests |
| CI 脚本 | 3 个（check-forbidden-files.sh / ci-check.sh / release-check.sh） |
| 架构文档 | 8 篇专题 + 19 篇阶段记录 |

## 架构分层

```
┌──────────────────────────────────────┐
│               :app                    │  Application（组装层）
│   MainActivity, AppNavHost, Hilt DI  │
├──────┬──────┬──────┬─────────────────┤
│ feat │ feat │ feat │                  │  Feature Layer（UI + Presentation）
│ login│ home │content│                 │  Compose Screens, ViewModels
├──────┴──────┴──────┴─────────────────┤
│       Domain Layer                    │  Domain Layer（Business Rules）
│  auth / session / content             │  UseCases, Repository Interfaces
├───────────────────────────────────────┤
│       Data Layer                      │  Data Layer（Implementation）
│  auth / session / content             │  RepositoryImpls, DataSources, DTOs
├──────┬──────┬──────┬─────────────────┤
│ core │ core │ core │  ...             │  Core Layer（Infrastructure）
│common│model│design│                    │  Shared utilities, base components
└──────┴──────┴──────┴─────────────────┘
```

### 各层职责

#### Application 层（`:app`）

仅负责应用组装：

- Application 入口（Hilt）
- MainActivity
- 顶层 NavHost
- Hilt Module 注册

不包含业务逻辑、Repository 实现、API 定义、UI 组件。

#### Feature 层

负责 UI 和表现逻辑：

- Compose Screen + Route
- ViewModel
- UiState / UiAction / UiEffect 合约

Feature 模块只依赖 domain 和 core，**不依赖 data 模块**，**不依赖其他 feature 模块**。

#### Domain 层

负责业务规则：

- Repository 接口
- UseCase 类
- 领域模型（仅在模块内部共享时不放入 `:core:model`）

Domain 是纯 Kotlin 模块，**不依赖 Android UI、Compose、Retrofit、Room、DataStore**。

#### Data 层

负责数据实现细节：

- RepositoryImpl
- RemoteDataSource / LocalDataSource
- Retrofit API 接口
- Room Entity / DAO
- DTO / Mapper

Data 模块**实现 domain 中定义的 Repository 接口**，依赖 core 基础设施。

#### Core 层

负责稳定、可复用的基础设施：

| 模块 | 类型 | 性质 |
|------|------|------|
| `:core:common` | Kotlin | 无需 Android 依赖 |
| `:core:model` | Kotlin | 无需 Android 依赖 |
| `:core:network` | Kotlin | 无需 Android 依赖 |
| `:core:designsystem` | Android | 需要 Compose |
| `:core:navigation` | Android | 需要 Navigation |
| `:core:database` | Android | 需要 Room |
| `:core:datastore` | Android | 需要 DataStore |
| `:core:security` | Android | 需要 DataStore |
| `:core:logging` | Android | 需要 Android Log |

## 依赖规则

```
┌──────────────────────────────────────────┐
│                 :app                      │
│  (wiring: feature + domain + data + core) │
└──┬────────┬──────────┬───────────────────┘
   │        │          │
   ▼        ▼          ▼
┌──────┐ ┌──────┐ ┌──────────┐
│feature│ │feature│ │  feature  │  依赖 domain ✓
│login │ │home   │ │ content  │  依赖 core ✓
└──┬───┘ └──┬───┘ └──┬───────┘  依赖 data ✗
   │        │         │          依赖其他 feature ✗
   │        │         │
   ▼        ▼         ▼
┌──────┐ ┌──────┐ ┌──────────┐
│domain│ │domain│ │ domain   │  纯 Kotlin
│auth  │ │session│ │ content  │  不依赖 Android/Compose/Retrofit/Room
└──┬───┘ └──┬───┘ └──┬───────┘
   ▲        ▲         ▲
   │        │         │
┌──┴───┐ ┌──┴───┐ ┌──┴───────┐
│ data │ │ data │ │  data    │  实现 domain 接口
│ auth │ │session│ │ content  │  依赖 core
└──┬───┘ └──┬───┘ └──┬───────┘
   │        │         │
   ▼        ▼         ▼
┌──────────────────────────────────────────┐
│              Core Layer                   │
│  common / model / network / database /   │
│  datastore / security / design / nav     │
└──────────────────────────────────────────┘
```

核心规则：

1. Feature → Domain, Core ✓ — Feature → Data, Feature ✗
2. Domain 纯 Kotlin，不依赖 Android UI
3. Data 实现 Domain 接口
4. Core 不依赖业务模块
5. App 负责组装所有模块

## 数据流

标准数据流（以内容列表加载为例）：

```
User Scroll / Click
       │
       ▼
┌─────────────┐
│  UiAction   │  (ContentListContract)
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  ViewModel  │  (ContentListViewModel)
│  调用 UseCase│
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  UseCase    │  (domain:content)
│  调用 Repo  │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  Repository │  (interface in domain,
│  Interface  │   impl in data)
└──────┬──────┘
       │
       ▼
┌─────────────────┐
│  DataSource      │
│  Remote / Local  │
└──────┬───────────┘
       │
       ▼
┌─────────────┐      ┌─────────────┐
│  DTO/Entity │  →   │  Mapper     │  →  Domain Model
└─────────────┘      └─────────────┘
       │
       ▼
┌─────────────┐
│  AppResult  │  (Success / Error)
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  UiState    │  (immutable data class)
└──────┬──────┘
       │
       ▼
┌─────────────┐
│  Compose    │  (stateless Screen)
│  Screen     │
└─────────────┘
```

每一层都做一次模型转换，**绝不让 DTO / Entity 泄漏到 UI 层**。

## 错误处理分层

```
UI Layer          String (user-facing message)
                      ▲
                      │ ErrorMessageMapper.toUserMessage()
core:common        AppError (10 sealed subtypes)
                      ▲
                      │ NetworkError → AppError mapping
data layer         NetworkError
```

详见 [error-handling.md](error-handling.md)。

## Gradle 构建体系

### Convention Plugins

`:build-logic` 包含 3 个 Convention Plugin：

| Plugin | 适用模块 | 自动配置 |
|--------|---------|---------|
| `jensen.android.application` | `:app` | Android Application + Java 11 |
| `jensen.android.library` | feature / data / Android core | Android Library + Java 11 |
| `jensen.kotlin.library` | domain / Kotlin core | Kotlin JVM + Java 11 |

Compose、Hilt、KSP、Serialization 由各模块按需显式引入，不在 Convention Plugin 中统一开启。

### Version Catalog

所有依赖版本集中在 `gradle/libs.versions.toml` 管理，模块 `build.gradle.kts` 中只引用别名，不硬编码版本号。

## 架构文档索引

| 文档 | 专题 |
|------|------|
| [network-layer.md](network-layer.md) | Retrofit / OkHttp / NetworkResult |
| [error-handling.md](error-handling.md) | AppError / ErrorMessageMapper |
| [dependency-injection.md](dependency-injection.md) | AppContainer → Hilt 演进 |
| [local-storage.md](local-storage.md) | Room / DataStore / 离线缓存策略 |
| [design-system.md](design-system.md) | Design System 组件库 |
| [app-configuration.md](app-configuration.md) | BuildConfig / 数据源切换 |
| [security.md](security.md) | SecureTokenStorage / Authorization |
| [release-build.md](release-build.md) | R8 / ProGuard / 资源压缩 |
| [ci.md](ci.md) | GitHub Actions / 本地脚本 |

## 各阶段变更记录

项目以编号阶段（Stage）逐步演进，每个阶段对应一次完整的设计—修正—执行闭环。详见 [`docs/stages/00-stage-index.md`](../stages/00-stage-index.md)。

# JensenKotlinApp

一个基于 Kotlin、Jetpack Compose、Hilt、Retrofit、Room、DataStore 的现代 Android 多模块架构样板项目。

## 项目定位

这是一个 **Android 多模块架构样板项目**（architecture sample / learning project），面向真实工程实践，用于演示现代 Android 工程中的分层架构、依赖管理、数据流、错误处理、CI 和 release build。

业务功能以登录、首页、内容列表、内容详情为载体 —— 重点不在复杂业务场景，而在**工程架构能力**。

## 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| Language | Kotlin | 2.2.10 |
| UI | Jetpack Compose + Material 3 | BOM 2026.02.01 |
| Architecture | Multi-module, Clean Architecture style, MVVM + UDF | — |
| DI | Hilt + KSP | 2.59.2 |
| Network | Retrofit + OkHttp + kotlinx.serialization | 2.11.0 / 4.12.0 / 1.9.0 |
| Local Cache | Room | 2.8.1 |
| Preferences | DataStore | 1.2.1 |
| Navigation | Navigation Compose | 2.8.5 |
| Concurrency | Kotlin Coroutines + Flow | 1.9.0 |
| Build | Gradle Kotlin DSL + Convention Plugins + Version Catalog | AGP 9.2.1 |
| CI | GitHub Actions | — |
| Quality | ktlint, architecture boundary check, Unit tests (276+), Lint, R8 release build | — |

> Security：SecureTokenStorage 接口 + DataStore-backed sample implementation（非生产级加密存储）。

## 架构总览

```mermaid
flowchart TB
    subgraph app["Application"]
        a[":app"]
    end

    subgraph feature["Feature Layer"]
        fl[":feature:login"]
        fh[":feature:home"]
        fc[":feature:content"]
    end

    subgraph domain["Domain Layer"]
        dauth[":domain:auth"]
        dsession[":domain:session"]
        dcontent[":domain:content"]
    end

    subgraph data["Data Layer"]
        dauth2[":data:auth"]
        dsession2[":data:session"]
        dcontent2[":data:content"]
    end

    subgraph core["Core Layer"]
        ccommon[":core:common"]
        cmodel[":core:model"]
        cdesign[":core:designsystem"]
        cnavigation[":core:navigation"]
        cnetwork[":core:network"]
        cdatabase[":core:database"]
        cdatastore[":core:datastore"]
        csecurity[":core:security"]
        clogging[":core:logging"]
    end

    a --> fl & fh & fc
    a --> dauth & dsession & dcontent
    a --> dauth2 & dsession2 & dcontent2

    fl --> dauth
    fl --> dsession
    fh --> dsession
    fc --> dcontent

    dauth2 --> dauth
    dsession2 --> dsession
    dcontent2 --> dcontent

    dcontent2 --> cnetwork
    dcontent2 --> cdatabase
    dsession2 --> csecurity
    dsession2 --> cdatastore
    csecurity --> cmodel

    fl ~~~ cdesign
    fh ~~~ cdesign
    fc ~~~ cdesign
    a ~~~ cnavigation
```

**依赖方向**：feature → domain ← data → core（单向，不反向）。

## 模块结构

截止当前阶段共 **19 个模块**：

### Core 层（9 个）

| 模块 | 类型 | 职责 |
|------|------|------|
| `:core:common` | Kotlin | AppResult、AppError (10 subtypes)、ErrorMessageMapper |
| `:core:model` | Kotlin | 跨模块共享的领域模型 |
| `:core:designsystem` | Android | App 主题、基础 UI 组件（Scaffold / Button / Card / TextField 等） |
| `:core:navigation` | Android | 路由定义、导航合约 |
| `:core:network` | Kotlin | Retrofit / OkHttp 配置、NetworkResult、拦截器 |
| `:core:database` | Android | Room 数据库实例、公共 DAO 配置 |
| `:core:datastore` | Android | DataStore Preferences 封装 |
| `:core:security` | Android | SecureTokenStorage 接口 + DataStore 实现 |
| `:core:logging` | Android | AppLog 统一日志门面 |

### Domain 层（3 个）

| 模块 | 职责 |
|------|------|
| `:domain:auth` | AuthRepository 接口、AuthToken、LoginUseCase、RefreshTokenUseCase |
| `:domain:session` | SessionRepository 接口、SessionState、SessionStatus |
| `:domain:content` | ContentRepository 接口、ContentItem、ContentQuery、ContentPage |

### Data 层（3 个）

| 模块 | 职责 |
|------|------|
| `:data:auth` | FakeAuthRepository、login / refreshToken 实现 |
| `:data:session` | SessionRepositoryImpl、DataStore 持久化 token |
| `:data:content` | FakeContentDataSource、RetrofitContentRemoteDataSource、RoomContentLocalDataSource、缓存策略 |

### Feature 层（3 个）

| 模块 | 职责 |
|------|------|
| `:feature:login` | 登录页（提交式）、ViewModel + Contract |
| `:feature:home` | 首页（导航入口、session 状态展示） |
| `:feature:content` | 内容列表（搜索 / 刷新 / 加载更多）、内容详情 |

### Build（1 个）

| 模块 | 职责 |
|------|------|
| `:build-logic` | Gradle Convention Plugins（Android App / Android Library / Kotlin Library） |

## 功能页面

| 页面 | 模块 | 核心功能 |
|------|------|----------|
| 登录 | `:feature:login` | 提交式登录、token 持久化、登录态派生 |
| 首页 | `:feature:home` | 导航入口、session 状态展示、退出登录 |
| 内容列表 | `:feature:content` | 搜索提交、下拉刷新、加载更多分页 |
| 内容详情 | `:feature:content` | 参数化导航、数据加载、错误/空态处理 |

## 设计亮点

| 亮点 | 说明 |
|------|------|
| 19 模块分层架构 | core / domain / data / feature 四层，依赖方向单向可控 |
| Gradle Convention Plugins | 3 个插件消除重复 Android/Kotlin/Compose 配置 |
| Version Catalog | `gradle/libs.versions.toml` 统一管理所有依赖版本 |
| 统一错误处理 | AppError 10 种子类型，ErrorMessageMapper 映射中文文案 |
| 数据源可切换 | BuildConfig 一行属性控制 Fake ↔ Retrofit 切换 |
| 离线缓存策略 | remote success → write cache，remote error → fallback cache |
| 安全抽象 | SecureTokenStorage 接口，可替换加密实现 |
| 手动 DI → Hilt 演进 | Stage 02–10 手动 DI，Stage 11 迁移 Hilt，演进路径清晰可见 |
| CI 质量门禁 | 禁止文件 → 架构边界 → ktlint → 编译/测试/lint → R8 release |
| 本地 Mock Server | 零依赖 Python 标准库 http.server，可独立运行 |

## 构建与运行

### 前置要求

- JDK 17+
- Android Studio（任意较新版本）
- Python 3（仅运行 Mock Server 时需要）

### 命令

```bash
# Debug 构建
./gradlew assembleDebug

# 运行全部单元测试
./gradlew test

# Lint 检查
./gradlew lintDebug

# Release 构建（含 R8 + 资源压缩）
./gradlew assembleRelease

# 代码风格检查
./gradlew ktlintCheck

# 自动格式化（本地使用）
./gradlew ktlintFormat
```

### 在 Android Studio 中运行

1. 用 Android Studio 打开项目根目录
2. Sync Gradle
3. 选择 `app` configuration
4. Run（默认使用 Fake 数据源，无需网络）

## 测试

```bash
# 全部单元测试（截至 Stage 19：276+ tests）
./gradlew test

# 指定模块
./gradlew :core:network:test
./gradlew :data:content:test

# 设备测试（需要模拟器或真机）
./gradlew connectedCheck
```

## CI 流程

GitHub Actions 工作流在每次 push/PR 到 `main` 分支时自动执行：

```
check-forbidden-files.sh            # 检查是否提交了禁止文件
  ↓
check-architecture-boundaries.sh    # 架构边界检查（9 条规则）
  ↓
quality-check.sh                    # ktlint 代码风格检查
  ↓
ci-check.sh                         # assembleDebug + test + lintDebug
  ↓
release-check.sh                    # assembleRelease（R8 + shrinkResources）
```

本地亦可直接运行这些脚本：

```bash
./scripts/check-forbidden-files.sh
./scripts/check-architecture-boundaries.sh
./scripts/quality-check.sh
./scripts/ci-check.sh
./scripts/release-check.sh
```

使用 `./scripts/quality-format.sh` 可自动修复格式问题（CI 不执行 format）。

## Mock Server

项目包含一个**零依赖 Python 本地 Mock Server**（Python 标准库 `http.server` 实现），用于模拟后端 API 响应：

```bash
python3 content_mock_server.py
```

Mock API 合约详见 [`docs/api/content-api.md`](docs/api/content-api.md)。

## 环境切换

通过 Gradle 属性切换数据源模式，无需修改代码：

```bash
# Fake 数据源（默认，离线可用）
./gradlew assembleDebug

# Retrofit + 本地 Mock Server
./gradlew assembleDebug -PCONTENT_REMOTE_MODE=retrofit -PCONTENT_BASE_URL=http://10.0.2.2:8080/

# Retrofit + 自定义地址
./gradlew assembleDebug -PCONTENT_REMOTE_MODE=retrofit -PCONTENT_BASE_URL=https://example.invalid/
```

| 属性 | 默认值 | 说明 |
|------|--------|------|
| `CONTENT_REMOTE_MODE` | `fake` | `fake`（离线 Fake 数据）或 `retrofit`（真实 HTTP 请求） |
| `CONTENT_BASE_URL` | `https://example.invalid/` | Retrofit 模式下的 API 基地址 |

## 项目局限

为避免误解，以下明确列出本项目 **不做什么**：

- 不是生产级 App——用于演示架构模式和工程实践
- `DataStoreTokenStorage` 是 token 存储的 sample 实现，非生产级加密存储
- 未实现完整的 refresh token / 401 自动重试流程
- 未接入真实公网 API（默认 Fake 数据源，Mock Server 仅本地测试）
- 未配置 release 签名（`assembleRelease` 仅用于验证 R8 编译）
- 无 Baseline Profile / 性能优化 / 线上监控
- 未接入 Play Store / App Gallery 发布流程

## 架构文档索引

| 文档 | 说明 |
|------|------|
| [project-overview.md](docs/architecture/project-overview.md) | 架构全景（分层、数据流、依赖规则） |
| [network-layer.md](docs/architecture/network-layer.md) | 网络层：Retrofit / OkHttp / NetworkResult |
| [error-handling.md](docs/architecture/error-handling.md) | 统一错误处理：AppError / ErrorMessageMapper |
| [dependency-injection.md](docs/architecture/dependency-injection.md) | DI 演进：AppContainer → Hilt |
| [local-storage.md](docs/architecture/local-storage.md) | 本地存储：Room / DataStore |
| [design-system.md](docs/architecture/design-system.md) | Design System：组件库 + 设计令牌 |
| [app-configuration.md](docs/architecture/app-configuration.md) | 环境配置：BuildConfig / 数据源切换 |
| [security.md](docs/architecture/security.md) | 安全：SecureTokenStorage / Authorization Header |
| [release-build.md](docs/architecture/release-build.md) | Release 构建：R8 / ProGuard / shrinkResources |
| [ci.md](docs/architecture/ci.md) | CI 架构：GitHub Actions / 本地脚本 |
| [boundary-rules.md](docs/architecture/boundary-rules.md) | 架构边界规则：9 条规则 / 自动化检查 |

## 项目文档

| 文档 | 说明 |
|------|------|
| [portfolio-guide.md](docs/project/portfolio-guide.md) | 架构亮点与演示指南 |
| [project-tradeoffs.md](docs/architecture/project-tradeoffs.md) | 10 个关键工程取舍的决策记录 |
| [public-release-checklist.md](docs/project/public-release-checklist.md) | 公开前检查清单 |
| [stage-index](docs/stages/00-stage-index.md) | 22 个阶段演进索引 |

## License

暂无（后续补充）。

# Stage Index — JensenKotlinApp

本文档是本项目各阶段的索引。每个阶段对应一次完整的设计—修正—执行闭环。

## 阶段概览

| 阶段 | 名称 | 状态 | 对应 Commit | 核心产出 |
|---|---|---|---|---|
| 00 | 项目初始化 | 已完成 | a1c0aae | Android Studio Compose 项目骨架 |
| 01 | Foundation — 架构基底 | 已完成 | d9638b8 | build-logic、core:common、core:model、core:designsystem |
| 01.5 | Logging — 日志基础设施 | 已完成 | d9638b8 | core:logging、AppLog 统一日志门面 |
| 02 | Auth/Login — 第一个业务闭环 | 已完成 | ab456e5 | domain:auth、data:auth、feature:login、AppContainer |
| 03 | App Shell & Navigation — 应用壳与导航 | 已完成 | 13d1e89/8276c60 | core:navigation、feature:home、AppNavHost、SessionManager |
| 04 | Network Layer & Repository 标准化 | 已完成 | f76b390/8c92ae4 | core:network（Retrofit+OkHttp+Kotlinx Serialization）、NetworkResult、SafeApiCall、SensitiveHeaderInterceptor、29 tests |
| 05 | Local Storage & Session Persistence | 已完成 | 未提交 | core:datastore、domain:session、data:session、DataStore 持久化登录态、AppStartState 启动流程 |
| 06 | Sample Content List/Detail Flow | 已完成 | 未提交 | domain:content、data:content、feature:content、Fake 数据流、参数化导航、Clean Architecture 全链路 Demo |
| 07 | Retrofit Content RemoteDataSource | 已完成 | 未提交 | RetrofitContentRemoteDataSource、ContentApiService、MockWebServer 测试、ContentDataSourceFactory public factory |
| 08 | Room Local Cache / Offline Cache | 已完成 | 未提交 | core:database、Room/ContentEntity/ContentDao、ContentLocalDataSource/RoomContentLocalDataSource、缓存策略（remote success→write cache, remote error→fallback cache） |
| 09 | Environment Config / Data Source Switching | 已完成 | 未提交 | ContentRemoteMode、AppConfig、AppConfigProvider、BuildConfig 字段控制 Fake↔Retrofit 切换、OkHttp/Retrofit 懒初始化 |
| 10 | Mock API Contract / Local Mock Server | 已完成 | 24061b9 | Mock API JSON、content_mock_server.py、Gradle property 覆盖、Debug cleartext 配置、docs/api/content-api.md |
| 11 | Hilt Dependency Injection | 已完成 | 未提交 | Hilt 2.59.2 + KSP、5 个 app/di Module、@HiltViewModel ViewModel 迁移、AppNavViewModel、AppContainer 删除、SavedStateHandle 参数注入 |
| 12 | Design System / UI State Polish | 已完成 | 未提交 | 9 个基础组件、2 个设计令牌、feature 页面统一使用 DesignSystem 组件、核心依赖 ui-tooling-preview |
| 13 | Search / Refresh / Simple Pagination | 已完成 | 未提交 | ContentQuery/ContentPage、pageSize+1 探测、upsertContents 缓存、提交式搜索、显式刷新/加载更多按钮 |
| 14 | Auth Token / Secure Storage | 已完成 | 未提交 | core:security、SecureTokenStorage、DataStoreTokenStorage、AuthToken、AuthorizationHeaderInterceptor、token-based session、提交式登录 |
| 15 | Unified Error Handling / Session Expired | 已完成 | 未提交 | AppError 统一、ErrorMessageMapper、SessionStatus、SessionExpired、NetworkError→AppError 语义化映射 |
| 16 | Token Refresh / Authenticator Preparation | 已完成 | 未提交 | AuthRepository.refreshToken()、RefreshTokenUseCase、FakeAuthRepository refresh 实现、AuthModule 绑定 |
| 17 | CI / GitHub Actions | 已完成 | 未提交 | GitHub Actions workflow, ci-check.sh, check-forbidden-files.sh, JDK 17 Temurin |
| 18 | Release Build / ProGuard / Build Hardening | 已完成 | 未提交 | minifyEnabled, shrinkResources, R8 rules, release-check.sh, CI assembleRelease |
| 19 | README / Architecture Portfolio Packaging | 已完成 | 未提交 | README.md, project-overview.md, portfolio-guide.md, 项目展示包装 |
| 20 | Static Analysis / Code Quality | 已完成 | 未提交 | ktlint 14.2.0, quality-check.sh, quality-format.sh, .editorconfig |
| 21 | Architecture Boundary Check | 已完成 | 未提交 | check-architecture-boundaries.sh, 9 条架构规则, CI 架构门禁 |
| 22 | GitHub Public Release Polish | 已完成 | 未提交 | public-release-checklist.md, project-tradeoffs.md, 文档公开化调整 |

## 模块依赖关系演进

```
Stage 01                    Stage 01.5                  Stage 02                        Stage 03
┌──────────┐               ┌──────────┐               ┌──────────┐                    ┌──────────┐
│   :app   │               │   :app   │               │   :app   │                    │   :app   │
│ (单模块)  │               │ (单模块)  │               │├── :feature:login            │├── :feature:login         │
└──────────┘               │├── :core:designsystem    │├── :feature:login            │├── :feature:home          │
                            │├── :core:common          │├── :data:auth               │├── :data:auth             │
                            │├── :core:model           │├── :data:auth               │├── :domain:auth           │
                            │├── :core:logging         │├── :domain:auth             │├── :core:navigation       │
                            │└── :build-logic           │├── :core:designsystem       │├── :core:designsystem     │
                            └──────────                 │├── :core:common             │├── :core:common           │
                                                        │├── :core:logging            │├── :core:model            │
                                                        │└── :build-logic              │├── :core:logging           │
                                                        └──────────                     │└── :build-logic            │
                                                                                        └────────────────────

Stage 04
┌──────────┐
│   :app   │
│├── :feature:login
│├── :feature:home
│├── :data:auth
│├── :domain:auth
│├── :core:navigation
│├── :core:designsystem
│├── :core:common
│├── :core:model
│├── :core:logging
│├── :core:network         ← 新增纯 Kotlin 模块
│└── :build-logic
└────────────────────

Stage 04 新增模块依赖关系（纯 Kotlin，无 Android 依赖）:
:core:network
├── retrofit-core / converter-kotlinx-serialization
├── okhttp-core
├── kotlinx-serialization-json
├── kotlinx-coroutines-core
├── (test) okhttp-mockwebserver
├── (test) kotlinx-coroutines-test
└── (test) junit
```

```
Stage 05
┌──────────────┐
│    :app      │
│├── :feature:login
│├── :feature:home
│├── :data:auth
│├── :data:session      ← 新增 data 模块
│├── :domain:auth
│├── :domain:session    ← 新增 domain 模块
│├── :core:navigation
│├── :core:designsystem
│├── :core:common
│├── :core:model
│├── :core:logging
│├── :core:network
│├── :core:datastore    ← 新增 core 模块
│└── :build-logic
└──────────────────────

Stage 05 新增模块依赖关系:

domain:session  (Kotlin Library, 纯 Kotlin)
├── kotlinx-coroutines-core

data:session    (Android Library)
├── :domain:session
├── :core:datastore
├── kotlinx-coroutines-core
├── (test) kotlinx-coroutines-test
└── (test) junit

core:datastore  (Android Library, 不含业务 key)
└── androidx-datastore-preferences
```

```
Stage 06
┌──────────────┐
│    :app      │
│├── :feature:login
│├── :feature:home
│├── :feature:content      ← 新增 feature 模块
│├── :data:auth
│├── :data:session
│├── :data:content          ← 新增 data 模块
│├── :domain:auth
│├── :domain:session
│├── :domain:content        ← 新增 domain 模块
│├── :core:navigation
│├── :core:designsystem
│├── :core:common
│├── :core:model
│├── :core:logging
│├── :core:network
│├── :core:datastore
│└── :build-logic
└──────────────────────

Stage 06 新增模块依赖关系:

domain:content  (Kotlin Library, 纯 Kotlin)
├── :core:common
├── kotlinx-coroutines-core
├── (test) kotlinx-coroutines-test
└── (test) junit

data:content    (Kotlin Library, 纯 Kotlin)
├── :domain:content
├── :core:network
├── :core:common
├── kotlinx-coroutines-core
├── (test) kotlinx-coroutines-test
└── (test) junit

feature:content (Android Library + Compose)
├── :domain:content
├── :core:common
├── :core:designsystem
├── :core:logging
├── material3/compose
├── (test) kotlinx-coroutines-test
└── (test) junit
```

```
Stage 07 (data:content 内部增强，无新增模块)

data:content    (Kotlin Library + serialization plugin)
├── :domain:content
├── :core:network
├── :core:common
├── kotlinx-coroutines-core
├── retrofit-core                      ← 新增
├── kotlinx-serialization-json        ← 新增
├── (test) okhttp-mockwebserver       ← 新增
├── (test) kotlinx-coroutines-test
└── (test) junit
```

```
Stage 08

core:database  (Android Library + KSP)  ← 新增模块
├── room-runtime (api)
├── room-ktx
└── room-compiler (ksp)

data:content  (Android Library + serialization)  ← 从 Kotlin Library 切换
├── :domain:content
├── :core:network
├── :core:common
├── :core:database                   ← 新增
├── retrofit-core
├── kotlinx-serialization-json
├── (test) okhttp-mockwebserver
├── (test) kotlinx-coroutines-test
└── (test) junit
```## 每个阶段的关键限制

- **Stage 01**: 纯基础设施，不包含业务逻辑。
- **Stage 01.5**: 日志门面采用接口+实现分离，debug/release 不同策略。
- **Stage 02**: 第一个业务闭环，验证 Clean Architecture 层间依赖规则。关键决策：暂不引入 Hilt，使用手动 DI。
- **Stage 03**: 验证模块间导航隔离，feature 模块不依赖其他 feature。
- **Stage 04**: 纯 Kotlin 模块，不依赖 core:logging、不引入 okhttp-logging、NetworkError 不暴露 Throwable、domain/feature 不依赖 core:network。
- **Stage 05**: DataStore 持久化、删除旧的 app 内存 SessionManager、不保存 userId/displayName/token、feature 不感知 session。
- **Stage 06**: 完整展示 Clean Architecture 数据流、domain/data/feature 三层模块、DTO→Domain→UiState 映射、Fake 数据源、参数化导航、feature 模块零耦合。
- **Stage 07**: RetrofitContentRemoteDataSource 内部增强、ContentApiService、MockWebServer 测试、ContentDataSourceFactory public factory、DTO internal 化、不新增 UI 页面、不切换默认数据源。
- **Stage 08**: Room 本地缓存、core:database 作为统一数据库模块、remote success→write cache、remote error→fallback cache、data:content 从纯 Kotlin 切换为 Android Library、KSP 2.2.10-2.0.2、Room 2.8.1、feature/domain 不知道 Room 存在、不新增 UI、不引入 Hilt/Paging/WorkManager。
- **Stage 09**: 应用层环境配置 + 数据源切换、ContentRemoteMode、AppConfig、AppConfigProvider、BuildConfig 字段控制 Fake↔Retrofit、OkHttp/Retrofit 懒初始化、不引入 Hilt/productFlavors/secrets。
- **Stage 10**: Mock API 合约 + 本地 Mock Server、Mock JSON、content_mock_server.py、Gradle property 覆盖 BuildConfig、debug cleartext 配置、不新增 UI、不修改 feature/domain/data 业务逻辑。
- **Stage 11**: Hilt 2.59.2 + KSP、app/di 全部 @Module、feature @HiltViewModel 不参与依赖组装、domain/data/core 零 Hilt 渗透、AppContainer 完全删除、AppNavViewModel 分离 session 状态观察与导航控制、不修改业务逻辑/Room Schema/session/login。
- **Stage 12**: 扩展 core:designsystem、9 个基础组件（Scaffold/TopAppBar/Loading/Error/Empty/PrimaryButton/OutlinedButton/Card/TextField）、2 个设计令牌（Dimens/Shapes）、feature 页面统一使用 DesignSystem 组件、不引入 material-icons-extended、不修改 ViewModel/Route/Contract/Hilt Module。
- **Stage 13**: 搜索/刷新/简单分页、ContentQuery/ContentPage 领域模型、pageSize+1 探测策略（Fake/Retrofit/Room 三源统一）、upsertContents 缓存策略、提交式搜索（SearchKeywordChanged vs SearchSubmitted）、显式刷新/加载更多按钮、不引入 Paging3/新依赖、不修改 Room schema/Mock API/ContentDetail。
- **Stage 14**: Auth Token / Secure Storage、AuthToken 领域模型、core:security 模块、SecureTokenStorage 接口、DataStoreTokenStorage plaintext sample 实现、AuthorizationHeaderInterceptor（未接入 OkHttpClient）、token-based session 推导、LoginViewModel 提交式 token 保存、AppNavViewModel.onLoginSuccess() 移除、不接真实登录接口、不加密、不刷新 token、不修改 Content/Room/Mock API。
- **Stage 15**: Unified Error Handling / Session Expired、AppError 统一改造（message→String?、新增 Unauthorized/Forbidden/NotFound/Serialization/SessionExpired）、ErrorMessageMapper 默认文案映射、SessionStatus 枚举扩展、SessionExpired AppStartState、NetworkError→AppError 语义化映射、feature 层统一使用 ErrorMessageMapper、不做 refresh token/401 重试/Snackbar Toast。
- **Stage 16**: Token Refresh / Authenticator Preparation、AuthRepository 新增 refreshToken()、RefreshTokenUseCase、FakeAuthRepository refresh 实现（只接受 sample-refresh-token）、不接入 OkHttp Authenticator、不做 401 自动重试、不新增 UI/UpdateTokenUseCase/跨 domain 组合 UseCase。
- **Stage 17**: CI / GitHub Actions、单 Job 串行 assembleDebug/test/lintDebug、JDK 17 Temurin、check-forbidden-files.sh 跟踪文件检查、本地+CI 共用脚本、不上传 artifact、不新增三方库。
- **Stage 18**: Release Build / ProGuard / Build Hardening、minifyEnabled + shrinkResources、Retrofit R8 最小规则、release-check.sh、CI 加入 assembleRelease、不配置 signingConfig、不提交 keystore、不新增三方库。
- **Stage 19**: README / Architecture Portfolio Packaging、README.md 项目入口、project-overview.md 架构全景、portfolio-guide.md 面试讲解、文档包装不修改代码、不夸大项目能力。
- **Stage 20**: Static Analysis / Code Quality、ktlint 14.2.0、ktlintCheck/ktlintFormat、quality-check.sh/quality-format.sh、.editorconfig 代码风格配置、CI 加入 ktlintCheck、暂不引入 detekt、不修改业务逻辑。
- **Stage 21**: Architecture Boundary Check、9 条架构规则、check-architecture-boundaries.sh、纯 bash+grep 零依赖、CI 加入架构门禁、不修改业务逻辑/不引入新依赖。
- **Stage 22**: GitHub Public Release Polish、公开前检查清单、工程取舍文档、portfolio 语气公开化、纯文档整理不修改代码/CI/Gradle。

## 后续阶段规划（待定）

- Stage 23：可选后续方向，根据测试、演示素材或真实接口准备情况再决定

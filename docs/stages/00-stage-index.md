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
| 04 | Network Layer & Repository 标准化 | 已完成 | 未提交 | core:network（Retrofit+OkHttp+Kotlinx Serialization）、NetworkResult、SafeApiCall、SensitiveHeaderInterceptor、29 tests |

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

## 每个阶段的关键限制

- **Stage 01**: 纯基础设施，不包含业务逻辑。
- **Stage 01.5**: 日志门面采用接口+实现分离，debug/release 不同策略。
- **Stage 02**: 第一个业务闭环，验证 Clean Architecture 层间依赖规则。关键决策：暂不引入 Hilt，使用手动 DI。
- **Stage 03**: 验证模块间导航隔离，feature 模块不依赖其他 feature。
- **Stage 04**: 纯 Kotlin 模块，不依赖 core:logging、不引入 okhttp-logging、NetworkError 不暴露 Throwable、domain/feature 不依赖 core:network。

## 后续阶段规划（待定）

- Stage 05: 登录态持久化（DataStore）
- Stage 06: 统一错误页面
- Stage 07: Hilt 依赖注入迁移
- Stage 08: 复杂导航参数（Safe Args 等价方案）

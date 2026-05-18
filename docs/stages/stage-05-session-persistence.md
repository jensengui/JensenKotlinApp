# Stage 05 — Local Storage & Session Persistence

## 1. 阶段目标

将 app 模块中的内存 SessionManager 升级为基于 DataStore Preferences 的持久化登录态管理，实现 App 启动时根据本地登录态决定进入 Login 或 Home。

核心产出：
- `core:datastore` Android Library（DataStore Preferences 创建封装）
- `domain:session` Kotlin Library（SessionState + SessionRepository + 3 UseCases）
- `data:session` Android Library（SessionRepositoryImpl）
- 删除旧的 app 内存 SessionManager
- AppNavHost 启动流程改为 session 驱动，Loading → LoggedIn/LoggedOut
- 配套单元测试（domain + data 层）

## 2. 模块设计

### 2.1 core:datastore

| 属性 | 值 |
|---|---|
| 类型 | Android Library (`jensen.android.library`) |
| 职责 | 封装 Preferences DataStore 创建 |
| 产出 | `Context.appPreferencesDataStore` 扩展属性 |

```kotlin
val Context.appPreferencesDataStore by preferencesDataStore(name = "app_preferences")
```

- 不含任何业务 key
- 不含 session、login、user 等业务命名
- 不依赖 app、feature、domain、data

### 2.2 domain:session

| 属性 | 值 |
|---|---|
| 类型 | Kotlin Library (`jensen.kotlin.library`) |
| 依赖 | `kotlinx-coroutines-core` |
| 不依赖 | Android、DataStore、core:datastore、data、feature |

```
domain/session/src/main/kotlin/.../domain/session/
├── SessionState.kt          # data class(isLoggedIn: Boolean)
├── SessionRepository.kt     # interface(observeSession, markLoggedIn, clearSession)
├── ObserveSessionUseCase.kt # Flow<SessionState>
├── MarkLoggedInUseCase.kt   # suspend()
└── ClearSessionUseCase.kt   # suspend()
```

### 2.3 data:session

| 属性 | 值 |
|---|---|
| 类型 | Android Library (`jensen.android.library`) |
| 依赖 | `:domain:session` + `:core:datastore` |
| 产出 | SessionRepositoryImpl |

```
data/session/src/main/kotlin/.../data/session/
├── SessionKeys.kt           # internal object, DataStore keys
└── SessionRepositoryImpl.kt # DataStore-backed 实现
```

DataStore key 全部声明为 `internal`，不暴露给模块外部。

## 3. Session 数据设计

```kotlin
data class SessionState(
    val isLoggedIn: Boolean,
)
```

本阶段只持久化 `isLoggedIn`。不保存 userId、displayName、token、手机号、密码、Authorization、Cookie。

userId/displayName 不属于授权凭证，但仍属于用户相关数据，后续保存时应遵循最小化原则，避免写入日志。

## 4. App 启动流程

```
Application.onCreate()
  ↓
AppContainer 懒创建
  ├── DataStore（通过 appPreferencesDataStore 委托）
  ├── SessionRepositoryImpl
  ├── ObserveSessionUseCase / MarkLoggedInUseCase / ClearSessionUseCase
  └── 原有 auth 依赖
  ↓
MainActivity.setContent()
  ↓
AppNavHost(appContainer)
  ↓
collect observeSessionUseCase().map { isLoggedIn → AppStartState }
  ├── initial = AppStartState.Loading
  │   └── 显示 CircularProgressIndicator（不创建 NavHost）
  ├── DataStore 返回 isLoggedIn = false → LoggedOut
  │   └── 创建 NavHost，startDestination = Login
  └── DataStore 返回 isLoggedIn = true → LoggedIn
      └── 创建 NavHost，startDestination = Home
```

关键设计：

- Loading 状态下不创建 `NavHost`，避免闪现 Login
- 登录/退出后 `when` 分支切换，旧的 `NavHost` 完全 dispose，新的 `NavHost` 创建，无返回栈污染
- `collectAsState(initial = AppStartState.Loading)` 确保初始渲染不显示 Login

## 5. AppNavHost 防闪屏与防重复重建

```kotlin
when (startState) {
    AppStartState.Loading -> {
        // 没有 NavHost，只有 Loading UI
        Box(...) { CircularProgressIndicator() }
    }
    is AppStartState.LoggedIn -> {
        // 创建 NavHost，startDestination = Home
        AppNavHostContent(...)
    }
    is AppStartState.LoggedOut -> {
        // 创建 NavHost，startDestination = Login
        AppNavHostContent(...)
    }
}
```

- `when` 分支切换时 Compose 自动 dispose 旧分支所有 composable（包括 NavHost）
- 登录/退出后 NavHost 完全重建，无残留返回栈
- 同一个分支内的 Flow 重复 emit 相同值不会重建 NavHost（Compose 重组仅更新已有 state）
- `rememberNavController()` 在 NavHost 重建时自动创建新实例

## 6. app 模块变更

### 6.1 删除

| 文件 | 原因 |
|---|---|
| `app/.../SessionManager.kt` | 被 data:session RepositoryImpl 替代 |
| `app/test/.../SessionManagerTest.kt` | 被 domain/data 层测试覆盖 |

### 6.2 新增

| 文件 | 作用 |
|---|---|
| `app/.../navigation/AppStartState.kt` | `sealed interface { Loading, LoggedIn, LoggedOut }` |

### 6.3 修改

| 文件 | 变更内容 |
|---|---|
| `app/.../JensenKotlinApp.kt` | AppContainer 移除 `sessionManager`，新增 DataStore + SessionRepository + 3 UseCases |
| `app/.../navigation/AppNavHost.kt` | 启动流程改为 session 驱动，使用 `observeSessionUseCase` + `AppStartState` |

## 7. 测试

### domain:session（6 个用例）

| 测试类 | 用例数 | 覆盖范围 |
|---|---|---|
| `ObserveSessionUseCaseTest` | 3 | 初始未登录、markLoggedIn 后已登录、clearSession 后未登录 |
| `MarkLoggedInUseCaseTest` | 1 | invoke 委托到 repository |
| `ClearSessionUseCaseTest` | 1 | invoke 委托到 repository |

### data:session（8 个用例）

| 测试类 | 用例数 | 覆盖范围 |
|---|---|---|
| `SessionRepositoryImplTest` | 8 | 初始态、markLoggedIn、clearSession、Flow 状态更新、多 key 隔离、新实例持久化验证 |

data:session 测试使用 `PreferenceDataStoreFactory.create` + 临时文件，不依赖 Android 环境。

## 8. 为什么使用 DataStore 而不是 Room

| 对比维度 | DataStore Preferences | Room |
|---|---|---|
| 数据量 | 极小（1 个 boolean key） | 适合复杂关系型数据 |
| 类型安全 | 通过特定 key 访问 | 强类型 Entity + DAO |
| 异步 | Flow 原生 | Flow 通过 DAO |
| 依赖大小 | 轻量 | 较重（需要 KSP + 注解处理器） |
| 适用场景 | 简单 KV 存储 | 复杂数据库操作 |

本阶段只需要持久化 1 个 boolean 值，DataStore Preferences 是最轻量且正确的选择。

## 9. 为什么不保存 token

本阶段不接真实登录接口，`FakeAuthRepository` 的登录验证不产生 token。保存 token 需要：
1. 真实的 Auth API（`:data:auth` 接入 `:core:network`）
2. 安全的 token 存储方案（后续可引入 `:core:security`）
3. AuthorizationHeaderInterceptor 自动注入

token 持久化是独立阶段的工作，本阶段不涉及。

## 10. 为什么删除旧 SessionManager

| 对比 | 旧 SessionManager | 新 SessionRepositoryImpl |
|---|---|---|
| 存储 | 内存 | DataStore Preferences |
| 观察 | 无（需手动调用 isLoggedIn） | Flow 自动推送 |
| 持久化 | 不持久化 | 写入磁盘，App 重启保留 |
| 模块 | app（内联类） | data:session（独立模块） |

保留两套状态源必然导致不一致 bug。新方案完全覆盖旧功能且更强。

## 11. 为什么 feature 不直接感知 session

- `feature:login` 仍然只通过 `onLoginSuccess: () -> Unit` 回调通知 app
- `feature:home` 仍然只通过 `onLogout: () -> Unit` 回调通知 app
- 两个 feature 不需要知道 session 是否存在、如何持久化
- app 层（组装层）负责协调：收到 `onLoginSuccess` → 调用 `markLoggedInUseCase` → session 持久化 → Flow 通知 AppNavHost

保持 feature 对 session 无感知，符合 Clean Architecture 层间依赖规则。

## 12. Gradle 变更

### 新增版本与依赖

```toml
[versions]
datastore = "1.2.1"

[libraries]
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
```

### 新增模块

```kotlin
include(":core:datastore")
include(":domain:session")
include(":data:session")
```

### app/build.gradle.kts 新增

```kotlin
implementation(project(":core:datastore"))
implementation(project(":domain:session"))
implementation(project(":data:session"))
```

## 13. 架构边界检查

| 规则 | 状态 |
|---|---|
| domain:session 不依赖 Android | ✓ |
| domain:session 不依赖 DataStore | ✓ |
| domain:session 不依赖 data | ✓ |
| domain:session 不依赖 feature | ✓ |
| feature 不依赖 data:session | ✓ |
| feature 不依赖 core:datastore | ✓ |
| feature 不直接依赖 domain:session | ✓ |
| ViewModel 不持有 DataStore | ✓ |
| ViewModel 不持有 Context | ✓ |
| ViewModel 不持有 NavController | ✓ |
| app 可依赖 data:session + domain:session + core:datastore | ✓ |
| data:session 实现 domain:session | ✓ |
| data:session 可依赖 core:datastore + domain:session | ✓ |
| core:datastore 不含业务 key | ✓ |
| Session key 只放在 data:session（internal） | ✓ |
| 不保存 token / 手机号 / 密码 / Authorization / Cookie | ✓ |
| 不引入 Hilt / Room | ✓ |
| 不升级核心版本 | ✓ |

## 14. 验证命令

```bash
./gradlew :domain:session:test
./gradlew :data:session:testDebugUnitTest
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

## 15. 关键决策记录

### 为什么 Context.appPreferencesDataStore 不使用 Context.dataStore？

避免命名过于泛化，与其他 DataStore 实例冲突。`appPreferencesDataStore` 明确表达"应用级偏好存储"的语义。

### 为什么用 collectAsState(initial = Loading) 而不是先在 ViewModel 中处理？

Loading 状态是纯 UI 行为——决定显示什么导航页面。ViewModel 不应持有 NavController，而 AppNavHost 是 NavHost 的唯一所有者。Loading/LoggedIn/LoggedOut 是导航状态的三种分支，属于 app 层的组合职责。

### 为什么 AppStartState 不放在单独的文件包？

One file 足够简单（5 行代码 + 注释），和 AppNavHost 同属 `navigation` 包，表达"这是导航启动状态"的语义。

## 16. 后续计划

- **真实 token 持久化**：接入真实 Auth API 后，通过 `:core:security` 安全保存 token
- **userId/displayName 持久化**：需要时在 `SessionState` 中扩展字段，同步修改 `data:auth`、`feature:login`、`SessionKeys`
- **自动登录**：本阶段持久化 isLoggedIn 后，App 重启时自动进入 Home，后续可结合 token 刷新实现无感登录
- **DataStore migration**：如果 SessionState 字段需要增减，DataStore 支持 JSON-based migration

# Stage 03 — App Shell & Navigation 应用壳与导航

## 1. 阶段目标

为项目搭建应用壳（App Shell），包含：

- **路由定义**：在 `core:navigation` 中集中定义所有导航路由；
- **首页（Home）**：登录成功后显示的首页，包含退出登录功能；
- **导航框架**：使用 Jetpack Compose Navigation 实现 Login → Home → Login 的完整跳转；
- **Session 管理**：在 app 层维护登录态，不暴露给 feature 模块；
- **完整的导航闭环验证**：登录成功 → 进入 Home → 退出 → 回到 Login。

## 2. 用户原始要求

- 使用 Jetpack Compose Navigation（`navigation-compose`）；
- SessionManager 只放在 app 模块，不暴露给 feature 模块；
- `core:navigation` 保持纯 Kotlin，只定义 AppRoute，不包含 NavController、Composable 或任何 Android/Compose/Navigation 依赖；
- app 层持有 NavController，ViewModel 不持有 NavController；
- HomeRoute 和 Feature 通过回调（如 `onLogout`）与 app 层交互，不直接导航；
- 导航逻辑：登录成功 → Home；Home 退出 → Login，使用 `popUpTo` 清除回退栈；
- 不升级任何已有版本（AGP、Kotlin、Compose BOM 等）；
- 不引入 .idea、.kotlin、build 等文件到 git 跟踪。

## 3. Claude Code 初始设计

### 3.1 新增模块

| 模块 | 类型 | 职责 |
|---|---|---|
| `:core:navigation` | Kotlin Library | AppRoute 路由定义（纯 Kotlin，无导航库依赖） |
| `:feature:home` | Android Library + Compose | 首页、HomeViewModel、HomeContract |

### 3.2 新增核心类

| 类/文件 | 所在模块 | 职责 |
|---|---|---|
| `AppRoute` | core:navigation | Login、Home 路由常量密封类 |
| `HomeUiState/HomeUiAction/HomeUiEffect` | feature:home | 首页 UDF 三件套 |
| `HomeViewModel` | feature:home | 首页 ViewModel（无外部依赖） |
| `HomeScreen` | feature:home | 首页 Composable UI |
| `HomeRoute` | feature:home | 连接 HomeViewModel 和 HomeScreen |
| `SessionManager` | app | 内存登录态管理 |
| `AppNavHost` | app | Compose Navigation NavHost |

### 3.3 数据流与导航闭

```
LoginRoute
  → onLoginSuccess:
      → SessionManager.markLoggedIn()
      → navController.navigate(Home) { popUpTo(Login) { inclusive = true } }
      → Home Screen 展示

HomeRoute
  → onLogout:
      → SessionManager.clearSession()
      → navController.navigate(Login) { popUpTo(Home) { inclusive = true } }
      → Login Screen 展示
```

### 3.4 关键技术选择

- `navigation-compose` 版本 2.8.5（匹配现有 lifecycle 版本生态）；
- `popUpTo` 加 `inclusive = true` 防止回退到已销毁页面；
- `SessionManager` 是纯内存类，不涉及持久化。

## 4. 用户二次沟通与修正意见

### 4.1 navigation-compose 版本

确认 `2.8.5` 与 `lifecycle-runtime-ktx 2.10.0` 和 Compose BOM 2026.02.01 兼容。允许添加此版本，但不升级任何已有版本。

### 4.2 core:navigation 零依赖

确认 `core:navigation` 为纯 Kotlin 模块，不依赖 Android、Compose、Navigation 库。

### 4.3 AppNavHost 位置

确认 `AppNavHost` 放在 app 模块（`app/.../navigation/AppNavHost.kt`），不在 core:navigation 中。

### 4.4 所有其他约束

所有 Stage 02 中的架构约束继续适用。

## 5. 最终执行方案

### 5.1 新增模块

| 模块 | type | 依赖 |
|---|---|---|
| `:core:navigation` | jensen.kotlin.library | 纯 Kotlin，无任何依赖 |
| `:feature:home` | jensen.android.library + compose | core:common、core:designsystem、core:logging |

### 5.2 AppShell 结构

```
app/.../navigation/AppNavHost.kt
    └── NavHost(startDestination = "login")
        ├── composable("login")
        │   └── LoginRoute(loginUseCase, onLoginSuccess = { ... })
        └── composable("home")
            └── HomeRoute(onLogout = { ... })
```

### 5.3 最终文件结构

```
app/src/main/java/com/example/jensenkotlinapp/
├── JensenKotlinApp.kt         ← 更新：AppContainer 添加 sessionManager
├── MainActivity.kt            ← 更新：使用 AppNavHost
├── SessionManager.kt          ← 新增
└── navigation/
    └── AppNavHost.kt          ← 新增

app/src/test/java/.../
└── SessionManagerTest.kt      ← 新增

core/navigation/
├── build.gradle.kts           ← 新增
└── src/main/kotlin/.../
    └── AppRoute.kt            ← 新增

core/navigation/src/test/.../
└── AppRouteTest.kt            ← 新增

feature/home/
├── build.gradle.kts           ← 新增
└── src/main/kotlin/.../feature/home/
    ├── HomeContract.kt        ← 新增
    ├── HomeViewModel.kt       ← 新增
    ├── HomeScreen.kt          ← 新增
    └── HomeRoute.kt           ← 新增

feature/home/src/test/.../
└── HomeViewModelTest.kt       ← 新增
```

### 5.4 SessionManager 设计

```kotlin
class SessionManager {
    private var _isLoggedIn = false
    val isLoggedIn: Boolean get() = _isLoggedIn

    fun markLoggedIn() { _isLoggedIn = true }
    fun clearSession() { _isLoggedIn = false }
}
```

## 6. 模块依赖关系

```
:app (组装层)
├── :feature:login
├── :feature:home              ← 新增
├── :data:auth
├── :domain:auth
├── :core:navigation           ← 新增
├── :core:designsystem
├── :core:logging
└── navigation-compose 库

:feature:home (新增)
├── :core:common
├── :core:designsystem
└── :core:logging
（无 domain 依赖 — 首页 ViewModel 无外部依赖）

:core:navigation (新增)
├── 纯 Kotlin
└── 无任何依赖

app 内部:
├── SessionManager       ← 不暴露给 feature
├── AppNavHost           ← 持有 NavController
└── AppContainer         ← 组合根
```

## 7. 新增文件

### core:navigation（2 个源文件）

| 文件 | 作用 |
|---|---|
| `core/navigation/build.gradle.kts` | Kotlin library 配置 |
| `core/navigation/.../AppRoute.kt` | 路由密封类（Login、Home） |
| `core/navigation/.../AppRouteTest.kt` | 路由常量测试 |

### feature:home（4 个源文件 + 1 个测试）

| 文件 | 作用 |
|---|---|
| `feature/home/build.gradle.kts` | Android library + Compose opt-in |
| `feature/home/.../HomeContract.kt` | HomeUiState、HomeUiAction、HomeUiEffect |
| `feature/home/.../HomeViewModel.kt` | 无外部依赖，仅处理 LogoutClicked |
| `feature/home/.../HomeRoute.kt` | 创建 ViewModel、收集 State/Effect |
| `feature/home/.../HomeScreen.kt` | 标题 + 描述 + 退出按钮 |
| `feature/home/.../HomeViewModelTest.kt` | 3 个测试用例 |

### app（3 个源文件）

| 文件 | 作用 |
|---|---|
| `app/.../SessionManager.kt` | 内存登录态管理 |
| `app/.../navigation/AppNavHost.kt` | Compose Navigation NavHost |
| `app/.../SessionManagerTest.kt` | 5 个测试用例 |

## 8. 修改文件

| 文件 | 修改原因 |
|---|---|
| `gradle/libs.versions.toml` | 添加 navigationCompose = "2.8.5" + androidx-navigation-compose |
| `settings.gradle.kts` | 添加 core:navigation、feature:home |
| `app/build.gradle.kts` | 添加 feature:home、core:navigation、navigation-compose 依赖 |
| `app/.../JensenKotlinApp.kt` | AppContainer 添加 sessionManager |
| `app/.../MainActivity.kt` | 替换 LoginRoute 为 AppNavHost |

## 9. 架构边界约束

- **SessionManager 仅在 app 模块**：feature 模块无法访问 SessionManager，所有「是否已登录」的判断由 app 层处理；
- **Feature 通过回调导航**：HomeRoute/LoginRoute 不持有 NavController，通过 `onLogout`、`onLoginSuccess` 回调触发导航；
- **NavController 在 app 层**：AppNavHost 创建并持有 NavController，ViewModel 层无导航逻辑；
- **core:navigation 无依赖**：纯 Kotlin，不含 Compose/Navigation 库引用；
- **Home ViewModel 无外部依赖**：不依赖 UseCase、Repository 或任何业务接口；
- **popUpTo 正确性**：Login → Home 后清除 Login 回退栈；Home → Login 后清除 Home 回退栈；
- **不升级已有版本**：仅新增 navigation-compose 2.8.5，不修改 AGP/Kotlin/Compose BOM 等。

## 10. 验证命令与结果

```bash
./gradlew assembleDebug      # PASS
./gradlew test                # PASS
./gradlew lintDebug           # PASS
```

测试计数：AppRouteTest(1) + HomeViewModelTest(3) + SessionManagerTest(5) + 之前阶段 15 = 24 tests passing。

## 11. 本阶段关键决策

### 为什么 core:navigation 保持纯 Kotlin？

- 不是所有需要路由定义的地方都需要 Navigation Compose 库；
- 保持了核心模块的轻量化，ViewModel 或 UseCase 中可以引用 AppRoute 而不引入 Compose/Navigation 依赖；
- 后续如果切换导航方案（如 Voyager、Decompose），路由定义不受影响。

### 为什么 SessionManager 放在 app 模块？

- SessionManager 属于应用级状态，不是业务模块的职责；
- feature 模块不关心「谁在管理会话」，它们只接收回调；
- 放在 app 模块避免了 SessionManager 成为跨模块共享状态，降低了耦合；
- 后续切换到 DataStore 持久化时，改动范围仅限于 app 模块。

### 为什么 AppNavHost 放在 app 模块而非 core:navigation？

- AppNavHost 包含了模块装配逻辑（new LoginUseCase(authRepository) 调用链），属于组装层职责；
- 如果放在 core:navigation，会迫使 core:navigation 依赖 feature:login、feature:home 等模块，违反依赖规则；
- app 模块作为组装层，天然适合做这种装配工作。

### 为什么 HomeViewModel 没有任何外部依赖？

- HomePage 初期只是一个静态信息展示页 + 退出按钮，不需要调用 API、读取数据库或使用任何 UseCase；
- 这验证了 ViewModel 可以做到完全无外部依赖，仅依赖 ViewModel() 基类即可工作；
- 后续如果需要展示用户信息等动态数据，再按需引入依赖。

## 12. 遗留问题与后续计划

- **登录态未持久化**：SessionManager 是内存状态，App 重启后需要重新登录。后续通过 DataStore 或 EncryptedSharedPreferences 持久化；
- **未接入真实网络**：FakeAuthRepository 需要替换为 Retrofit 实现；
- **未做 Splash 页**：正式应用中通常有 Splash 页判断登录态并决定起始目的地；
- **未做统一错误页面/对话框**：网络错误、超时等应统一处理；
- **未做导航参数传递**：后续可能需要传递用户信息等到 Home 页面；
- **AppRoute 尚未扩展**：随着更多 feature 加入，路由定义将增加；
- **导航动画**：当前未配置页面切换动画；
- **深层链接**：尚未支持深层链接。

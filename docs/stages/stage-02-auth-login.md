# Stage 02 — Auth/Login 第一个业务闭环

## 1. 阶段目标

创建项目第一个完整的业务闭环：用户登录功能。通过这个功能验证 Clean Architecture 层间依赖规则在工作中的可行性，建立 feature → domain → data 的标准调用链路。

## 2. 用户原始要求

- 实现一个手机号+密码的登录页；
- 验证在真实网络未接入前，使用 FakeAuthRepository 模拟登录；
- 登录按钮点击后显示 loading，登录成功或失败都有相应反馈；
- 输入校验在 UseCase 层完成，不放在 ViewModel 或 UI 层；
- 校验失败应有明确的字段级错误提示（如手机号/密码格式错误）；
- 密码输入框要有密码遮挡；
- 所有文案用中文；
- **不在 feature 模块中引用 app 模块**；
- **不在 LoginResult 中包含 token**（暂不需要）；
- **不打印手机号、密码等敏感信息**。

后续补充要求：

- 需要包含完整的单元测试：LoginUseCaseTest、FakeAuthRepositoryTest、LoginViewModelTest；
- AppError 需要区分 Validation（输入校验）、Business（业务错误，如密码错误）、Unknown（未知错误）；
- 不使用 AppLoggerFactory 或从 Application 获取依赖；LoginRoute 通过参数接收 LoginUseCase；
- Gradle DSL 风格必须与现有项目一致，不混用。

## 3. Claude Code 初始设计

### 3.1 新增模块

| 模块 | 类型 | 职责 |
|---|---|---|
| `:domain:auth` | Kotlin Library | AuthRepository 接口、LoginResult 模型、LoginUseCase |
| `:data:auth` | Android Library | FakeAuthRepository 实现 |
| `:feature:login` | Android Library + Compose | 登录页面、LoginViewModel、LoginContract |

### 3.2 新增核心类

| 类/文件 | 所在模块 | 职责 |
|---|---|---|
| `AuthRepository` | domain:auth | 登录接口定义 |
| `LoginResult` | domain:auth | 登录成功结果模型 |
| `LoginUseCase` | domain:auth | 输入校验 + 委托 AuthRepository |
| `FakeAuthRepository` | data:auth | 模拟登录（硬编码 13800138000/123456） |
| `LoginUiState/LoginUiAction/LoginUiEffect` | feature:login | UDF 三件套 |
| `LoginViewModel` | feature:login | 业务逻辑编排 |
| `LoginScreen` | feature:login | Compose UI |
| `LoginRoute` | feature:login | 连接 ViewModel 和 Screen |

### 3.3 初始设计中的依赖注入方案

初始设计拟在 `LoginRoute` 中通过 `(context.applicationContext as JensenKotlinApp).container` 获取 LoginUseCase。用户明确拒绝此方案。

## 4. 用户二次沟通与修正意见

### 4.1 依赖注入方式（关键修正）

用户拒绝在 feature 模块中使用 `(context.applicationContext as JensenKotlinApp).container` 获取依赖，原因：

> feature 模块不能引用 app 模块

**修正方案**：LoginRoute 通过参数接收 LoginUseCase，由 app 模块的 MainActivity 在调用时传入。

### 4.2 LoginResult 设计

用户拒绝在 LoginResult 中包含 token 字段。

**修正方案**：LoginResult 仅包含 userId 和 displayName。

### 4.3 AppError 层次结构

用户拒绝将输入校验错误映射为 `AppError.Unknown`，要求：

| 错误场景 | AppError 类型 |
|---|---|
| 手机号/密码格式不正确 | `AppError.Validation(field, message)` |
| 账号或密码错误 | `AppError.Business(message)` |
| 意外的未知错误 | `AppError.Unknown(message)` |

需在 AppError 中添加 `abstract val message` 属性，确保所有子类都携带可读消息。

### 4.4 数据流设计

用户明确 validation 逻辑应在 LoginUseCase 中完成，ViewModel 只做 UI 状态映射：

```
UI Action → LoginUseCase → AppResult.Success → UiEffect.LoginSuccess
                         → AppResult.Error(Validation) → 字段级错误提示
                         → AppResult.Error(Business) → 通用登录错误
```

### 4.5 日志敏感信息

明确要求不得打印：

- 手机号（即使打码也不行）
- 密码
- token

### 4.6 Gradle DSL 风格一致性

要求不要混用不同 DSL 风格（如 alias(libs.xxx) 和直接写版本字符串在一个文件中）。

## 5. 最终执行方案

### 5.1 新增模块

| 模块 | build 类型 | 依赖 |
|---|---|---|
| `:domain:auth` | jensen.kotlin.library | core:common、core:model、coroutines-core |
| `:data:auth` | jensen.android.library | domain:auth、core:common、core:logging |
| `:feature:login` | jensen.android.library + compose | domain:auth、core:designsystem、core:common、core:logging |

### 5.2 AppContainer 手动 DI

在 app 模块创建 `JensenKotlinApp : Application()`，持有 `AppContainer` 内部类作为临时组合根：

```kotlin
class JensenKotlinApp : Application() {
    val container: AppContainer by lazy { AppContainer() }

    inner class AppContainer {
        val authRepository = FakeAuthRepository()
        val loginUseCase = LoginUseCase(authRepository)
    }
}
```

### 5.3 关键修正

- Compose 插件从约定插件中移除，改为各模块显式 opt-in；
- AppError 增加 Validation 和 Business 子类，所有子类增加 `abstract val message`；
- 测试配置中增加 `testOptions { unitTests { isReturnDefaultValues = true } }` 解决 `android.util.Log` not mocked 问题。

### 5.4 数据流

```
用户在 LoginScreen 输入
  → onAction(PhoneNumberChanged, PasswordChanged, LoginClicked)
  → LoginViewModel.onAction()
  → LoginUseCase.invoke(phone, password)
      → 校验输入 → Validation Error → ViewModel 映射字段错误
      → 委托 AuthRepository.login()
          → FakeAuthRepository (1.5s delay)
              → 正确凭据 → LoginResult → UiEffect.LoginSuccess
              → 错误凭据 → AppError.Business → loginError
  → Compose UI 响应式更新
```

## 6. 模块依赖关系

```
:app (组装层)
├── :feature:login
├── :data:auth
└── :domain:auth

:feature:login
├── :domain:auth           ← 通过接口依赖，不关心实现
├── :core:designsystem
├── :core:common
└── :core:logging

:data:auth
├── :domain:auth           ← 实现 domain 接口
├── :core:common
└── :core:logging

:domain:auth               ← 纯 Kotlin，无 Android 依赖
├── :core:common
└── :core:model

依赖方向: app → feature → domain ← data → domain
                              ↑ 依赖反转
```

## 7. 新增文件

### domain:auth（3 个源文件 + 1 个测试）

| 文件 | 作用 |
|---|---|
| `domain/auth/build.gradle.kts` | Kotlin library，依赖 core:common、core:model |
| `domain/auth/.../AuthRepository.kt` | 登录接口定义 |
| `domain/auth/.../LoginResult.kt` | 登录成功结果（userId, displayName） |
| `domain/auth/.../LoginUseCase.kt` | 输入校验 + 委托仓库 |
| `domain/auth/.../LoginUseCaseTest.kt` | 6 个测试用例 |

### data:auth（2 个源文件 + 1 个测试）

| 文件 | 作用 |
|---|---|
| `data/auth/build.gradle.kts` | Android library，testOptions 配置 |
| `data/auth/.../FakeAuthRepository.kt` | 模拟登录实现 |
| `data/auth/.../FakeAuthRepositoryTest.kt` | 3 个测试用例 |

### feature:login（4 个源文件 + 1 个测试）

| 文件 | 作用 |
|---|---|
| `feature/login/build.gradle.kts` | Android library + Compose opt-in |
| `feature/login/.../LoginContract.kt` | LoginUiState、LoginUiAction、LoginUiEffect |
| `feature/login/.../LoginViewModel.kt` | 接收 LoginUseCase，编排登录流程 |
| `feature/login/.../LoginRoute.kt` | 创建 ViewModel、收集 State/Effect |
| `feature/login/.../LoginScreen.kt` | 两个输入框 + 登录按钮 + 错误提示 + loading |
| `feature/login/.../LoginViewModelTest.kt` | 6 个测试用例 |

### app 模块（2 个源文件 + 1 个 manifest 修改）

| 文件 | 作用 |
|---|---|
| `app/.../JensenKotlinApp.kt` | Application + AppContainer（手动 DI） |
| `AndroidManifest.xml` | 添加 android:name=".JensenKotlinApp" |

## 8. 修改文件

| 文件 | 修改原因 |
|---|---|
| `build-logic/.../AndroidApplicationConventionPlugin.kt` | **移除** Compose 插件 apply — 改为各模块显式 opt-in |
| `build-logic/.../AndroidLibraryConventionPlugin.kt` | **移除** Compose 插件 apply + buildFeatures |
| `build-logic/.../KotlinLibraryConventionPlugin.kt` | 添加 JavaPluginExtension Java 11 兼容配置 |
| `core/common/.../AppResult.kt` | 添加 AppError.Validation、AppError.Business、abstract val message |
| `core/designsystem/build.gradle.kts` | 显式添加 compose 插件 + buildFeatures |
| `app/build.gradle.kts` | 添加 feature:login、data:auth、domain:auth 依赖 |
| `app/.../MainActivity.kt` | 移除模板代码，接入 LoginRoute |
| `gradle/libs.versions.toml` | 添加 coroutines-test、lifecycle-viewmodel-compose、lifecycle-runtime-compose |
| `settings.gradle.kts` | 添加 include domain、data、feature 模块 |

## 9. 架构边界约束

- **Feature 不依赖 app**：LoginRoute 通过参数接收 LoginUseCase，不自己从 Application 获取；
- **Feature 不依赖 data**：feature:login 只依赖 domain:auth，不直接引用 FakeAuthRepository；
- **Domain 为纯 Kotlin**：不依赖 Android、Compose、Hilt、Retrofit、Room；
- **Data 实现 Domain**：FakeAuthRepository 实现 AuthRepository 接口；
- **ViewModel 不持有 Context、Activity、NavController**；
- **ViewModel 不直接调用 Retrofit/Room/DataStore**；
- **UiState、UiAction、UiEffect 分离**；
- **不打印敏感信息**（手机号、密码、token）；
- **Compose 显式 opt-in**：每个需要 Compose 的模块自行启用；
- **不升级已有核心版本**；
- **不引入尚未规划的三方库**。

## 10. 验证命令与结果

```bash
./gradlew assembleDebug      # PASS（约 60s）
./gradlew test                # PASS — LoginUseCaseTest(6) + FakeAuthRepositoryTest(3) + LoginViewModelTest(6) = 15 tests
./gradlew lintDebug           # PASS
```

## 11. 本阶段关键决策

### 为什么暂不引入 Hilt？

项目尚处于早期，仅有一个 Module Group（auth），Hilt 的模块化配置（Hilt module、@Component、@EntryPoint、多模块绑定规则）带来的复杂度远高于收益。使用 `AppContainer` 内联类作为临时组合根，改动集中、易于理解。待模块数量增长到 3-5 个业务组时再引入 Hilt。

### 为什么 Compose 要从约定插件中移除？

因为约定插件在 `build-logic` 项目中，而 Compose 编译器插件（`org.jetbrains.kotlin.plugin.compose`）需要匹配 Kotlin 编译器版本。当约定插件统一 apply Compose 时，所有 Android 模块（包括不需要 Compose 的 data 模块）都获得了 Compose 依赖，这是不必要的。改为显式 opt-in 后，各模块自行决定是否启用 Compose。

### 为什么 LoginRoute 接收 LoginUseCase 而不自己获取？

这遵循了「依赖反转 + 控制反转」原则。LoginRoute（feature 层）不知道 LoginUseCase 的来源——它既不从 Application 获取，也不自己创建。由 app 组装层在调用 `LoginRoute(loginUseCase = ..., onLoginSuccess = ...)` 时注入。这使得 feature 模块的可测试性和模块独立性达到最大。

### 为什么 AppError 要有 abstract val message？

确保每个错误子类都必须提供可读消息，避免出现没有消息的 Unknown error。同时让 ViewModel 层可以统一通过 `error.message` 来展示错误信息，无需针对每个子类做模式匹配。

### 为什么 LoginResult 不含 token？

因为当前阶段没有真实网络、没有持久化、不需要 token。过早引入 token 会迫使 data 层做 token 管理，增加不必要的复杂度。token 会在后续阶段需要时再添加。

## 12. 遗留问题与后续计划

- **登录态未持久化**：当前登录状态仅存在于 AppContainer 中的 SessionManager（尚未创建），App 重启后需要重新登录。
- **无真实网络**：FakeAuthRepository 需要替换为 Retrofit 实现。
- **无 token 管理**：后续需要 token 存储、刷新机制。
- **暂未引入 DataStore**：首选项/登录态持久化依赖 DataStore。
- **阶段 03 将建立 App Shell**：创建 Home 页面，接入 Navigation，实现登录后的页面跳转。

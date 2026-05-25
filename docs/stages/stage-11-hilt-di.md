# Stage 11 — Hilt Dependency Injection

## 目标

引入 Hilt 依赖注入，将 AppContainer 中的手动依赖组装迁移为 Hilt 标准注入，同时不修改任何业务逻辑。

## 为什么 Stage 11 引入 Hilt

前 10 个阶段使用手动 DI（AppContainer）验证了 Clean Architecture 层间依赖规则的可行性。引入 Hilt 是为了：

1. 替代逐步膨胀的 AppContainer，用声明式 Module 组织依赖
2. ViewModel 通过 @HiltViewModel 自动获取 UseCase，消除 Route 中的手动 factory 代码
3. 为后续测试替换实现、dev/staging/prod 配置、真实 Auth/Token 接入奠定基础

## 为什么之前先手动 DI

- Stage 02–10 的重点是验证架构分层，手动 DI 让依赖关系显式可见
- 避免 Hilt 学习曲线和配置复杂度过早引入
- 快速迭代模块结构，不受 DI 框架约束

## 版本选择

| 组件 | 版本 | 说明 |
|---|---|---|
| Hilt | 2.59.2 | 通过 KSP 编译，不使用 kapt |
| hilt-navigation-compose | 1.3.0 | 提供 hiltViewModel() Composable |
| KSP | 2.2.10-2.0.2 | 已存在，未升级 |

## Gradle 变更

### `gradle/libs.versions.toml`

```toml
[versions]
hilt = "2.59.2"
hiltNavigationCompose = "1.3.0"

[libraries]
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }

[plugins]
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

### `build.gradle.kts` (root)

```kotlin
alias(libs.plugins.hilt) apply false
```

### `app/build.gradle.kts`

新增：
- plugins: `alias(libs.plugins.hilt)`, `alias(libs.plugins.ksp)`
- deps: `hilt-android`, `hilt-compiler` (ksp), `hilt-navigation-compose`
- testOptions: `isReturnDefaultValues = true`

### 三个 feature 模块

每个新增：
- plugins: `alias(libs.plugins.hilt)`, `alias(libs.plugins.ksp)`
- deps: `hilt-android`, `hilt-compiler` (ksp), `hilt-navigation-compose`

feature:content 额外新增：
- `implementation(project(":core:navigation"))` — 用于 SavedStateHandle 读取 ARG_CONTENT_ID

## 模块渗透策略

| 层 | Hilt 渗透 | 理由 |
|---|---|---|
| **app** | 完全渗透 — @HiltAndroidApp, @AndroidEntryPoint, di/ Modules | app 是 DI 组装入口 |
| **feature** | ViewModel 使用 @HiltViewModel + hiltViewModel() | 不参与依赖组装，无 @Module |
| **domain** | **零渗透** | UseCase 保持普通 constructor，由 app/di @Provides 提供 |
| **data** | **零渗透** | RepositoryImpl 保持 internal + 普通 constructor，由 app/di @Provides 提供 |
| **core** | **零渗透** | Database/DataStore/Network 工厂由 app/di @Provides 调用 |

## DI Module 设计

所有 Module 位于 `app/src/main/java/com/example/jensenkotlinapp/di/`：

### AppConfigModule

```kotlin
@Module @InstallIn(SingletonComponent::class)
object AppConfigModule {
    @Provides @Singleton
    fun provideAppConfig(): AppConfig = AppConfigProvider.fromBuildConfig()
}
```

### DatabaseModule

```kotlin
@Module @InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): JensenDatabase

    @Provides
    fun provideContentDao(database: JensenDatabase): ContentDao
}
```

### SessionModule

```kotlin
@Module @InstallIn(SingletonComponent::class)
object SessionModule {
    @Provides @Singleton fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences>
    @Provides @Singleton fun provideSessionRepository(...): SessionRepository
    @Provides @Singleton fun provideObserveSessionUseCase(...): ObserveSessionUseCase
    @Provides @Singleton fun provideMarkLoggedInUseCase(...): MarkLoggedInUseCase
    @Provides @Singleton fun provideClearSessionUseCase(...): ClearSessionUseCase
}
```

### AuthModule

```kotlin
@Module @InstallIn(SingletonComponent::class)
object AuthModule {
    @Provides @Singleton fun provideAuthRepository(): AuthRepository = FakeAuthRepository()
    @Provides @Singleton fun provideLoginUseCase(...): LoginUseCase
}
```

### ContentModule

```kotlin
@Module @InstallIn(SingletonComponent::class)
object ContentModule {
    @Provides @Singleton
    fun provideContentRepository(appConfig: AppConfig, contentDao: ContentDao): ContentRepository {
        return when (appConfig.contentRemoteMode) {
            Fake -> ContentDataSourceFactory.createFakeRepository(contentDao)
            Retrofit -> {
                val okHttpClient = OkHttpClientFactory.create()
                val retrofit = RetrofitFactory.create(appConfig.contentBaseUrl, okHttpClient)
                ContentDataSourceFactory.createRetrofitRepository(retrofit, contentDao)
            }
        }
    }
    @Provides @Singleton fun provideGetContentListUseCase(...)
    @Provides @Singleton fun provideGetContentDetailUseCase(...)
}
```

关键：Retrofit 仍在 Retrofit 分支内部创建，保持 Stage 09 懒初始化语义。不单独提供全局 OkHttpClient/Retrofit。

## AppNavViewModel

新增 `app/navigation/AppNavViewModel.kt`：

```kotlin
@HiltViewModel
class AppNavViewModel @Inject constructor(
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val markLoggedInUseCase: MarkLoggedInUseCase,
    private val clearSessionUseCase: ClearSessionUseCase,
) : ViewModel() {
    val startState: StateFlow<AppStartState> = observeSessionUseCase()
        .map { ... }
        .stateIn(viewModelScope, WhileSubscribed(5000), AppStartState.Loading)

    fun onLoginSuccess() { markLoggedInUseCase() }
    fun onLogout() { clearSessionUseCase() }
}
```

**职责**：
- 观察 session → 产出 AppStartState
- onLoginSuccess → mark session
- onLogout → clear session

**不持有 NavController**。导航由 AppNavHost Composable 在调用 ViewModel 方法后执行 `navController.navigate()`。

## ViewModel 迁移

| ViewModel | 变化 |
|---|---|
| LoginViewModel | 添加 @HiltViewModel + @Inject constructor |
| HomeViewModel | 添加 @HiltViewModel + @Inject constructor() |
| ContentListViewModel | 添加 @HiltViewModel + @Inject constructor |
| ContentDetailViewModel | 添加 @HiltViewModel + @Inject constructor(SavedStateHandle, ...) |

### ContentDetailViewModel SavedStateHandle

```kotlin
private val contentId = savedStateHandle
    .get<String>(AppRoute.ContentDetail.ARG_CONTENT_ID)
    .orEmpty()
```

参数名一致性：
- `AppRoute.ContentDetail.ARG_CONTENT_ID = "contentId"`
- AppNavHost: `navArgument(AppRoute.ContentDetail.ARG_CONTENT_ID)`
- SavedStateHandle: `get<String>(AppRoute.ContentDetail.ARG_CONTENT_ID)`

feature:content 新增对 core:navigation 的依赖（纯 Kotlin 路由定义模块，无重量级依赖）。

## Route 简化

所有 Route Composable 不再接收 UseCase 参数：

```kotlin
// Before
fun LoginRoute(loginUseCase: LoginUseCase, onLoginSuccess: () -> Unit)
fun ContentListRoute(getContentListUseCase: GetContentListUseCase, onContentClicked: ..., onBack: ...)
fun ContentDetailRoute(contentId: String, getContentDetailUseCase: GetContentDetailUseCase, onBack: ...)

// After
fun LoginRoute(onLoginSuccess: () -> Unit)
fun ContentListRoute(onContentClicked: (String) -> Unit, onBack: () -> Unit)
fun ContentDetailRoute(onBack: () -> Unit)
```

所有 Route 通过 `hiltViewModel<XxxViewModel>()` 获取 ViewModel。

## AppContainer 删除

- `JensenKotlinApp` 只保留 `@HiltAndroidApp class JensenKotlinApp : Application()`
- `inner class AppContainer` 完全删除
- `MainActivity` 通过 `@AndroidEntryPoint` 启用 Hilt，不再持有 appContainer
- `AppNavHost` 通过 `hiltViewModel<AppNavViewModel>()` 获取 session 状态

## 测试

### 调整

- `ContentDetailViewModelTest`: constructor 从 `(String, UseCase)` 改为 `(SavedStateHandle, UseCase)`，创建 `SavedStateHandle(mapOf("contentId" to "1"))` 模拟
- 新增 `AppNavViewModelTest`: 4 个测试，验证 onLoginSuccess/onLogout 调用正确的 UseCase
- app/build.gradle.kts 新增 `testOptions.unitTests.isReturnDefaultValues = true`
- 新增 `kotlinx-coroutines-test` testImplementation

### 未变

- LoginViewModelTest / HomeViewModelTest / ContentListViewModelTest — constructor 接口不变，零修改通过
- data:content 测试 — 零修改通过
- 不引入 Hilt instrumentation test / Robolectric / connectedAndroidTest

## 架构边界检查

| 规则 | 状态 |
|---|---|
| feature 不依赖 data | ✓ |
| feature 不依赖 app | ✓ (feature 不 import app 包) |
| domain 不依赖 data | ✓ |
| domain 不依赖 Hilt | ✓ |
| core 不依赖 Hilt | ✓ |
| data 不依赖 Hilt | ✓ |
| data 不依赖 app | ✓ |
| AppContainer 已删除 | ✓ |
| MainActivity 不持有 UseCase | ✓ |
| ViewModel 不持有 NavController/Context | ✓ |
| ViewModel 不直接依赖 Retrofit/Room/DataStore | ✓ |
| 所有 @Module 只在 app/di | ✓ |
| 不改业务逻辑 | ✓ |

## 后续扩展

1. **测试替换依赖**：通过 Hilt Test Module 替换 FakeAuthRepository → TestDouble
2. **dev/staging/prod Module**：按 flavor 提供不同 NetworkModule/ContentModule
3. **真实 Auth/Retrofit/Token**：替换 AuthRepository 实现 + 增加 TokenInterceptor
4. **OkHttpClient 抽取**：多接口场景将 OkHttpClient 提到独立 NetworkModule
5. **ViewModel SavedStateHandle 统一**：其他 ViewModel 如需 navigation arg，遵循同样模式

## 验证命令

```bash
./gradlew :app:testDebugUnitTest
./gradlew :feature:login:testDebugUnitTest
./gradlew :feature:home:testDebugUnitTest
./gradlew :feature:content:testDebugUnitTest
./gradlew :data:content:test
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

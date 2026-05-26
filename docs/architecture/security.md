# Security Architecture

本文档描述 JensenKotlinApp 的安全存储架构。

## 1. 模块概览

安全存储能力集中在 `:core:security` 模块，该模块为纯 Kotlin 模块（`jensen.kotlin.library`），不依赖 Android SDK 或 Compose。

### 技术栈

| 组件 | 库 | 用途 |
|---|---|---|
| 接口 | — | `SecureTokenStorage` 纯接口 |
| 当前实现 | DataStore Preferences | Plaintext token 存储（sample only） |

## 2. 核心接口

### SecureTokenStorage

```kotlin
interface SecureTokenStorage {
    fun observeToken(): Flow<AuthToken?>
    suspend fun saveToken(token: AuthToken)
    suspend fun clearToken()
}
```

使用方仅依赖接口，不感知具体存储实现。

## 3. 当前实现：DataStoreTokenStorage

### 重要声明

**DataStoreTokenStorage 是 sample implementation，非生产级加密存储。** Token 以 plaintext 存储在 DataStore Preferences 中。生产环境必须替换为 Keystore-backed encrypted storage（如 `EncryptedSharedPreferences` 或 Android Keystore + AES-GCM）。

### 存储 Keys（internal to core:security）

```kotlin
internal companion object {
    val KEY_ACCESS_TOKEN = stringPreferencesKey("token_access_token")
    val KEY_REFRESH_TOKEN = stringPreferencesKey("token_refresh_token")
    val KEY_EXPIRES_AT = longPreferencesKey("token_expires_at")
}
```

Token keys 为 `internal`，外部模块不可直接访问，所有存取通过 `SecureTokenStorage` 接口。

### 部分字段处理

- accessToken 缺失或 blank → observeToken() 返回 null
- refreshToken 缺失或 blank → observeToken() 返回 null
- expiresAt 缺失 → observeToken() 返回 null
- 三个字段完整才返回 `AuthToken`

### blank token 处理

- saveToken() 时 accessToken 为 blank 或 refreshToken 为 blank → 调用 `clearToken()`，不保存无效 token

## 4. AuthToken 模型

```kotlin
// core:model
data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtEpochMillis: Long,
)
```

AuthToken 位于 `:core:model` 而非 `:core:security`：
- `domain:auth.LoginResult` 需要 token 类型
- `domain:session.MarkLoggedInUseCase` 需要 token 类型
- `domain` 层允许依赖 `core:model`（已有先例）
- `:core:security` 只负责存取，不定义 token 领域模型

## 5. Session 由 Token 推导

`SessionRepositoryImpl` 将 token 存在性 + 过期时间映射为 session 状态：

```kotlin
override fun observeSession(): Flow<SessionState> =
    tokenStorage.observeToken().map { token ->
        val isValid = token != null && token.expiresAtEpochMillis > clock()
        SessionState(isLoggedIn = isValid, hasValidToken = isValid)
    }
```

- `isLoggedIn` 由 token 是否存在且未过期推导
- `SessionState` 不暴露 token 字符串
- 不再单独持久化 `IS_LOGGED_IN` 布尔值

## 6. Token 流转（提交式搜索模式）

```
LoginScreen
  → LoginViewModel.login()
    → loginUseCase() → LoginResult(token: AuthToken)
    → markLoggedInUseCase(token)    ← token 保存，不经过 UI
    → emit LoginSuccess             ← 仅导航信号
  → AppNavHost: navigate Home       ← 不调用 onLoginSuccess()
```

`LoginUiEffect.LoginSuccess` 只承载导航信号，不含 token。AppNavHost 的 `onLoginSuccess` 回调只负责 navigate Home。

## 7. Hilt Module

```kotlin
// SecurityModule — 提供 SecureTokenStorage 实现
@Module @InstallIn(SingletonComponent::class)
object SecurityModule {
    @Provides @Singleton
    fun provideSecureTokenStorage(dataStore: DataStore<Preferences>): SecureTokenStorage =
        DataStoreTokenStorage(dataStore)
}
```

```kotlin
// SessionModule — 消费 SecureTokenStorage
@Provides @Singleton
fun provideSessionRepository(tokenStorage: SecureTokenStorage): SessionRepository =
    SessionRepositoryImpl(tokenStorage)
```

SecurityModule 与 SessionModule 分离：SecurityModule 负责 token 存储实现，SessionModule 负责 session 业务。

## 8. 模块依赖关系

```
:core:security (Kotlin Library)
├── :core:model (AuthToken)
├── androidx-datastore-preferences-core
├── kotlinx-coroutines-core
├── (test) kotlinx-coroutines-test
└── (test) junit
```

`:core:security` 不依赖 Android SDK，是纯 Kotlin 模块。

## 9. 后续升级路径

1. **生产级加密存储**：替换 `DataStoreTokenStorage` 为 `KeystoreTokenStorage`（Android Keystore + AES-GCM）
2. **真实 Auth API**：替换 `FakeAuthRepository` 为 `RemoteAuthRepository`
3. **401 自动处理**：实现 `Authenticator` + token 刷新拦截器
4. **AuthorizationHeaderInterceptor 接入**：在 `OkHttpClientFactory` 中注册
5. **Refresh Token**：实现 token 自动刷新并在 `SessionRepository` 中管理

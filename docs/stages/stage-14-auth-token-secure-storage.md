# Stage 14 — Auth Token / Secure Storage

## 目标

将登录态从 `isLoggedIn` 布尔值升级为带 token 的会话模型，引入 `SecureTokenStorage` 抽象，为后续真实登录接口、Authorization Header、401 Session Expired、Refresh Token 机制打基础。

## 为什么 Stage 14 做 token/session

前 13 个阶段建立了完整的 Clean Architecture、网络层、本地存储、DI，但登录态仅是一个 `isLoggedIn` 布尔值。真实应用中需要：

- **Token 管理**：access token / refresh token / 过期时间
- **安全存储抽象**：token 的存取边界，便于后续替换加密实现
- **Network 层预留**：Authorization header 注入点
- **Session 推导**：登录态由 token 存在且未过期推导，而非单独布尔值

## 为什么不做

- 不接真实登录接口
- 不接真实公网接口
- 不做 refresh token 自动刷新
- 不做 401 自动重试
- 不新增页面
- 不修改 Content 业务
- 不修改 Room schema
- 不修改 Mock API
- 不引入 encryption/security-crypto 依赖
- 不升级 AGP/Gradle/Kotlin/Compose BOM/SDK

## 安全存储方案决策

| 方案 | 判断 |
|------|------|
| A: DataStore-backed，不加密 | **采用**。实现简单，与当前 DataStore 架构一致 |
| B: Keystore + 自定义加密 | 不采用。Cipher/KeyGenParameterSpec/IV/迁移过于复杂 |
| C: Jetpack Security Crypto | 不采用。security-crypto 生态有弃用争议 |

**当前实现为 sample implementation**：
- `DataStoreTokenStorage` 将 token 以 plaintext 存储在 DataStore Preferences 中
- `SecureTokenStorage` 是抽象边界，不代表当前实现已加密
- 生产环境应替换为 Keystore-backed encrypted storage
- 文档和代码注释均明确标注 sample only

## 设计决策

### AuthToken 放在 core:model

`AuthToken` 放在 `:core:model` 而非 `:core:security`：
- `domain:auth.LoginResult` 需要 token 类型
- `domain:session.MarkLoggedInUseCase` 需要 token 类型
- `domain` 层允许依赖 `core:model`（已有先例）
- `core:security` 只负责存取，不定义 token 领域模型

### 提交式搜索（Submit-style）

login 中 token 不经过 UI：
- `LoginViewModel` 登录成功 → 直接调用 `MarkLoggedInUseCase(token)` 保存
- `LoginUiEffect.LoginSuccess` 只承载导航信号，不含 token
- `AppNavHost` 的 `onLoginSuccess` 回调只负责 navigate Home
- `AppNavViewModel.onLoginSuccess()` 已移除

### session 由 token 推导

- `isLoggedIn` 由 token 是否存在且未过期推导
- `SessionState` 不暴露 token 字符串
- 不再单独持久化 `IS_LOGGED_IN` 布尔值

### AuthorizationHeaderInterceptor 预留

- 类已定义并测试
- **不接入 OkHttpClientFactory**
- 原因：DataStore 是异步 Flow，OkHttp Interceptor 是同步接口，强行接入容易引入 `runBlocking`
- 后续真实 Auth API 阶段再提供同步 token provider（如内存缓存 + Authenticator）

## 新增模块

```
:core:security    (jensen.kotlin.library)
├── SecureTokenStorage.kt       — 接口
└── DataStoreTokenStorage.kt    — sample 实现 (DataStore<Preferences>)
```

## 文件变更

### 新增（9 个文件）

| 文件 | 说明 |
|------|------|
| `core/model/.../AuthToken.kt` | Token 领域模型 |
| `core/security/build.gradle.kts` | 模块构建配置 |
| `core/security/.../SecureTokenStorage.kt` | 安全存储接口 |
| `core/security/.../DataStoreTokenStorage.kt` | DataStore 实现 |
| `core/security/src/test/.../DataStoreTokenStorageTest.kt` | 10 tests |
| `core/network/.../AuthorizationHeaderInterceptor.kt` | Auth header 拦截器 |
| `core/network/src/test/.../AuthorizationHeaderInterceptorTest.kt` | 4 tests |
| `app/.../di/SecurityModule.kt` | Hilt SecurityModule |
| `docs/stages/stage-14-auth-token-secure-storage.md` | 本文档 |

### 修改文件（21 个）

| 文件 | 变更说明 |
|------|---------|
| `gradle/libs.versions.toml` | 新增 `datastore-preferences-core` alias |
| `settings.gradle.kts` | `include(":core:security")` |
| `domain/auth/.../LoginResult.kt` | 新增 `token: AuthToken` |
| `domain/auth/build.gradle.kts` | `core:model` → `api` |
| `domain/auth/src/test/.../LoginUseCaseTest.kt` | 新增 token 断言 |
| `domain/session/build.gradle.kts` | 新增 `api(project(":core:model"))` |
| `domain/session/.../SessionState.kt` | 新增 `hasValidToken` |
| `domain/session/.../SessionRepository.kt` | `markLoggedIn(token: AuthToken)` |
| `domain/session/.../MarkLoggedInUseCase.kt` | `invoke(token: AuthToken)` |
| `domain/session/src/test/.../*.kt` | 4 个测试文件适配新签名 |
| `data/auth/build.gradle.kts` | 新增 `core:model` |
| `data/auth/.../FakeAuthRepository.kt` | clock 注入 + token 返回 |
| `data/auth/src/test/.../FakeAuthRepositoryTest.kt` | token 断言 + fixed clock |
| `data/session/build.gradle.kts` | 替换依赖为 `core:security` + `core:model` |
| `data/session/.../SessionRepositoryImpl.kt` | 使用 `SecureTokenStorage` |
| `data/session/src/test/.../SessionRepositoryImplTest.kt` | 7 tests 重写 |
| `feature/login/build.gradle.kts` | 新增 `domain:session` |
| `feature/login/.../LoginViewModel.kt` | 注入 `MarkLoggedInUseCase` |
| `feature/login/src/test/.../LoginViewModelTest.kt` | 验证 token 保存 |
| `app/build.gradle.kts` | 新增 `core:security` |
| `app/.../di/SessionModule.kt` | 使用 `SecureTokenStorage` |
| `app/.../navigation/AppNavViewModel.kt` | 移除 `onLoginSuccess()` |
| `app/.../navigation/AppNavHost.kt` | 移除 `viewModel.onLoginSuccess()` |
| `app/src/test/.../AppNavViewModelTest.kt` | 适配 |
| `docs/stages/00-stage-index.md` | 新增 Stage 14 |
| `docs/architecture/security.md` | 新增架构文档 |
| `docs/architecture/network-layer.md` | 补充 AuthorizationHeaderInterceptor |
| `docs/architecture/dependency-injection.md` | 补充 SecurityModule |

### 删除文件

| 文件 | 原因 |
|------|------|
| `data/session/.../SessionKeys.kt` | `IS_LOGGED_IN` key 不再使用，token keys 在 core:security 内部 |

## DataStoreTokenStorage 设计细节

### Token keys（internal to core:security）

```kotlin
internal companion object {
    val KEY_ACCESS_TOKEN = stringPreferencesKey("token_access_token")
    val KEY_REFRESH_TOKEN = stringPreferencesKey("token_refresh_token")
    val KEY_EXPIRES_AT = longPreferencesKey("token_expires_at")
}
```

### observeToken() 部分字段处理

- accessToken 缺失或 blank → null
- refreshToken 缺失或 blank → null
- expiresAt 缺失 → null
- 三个字段完整才返回 AuthToken

### saveToken() blank token 处理

- accessToken blank 或 refreshToken blank → 调用 `clearToken()`，不保存无效 token

## Token 流转

```
LoginScreen
  → LoginViewModel.login()
    → loginUseCase() → LoginResult(token: AuthToken)
    → markLoggedInUseCase(token)    ← token 保存，不经过 UI
    → emit LoginSuccess             ← 仅导航信号
  → AppNavHost: navigate Home       ← 不调用 onLoginSuccess()
```

## 架构边界检查

| 规则 | 状态 |
|------|------|
| feature 不依赖 data | ✓ |
| feature 不依赖 core:security | ✓（只依赖 domain:session） |
| domain 不依赖 data | ✓ |
| token 不进入 UiState | ✓ |
| token 不进入 UiEffect | ✓ |
| token 不进入 NavHost | ✓ |
| token 不打印日志 | ✓ |
| 不新增页面 | ✓ |
| 不修改 Content 业务 | ✓ |
| AuthorizationHeaderInterceptor 不接入 OkHttpClient | ✓ |
| DataStoreTokenStorage 标注 sample only | ✓ |

## 后续升级路径

1. **生产级加密存储**：替换 `DataStoreTokenStorage` 为 `KeystoreTokenStorage`（Android Keystore + AES-GCM）
2. **真实 Auth API**：替换 `FakeAuthRepository` 为 `RemoteAuthRepository`
3. **401 自动处理**：实现 `Authenticator` + token 刷新拦截器
4. **AuthorizationHeaderInterceptor 接入**：在 `OkHttpClientFactory` 中注册
5. **Refresh Token**：实现 token 自动刷新并在 `SessionRepository` 中管理

## 验证命令

```bash
./gradlew :core:security:test
./gradlew :domain:session:test
./gradlew :data:session:testDebugUnitTest
./gradlew :data:auth:test
./gradlew :feature:login:testDebugUnitTest
./gradlew :core:network:test
./gradlew :app:testDebugUnitTest
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

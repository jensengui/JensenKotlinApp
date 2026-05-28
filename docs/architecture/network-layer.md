# Network Layer Architecture

本文档描述 JensenKotlinApp 的网络层架构设计与使用方法。

## 1. 模块概览

网络能力集中在 `:core:network` 模块，该模块为纯 Kotlin 模块（`jensen.kotlin.library`），不依赖 Android SDK 或 Compose。

### 技术栈

| 组件 | 库 | 用途 |
|---|---|---|
| HTTP Client | OkHttp 4.12.0 | 网络请求、拦截器链 |
| REST Client | Retrofit 2.11.0 | API 接口定义与调用 |
| JSON | Kotlinx Serialization 1.9.0 | 编译期 JSON 序列化 |

## 2. 核心类型

### NetworkResult

```kotlin
sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(val error: NetworkError) : NetworkResult<Nothing>
}
```

### NetworkError

8 种密封错误类型，不暴露 `Throwable`：

| 类型 | HTTP 关联 | 含义 |
|---|---|---|
| `NetworkUnavailable` | — | 无网络连接 |
| `Timeout` | — | 请求超时 |
| `Unauthorized` | 401 | 未授权 |
| `Forbidden` | 403 | 禁止访问 |
| `NotFound` | 404 | 资源不存在 |
| `ServerError` | 500+ | 服务器错误 |
| `SerializationError` | — | 数据解析失败 |
| `Unknown` | — | 其他未知错误 |

### SafeApiCall

```kotlin
suspend inline fun <T> safeApiCall(crossinline call: suspend () -> T): NetworkResult<T>
```

自动将 Retrofit 抛出的异常映射为 `NetworkResult`：

| 原始异常 | 映射结果 |
|---|---|
| `SocketTimeoutException` | `NetworkError.Timeout` |
| `IOException` | `NetworkError.NetworkUnavailable` |
| `HttpException(code=401)` | `NetworkError.Unauthorized` |
| `HttpException(code=403)` | `NetworkError.Forbidden` |
| `HttpException(code=404)` | `NetworkError.NotFound` |
| `HttpException(code=500+)` | `NetworkError.ServerError(code)` |
| `SerializationException` | `NetworkError.SerializationError` |
| 其他 `Exception` | `NetworkError.Unknown` |

## 3. NetworkResult ↔ AppResult 映射

`core:network` 的输出是 `NetworkResult<T>`，`core:common` 定义了 `AppResult<T>`。两者的边界如下：

- **`core:network`** 只关心「网络操作的原始结果」；
- **data 模块** 负责将 `NetworkResult<DTO>` 转换为 `AppResult<DomainModel>`；
- **domain/feature 层** 只感知 `AppResult`。

映射规则：

```kotlin
// data 层 RepositoryImpl
class AuthRepositoryImpl(
    private val api: AuthApi,
) : AuthRepository {

    override suspend fun login(phoneNumber: String, password: String): AppResult<LoginResult> {
        return when (val result = safeApiCall { api.login(LoginRequest(phoneNumber, password)) }) {
            is NetworkResult.Success -> {
                AppResult.Success(result.data.toDomain())
            }
            is NetworkResult.Error -> {
                AppResult.Error(result.error.toAppError())
            }
        }
    }
}
```

### NetworkError → AppError 映射表

| NetworkError | AppError |
|---|---|
| `NetworkUnavailable` | `AppError.Network(message)` |
| `Timeout` | `AppError.Network(message)` |
| `Unauthorized` | `AppError.Network(message)` |
| `Forbidden` | `AppError.Server(403, message)` |
| `NotFound` | `AppError.Server(404, message)` |
| `ServerError(code)` | `AppError.Server(code, message)` |
| `SerializationError` | `AppError.Unknown(message)` |
| `Unknown` | `AppError.Unknown(message)` |

## 4a. Content 模块网络接入

### 4a.1 数据源接口

`data:content` 定义 `ContentRemoteDataSource`（`internal`）作为数据源抽象：

```kotlin
internal interface ContentRemoteDataSource {
    suspend fun getContentList(): NetworkResult<List<ContentDto>>
    suspend fun getContentDetail(id: String): NetworkResult<ContentDto>
}
```

两种实现通过同一接口替换：

| 实现 | 用途 | 范围 |
|---|---|---|
| `FakeContentRemoteDataSource` | 默认 Fake 数据源，用于 UI 调试 | `internal` in data:content |
| `RetrofitContentRemoteDataSource` | Retrofit 真实网络数据源 | `internal` in data:content |

### 4a.2 ContentApiService

```kotlin
internal interface ContentApiService {
    @GET("contents")
    suspend fun getContentList(): ContentListResponseDto

    @GET("contents/{id}")
    suspend fun getContentDetail(@Path("id") id: String): ContentDetailResponseDto
}
```

- `internal` 可见性，不暴露给 domain/feature/app
- Retrofit 注解封装在 data 模块内部

### 4a.3 ContentDataSourceFactory

`ContentDataSourceFactory` 是 data:content 对外部（app 模块）的唯一公开入口：

```kotlin
object ContentDataSourceFactory {
    fun createFakeRepository(mode: FakeContentMode = FakeContentMode.Success): ContentRepository
    fun createRetrofitRepository(retrofit: Retrofit): ContentRepository
}
```

返回 `ContentRepository`（`:domain:content` 接口），外部模块不感知 internal 类型。

### 4a.4 NetworkResult → AppResult 流转

```
RetrofitContentRemoteDataSource
  → safeApiCall { apiService.getContentList() }
  → NetworkResult.Success(ContentListResponseDto)
  → .data.items → NetworkResult.Success(List<ContentDto>)

ContentRepositoryImpl
  → remoteDataSource.getContentList()  ← NetworkResult<List<ContentDto>>
  → result.data.toDomain()            ← ContentDto → ContentItem
  → AppResult.Success(List<ContentItem>) ← 返回 domain 模型
```

### 4a.5 测试

RetrofitContentRemoteDataSource 使用 MockWebServer 进行集成测试：

| 测试 | 验证点 |
|---|---|
| getContentList 200 + 合法 JSON | `NetworkResult.Success` |
| getContentList 200 + 空 items | `NetworkResult.Success(emptyList)` |
| getContentList 500 | `NetworkResult.Error(ServerError(500))` |
| getContentList 非法 JSON | `NetworkResult.Error(SerializationError)` |
| getContentDetail 200 + 合法 JSON | `NetworkResult.Success` |
| getContentDetail 404 | `NetworkResult.Error(NotFound)` |
| getContentDetail 非法 JSON | `NetworkResult.Error(SerializationError)` |
| RepositoryImpl + Retrofit 200 | `AppResult.Success` |
| RepositoryImpl + Retrofit 404 | `AppResult.Error(Server(404))` |

MockWebServer 仅在 `testImplementation` 依赖，不影响生产代码。

## 4. Data 层 Repository 标准

### 4.1 模块结构

```
data:xxx/
├── build.gradle.kts
└── src/main/kotlin/.../data/xxx/
    ├── api/
    │   └── XxxApi.kt              ← Retrofit Service 接口
    ├── dto/
    │   └── XxxDto.kt              ← @Serializable DTO 类
    ├── mapper/
    │   └── XxxMapper.kt           ← DTO ↔ Domain Model 转换
    └── XxxRepositoryImpl.kt      ← Repository 接口实现
```

### 4.2 编写规则

1. **DTO 不可暴露给 domain/feature**：`data` 模块内的 `@Serializable` 类应声明为 `internal` 或在 DTO 包内管理；
2. **Domain Model 不含 `@Serializable`**：`domain` 模块中的模型不含任何序列化注解或 Retrofit 引用；
3. **RepositoryImpl 只依赖 `Retrofit Service 接口`**：不直接依赖 `Retrofit`、`OkHttpClient` 或 `HttpUrl`；
4. **RepositoryImpl 使用 `safeApiCall`**：所有 Retrofit 调用包裹在 `safeApiCall` 中，不直接 try-catch；
5. **DTO → Domain Model 通过 Mapper**：Mapper 为纯函数，可独立单元测试。

### 4.3 完整调用链

```
ViewModel
  → UseCase.invoke()
    → Repository Interface.login()     ← domain 层接口
      → RepositoryImpl.login()         ← data 层实现
        → safeApiCall { api.login() }  ← core:network 安全调用
          → Retrofit Service           ← HTTP 请求
          → NetworkResult<LoginResponseDto>
        → LoginResponseDto.toDomain()  ← DTO → Domain Model
        → AppResult<LoginResult>       ← 返回 domain 层
      → 返回 AppResult<LoginResult>
    → 返回 AppResult<LoginResult>
  → 映射到 UiState
```

## 5. 拦截器

### SensitiveHeaderInterceptor

`SensitiveHeaderInterceptor` 在 `OkHttpClientFactory` 中默认注册，自动从所有出站请求中移除以下 Header：

- `Cookie`
- `Set-Cookie`

Authorization header **不自动移除**（有明确业务语义，由业务层控制）。

### AuthorizationHeaderInterceptor

`AuthorizationHeaderInterceptor` 为预留的 OkHttp 拦截器，负责在出站请求中注入 `Authorization: Bearer <token>` header。

```kotlin
class AuthorizationHeaderInterceptor(
    private val tokenProvider: () -> String?,
) : Interceptor
```

**行为**：
- tokenProvider 返回 null 或 blank → 不添加 Authorization header
- tokenProvider 返回有效 token → 添加 `Authorization: Bearer <token>`
- 请求已存在 Authorization header → 覆盖为最新 token

**当前状态：已定义并测试，未接入 OkHttpClientFactory。**

### OkHttp Authenticator 准备（Stage 16）

`AuthRepository.refreshToken()` 和 `RefreshTokenUseCase` 已准备就绪（Stage 16），但未接入 OkHttp 管道。

**不接入原因**：
- OkHttp `Authenticator` 是同步接口：`authenticate(Route, Response): Request?`
- `Interceptor` 同样是同步接口
- DataStore token 读取是异步 Flow
- 直接 `runBlocking` 桥接会阻塞 OkHttp 线程，可能导致 ANR

**后续接入路径**：

1. 创建 `TokenProvider` 内存缓存，提供同步 `getAccessToken(): String?`
2. `TokenProvider` 在 `markLoggedIn()` / `refreshToken()` 成功时更新缓存
3. `AuthorizationHeaderInterceptor` 从 `TokenProvider` 同步读取 token 并注入
4. OkHttp `Authenticator` 在 401 时调用 `RefreshTokenUseCase`：
   - 成功 → 更新 `TokenProvider` → 重试原始请求
   - 失败 → 清 session → 不重试
5. 在 `OkHttpClientFactory` 中注册 `Interceptor` 和 `Authenticator`

### 数据日志规则（设计原则）

当前阶段未实现网络日志（`okhttp-logging`）。后续实现时需要遵守：

1. 不打印 `Authorization` 的完整值；
2. 不打印 `Cookie` / `Set-Cookie`；
3. 不打印请求/响应 body 中的手机号、密码、token；
4. 允许记录：method、url path、status code、duration。

## 6. 后续接入真实接口的步骤

1. `data:xxx` 模块 `build.gradle.kts` 添加 `implementation(project(":core:network"))`；
2. 在 `data:xxx/api/` 下创建 `XxxApi.kt`（Retrofit Service 接口）；
3. 在 `data:xxx/dto/` 下创建 `XxxDto.kt`（`@Serializable` DTO）；
4. 在 `data:xxx/mapper/` 下创建 `XxxMapper.kt`（DTO → Domain Model）；
5. 在 `data:xxx/` 下创建 `XxxRepositoryImpl.kt`（实现 domain 中的 Repository 接口）；
6. 在 `app` 的 `AppContainer` 中创建 `Retrofit` 实例并注入 `RepositoryImpl`。

## 7. 依赖关系汇总

```
┌─────────────────────────────────────────────────┐
│                    app                           │
│  AppContainer: 创建 Retrofit → RepositoryImpl   │
└──────────────────┬──────────────────────────────┘
                   │
    ┌──────────────┴──────────────┐
    ▼                             ▼
┌─────────────┐           ┌──────────────┐
│ feature:xxx │           │  data:xxx    │
│ (UiState)   │           │ (Repository  │
│             │           │  Impl, DTO,  │
│             │           │  Api, Mapper)│
└──────┬──────┘           └──────┬───────┘
       │                         │ depends on
       ▼                         ▼
┌─────────────┐           ┌──────────────┐
│ domain:xxx  │           │ core:network │
│ (interface, │           │ (Retrofit,   │
│  UseCase,   │           │  OkHttp,     │
│  Model)     │           │  NetworkRes..│
└─────────────┘           └──────────────┘
```

## 8. 依赖规则重申

- `domain` 不依赖 `core:network`；
- `feature` 不依赖 `core:network`；
- `feature` 不依赖 `data`；
- `data` 可以依赖 `core:network`（接真实接口时）；
- `core:network` 不依赖其他 `core` 模块（无 Android/Compose/Logging 依赖）；
- ViewModel 不持有 `Retrofit`、`OkHttpClient`、`Service` 引用。

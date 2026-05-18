# Stage 04 — Network Layer & Repository 标准化

## 1. 阶段目标

搭建通用网络层能力，并建立 data 层 Repository 的标准实现范式，为后续接入真实业务接口、列表页、详情页打好基础。

核心产出：
- `core:network` 纯 Kotlin 模块（Retrofit + OkHttp + Kotlinx Serialization）
- 统一的 `NetworkResult` / `NetworkError` 封装
- `SafeApiCall` 高阶函数屏蔽原始异常
- `SensitiveHeaderInterceptor` 防止敏感 Header 泄漏
- 配套单元测试和 MockWebServer 集成测试
- `docs/architecture/network-layer.md` 网络层架构参考文档

## 2. 用户原始要求

- 创建 `:core:network` 模块；
- 引入 Retrofit + OkHttp；
- 选择并引入 JSON 序列化方案（要求说明理由）；
- 建立统一网络结果封装 `NetworkResult`；
- 建立统一网络错误类型 `NetworkError`（8 种子类型）；
- 提供 `OkHttpClientFactory` / `RetrofitFactory` / `SafeApiCall`；
- 提供敏感信息拦截器，不打印 Authorization、Cookie、手机号、密码、token；
- 不接真实业务接口；
- 不接真实线上 baseUrl，使用 `https://example.com/` 占位；
- 不引入 Hilt、Room、DataStore；
- 不升级 AGP、Gradle、Kotlin、Compose BOM、compileSdk、targetSdk、minSdk；
- Domain 不依赖 core:network；
- Feature 不依赖 core:network；
- ViewModel 不直接调用 Retrofit Service；
- 日志统一通过 core:logging（本阶段暂不实现网络日志）；
- 不使用 `android.util.Log`。

## 3. Claude Code 初始设计

### 3.1 新增模块

| 模块 | 类型 | 职责 |
|---|---|---|
| `:core:network` | Kotlin Library (`jensen.kotlin.library`) | 通用网络基础设施 |

### 3.2 初始方案

| 组件 | 方案 |
|---|---|
| JSON 序列化 | Kotlinx Serialization（编译期安全、Kotlin 原生） |
| Retrofit Converter | 使用 Jake Wharton 的 `retrofit2-kotlinx-serialization-converter` |
| kotlinx-serialization 版本 | 复用 Kotlin 版本号 |
| 网络日志 | OkHttp `HttpLoggingInterceptor` + 自定义 `SafeLoggingInterceptor` |
| NetworkError | 包含 `val cause: Throwable?` 公共字段 |
| core:network 依赖 | 依赖 `core:logging`（用于日志拦截器） |

## 4. 用户二次沟通与修正意见

### 4.1 Retrofit Kotlinx Serialization Converter

**修正**：不使用 Jake Wharton 的库（已 deprecated），改用 Retrofit 官方 `com.squareup.retrofit2:converter-kotlinx-serialization`。

### 4.2 kotlinx-serialization-json 版本号

**修正**：kotlinx-serialization-json 的版本号不是 Kotlin 编译器版本号。需要独立版本号：

```toml
kotlinxSerialization = "1.9.0"
```

serialization Gradle 插件仍使用 `version.ref = "kotlin"`。

### 4.3 暂不引入 okhttp-logging，不做网络日志

**修正**：
- 不引入 `okhttp-logging`；
- 不实现 `SafeLoggingInterceptor`；
- 只实现 `SensitiveHeaderInterceptor`（过滤 Cookie 类 Header）；
- 本阶段 core:network 不依赖 core:logging；
- 网络日志能力后续需要时再增强。

### 4.4 NetworkError 不暴露 Throwable

**修正**：NetworkError 所有子类不包含 `val cause: Throwable?` 公共字段。异常 cause 只在 `safeApiCall` 内部处理，不向外暴露。

### 4.5 core:network 保持轻量

**修正**：core:network 保持纯 Kotlin 模块，不依赖其他 core 模块。日志能力暂不实现，后续有需要时再单独增强。

## 5. 最终执行方案

### 5.1 核心组件

| 组件 | 描述 |
|---|---|
| `NetworkResult<T>` | `sealed interface`，`Success(data)` / `Error(error)` |
| `NetworkError` | `sealed class`，8 种子类型（NetworkUnavailable、Timeout、Unauthorized、Forbidden、NotFound、ServerError、SerializationError、Unknown） |
| `SafeApiCall` | `suspend inline fun`，`try-catch` 包装，将原始异常映射为 `NetworkResult` |
| `mapHttpCode` | `@PublishedApi internal` 辅助函数，HTTP code → `NetworkError` |
| `NetworkConfig` | `data class`，占位 baseUrl + timeout 配置 |
| `OkHttpClientFactory` | `object`，创建预装 `SensitiveHeaderInterceptor` 的 `OkHttpClient` |
| `RetrofitFactory` | `object`，创建预配 kotlinx-serialization converter 的 `Retrofit` |
| `SensitiveHeaderInterceptor` | 拦截并移除 `Cookie` / `Set-Cookie` Header |

### 5.2 源码结构

```
core/network/
├── build.gradle.kts
└── src/
    ├── main/kotlin/.../core/network/
    │   ├── NetworkResult.kt
    │   ├── NetworkError.kt
    │   ├── NetworkConfig.kt
    │   ├── SafeApiCall.kt
    │   ├── OkHttpClientFactory.kt
    │   ├── RetrofitFactory.kt
    │   └── interceptor/
    │       └── SensitiveHeaderInterceptor.kt
    └── test/kotlin/.../core/network/
        ├── NetworkErrorTest.kt
        ├── SafeApiCallTest.kt
        ├── SensitiveHeaderInterceptorTest.kt
        ├── MockWebServerTest.kt
        ├── RetrofitFactoryTest.kt
        └── mock/
            └── TestApiService.kt
```

### 5.3 Gradle 依赖

```toml
[versions]
retrofit = "2.11.0"
okhttp = "4.12.0"
kotlinxSerialization = "1.9.0"

[libraries]
retrofit-core = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-converter-kotlinx-serialization = { group = "com.squareup.retrofit2", name = "converter-kotlinx-serialization", version.ref = "retrofit" }
okhttp-core = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-mockwebserver = { group = "com.squareup.okhttp3", name = "mockwebserver", version.ref = "okhttp" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerialization" }

[plugins]
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

## 6. 模块依赖关系

```
:core:network (纯 Kotlin, 无 Android 依赖)
├── retrofit-core
├── retrofit-converter-kotlinx-serialization
├── okhttp-core
├── kotlinx-serialization-json
├── kotlinx-coroutines-core
├── (test) okhttp-mockwebserver
├── (test) kotlinx-coroutines-test
└── (test) junit

核心依赖原则:
├── domain ──/──> core:network      (domain 不依赖)
├── feature ──/──> core:network      (feature 不依赖)
├── app     ──/──> core:network      (app 暂不依赖)
├── data    ──/──> core:network      (后续 data 模块接真实接口时依赖)
└── core:network ──/──> other core   (不依赖其他 core 模块)
```

## 7. 新增文件

### core:network 源文件（7 个）

| 文件 | 作用 |
|---|---|
| `core/network/build.gradle.kts` | Kotlin library + serialization 插件 + 网络库依赖 |
| `core/network/.../NetworkResult.kt` | `sealed interface Success/Error` |
| `core/network/.../NetworkError.kt` | 8 种密封错误类型，无 `Throwable` 公共字段 |
| `core/network/.../NetworkConfig.kt` | 占位 baseUrl + 超时配置 |
| `core/network/.../SafeApiCall.kt` | `suspend inline fun` 异常映射 + `mapHttpCode` 辅助函数 |
| `core/network/.../OkHttpClientFactory.kt` | `object` 工厂，预装 `SensitiveHeaderInterceptor` |
| `core/network/.../RetrofitFactory.kt` | `object` 工厂，kotlinx 序列化 converter |
| `core/network/.../interceptor/SensitiveHeaderInterceptor.kt` | 拦截并移除 Cookie/Set-Cookie |

### core:network 测试文件（6 个）

| 文件 | 作用 |
|---|---|
| `core/network/.../NetworkErrorTest.kt` | 7 个用例：全部 HTTP code 映射 + message 验证 |
| `core/network/.../SafeApiCallTest.kt` | 6 个用例：成功/IO/超时/序列化/未知/IO 优先 |
| `core/network/.../SensitiveHeaderInterceptorTest.kt` | 6 个用例：Cookie/Set-Cookie 移除、正常 Header 通过、Authorization 放行、默认注册 |
| `core/network/.../MockWebServerTest.kt` | 6 个用例：200/401/500/404/非法 JSON/POST |
| `core/network/.../RetrofitFactoryTest.kt` | 4 个用例：创建实例、自定义 client、创建 service、OkHttpClient |
| `core/network/.../mock/TestApiService.kt` | `@Serializable TestResponse` + GET/POST 接口 |

### 文档文件（2 个）

| 文件 | 作用 |
|---|---|
| `docs/stages/stage-04-network-layer.md` | 本阶段设计决策与执行记录 |
| `docs/architecture/network-layer.md` | 网络层架构参考文档 |

## 8. 修改文件

| 文件 | 修改原因 |
|---|---|
| `gradle/libs.versions.toml` | 新增 retrofit、okhttp、kotlinx-serialization 版本和库；新增 kotlin-serialization 插件 |
| `build.gradle.kts`（根） | 新增 `alias(libs.plugins.kotlin.serialization) apply false` |
| `settings.gradle.kts` | 新增 `include(":core:network")` |
| `docs/stages/00-stage-index.md` | 新增 Stage 04 索引行 |

## 9. 架构边界约束

- **Domain 不依赖 core:network**：所有 domain 模块不知道网络层的存在，Repository 接口返回 `AppResult`，不返回 `NetworkResult`；
- **Feature 不依赖 core:network**：feature 模块不知道 Retrofit、OkHttp、`NetworkResult` 的存在；
- **core:network 不依赖其他 core 模块**：保持纯 Kotlin，无 Android 依赖，不做网络日志（`core:logging`）；
- **NetworkError 不暴露 Throwable**：`cause` 不在公共 API 中，只在 `safeApiCall` 内部使用；
- **ViewMode l不持有 Retrofit/OkHttp**：ViewModel 通过 UseCase 获取数据，不接触网络层；
- **不打印敏感信息**：`SensitiveHeaderInterceptor` 移除 Cookie 类 Header；暂不引入 `okhttp-logging`；
- **不升级已有版本**：仅新增 3 个版本号（retrofit/okhttp/kotlinxSerialization）；
- **不引入 Hilt/Room/DataStore/Coil**。

## 10. NetworkResult → AppResult 映射规则

```
core:network 层         data 层                    domain/feature 层
───────────────         ──────────                ────────────────
NetworkResult<T>        RepositoryImpl            Repository 接口
├── Success(T)          → AppResult.Success       → AppResult.Success
└── Error(NetworkError) → AppResult.Error         → AppResult.Error
    ├── NetworkUnavailable  → AppError.Network
    ├── Timeout             → AppError.Network
    ├── Unauthorized        → AppError.Network
    ├── Forbidden           → AppError.Server(403)
    ├── NotFound            → AppError.Server(404)
    ├── ServerError(code)   → AppError.Server(code)
    ├── SerializationError  → AppError.Unknown
    └── Unknown             → AppError.Unknown
```

data 层 RepositoryImpl 负责完成 `NetworkResult<DTO>` → `AppResult<DomainModel>` 的完整转换，包括 DTO → Domain Model 的映射。

## 11. 验证命令与结果

```bash
./gradlew :core:network:test    # PASS — 29 tests passing
./gradlew assembleDebug         # PASS
./gradlew test                  # PASS — 包括之前所有阶段共 53 tests
./gradlew lintDebug             # PASS
```

## 12. 本阶段关键决策

### 为什么选择 Kotlinx Serialization？

| 对比维度 | Kotlinx Serialization | Moshi | Gson |
|---|---|---|---|
| 编译期安全 | 是（无反射） | 是（KSP codegen） | 否（运行时反射） |
| Kotlin 原生 | JetBrains 官方 | Square 第三方 | Google 第三方 |
| 版本管理 | 与 Kotlin 绑定 | 独立版本 | 独立版本 |
| KMP 支持 | 原生 | 有限 | 不支持 |

Kotlinx Serialization 是 Kotlin 编译器插件 (`org.jetbrains.kotlin.plugin.serialization`)，编译期生成序列化器。意味着：
- 零反射调用，性能更优；
- 没有 `@Keep`、`@SerializedName` 等注解冲突；
- `@Serializable` 注解直接由 Kotlin 编译器处理，IDE 支持最好。

### 为什么 core:network 是纯 Kotlin 模块？

Retrofit 2.x、OkHttp 4.x、kotlinx-serialization 全部在纯 JVM 上工作。纯 Kotlin 模块编译更快、测试不需要 Android 环境、不引入 Android 平台依赖。这是核心基础设施应该保持的纯度。

### 为什么不引入 okhttp-logging？

本阶段 core:network 不依赖 `core:logging`（保持轻量）。如果引入 `okhttp-logging`，它的 `HttpLoggingInterceptor` 默认使用 `java.util.logging.Logger`，与项目现有的 `core:logging`（android.util.Log 路线）不统一。定制 `SafeLoggingInterceptor` 路由到 `AppLog` 会使 core:network 依赖 `core:logging`（Android Library），破坏纯 Kotlin 性质。因此本阶段决定不做网络日志，后续需要时再独立评估。

### 为什么 SensitiveHeaderInterceptor 只过滤 Cookie？

Cookie 在现代 Token-based API 中不应该出现在客户端请求中。拦截 Cookie/Set-Cookie 防止：
1. 意外通过 Cookie 传递 session 信息（应使用 Authorization header）；
2. 后端错误配置下发 cookie 泄露 session 信息；
3. 跨域场景下的 cookie 意外泄漏。

Authorization header 有明确业务语义，由业务层控制，不做自动拦截。

### 为什么 NetworkError 不暴露 Throwable？

`Throwable` 是 Java 异常类型，UI 层不应依赖异常类型做判断。保持 `NetworkError` 为纯错误描述（type + code + message），UI 层只需做 sealed class when 分支处理。异常 `cause` 在 `safeApiCall` 内部用于确定错误类型后即丢弃。

## 13. 遗留问题与后续计划

- **网络日志**：本阶段未实现，后续需要时引入 `okhttp-logging` 或自定义拦截器；
- **真实 API 对接**：本阶段只建模块，后续 data:auth 通过依赖 `core:network` 接入真实登录 API；
- **Auth interceptor**：后续需要 `AuthorizationHeaderInterceptor` 自动注入 token；
- **统一错误页面/对话框**：网络错误在 UI 层的统一展示方案；
- **请求重试**：暂无自动化重试机制，后续可引入 OkHttp retry interceptor 或自定义策略；
- **请求取消**：暂无结构化取消机制，目前依赖协程 scope 取消；
- **`docs/architecture/network-layer.md`** 已创建，作为网络层架构稳定参考文档。

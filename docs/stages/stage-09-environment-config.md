# Stage 09 — Environment Config / Data Source Switching

## 目标

为 Content 模块添加应用层环境配置和数据源切换能力（Fake ↔ Retrofit），通过 BuildConfig 字段控制，默认使用 Fake。

## 为什么本阶段不引入 Hilt / productFlavors

- **不引入 Hilt**：项目当前使用手动 DI（AppContainer），引入 Hilt 是需要单独规划的大变更
- **不引入 productFlavors**：在只有两个环境（dev/prod）和两个数据源（Fake/Retrofit）的场景下，productFlavors 过于重量级
- **BuildConfig 方案**：轻量、零依赖、零配置变更，适合当前阶段

## 核心设计

```
BuildConfig.CONTENT_REMOTE_MODE ("fake"/"retrofit")
       │
       ▼
ContentRemoteMode.from()  ← 大小写不敏感，未知值默认 Fake
       │
       ▼
AppConfig(contentRemoteMode, contentBaseUrl)
       │
       ▼
AppContainer.createContentRepository()
       │
       ├── Fake    → ContentDataSourceFactory.createFakeRepository(contentDao)
       └── Retrofit → OkHttpClientFactory.create()
                      → RetrofitFactory.create(baseUrl, okHttpClient)
                      → ContentDataSourceFactory.createRetrofitRepository(retrofit, contentDao)
```

OkHttpClient 和 Retrofit 实例**仅在 ContentRemoteMode.Retrofit 分支内部创建**。Fake 模式下不创建 OkHttpClient/Retrofit，避免默认启动受 baseUrl 或 Retrofit 初始化影响。

## 新增文件

| 文件 | 用途 |
|---|---|
| `app/src/main/java/.../config/ContentRemoteMode.kt` | 配置模式枚举，`from(String)` 解析器 |
| `app/src/main/java/.../config/AppConfig.kt` | 配置数据类 |
| `app/src/main/java/.../config/AppConfigProvider.kt` | 从 BuildConfig 读取配置 |
| `app/src/test/java/.../config/ContentRemoteModeTest.kt` | 6 个单元测试 |

## 修改文件

| 文件 | 改动 |
|---|---|
| `app/build.gradle.kts` | +`buildFeatures { buildConfig = true }`, +2 个 `buildConfigField`, +`:core:network`, +`okhttp-core`, +`retrofit-core` 依赖 |
| `app/.../JensenKotlinApp.kt` | AppContainer 新增 `appConfig`、`createContentRepository()` 配置驱动工厂方法 |

## 文件详情

### ContentRemoteMode.kt

```kotlin
internal enum class ContentRemoteMode {
    Fake,
    Retrofit;

    companion object {
        fun from(value: String): ContentRemoteMode = when (value.lowercase()) {
            "retrofit" -> Retrofit
            else -> Fake
        }
    }
}
```

- 大小写不敏感（"FAKE" / "RETROFIT" / "Fake" / "Retrofit" 均可识别）
- 未知字符串（"staging"、"dev"、"prod" 等）和空字符串默认返回 `Fake`
- 新增 mode 需要在 `when` 分支中覆盖，否则 falls through 到 `Fake`

### AppConfig.kt

```kotlin
internal data class AppConfig(
    val contentRemoteMode: ContentRemoteMode,
    val contentBaseUrl: String,
)
```

- `contentBaseUrl` 当前仅在 `ContentRemoteMode.Retrofit` 模式下使用
- `contentBaseUrl` 默认值为 `"https://example.invalid/"`（RFC 2606 保留域名，不会路由到真实服务器）

### AppConfigProvider.kt

```kotlin
internal object AppConfigProvider {
    fun fromBuildConfig(): AppConfig = AppConfig(
        contentRemoteMode = ContentRemoteMode.from(BuildConfig.CONTENT_REMOTE_MODE),
        contentBaseUrl = BuildConfig.CONTENT_BASE_URL,
    )
}
```

- `BuildConfig` 在 `com.example.jensenkotlinapp` 包下生成，在子包 `config` 中需要显式 import
- 使用 `object` 而非 `class` + 构造注入，因当前手动 DI 阶段不需要替换

### build.gradle.kts (app) 变更

```kotlin
buildFeatures { buildConfig = true }

defaultConfig {
    buildConfigField("String", "CONTENT_REMOTE_MODE", "\"fake\"")
    buildConfigField("String", "CONTENT_BASE_URL", "\"https://example.invalid/\"")
}

dependencies {
    implementation(project(":core:network"))
    implementation(libs.okhttp.core)        // 必要：:core:network 使用 implementation，非 transitive
    implementation(libs.retrofit.core)      // 必要：同上
    // ...
}
```

**关键说明**：`:core:network` 对 `okhttp-core` 和 `retrofit-core` 使用的是 `implementation` 而非 `api` 依赖作用域。Gradle 的 `implementation` 依赖不会透传给下游消费者，因此 `:app` 模块即使通过 `:core:network` 间接使用 OkHttp/Retrofit 类型（如 `OkHttpClientFactory.create()` 返回 `OkHttpClient`），也需要直接声明这两项依赖。

### AppContainer 变更要点

- `appConfig` 在 `AppContainer` 初始化时加载，不可变
- `createContentRepository()` 私有方法，仅在 `contentRepository` 的 `lazy` 初始化中调用一次
- `ContentRemoteMode.Fake` 分支：仅调用 `createFakeRepository(contentDao)`，不涉及网络
- `ContentRemoteMode.Retrofit` 分支：在分支内部创建 `OkHttpClient` 和 `Retrofit`，不污染外部作用域
- Room `DatabaseProvider.create()`、`contentDao` 独立初始化，不依赖 config

## 默认值约束

- `CONTENT_REMOTE_MODE` 默认 `"fake"`，确保首次安装不尝试连接任何远程服务器
- `CONTENT_BASE_URL` 默认 `"https://example.invalid/"`，RFC 2606 保留域名，不会误连真实服务器
- 当前所有值由 BuildConfig 编译期固定，不支持命令行 `-P` 覆盖（属于未来扩展）
- 不提交真实公网 URL、token、API key 等敏感信息

## 后续扩展

1. **命令行 `-P` 覆盖**：通过 `gradle.properties` 加 `buildConfigField` 从 `project.findProperty` 读取，支持 CI 自定义
2. **productFlavors**：按需增加 `dev`/`staging`/`production` flavor
3. **Hilt 迁移**：将 `AppConfig` 改为 Hilt `@Singleton` 注入，`ContentRemoteMode` 用于条件绑定
4. **多模块配置**：如有多个 feature 需要配置，可提取 `core:config` 模块
5. **配置热切换**：运行时动态切换数据源（需增加 UI 入口和重启逻辑）

## 连本地 Mock Server

Android 模拟器连接本地 mock server 应使用：

```
http://10.0.2.2:8080/
```

`10.0.2.2` 是 Android 模拟器映射到宿主机 `localhost` 的特殊 IP。`127.0.0.1` 在 Android 设备/模拟器中指设备自身，不可用于访问宿主机服务。

## 验证命令

```bash
./gradlew :app:testDebugUnitTest
./gradlew :data:content:test
./gradlew :core:network:test
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

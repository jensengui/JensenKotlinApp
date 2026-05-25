# App Configuration Architecture

本文档描述 JensenKotlinApp 的应用层配置架构。

## 设计原则

1. **配置集中化**：所有应用层配置集中在 `config/` 包，不散落在各模块
2. **默认安全**：默认使用 Fake 数据源，默认 baseUrl 使用 RFC 2606 保留域名
3. **懒初始化**：OkHttpClient 和 Retrofit 仅在需要时（Retrofit 模式）创建
4. **编译期开关**：通过 BuildConfig 编译期字段控制，运行时不变；支持 Gradle property 命令行覆盖
5. **零外部依赖**：配置层只依赖 Kotlin stdlib 和 BuildConfig，不引入第三方库
6. **默认 Mock**：默认 Fake 模式不发起网络请求，Retrofit 模式需显式配置

## 配置层级

```
Gradle property (-PCONTENT_REMOTE_MODE) 或 gradle.properties
    │
    ▼
build.gradle.kts → providers.gradleProperty().orElse("fake")
    │
    ▼
BuildConfig (编译期常量)
    │
    ▼
AppConfigProvider.fromBuildConfig()
    │
    ▼
AppConfig (data class)
    ├── contentRemoteMode: ContentRemoteMode  →  Fake / Retrofit
    └── contentBaseUrl: String                 →  RFC 2606 / 10.0.2.2
```

## ContentRemoteMode

```kotlin
internal enum class ContentRemoteMode {
    Fake,
    Retrofit;
    // 未来可能：Staging, Prod, MockServer 等
}
```

- `from(String)` 方法大小写不敏感
- 未知值/空值默认返回 `Fake`（fail-safe）
- `internal` 可见性，不暴露到 app 模块外

## 使用场景

当前 `AppContainer` 使用 `AppConfig` 决定如何创建 `ContentRepository`：

| Mode | 创建路径 | OkHttpClient/Retrofit 创建时机 |
|---|---|---|
| Fake | `ContentDataSourceFactory.createFakeRepository(contentDao)` | 不创建 |
| Retrofit | `OkHttpClientFactory.create()` → `RetrofitFactory.create()` → `ContentDataSourceFactory.createRetrofitRepository()` | Retrofit 分支内创建 |

## Gradle Property 覆盖

BuildConfig 字段支持通过 Gradle property 在命令行覆盖，无需修改 `gradle.properties`：

```bash
# 默认 fake 模式
./gradlew assembleDebug

# Retrofit 模式 + 本地 mock server
./gradlew assembleDebug \
  -PCONTENT_REMOTE_MODE=retrofit \
  -PCONTENT_BASE_URL=http://10.0.2.2:8080/
```

### 实现方式

```kotlin
val contentRemoteMode = providers.gradleProperty("CONTENT_REMOTE_MODE").orElse("fake")
val contentBaseUrl = providers.gradleProperty("CONTENT_BASE_URL").orElse("https://example.invalid/")

buildConfigField("String", "CONTENT_REMOTE_MODE", "\"${contentRemoteMode.get()}\"")
buildConfigField("String", "CONTENT_BASE_URL", "\"${contentBaseUrl.get()}\"")
```

### 值约束

- `CONTENT_REMOTE_MODE`：仅允许 `fake` 或 `retrofit`；其他值被 `ContentRemoteMode.from()` 降级为 `Fake`
- `CONTENT_BASE_URL`：应为合法 URL 字符串；不应包含引号、换行、token、API key 等敏感内容
- 不传 Gradle property 时保持默认值
- 修改后需重新构建（BuildConfig 是编译期常量）

## Debug Cleartext 配置

Android 9+ 默认禁止 HTTP 明文流量。本地 mock server 使用 `http://10.0.2.2:8080/`，需在 debug 环境下放行。

### 配置范围

仅允许三个本地开发地址的 cleartext HTTP：

- `10.0.2.2` — Android 模拟器到宿主机的标准映射 IP
- `localhost` — 本机回环
- `127.0.0.1` — 本机回环 IP

### 配置文件

- `app/src/debug/res/xml/network_security_config.xml` — domain-config 白名单
- `app/src/debug/AndroidManifest.xml` — 通过 `tools:replace` 注入 `android:networkSecurityConfig`

### 生效范围

- 仅 debug 构建生效，release 不受影响
- 不配置真实公网域名
- 不全局允许 release cleartext

## 扩展点

- **新增 mode**：在 `ContentRemoteMode` 增加枚举值，在 `AppContainer.createContentRepository()` 增加 `when` 分支
- **新增配置字段**：在 `AppConfig` 增加属性，在 `AppConfigProvider` 中读取对应的 BuildConfig 字段
- **模块化**：如果多个 feature 需要配置，可提取 `core:config` 模块，将 `ContentRemoteMode`、`AppConfig`、`AppConfigProvider` 移入

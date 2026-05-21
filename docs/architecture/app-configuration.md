# App Configuration Architecture

本文档描述 JensenKotlinApp 的应用层配置架构。

## 设计原则

1. **配置集中化**：所有应用层配置集中在 `config/` 包，不散落在各模块
2. **默认安全**：默认使用 Fake 数据源，默认 baseUrl 使用 RFC 2606 保留域名
3. **懒初始化**：OkHttpClient 和 Retrofit 仅在需要时（Retrofit 模式）创建
4. **编译期开关**：通过 BuildConfig 编译期字段控制，运行时不变
5. **零外部依赖**：配置层只依赖 Kotlin stdlib 和 BuildConfig，不引入第三方库

## 配置层级

```
BuildConfig (编译期固定)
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

## 扩展点

- **新增 mode**：在 `ContentRemoteMode` 增加枚举值，在 `AppContainer.createContentRepository()` 增加 `when` 分支
- **新增配置字段**：在 `AppConfig` 增加属性，在 `AppConfigProvider` 中读取对应的 BuildConfig 字段
- **模块化**：如果多个 feature 需要配置，可提取 `core:config` 模块，将 `ContentRemoteMode`、`AppConfig`、`AppConfigProvider` 移入

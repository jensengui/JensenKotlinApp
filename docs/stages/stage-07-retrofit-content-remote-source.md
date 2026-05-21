# Stage 07 — Retrofit Content RemoteDataSource

## 目标

在 data:content 中新增 RetrofitContentRemoteDataSource，使内容模块具备通过 Retrofit 接入网络数据源的能力。本阶段不接真实线上接口，通过 MockWebServer 验证 Retrofit → Kotlinx Serialization → NetworkResult → Repository 的完整链路。

## 为什么 Stage 07 不新增 UI

本阶段是数据层基础设施增强，不涉及业务页面变更。Content list/detail 页面在 Stage 06 已完成，本阶段只替换数据源实现。

## 为什么保留 FakeContentRemoteDataSource

1. 本阶段没有真实 baseUrl，不依赖公网接口；
2. Fake 数据源可用于 UI 调试和离线预览；
3. 自动化测试中用 Fake 验证 Repository 逻辑，用 Retrofit + MockWebServer 验证网络链路。

## 新增模块

无。所有变更在已有 `:data:content` 模块内。

## 新增文件

```
data/content/
├── src/main/kotlin/.../data/content/
│   ├── dto/
│   │   ├── ContentListResponseDto.kt     ← 新增：列表响应包装
│   │   └── ContentDetailResponseDto.kt   ← 新增：详情响应包装
│   ├── remote/
│   │   ├── ContentApiService.kt          ← 新增：Retrofit 接口
│   │   └── RetrofitContentRemoteDataSource.kt  ← 新增：Retrofit 数据源
│   └── ContentDataSourceFactory.kt       ← 新增：public factory
└── src/test/kotlin/.../data/content/
    └── RetrofitContentRemoteDataSourceTest.kt  ← 新增：MockWebServer 测试
```

## 修改文件

| 文件 | 改动 |
|---|---|
| `data/content/build.gradle.kts` | +serialization plugin, +retrofit-core, +kotlinx-serialization-json, +mockwebserver test |
| `data/content/.../dto/ContentDto.kt` | +@Serializable, +internal |
| `app/.../JensenKotlinApp.kt` | 使用 ContentDataSourceFactory.createFakeRepository()，不再直接引用 internal 类型 |
| `docs/architecture/network-layer.md` | 补充 RetrofitContentRemoteDataSource 说明 |
| `docs/stages/00-stage-index.md` | Stage 07 条目 |

## 模块依赖关系

```
data:content  (Kotlin Library + serialization plugin)
├── :domain:content
├── :core:network
├── :core:common
├── kotlinx-coroutines-core
├── retrofit-core              ← 新增（@GET/@Path 注解）
├── kotlinx-serialization-json ← 新增（@Serializable）
├── (test) okhttp-mockwebserver ← 新增
├── (test) kotlinx-coroutines-test
└── (test) junit
```

## ContentApiService 边界

```kotlin
internal interface ContentApiService {
    @GET("contents")
    suspend fun getContentList(): ContentListResponseDto

    @GET("contents/{id}")  
    suspend fun getContentDetail(@Path("id") id: String): ContentDetailResponseDto
}
```

- `internal`：只存在于 `data:content` 模块
- Retrofit 注解不泄漏到 domain/feature
- 路径仅用于 MockWebServer 测试

## DTO / ResponseDto / Domain Model 关系

```
ContentListResponseDto (响应包装, @Serializable, internal)
  └── items: List<ContentDto> (数据 DTO, @Serializable, internal)
        └── .toDomain() → ContentItem (领域模型, 纯 Kotlin)

ContentDetailResponseDto (响应包装, @Serializable, internal)
  └── item: ContentDto
        └── .toDomain() → ContentItem
```

## NetworkResult → AppResult 责任边界

| 层 | 职责 |
|---|---|
| `RemoteDataSource` | 返回 `NetworkResult<DTO>` |
| `RepositoryImpl` | 调用 RemoteDataSource，将 `NetworkResult` 映射为 `AppResult<DomainModel>` |
| `Domain/Feature` | 只感知 `AppResult` |

## ContentDataSourceFactory

```kotlin
object ContentDataSourceFactory {
    // 当前默认使用 Fake 数据源
    fun createFakeRepository(mode: FakeContentMode = FakeContentMode.Success): ContentRepository
    
    // 接入真实 API 时使用
    fun createRetrofitRepository(retrofit: Retrofit): ContentRepository
}
```

public factory 是 `data:content` 模块的唯一外部入口。app/feature/domain 只通过 `ContentRepository` 接口交互。

## Fake 和 Retrofit 两种数据源的替换

通过 `ContentRemoteDataSource` 接口替换：

```text
AppContainer
  → ContentDataSourceFactory.createFakeRepository()   ← 当前
  → ContentDataSourceFactory.createRetrofitRepository(retrofit)  ← 未来接真实 API
    → ContentRemoteDataSource 接口（data:content 内部，external 不可见）
      → FakeContentRemoteDataSource / RetrofitContentRemoteDataSource
    → ContentRepositoryImpl（data:content 内部）
  → ContentRepository 接口（:domain:content）  ← domain/feature 只感知此接口
```

## MockWebServer 只用于测试

- `testImplementation(libs.okhttp.mockwebserver)` 仅在 `:data:content` 测试中使用
- 测试创建独立 Retrofit 实例，使用 MockWebServer URL 作为 baseUrl
- 不修改生产代码

## 后续接真实接口时需要修改的位置

1. `data:content` 中创建真实 API 实现替换 `ContentApiService`
2. `AppContainer` 将 `createFakeRepository()` 替换为 `createRetrofitRepository(retrofit)`
3. 配置真实 baseUrl

## 为什么暂不引入 Hilt

Hilt 迁移计划在后续阶段单独执行。本阶段保持手动 DI。

## 测试设计

### RetrofitContentRemoteDataSourceTest

| # | 测试场景 | HTTP | Mock 响应 | 预期 |
|---|---|---|---|---|
| 1 | getContentList 200+合法 JSON | 200 | `{"items":[{"id":"1","title":...}]}` | `NetworkResult.Success` |
| 2 | getContentList 空 items | 200 | `{"items":[]}` | `NetworkResult.Success(emptyList)` |
| 3 | getContentList 500 | 500 | — | `NetworkResult.Error(ServerError(500))` |
| 4 | getContentList 非法 JSON | 200 | `"not json"` | `NetworkResult.Error(SerializationError)` |
| 5 | getContentDetail 200+合法 JSON | 200 | `{"item":{"id":"1",...}}` | `NetworkResult.Success` |
| 6 | getContentDetail 404 | 404 | — | `NetworkResult.Error(NotFound)` |
| 7 | getContentDetail 非法 JSON | 200 | `"{broken"` | `NetworkResult.Error(SerializationError)` |

### RetrofitContentRepositoryIntegrationTest

| # | 测试场景 | HTTP | 预期 |
|---|---|---|---|
| 8 | RepositoryImpl + Retrofit 200 | 200 | `AppResult.Success` |
| 9 | RepositoryImpl + Retrofit 404 | 404 | `AppResult.Error(Server(404))` |

## 验证命令

```bash
./gradlew :data:content:test
./gradlew :domain:content:test
./gradlew :feature:content:testDebugUnitTest
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

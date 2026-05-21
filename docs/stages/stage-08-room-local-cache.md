# Stage 08 — Room Local Cache / Offline Cache

## 目标

为 Content 模块增加 Room 本地缓存能力，实现远端数据成功后写入本地，远端失败时尝试本地缓存兜底。

## 为什么本阶段引入 Room

Room 是 Android 官方推荐的持久化库，提供编译期 SQLite 校验、DAO 抽象和协程支持。本阶段引入 Room 为后续离线缓存、数据持久化和查询优化奠定基础。

## 为什么不新增 UI

本阶段是数据层基础设施增强。页面、交互、ViewModel 均不需要变更。

## 新增模块

| 模块 | 类型 | 用途 |
|---|---|---|
| `:core:database` | Android Library | RoomDatabase、Entity、Dao、DatabaseProvider |

## 文件树变更

### 新增文件

```
core/database/
├── build.gradle.kts
└── src/main/kotlin/.../core/database/
    ├── JensenDatabase.kt
    ├── DatabaseProvider.kt
    ├── dao/
    │   └── ContentDao.kt
    └── entity/
        └── ContentEntity.kt

data/content/
├── src/main/kotlin/.../data/content/
│   ├── local/
│   │   ├── ContentLocalDataSource.kt
│   │   └── RoomContentLocalDataSource.kt
│   └── mapper/
│       └── ContentEntityMapper.kt
└── src/test/kotlin/.../data/content/
    ├── FakeContentLocalDataSource.kt
    └── (ContentDataLayerTest.kt 新增用例)
```

### 修改文件

| 文件 | 改动 |
|---|---|
| `gradle/libs.versions.toml` | +ksp `2.2.10-2.0.2`, +room `2.8.1`, +room dependencies, +ksp plugin |
| `build.gradle.kts` (root) | +alias(libs.plugins.ksp) apply false |
| `gradle.properties` | +android.disallowKotlinSourceSets=false |
| `settings.gradle.kts` | +include(":core:database") |
| `app/build.gradle.kts` | +implementation(project(":core:database")) |
| `data/content/build.gradle.kts` | `jensen.kotlin.library` → `jensen.android.library`, +namespace/compileSdk/minSdk, +:core:database |
| `data/content/.../ContentRepositoryImpl.kt` | +localDataSource, +clock, 缓存策略 |
| `data/content/.../ContentDataSourceFactory.kt` | +contentDao 参数, 创建 RoomContentLocalDataSource |
| `app/.../JensenKotlinApp.kt` | +DatabaseProvider.create(), +contentDao, 传入工厂 |
| `data/content/.../ContentDataLayerTest.kt` | 更新构造参数, +8 个缓存测试, +EntityMapperTest |

## 模块依赖关系

```
core:database  (Android Library + KSP)
Room runtime (api) │ Room ktx (impl) │ Room compiler (ksp)

data:content  (Android Library + serialization)
├── :domain:content
├── :core:network
├── :core:database        ← 新增
├── :core:common
├── retrofit-core / kotlinx-serialization-json
├── (test) okhttp-mockwebserver
└── ...

app
├── :data:content
├── :core:database         ← 新增
└── ...
```

## core:database 设计边界

- **不包含 Repository**
- **不包含 UseCase**
- **不包含业务缓存策略**
- **不依赖 domain/data/feature**
- Entity 是纯持久化模型，无业务逻辑
- Dao 是纯数据库访问接口，无缓存/重试/fallback 逻辑
- DatabaseProvider 仅负责 Room 创建，不写业务代码

## 缓存策略

```
remote success → 写 Room → 返回远端数据
remote error  → 查 Room → 有缓存 → 返回缓存
                         → 无缓存 → 返回 AppResult.Error(原始错误)
```

RepositoryImpl 负责 remote/local 协调，但：
- `RemoteDataSource` 不知道 `LocalDataSource`
- `LocalDataSource` 不知道 `RemoteDataSource`
- ViewModel/UseCase/feature 不知道缓存存在

## 为什么 feature 不知道缓存

feature 只与 domain 的 `ContentRepository` 接口交互，返回类型是 `AppResult<ContentItem>`。缓存逻辑完全封装在 data 层的 `ContentRepositoryImpl` 中。后续如需展示 "fromCache"，需扩展 Domain Model 或 UiState。

## 为什么 AppContainer 默认仍使用 Fake remote

本阶段不接真实公网接口。AppContainer 使用 `ContentDataSourceFactory.createFakeRepository(contentDao)`，远程数据仍然来自 `FakeContentRemoteDataSource`，但结果会写入 Room。

## 技术选型

| 组件 | 版本 | 说明 |
|---|---|---|
| KSP | `2.2.10-2.0.2` | 对应 Kotlin 2.2.10 的 KSP 版本 |
| Room | `2.8.1` | 最新稳定版，支持 KSP |
| `room-runtime` | `api` | 因 `JensenDatabase` 暴露 `RoomDatabase` 超类型 |
| `room-ktx` | `implementation` | Kotlin 扩展 |
| `room-compiler` | `ksp` | KSP 注解处理 |

### Gradle Properties 变更

`gradle.properties` 新增了 `android.disallowKotlinSourceSets=false`。该配置是因为新增 Android Library 模块并使用 KSP/Room 后，KSP 生成的 source sets（`build/generated/ksp/debug/kotlin`）与 AGP 内置 Kotlin source set 管理产生冲突，需要禁用此校验。后续升级 AGP 或 Kotlin 版本时需要复查该配置是否仍然必要。详情参考 https://developer.android.com/r/tools/built-in-kotlin

## 后续扩展

1. **缓存过期策略**：利用 `updatedAt` 字段，在 `ContentRepositoryImpl` 中判断是否命中有效缓存
2. **Room migration**：`version = 1, exportSchema = false`，后续 schema 变更时开启 schema export + Migration
3. **真实 Retrofit remote**：将 `createFakeRepository` 替换为 `createRetrofitRepository`
4. **展示 fromCache**：在 UiState 中区分数据来源
5. **分页/搜索**：Room PagingSource + Offset/Limit Query

## 验证命令

```bash
./gradlew :core:database:assembleDebug
./gradlew :data:content:test
./gradlew :domain:content:test
./gradlew :feature:content:testDebugUnitTest
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

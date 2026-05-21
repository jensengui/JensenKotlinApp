# Local Storage Architecture

本文档描述 JensenKotlinApp 的本地持久化架构设计与使用方法。

## 1. 模块概览

本地存储能力分布在两个模块：

| 模块 | 类型 | 用途 |
|---|---|---|
| `:core:datastore` | Android Library | DataStore Preferences — 键值对存储（登录态、用户偏好） |
| `:core:database` | Android Library | Room 关系型数据库 — 结构化离线缓存（内容数据） |

## 2. core:database 模块设计

### 模块边界

- **不包含 Repository**
- **不包含 UseCase**
- **不包含业务缓存策略**
- **不依赖 domain/data/feature**
- Entity 是纯持久化模型，无业务逻辑
- Dao 是纯数据库访问接口，无缓存/重试/fallback 逻辑

### JensenDatabase

```kotlin
@Database(
    entities = [ContentEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class JensenDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
}
```

### ContentEntity

```kotlin
@Entity(tableName = "contents")
data class ContentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val updatedAt: Long,   // 用于后续缓存过期策略
)
```

### ContentDao

```kotlin
@Dao
interface ContentDao {
    @Query("SELECT * FROM contents ORDER BY updatedAt DESC")
    suspend fun getContentList(): List<ContentEntity>

    @Query("SELECT * FROM contents WHERE id = :id")
    suspend fun getContentById(id: String): ContentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContent(entity: ContentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContents(entities: List<ContentEntity>)

    @Query("DELETE FROM contents")
    suspend fun clearContents()
}
```

`replaceContents` 操作（clear + upsert）在 `RoomContentLocalDataSource` 中组合调用，因为 Room 的 `@Transaction` 不能在 interface default 方法中使用。

### DatabaseProvider

```kotlin
object DatabaseProvider {
    fun create(context: Context): JensenDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            JensenDatabase::class.java,
            "jensen.db",
        ).build()
    }
}
```

不允许：`allowMainThreadQueries()`、`fallbackToDestructiveMigration()`。

## 3. Data 层 Local DataSource 设计

### ContentLocalDataSource 接口

```kotlin
internal interface ContentLocalDataSource {
    suspend fun getContentList(): List<ContentEntity>
    suspend fun getContentById(id: String): ContentEntity?
    suspend fun replaceContents(entities: List<ContentEntity>)
    suspend fun upsertContent(entity: ContentEntity)
}
```

### RoomContentLocalDataSource

Room 实现，包装 `ContentDao` 调用：

```kotlin
internal class RoomContentLocalDataSource(
    private val contentDao: ContentDao,
) : ContentLocalDataSource {
    // 委托调用 contentDao 方法
}
```

## 4. 缓存策略

RepositoryImpl 负责 remote/local 协调：

```
远端成功 → 写 Room → 返回远端数据
远端失败 → 查 Room → 有缓存 → 返回缓存
                  → 无缓存 → 返回 AppResult.Error(原始错误)
```

### ContentRepositoryImpl 缓存逻辑

```kotlin
// 列表
remoteDataSource.getContentList()  // NetworkResult<List<ContentDto>>
  → Success:  DTO.toEntity() → local.replaceContents() → DTO.toDomain() → AppResult.Success
  → Error:    local.getContentList()
              → 非空: Entity.toDomain() → AppResult.Success
              → 空:   error.toAppError() → AppResult.Error

// 详情
remoteDataSource.getContentDetail(id)  // NetworkResult<ContentDto>
  → Success:  DTO.toEntity() → local.upsertContent() → DTO.toDomain() → AppResult.Success
  → Error:    local.getContentById(id)
              → 存在: Entity.toDomain() → AppResult.Success
              → 空:   error.toAppError() → AppResult.Error
```

### 约束

- `RemoteDataSource` 不知道 `LocalDataSource`
- `LocalDataSource` 不知道 `RemoteDataSource`
- ViewModel/UseCase/feature 不知道缓存存在
- 本阶段不在 UiState 中展示 `fromCache`

## 5. Entity ↔ Domain 映射

```kotlin
// DTO → Entity (写缓存时使用)
fun ContentDto.toEntity(updatedAt: Long): ContentEntity

// Entity → Domain (读缓存时使用)
fun ContentEntity.toDomain(): ContentItem
```

映射职责归属 `data:content` 模块的 `ContentEntityMapper`。

## 6. 依赖关系

```
┌─────────────────────────────────────────────────────────┐
│                        app                               │
│  DatabaseProvider.create() → database                    │
│  database.contentDao() → contentDao                      │
│  ContentDataSourceFactory.createFakeRepository(contentDao)│
└────────────────────┬────────────────────────────────────┘
                     │
         ┌───────────┴───────────┐
         ▼                       ▼
   ┌─────────────┐       ┌──────────────┐
   │ data:content │       │core:database │
   │ RepositoryImpl│       │ (Room,       │
   │ LocalDataSource│──────│  Entity,     │
   │ RemoteDataSource│     │  Dao)        │
   └─────────────┘       └──────────────┘
```

## 7. Gradle 依赖

### core:database

```kotlin
api(libs.androidx.room.runtime)       // RoomDatabase 是超类型，需 api
implementation(libs.androidx.room.ktx)
ksp(libs.androidx.room.compiler)
```

### data:content

```kotlin
implementation(project(":core:database"))
```

### app

```kotlin
implementation(project(":core:database"))
```

## 8. 后续扩展

| 项目 | 说明 |
|---|---|
| 缓存过期策略 | 利用 `updatedAt` + TTL，在 RepositoryImpl 中判断缓存是否有效 |
| Room migration | `version = 1, exportSchema = false`；后续开启 schema export + Migration |
| 展示 fromCache | 扩展 Domain Model 或 UiState 增加 `fromCache: Boolean` |
| 分页/搜索 | Room PagingSource + Offset/Limit Query |
| 多个 Entity | 新增业务表时在 `JensenDatabase.entities` 中注册 |

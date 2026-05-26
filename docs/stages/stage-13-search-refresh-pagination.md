# Stage 13 — Search / Refresh / Simple Pagination

## 目标

为 ContentList 页面添加搜索（关键词过滤）、刷新和简单分页（加载更多）功能，不引入 Paging3 或任何新依赖。

## 为什么 Stage 13 做搜索/刷新/分页

前 12 个阶段建立了完整的 Clean Architecture、网络层、本地缓存、DI，但 ContentList 页面仍是一次性加载所有数据。真实应用中需要：

- **搜索**：用户通过关键词过滤内容
- **刷新**：用户主动重新加载最新数据
- **分页**：数据量大时分批加载，减少网络和内存压力

现在实现搜索/刷新/分页：
- 验证 pageSize+1 探测策略在 Fake/Retrofit/Room 三种数据源中的一致性
- 验证 submit-style 搜索（输入与提交分离）的 UiState 管理
- 验证缓存策略在分页场景下的正确性（upsertContents 而非 replaceContents）

## 为什么不做

- 不引入 Paging3 或任何新依赖
- 不修改 Mock API（ContentApiService 不变，RetrofitDataSource 本地过滤/分页）
- 不修改 Room schema（仅新增 paged query 方法）
- 不修改 ContentDetail 页面
- 不引入 Pull-to-Refresh 手势（使用显式刷新按钮）
- 不引入自动加载更多（使用显式加载更多按钮）
- 不升级 AGP / Gradle / Kotlin / Compose BOM / compileSdk / targetSdk / minSdk

## 设计决策

### ContentQuery — 分页参数模型

```kotlin
// domain:content/ContentQuery.kt
data class ContentQuery(
    val keyword: String = "",
    val page: Int = 1,        // 1-based
    val pageSize: Int = 20,   // default 20
)
```

`ContentQuery` 放在 domain 层（纯 Kotlin data class），data 层的 `ContentRemoteDataSource` 接收它——这是可接受的边界跨越，因为 `ContentQuery` 不依赖任何 Android/Room/Retrofit 类型。

### ContentPage — 分页结果模型

```kotlin
// domain:content/ContentPage.kt
data class ContentPage(
    val items: List<ContentItem>,
    val page: Int,
    val pageSize: Int,
    val hasMore: Boolean,
)
```

`ContentRepository.getContentList()` 返回 `AppResult<ContentPage>`，替代之前的 `AppResult<List<ContentItem>>`。

### pageSize+1 探测策略

所有数据源（Fake/Retrofit/Room）统一使用 `pageSize+1` 策略判断 `hasMore`：

- 请求 `pageSize + 1` 条数据
- 如果返回 > `pageSize` 条，则 `hasMore = true`
- 仅将前 `pageSize` 条返回给 UI

这避免了额外的 COUNT 查询，同时在三种数据源中保持一致性。

### upsertContents 缓存策略

Remote success 时始终使用 `upsertContents(pageItems)`：
- `pageItems = remoteResult.data.take(query.pageSize)` — 只写 pageSize 条，不写探测项
- 使用 upsert（而非 replaceContents）避免清除其他关键词的缓存条目
- 即使 page=1 也不使用 replaceContents，确保缓存中已有数据不受影响

### 提交式搜索

搜索交互采用 submit-style：
- `SearchKeywordChanged(keyword)` — 仅更新 UI 中的 text field 值，不触发网络请求
- `SearchSubmitted` — 真正执行搜索，重置 page=1，发起请求

这避免了每次按键都触发网络请求的抖动问题。

## 文件变更

### 新增文件

| 文件 | 说明 |
|---|---|
| `domain/content/src/main/kotlin/.../ContentQuery.kt` | 分页查询参数 data class |
| `domain/content/src/main/kotlin/.../ContentPage.kt` | 分页结果 data class |
| `docs/stages/stage-13-search-refresh-pagination.md` | 本文档 |

### 修改文件

| 文件 | 变更说明 |
|---|---|
| `domain/content/.../ContentRepository.kt` | `getContentList()` 签名从 `AppResult<List<ContentItem>>` → `AppResult<ContentPage>` |
| `domain/content/.../GetContentListUseCase.kt` | 透传 ContentQuery |
| `core/database/.../ContentDao.kt` | 新增 `getContentListPaged(keyword, limit, offset)` paged query |
| `data/content/.../ContentRemoteDataSource.kt` | 新增 ContentQuery 参数 |
| `data/content/.../ContentLocalDataSource.kt` | `getContentList` 改为 paged 版本，新增 `upsertContents` |
| `data/content/.../ContentRepositoryImpl.kt` | pageSize+1 策略 + upsertContents 缓存 |
| `data/content/.../FakeContentRemoteDataSource.kt` | 扩展至 25 条样本数据，支持 keyword 过滤 + pageSize+1 分页 |
| `data/content/.../RetrofitContentRemoteDataSource.kt` | 本地 keyword 过滤 + pageSize+1 分页 |
| `data/content/.../RoomContentLocalDataSource.kt` | 适配新接口 |
| `feature/content/.../ContentListContract.kt` | UiState 从 sealed interface → data class，新增 SearchKeywordChanged/SearchSubmitted/LoadMore/Refresh |
| `feature/content/.../ContentListViewModel.kt` | 搜索/刷新/分页逻辑 + load gate |
| `feature/content/.../ContentListScreen.kt` | 搜索框 + 刷新按钮 + 加载更多按钮 |
| `core/designsystem/.../JensenTextField.kt` | 新增 keyboardOptions/keyboardActions 参数 |

### 测试文件变更

| 文件 | 变更说明 |
|---|---|
| `domain/content/src/test/.../ContentUseCaseTest.kt` | FakeContentRepository 适配 ContentPage |
| `data/content/src/test/.../FakeContentLocalDataSource.kt` | 适配新接口（keyword/limit/offset + upsertContents） |
| `data/content/src/test/.../ContentDataLayerTest.kt` | 新增分页/过滤/缓存策略测试 |
| `data/content/src/test/.../RetrofitContentRemoteDataSourceTest.kt` | getContentList 传入 ContentQuery |
| `feature/content/src/test/.../ContentViewModelTest.kt` | 新增搜索/刷新/分页 ViewModel 测试 |

## ContentListUiState 设计

从 sealed interface 切换为 data class，以支持复合状态（如同时持有 items + isRefreshing + hasMore）：

```kotlin
data class ContentListUiState(
    val keyword: String = "",           // 搜索框当前文本
    val items: List<ContentListItemUiModel> = emptyList(),
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,   // 全屏错误
    val pagingErrorMessage: String? = null, // 加载更多错误
    val isEmpty: Boolean = false,
    val hasMore: Boolean = false,
)
```

## ContentListUiAction 设计

```kotlin
sealed class ContentListUiAction {
    data object LoadInitial : ContentListUiAction()
    data object Refresh : ContentListUiAction()
    data class SearchKeywordChanged(val keyword: String) : ContentListUiAction()
    data object SearchSubmitted : ContentListUiAction()
    data object LoadMore : ContentListUiAction()
    data class ItemClicked(val id: String) : ContentListUiAction()
    data object RetryClicked : ContentListUiAction()
}
```

## ViewModel 状态机

```
LoadInitial
  → isInitialLoading=true → load page=1
  → Success: items=..., isInitialLoading=false
  → Error: errorMessage=...

SearchKeywordChanged(keyword)
  → 仅更新 keyword in state

SearchSubmitted
  → isRefreshing=true → load page=1, keyword=state.keyword.trim()
  → Success: items=新结果, isRefreshing=false
  → Error: errorMessage=...

Refresh
  → isRefreshing=true → load page=1, keyword=appliedKeyword
  → Success: items=新结果, isRefreshing=false
  → Error: errorMessage=...

LoadMore
  → isLoadingMore=true → load page=currentPage+1
  → Success: items+=新结果, isLoadingMore=false, currentPage++
  → Error: pagingErrorMessage=..., isLoadingMore=false
```

Load gate: `isLoading` 布尔值阻止并发请求。

## Room paged query

```sql
SELECT * FROM contents
WHERE (:keyword = '' OR title LIKE '%' || :keyword || '%'
    OR summary LIKE '%' || :keyword || '%'
    OR body LIKE '%' || :keyword || '%')
ORDER BY updatedAt DESC
LIMIT :limit OFFSET :offset
```

当 keyword 为空字符串时，WHERE 子句退化为全量查询。

## 架构边界检查

| 规则 | 状态 |
|---|---|
| feature 不依赖 data | ✓ |
| domain 不依赖 Android/Room/Retrofit | ✓ |
| ContentQuery/ContentPage 不包含 Android 类型 | ✓ |
| UI 不感知 NetworkResult/DTO/Entity | ✓ |
| ViewModel 不持有 Context/NavController | ✓ |
| 不引入 Paging3 | ✓ |
| 不修改 Room schema | ✓ |
| 不修改 Mock API | ✓ |
| ContentDetail 不变 | ✓ |
| Hilt Module 不变 | ✓ |

## 验证命令

```bash
./gradlew :domain:content:compileKotlin
./gradlew :data:content:compileDebugKotlin
./gradlew :feature:content:compileDebugKotlin
./gradlew :domain:content:test
./gradlew :data:content:testDebugUnitTest
./gradlew :feature:content:testDebugUnitTest
./gradlew assembleDebug
./gradlew lintDebug
```

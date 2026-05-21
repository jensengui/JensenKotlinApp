# Stage 06 — Content List/Detail Business Flow

## 目标

创建第一个完整的业务闭环：内容列表 → 内容详情。展示完整的 Clean Architecture 数据流（DTO→Domain→UiState 映射、NetworkResult→AppResult 映射、参数化导航）。

## 新增模块

| 模块 | 类型 | 用途 |
|---|---|---|
| `:domain:content` | Kotlin Library | ContentItem 领域模型、ContentRepository 接口、GetContentList/GetContentDetail UseCase |
| `:data:content` | Kotlin Library | ContentDto、ContentRemoteDataSource、FakeContentRemoteDataSource、ContentRepositoryImpl、Map |
| `:feature:content` | Android Library + Compose | 内容列表页、内容详情页、ViewModel、Route |

## 模块依赖关系

```
:domain:content
├── :core:common
└── kotlinx-coroutines-core

:data:content
├── :domain:content
├── :core:network
├── :core:common
├── kotlinx-coroutines-core
└── (test) kotlinx-coroutines-test, junit

:feature:content
├── :domain:content
├── :core:common
├── :core:designsystem
├── :core:logging
├── androidx-compose / material3
└── (test) kotlinx-coroutines-test, junit
```

## 架构合规性

- `:domain:content` 是纯 Kotlin 模块，不依赖 Android/Compose/Retrofit/Room
- `:data:content` 是纯 Kotlin 模块（不依赖 Android），Fake 实现用于无网络测试
- `:feature:content` 不依赖其他 feature 模块
- `:feature:content` 不直接依赖 data 模块（通过 domain 接口交互）
- DTO/Entity 不暴露给 domain/feature 模块
- ViewModel 不持有 Context/Activity/NavController

## 数据流

```
Ui click → ContentListRoute → ContentListViewModel(GetContentListUseCase)
→ ContentRepositoryImpl.getContentList()
→ FakeContentRemoteDataSource.getContentList()
→ NetworkResult.Success(List<ContentDto>)
→ ContentMapper.toDomain() → List<ContentItem>
→ AppResult.Success → ContentListUiState.Success

Item click → ContentListUiEffect.NavigateToDetail(id)
→ AppNavHost → ContentDetailRoute(contentId)
→ ContentDetailViewModel(GetContentDetailUseCase)
→ ...同上... → ContentDetailUiState.Success
```

## 关键设计决策

1. **FakeContentMode 枚举**: Success/Empty/Error 三种模式，通过构造函数参数控制，AppContainer 使用 Success
2. **NetworkErrorMapper**: NetworkError → AppError 映射，处理 6 种错误类型
3. **参数化导航**: `AppRoute.ContentDetail.createRoute(id)` 生成路径字符串，`navArgument` 提取参数
4. **No @Serializable**: 纯内存 DTO，无需 JSON 序列化
5. **No Hilt**: 继续使用手动 DI，ViewModel 通过 Factory 接收参数
6. **ContentRemoteDataSource interface**: 可作为真实 API 接入点，后续替换为 Retrofit 实现

## 测试覆盖率

- `:domain:content:test` — UseCase 单元测试（FakeRepository）
- `:data:content:test` — DTO→Domain 映射、NetworkError→AppError 映射、FakeDataSource 模式测试、RepositoryImpl 测试
- `:feature:content:testDebugUnitTest` — ViewModel 状态/动作/效果测试
- `:feature:home:testDebugUnitTest` — 新增 OpenContentClicked 动作测试
- `:core:navigation:test` — 新增 ContentDetail createRoute/navArgument 测试

合计 25+ 测试用例。

## 验证命令

```bash
./gradlew assembleDebug          # 编译验证
./gradlew test                    # 全部单元测试
./gradlew lintDebug              # Lint 检查
```

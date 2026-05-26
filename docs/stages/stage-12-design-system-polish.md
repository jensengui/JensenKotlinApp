# Stage 12 — Design System / UI State Polish

## 目标

扩展 core:designsystem，将 feature 页面中重复的 UI 模式沉淀为可复用组件，统一 Login / Home / ContentList / ContentDetail 的视觉结构。

## 为什么 Stage 12 做 Design System

前 11 个阶段建立了完整的 Clean Architecture 分层（domain/data/feature）、网络层（Retrofit+OkHttp）、本地存储（Room+DataStore）、依赖注入（Hilt），但 UI 层面各 feature 页面仍在使用重复的样式模式：

- ContentListScreen 和 ContentDetailScreen 各自组装 `Scaffold` + `TopAppBar`（@OptIn ExperimentalMaterial3Api）
- Loading 状态在 3 个页面重复（Box + CircularProgressIndicator）
- Error 状态在 3 个页面重复（Column + Text + Button）
- Empty 状态在 ContentListScreen 重复
- 按钮样式、输入框样式、卡片样式没有统一入口
- 间距、圆角、内容宽度散落在各个页面的硬编码值中

现在沉淀 Design System：
- 减少 feature 页面的 UI 样板代码
- 为新 feature（如 settings、profile）提供一致的 UI 基础
- 后续主题升级、暗黑模式、screenshot test 只需改 core:designsystem

## 为什么不做

- 不新增业务功能
- 不新增网络接口
- 不修改 Repository / UseCase / DataSource / Room / DataStore / Hilt Module
- 不修改 session / login / content 的业务逻辑
- 不引入 Coil / Paging / 三方 UI 库
- 不引入 material-icons-extended
- 不升级 AGP / Gradle / Kotlin / Compose BOM / compileSdk / targetSdk / minSdk

## core:designsystem 目录结构

```
core/designsystem/src/main/kotlin/com/example/jensenkotlinapp/core/designsystem/
├── Color.kt                           ← 不动
├── Type.kt                            ← 不动
├── Theme.kt                           ← 不动
├── component/
│   ├── JensenTopAppBar.kt
│   ├── JensenScaffold.kt
│   ├── JensenLoadingState.kt
│   ├── JensenErrorState.kt
│   ├── JensenEmptyState.kt
│   ├── JensenPrimaryButton.kt
│   ├── JensenOutlinedButton.kt
│   ├── JensenCard.kt
│   └── JensenTextField.kt
└── tokens/
    ├── JensenDimens.kt
    └── JensenShapes.kt
```

## 组件设计

### JensenDimens

```kotlin
object JensenDimens {
    val screenHorizontalPadding = 16.dp
    val contentPadding = 16.dp
    val itemSpacingSmall = 4.dp
    val itemSpacingMedium = 8.dp
    val itemSpacingLarge = 16.dp
    val sectionSpacing = 24.dp
    val sectionSpacingXl = 32.dp
    val buttonHeight = 48.dp
    val cardElevation = 2.dp
}
```

### JensenShapes

```kotlin
object JensenShapes {
    val buttonShape = RoundedCornerShape(12.dp)
    val cardShape = RoundedCornerShape(12.dp)
}
```

Theme.kt 未注入 shapes（值与 Material3 默认一致），后续可扩展。

### JensenScaffold

统一页面容器，封装 Material3 `Scaffold` + `JensenTopAppBar`。

```kotlin
@Composable
fun JensenScaffold(
    title: String,
    showBack: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
)
```

`content` 接收 `(PaddingValues) -> Unit`（非 receiver 风格），由调用方自行处理 padding。

### JensenTopAppBar

内部组件，封装 Material3 `TopAppBar`。返回按钮使用 `Text("←")` 包裹在 `TextButton` 中，不引入 icons 依赖。内部使用 `@OptIn(ExperimentalMaterial3Api::class)`，feature 页面不再感知。

### JensenLoadingState

居中 `CircularProgressIndicator()`，不接受 message（当前无场景需要）。

### JensenErrorState

居中列：`Text(message, color=error)` + 可选 `JensenPrimaryButton("重试")`。

### JensenEmptyState

居中列：`Text(title)`，默认 "暂无内容"。

### JensenPrimaryButton

封装 `Button`，固定 `height=48dp`、`shape=RoundedCornerShape(12dp)`。支持 `isLoading` 时显示 `CircularProgressIndicator`。不强制 `fillMaxWidth`，由调用方通过 `modifier` 控制。

### JensenOutlinedButton

封装 `OutlinedButton`，样式同 `JensenPrimaryButton`，用于次要操作（如退出登录）。

### JensenCard

封装 `Card`，固定 `shape`、`elevation`、内边距 `16dp`。`onClick != null` 时添加 clickable。内部使用 `Column` 排列内容。

### JensenTextField

封装 `OutlinedTextField`，固定 `singleLine=true`、`fillMaxWidth`。支持 `isError`/`errorMessage`/`isPassword`/`keyboardType` 参数化。

## feature 页面改造

### LoginScreen

- `OutlinedTextField` ×2 → `JensenTextField` ×2
- `Button` + inline `CircularProgressIndicator` → `JensenPrimaryButton(isLoading=...)`
- 间距：`32.dp` 硬编码 → `JensenDimens.screenHorizontalPadding` / `sectionSpacingXl` / `itemSpacingLarge`

### HomeScreen

- 新增 `JensenScaffold(title=uiState.title)` 包裹
- `Button` "查看示例内容" → `JensenPrimaryButton`
- `Button` "退出登录" → `JensenOutlinedButton`
- 水平 padding 统一为 `JensenDimens.screenHorizontalPadding`

### ContentListScreen

- `Scaffold` + `TopAppBar` (@OptIn ExperimentalMaterial3Api) → `JensenScaffold(title="示例内容", showBack=true)`
- Loading → `JensenLoadingState`
- Empty → `JensenEmptyState`
- Error → `JensenErrorState(message, onRetry)`
- `Card` → `JensenCard`

### ContentDetailScreen

- `Scaffold` + `TopAppBar` (@OptIn ExperimentalMaterial3Api) → `JensenScaffold(title=..., showBack=true)`
- Loading → `JensenLoadingState`
- Error → `JensenErrorState(message, onRetry)`
- 内容 Container padding → `JensenDimens.contentPadding`

## 依赖变更

- core:designsystem 新增 `implementation(libs.androidx.compose.ui.tooling.preview)` — 组件 @Preview 需要，已在 version catalog 中
- 无其他新增或修改依赖

## 架构边界检查

| 规则 | 状态 |
|---|---|
| core:designsystem 不依赖 feature | ✓ |
| core:designsystem 不依赖 domain | ✓ |
| core:designsystem 不依赖 data | ✓ |
| core:designsystem 不依赖 app | ✓ |
| core:designsystem 不依赖 navigation | ✓ |
| 组件不持有 NavController | ✓ |
| 组件不读取 ViewModel | ✓ |
| 组件不包含业务文案 | ✓ |
| feature 不复制 Loading/Error/Empty | ✓ |
| ViewModel 不变 | ✓ |
| Route 不变 | ✓ |
| AppNavHost 不变 | ✓ |
| Hilt Module 不变 | ✓ |
| Repository / UseCase 不变 | ✓ |
| Room / DataStore / Network 不变 | ✓ |
| Theme.kt / Color.kt / Type.kt 不变 | ✓ |

## 后续扩展

1. **暗黑模式**：在 `JensenKotlinAppTheme` 注入 shapes，为组件的 dark variant 定制颜色
2. **图标系统**：引入 material-icons-core 或自定义图标，替换 Text("←") 为 ArrowBack icon
3. **Loading message**：`JensenLoadingState` 扩展 message 参数
4. **UI test / screenshot test**：基于设计规范建立 screenshot diff 机制
5. **设计规范文档**：将组件编目为 Figma 设计令牌 → 代码的映射

## 验证命令

```bash
./gradlew :core:designsystem:assembleDebug
./gradlew :feature:login:assembleDebug
./gradlew :feature:home:assembleDebug
./gradlew :feature:content:assembleDebug
./gradlew :feature:login:testDebugUnitTest
./gradlew :feature:home:testDebugUnitTest
./gradlew :feature:content:testDebugUnitTest
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

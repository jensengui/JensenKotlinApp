# Design System Architecture

本文档描述 JensenKotlinApp 的 Design System 架构。

## 模块职责

`core:designsystem` 是 App 范围内的 UI 基础设施层，提供主题、组件和设计令牌。

### 依赖边界

```
core:designsystem
├── compose-bom
├── material3
├── compose-ui
├── compose-ui-tooling-preview
└── core-ktx
```

core:designsystem 不依赖任何业务模块（feature / domain / data / app）。

### 目录结构

```
core/designsystem/
└── src/main/kotlin/.../designsystem/
    ├── Color.kt           ← Material3 色板
    ├── Type.kt            ← Typography 定义
    ├── Theme.kt           ← JensenKotlinAppTheme（dynamic color + light/dark）
    ├── component/         ← 可复用 Compose 组件
    └── tokens/            ← 设计令牌（间距、形状）
```

## 设计令牌 (tokens/)

### JensenDimens

统一间距、高度、内容宽度常量。所有组件和页面使用这些值而非硬编码 dp。

| 令牌 | 值 | 用途 |
|---|---|---|
| screenHorizontalPadding | 16.dp | 页面水平内边距 |
| contentPadding | 16.dp | 组件内容内边距 |
| itemSpacingSmall | 4.dp | 紧凑元素间距 |
| itemSpacingMedium | 8.dp | 常规元素间距 |
| itemSpacingLarge | 16.dp | 宽松元素间距 |
| sectionSpacing | 24.dp | 段落间距 |
| sectionSpacingXl | 32.dp | 大段落间距 |
| buttonHeight | 48.dp | 按钮统一高度 |
| cardElevation | 2.dp | 卡片投影 |

### JensenShapes

统一圆角定义。

| 令牌 | 值 | 用途 |
|---|---|---|
| buttonCornerRadius | 12.dp | 按钮圆角 |
| cardCornerRadius | 12.dp | 卡片圆角 |
| buttonShape | RoundedCornerShape(12.dp) | 按钮 Shape |
| cardShape | RoundedCornerShape(12.dp) | 卡片 Shape |

## 组件 (component/)

### 页面结构

| 组件 | 作用 | 状态 |
|---|---|---|
| JensenScaffold | 统一页面容器 | TopAppBar + content |
| JensenTopAppBar | 顶部栏（title/back/actions） | 由 JensenScaffold 内部使用 |

### 页面状态

| 组件 | 作用 | 可配置参数 |
|---|---|---|
| JensenLoadingState | 居中加载指示器 | — |
| JensenErrorState | 错误信息 + 重试 | message, onRetry |
| JensenEmptyState | 空数据提示 | title |

### 基础 UI 元素

| 组件 | 作用 | 可配置参数 |
|---|---|---|
| JensenPrimaryButton | 主按钮 | text, onClick, isLoading, enabled, modifier |
| JensenOutlinedButton | 次要按钮 | text, onClick, enabled, modifier |
| JensenCard | 通用卡片 | onClick, content |
| JensenTextField | 通用输入框 | label, isError, errorMessage, isPassword, keyboardType |

## 组件使用模式

### feature 页面使用 JensenScaffold

```kotlin
JensenScaffold(
    title = "页面标题",
    showBack = true,
    onBackClick = onBack,
) { paddingValues ->
    when (val state = uiState) {
        is Loading -> JensenLoadingState(modifier = Modifier.padding(paddingValues))
        is Error -> JensenErrorState(state.message, onRetry = { ... }, modifier = Modifier.padding(paddingValues))
        is Success -> { /* content */ }
    }
}
```

### feature 页面使用 JensenPrimaryButton

```kotlin
JensenPrimaryButton(
    text = "登录",
    onClick = { onAction(LoginClicked) },
    isLoading = uiState.isLoading,
    modifier = Modifier.fillMaxWidth(),
)
```

### feature 页面使用 JensenTextField

```kotlin
JensenTextField(
    value = uiState.phoneNumber,
    onValueChange = { onAction(PhoneNumberChanged(it)) },
    label = "手机号",
    isError = uiState.phoneNumberError != null,
    errorMessage = uiState.phoneNumberError,
    keyboardType = KeyboardType.Phone,
)
```

## 组件设计原则

1. **回调而非引用**：组件通过 `onClick`/`onBackClick` 回调暴露事件，不持有 NavController
2. **参数化而非状态化**：组件不持有内部状态（密码可见性等暂不引入），状态由 ViewModel 管理
3. **modifier 由调用方控制**：组件内部不强制 fillMaxWidth / fillMaxSize，由调用方按需传递
4. **不包含业务文案**：title、label、message 等文本由调用方传入
5. **不直接读取 ViewModel**：组件只接收原子参数

## 主题

`JensenKotlinAppTheme` 是 App 唯一的主题入口：

```kotlin
@Composable
fun JensenKotlinAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
)
```

- 支持 light/dark 主题
- 支持 Android 12+ dynamic color
- 未注入自定义 shapes（值与 Material3 默认一致）

## 后续扩展

1. **暗黑模式增强**：为组件定制 dark variant 颜色映射
2. **图标系统**：引入 material-icons-core，替换 Text("←") 返回按钮
3. **JensenLoadingState**：扩展可选的 message 参数
4. **UI test / screenshot test**：基于设计规范建立回归测试
5. **Figma / 设计规范**：将令牌和组件编目为设计工具 → 代码的映射
6. **Shape 注入 Theme**：当 shapes 值偏离 Material3 默认时，注入 `JensenKotlinAppTheme`

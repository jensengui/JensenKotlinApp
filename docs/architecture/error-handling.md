# Error Handling Architecture

本文档描述 JensenKotlinApp 的统一错误处理架构。

## 1. 错误分层

```
┌──────────────────────────────────────────────┐
│                 UI Layer                      │
│  String errorMessage (user-facing)           │
│  不感知 AppError / NetworkError               │
└──────────────────┬───────────────────────────┘
                   │ ErrorMessageMapper.toUserMessage()
┌──────────────────┴───────────────────────────┐
│            core:common                        │
│  AppError (sealed class, 10 subtypes)        │
│  ErrorMessageMapper                           │
└──────────────────┬───────────────────────────┘
                   │
    ┌──────────────┴──────────────┐
    ▼                             ▼
┌─────────────┐           ┌──────────────┐
│ data layer  │           │ domain layer │
│ NetworkError│           │ UseCase      │
│ → AppError  │           │ Validation   │
│   mapping   │           │ errors       │
└─────────────┘           └──────────────┘
```

## 2. AppError 类型

### 2.1 完整类型列表

| 类型 | message | 额外字段 | 来源 |
|------|---------|---------|------|
| `Network` | String? | cause: Throwable? | 网络层 |
| `Server` | String? | code: Int | 网络层 |
| `Unauthorized` | String? | — | 网络层 HTTP 401 |
| `Forbidden` | String? | — | 网络层 HTTP 403 |
| `NotFound` | String? | — | 网络层 HTTP 404 |
| `Validation` | String? | field: String? | domain use case |
| `Business` | String? | code: String? | data/domain |
| `Serialization` | String? | — | 网络层 |
| `SessionExpired` | String? | — | data:session |
| `Unknown` | String? | cause: Throwable? | 兜底 |

### 2.2 AppError 设计原则

1. **不依赖 Android**：纯 Kotlin 类型，不依赖 Context/Resources
2. **不依赖 Retrofit**：不暴露 HttpException 类型
3. **不依赖 Room**：不暴露 SQL 异常
4. **message 可为空**：`String?`，由 ErrorMessageMapper 提供默认文案
5. **不保存敏感信息**：不包含 token、密码、手机号、Authorization

### 2.3 Unauthorized vs SessionExpired

| | Unauthorized | SessionExpired |
|---|---|---|
| 含义 | 请求未授权 | 本地会话已过期 |
| 来源 | 网络层 HTTP 401 | SessionRepositoryImpl token 过期判断 |
| 触发 | Retrofit HttpException(401) | token.expiresAt <= clock() |
| 行为 | 仅标记错误，不清 session | 仅标记状态，不清 session（后续阶段处理） |

当前阶段 HTTP 401 不自动清 session。Session 清退由 SessionRepository 显式管理。

## 3. ErrorMessageMapper

### 3.1 职责

- 将 AppError 映射为用户可读的中文错误文案
- 自定义 message 优先于默认文案
- 不暴露底层异常详情给 UI

### 3.2 位置

位于 `core:common`，与 AppError 同模块。

**当前为 sample 实现**，中文文案硬编码。后续国际化应迁移到：
- Android string resources (`R.string.error_network`)
- 或 UI 层 `ErrorMessageMapper(context: Context)`

### 3.3 默认文案映射

| AppError | 默认文案 |
|---|---|
| Network | 网络连接异常，请稍后重试 |
| Server | 服务器异常，请稍后重试 |
| Unauthorized | 登录状态已失效，请重新登录 |
| Forbidden | 暂无权限访问该内容 |
| NotFound | 未找到相关内容 |
| Validation | 输入内容不符合要求 |
| Business | 操作暂时无法完成 |
| Serialization | 数据解析失败，请稍后重试 |
| SessionExpired | 登录已过期，请重新登录 |
| Unknown | 发生未知错误，请稍后重试 |

### 3.4 使用示例

```kotlin
// ViewModel 中
is AppResult.Error -> {
    val userMessage = ErrorMessageMapper.toUserMessage(result.error)
    _uiState.value = _uiState.value.copy(errorMessage = userMessage)
}
```

## 4. NetworkError → AppError 映射

位于 `data:content/mapper/NetworkErrorMapper.kt`：

| NetworkError | AppError |
|---|---|
| `NetworkUnavailable` | `AppError.Network` |
| `Timeout` | `AppError.Network` |
| `Unauthorized` (401) | `AppError.Unauthorized` |
| `Forbidden` (403) | `AppError.Forbidden` |
| `NotFound` (404) | `AppError.NotFound` |
| `ServerError(code)` (500-599) | `AppError.Server(code)` |
| `SerializationError` | `AppError.Serialization` |
| `Unknown` | `AppError.Unknown` |

## 5. Session 过期处理

### 5.1 SessionStatus

```kotlin
enum class SessionStatus { LoggedOut, LoggedIn, Expired }
```

### 5.2 推导逻辑（SessionRepositoryImpl）

```
token == null         → LoggedOut
token expired         → Expired
token exists && valid → LoggedIn
```

### 5.3 AppStartState 映射（AppNavViewModel）

| SessionStatus | AppStartState |
|---|---|
| LoggedIn | LoggedIn |
| LoggedOut | LoggedOut |
| Expired | SessionExpired |

### 5.4 当前行为

`SessionExpired` → `startDestination = Login`（与 `LoggedOut` 行为一致）

本阶段不展示 Snackbar/Toast。后续可通过以下方式增加用户提示：
1. AppNavViewModel 发射一次性 SessionExpired effect
2. AppNavHost 收集 effect 并展示 Snackbar
3. 全局 SnackbarHost 在 Material3 Scaffold 中注册

## 6. Feature 层错误处理规范

1. ViewModel 中使用 `ErrorMessageMapper.toUserMessage(error)` 转换所有 `AppResult.Error`
2. UiState 中只保存展示文案 `String`
3. UI 不感知 AppError 密封子类
4. UI 不直接拼接错误文案
5. 不使用 `result.error.message` 直接透传到 UI

## 7. 后续升级路径

| 阶段 | 内容 |
|------|------|
| Stage 17 | Refresh Token + 401 自动重试 |
| Stage 18 | 全局 SnackbarHost + SessionExpired 提示 |
| 后续 | ErrorMessageMapper 国际化（Android string resources） |
| 后续 | 全局事件总线 / one-shot effect 标准化 |

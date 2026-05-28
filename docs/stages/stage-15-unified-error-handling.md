# Stage 15 — Unified Error Handling / Session Expired

## 目标

统一全项目错误模型、错误文案映射和 Session Expired 处理逻辑，为后续真实接口、401、refresh token、自动登出打基础。

## 为什么 Stage 15 做统一错误处理

前 14 个阶段建立了完整的 Clean Architecture、网络层、本地存储、DI，但错误处理存在以下问题：

- **AppError 类型不完整**：缺少 Unauthorized、Forbidden、NotFound、Serialization、SessionExpired 等语义化错误类型
- **NetworkError → AppError 映射粗糙**：Unauthorized 映射为 Network，Forbidden/NotFound 映射为 Server，SerializationError 映射为 Unknown
- **Feature 层直接透传底层 message**：ContentListViewModel、ContentDetailViewModel 直接使用 `result.error.message`
- **无统一的用户可见错误文案**：错误文案分散在各层，无统一默认值
- **无法区分"从未登录"和"token 过期"**：SessionState 只有 isLoggedIn 布尔值

## 为什么不做

- 不做 refresh token
- 不做 401 自动重试
- 不做 Snackbar/Toast 提示 SessionExpired
- 不新增页面
- 不修改 Content 业务核心逻辑
- 不修改 Login 业务核心逻辑
- 不修改 Room schema
- 不修改 Mock API JSON
- 不修改 mock server
- 不引入新三方库
- 不升级 AGP/Gradle/Kotlin/Compose BOM/SDK

## 设计决策

### ErrorMessageMapper 放在 core:common

`ErrorMessageMapper` 放在 `core:common`：
- 提供 domain-neutral 的中文错误文案映射
- 当前是 sample 阶段的统一方案
- 后续如需国际化，应迁移到 Android string resources 或 UI 层 mapper

**文档已明确标注为 sample implementation。**

### Unauthorized vs SessionExpired

| 类型 | 含义 | 来源 |
|------|------|------|
| `AppError.Unauthorized` | 请求未授权 | HTTP 401（网络层） |
| `AppError.SessionExpired` | 本地会话已过期 | token 过期判断或后续 401 策略 |

**Stage 15 不会因为一次 401 自动清 session。**

### SessionStatus 方案

采用方案 B — 扩展 SessionState 增加 `SessionStatus` 枚举：

```kotlin
enum class SessionStatus { LoggedOut, LoggedIn, Expired }
```

- token == null → LoggedOut
- token exists && expired → Expired
- token exists && valid → LoggedIn

### SessionExpired AppStartState

`AppStartState.SessionExpired` 本阶段与 `LoggedOut` 行为一致（进入 Login），但作为独立状态值预留，为后续差异化 UI（Snackbar/Toast）做准备。

## 文件变更

### 新增（3 个文件）

| 文件 | 说明 |
|------|------|
| `core/common/.../ErrorMessageMapper.kt` | 错误文案映射器 |
| `core/common/src/test/.../ErrorMessageMapperTest.kt` | 11 tests |
| `docs/stages/stage-15-unified-error-handling.md` | 本文档 |

### 修改（22 个文件）

| 文件 | 变更说明 |
|------|---------|
| `core/common/.../AppResult.kt` | AppError 改造：message→String?、新增 5 种子类型 |
| `core/common/build.gradle.kts` | 新增 test 依赖 |
| `domain/session/.../SessionState.kt` | 新增 SessionStatus 枚举 + status 字段 |
| `data/session/.../SessionRepositoryImpl.kt` | 推导 SessionStatus |
| `data/session/src/test/.../SessionRepositoryImplTest.kt` | 7 tests 增加 status 断言 |
| `app/.../AppStartState.kt` | 新增 SessionExpired |
| `app/.../AppNavViewModel.kt` | 映射 SessionStatus |
| `app/.../AppNavHost.kt` | 处理 SessionExpired → Login |
| `app/src/test/.../AppNavViewModelTest.kt` | 新增 SessionExpired 测试 |
| `data/content/.../NetworkErrorMapper.kt` | 5 条映射更新 |
| `data/content/src/test/.../ContentDataLayerTest.kt` | 测试适配 (7 tests) |
| `data/content/src/test/.../RetrofitContentRemoteDataSourceTest.kt` | 404→AppError.NotFound |
| `domain/session/src/test/.../FakeSessionRepository.kt` | 新增 status 字段 |
| `feature/login/.../LoginViewModel.kt` | 使用 ErrorMessageMapper |
| `feature/login/src/test/.../LoginViewModelTest.kt` | FakeSessionRepository 适配 |
| `feature/content/.../ContentListViewModel.kt` | 使用 ErrorMessageMapper |
| `feature/content/.../ContentDetailViewModel.kt` | 使用 ErrorMessageMapper |
| `docs/stages/00-stage-index.md` | 新增 Stage 15 |
| `docs/architecture/error-handling.md` | 新增架构文档 |

## AppError 统一结构

```kotlin
sealed class AppError {
    abstract val message: String?   // nullable，由 ErrorMessageMapper 提供默认值

    data class Network(...)         // 网络连接异常
    data class Server(...)          // 服务器异常
    data class Unauthorized(...)    // 请求未授权 (HTTP 401)
    data class Forbidden(...)       // 禁止访问 (HTTP 403)
    data class NotFound(...)        // 资源不存在 (HTTP 404)
    data class Validation(...)      // 输入校验失败
    data class Business(...)        // 业务规则冲突
    data class Serialization(...)   // 序列化/反序列化失败
    data class SessionExpired(...)  // 本地会话已过期
    data class Unknown(...)         // 未知错误
}
```

## NetworkError → AppError 映射

| NetworkError | AppError |
|---|---|
| `NetworkUnavailable` | `Network` |
| `Timeout` | `Network` |
| `Unauthorized` (401) | `Unauthorized` |
| `Forbidden` (403) | `Forbidden` |
| `NotFound` (404) | `NotFound` |
| `ServerError(code)` | `Server(code)` |
| `SerializationError` | `Serialization` |
| `Unknown` | `Unknown` |

## ErrorMessageMapper 默认文案

| AppError | 默认中文文案 |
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

自定义 `AppError.message` 优先级高于默认文案。

## UI 为什么只拿 String message

1. UI 不应感知 AppError 的密封子类（feature 不依赖 core:network）
2. 用户可读的错误文案来自 ErrorMessageMapper 统一管理
3. 未来国际化只需替换 ErrorMessageMapper 实现或迁移到 Android resource
4. String message 保证 token、密码等敏感信息不会泄漏到 UI

## SessionExpired 与 token expired 的关系

| 场景 | token 状态 | SessionStatus | AppStartState |
|------|-----------|---------------|---------------|
| 从未登录 | null | LoggedOut | LoggedOut |
| 已登录，token 有效 | 存在且未过期 | LoggedIn | LoggedIn |
| token 已过期 | 存在但过期 | Expired | SessionExpired |

当前 SessionExpired → startDestination = Login（与 LoggedOut 行为一致）。

## 后续升级路径

1. **SnackbarHost / 全局事件总线**：在 AppNavHost 中根据 AppStartState.SessionExpired 展示"登录已过期"提示
2. **Refresh Token**：实现 token 自动刷新，减少 SessionExpired 发生
3. **401 自动重试**：在 OkHttp Authenticator 中实现 401 → refresh → 重试
4. **国际化**：将 ErrorMessageMapper 默认文案迁移到 Android string resources
5. **全局 Snackbar**：通过 one-shot effect 从 AppNavViewModel 发射 SessionExpired 事件

## 架构边界检查

| 规则 | 状态 |
|------|------|
| core:common 不依赖 Android | ✓ |
| ErrorMessageMapper 不依赖 Android resource | ✓ |
| feature 不依赖 core:network | ✓ |
| feature 不依赖 data | ✓ |
| UI 不感知 NetworkError | ✓ |
| UI 不感知 DTO/Entity | ✓ |
| token 不进入错误文案 | ✓ |
| token 不进入日志 | ✓ |
| SessionExpired 不携带 token | ✓ |
| 不接真实接口 | ✓ |
| 不做 refresh token | ✓ |
| 不修改 Room schema | ✓ |
| 不修改 Mock API | ✓ |
| 不新增三方依赖 | ✓ |

## 验证命令

```bash
./gradlew :core:common:test
./gradlew :data:content:test
./gradlew :data:auth:test
./gradlew :data:session:testDebugUnitTest
./gradlew :app:testDebugUnitTest
./gradlew :feature:login:testDebugUnitTest
./gradlew :feature:content:testDebugUnitTest
./gradlew :domain:auth:test
./gradlew :domain:session:test
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

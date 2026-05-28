# Stage 16 — Token Refresh / Authenticator Preparation

## 目标

为 refresh token 和后续 OkHttp Authenticator 做准备，补齐 `AuthRepository.refreshToken()` 接口、`RefreshTokenUseCase`、`FakeAuthRepository` refresh 实现及文档。

## 为什么 Stage 16 只做 refresh token 准备

前 15 个阶段建立了完整的 Clean Architecture、网络层、token 存储和安全抽象，但缺少 token 刷新语义。本阶段为后续 OkHttp Authenticator、401 自动重试、token 自动刷新提供最小原子能力。

本阶段不接入运行时自动刷新，因为：
- OkHttp Authenticator 是同步接口，DataStore token 读取是异步 Flow
- 直接 runBlocking 桥接会阻塞网络线程
- 需要 TokenProvider 内存缓存 + 同步 snapshot 解决阻抗不匹配
- 这些属于后续 Authenticator 阶段的职责

## 为什么不做

- 不接真实登录/刷新接口
- 不接入 OkHttp Authenticator
- 不做 401 自动重试
- 不把 AuthorizationHeaderInterceptor 接入 OkHttpClientFactory
- 不使用 runBlocking 从 DataStore 同步读取 token
- 不新增 UpdateTokenUseCase（复用 MarkLoggedInUseCase）
- 不新增跨 domain 组合 UseCase
- 不修改 UI / Content / Room schema / Mock API
- 不引入新三方库
- 不升级 SDK 版本

## 设计决策

### 复用 MarkLoggedInUseCase 而非新增 UpdateTokenUseCase

`MarkLoggedInUseCase(token)` 语义已是"保存当前有效 token"，refresh 成功后保存新 token 逻辑一致。不新增仅委托的间接层。

### 不新增跨 domain 组合 UseCase

`RefreshTokenUseCase`(domain:auth) + `MarkLoggedInUseCase`(domain:session) 的组合属于 Authenticator 或 ViewModel 编排职责，不创建跨 domain 依赖的组合 UseCase。

### Refresh 失败语义

| 场景 | 错误类型 | 理由 |
|------|---------|------|
| refreshToken blank | `AppError.Validation` | 输入校验失败，UseCase 层拦截 |
| refreshToken 无效 | `AppError.Unauthorized` | 凭证不可用，与 HTTP 401 语义一致 |

`SessionExpired` 由 session 层根据 token 过期时间推导，不通过 refresh 失败触发。

### FakeAuthRepository refresh 限制

- 只接受 `"sample-refresh-token"`（与 login 返回的一致）
- 只模拟一次 refresh 成功，不模拟连续 refresh、token rotation、refresh token 复用策略
- 这些留到后续真实 Auth API / Authenticator 阶段处理

## 文件变更

### 新增（3 个文件）

| 文件 | 说明 |
|------|------|
| `domain/auth/.../RefreshTokenUseCase.kt` | refreshToken 用例 |
| `domain/auth/src/test/.../RefreshTokenUseCaseTest.kt` | 4 tests |
| `docs/stages/stage-16-token-refresh-preparation.md` | 本文档 |

### 修改（6 个文件）

| 文件 | 变更说明 |
|------|---------|
| `domain/auth/.../AuthRepository.kt` | 新增 `refreshToken()` 方法 |
| `data/auth/.../FakeAuthRepository.kt` | 实现 `refreshToken()`，新增 REFRESH_DELAY_MS、VALID_REFRESH_TOKEN |
| `data/auth/src/test/.../FakeAuthRepositoryTest.kt` | 新增 5 个 refresh tests |
| `app/.../di/AuthModule.kt` | 新增 `provideRefreshTokenUseCase()` |
| `docs/stages/00-stage-index.md` | 新增 Stage 16 |
| `docs/architecture/security.md` | 补充 RefreshToken 链路说明 |

### 删除文件

（无）

## RefreshTokenUseCase 设计

```kotlin
class RefreshTokenUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(refreshToken: String): AppResult<AuthToken> {
        if (refreshToken.isBlank()) {
            return AppResult.Error(
                AppError.Validation(field = "refreshToken", message = "刷新凭证不能为空"),
            )
        }
        return repository.refreshToken(refreshToken)
    }
}
```

`AppError.Validation.field = "refreshToken"` 是领域层内部语义标记，不直接展示给 UI。UI 通过 `ErrorMessageMapper.toUserMessage(error)` 获取用户文案。

## FakeAuthRepository refresh 行为

| 输入 | 结果 | 延迟 |
|------|------|------|
| `"sample-refresh-token"` | Success: access=`"sample-access-token-refreshed"`, refresh=`"sample-refresh-token-refreshed"`, expiresAt=clock+1h | 800ms |
| 其他任意值 | Error: `AppError.Unauthorized` | 800ms |

## Token 刷新后续接入路径

```
后续 Authenticator 阶段：
1. 创建 TokenProvider：内存缓存最新 token，提供同步 snapshot
2. TokenProvider 在 markLoggedIn / refresh 成功时更新缓存
3. OkHttp Authenticator 从 TokenProvider 同步读取 token
4. 401 触发 → Authenticator 调用 RefreshTokenUseCase
5. Refresh 成功 → 更新 TokenProvider + 重试原始请求
6. Refresh 失败 → 清 session → 跳转登录页
```

## 架构边界检查

| 规则 | 状态 |
|------|------|
| feature 不依赖 data | ✓ |
| feature 不依赖 core:security | ✓ |
| domain:auth 和 domain:session 独立 | ✓ |
| data:auth 和 data:session 独立 | ✓ |
| domain 不依赖 DataStore/Retrofit | ✓ |
| 不接入 OkHttp Authenticator | ✓ |
| 不使用 runBlocking | ✓ |
| 不接真实接口 | ✓ |
| 不修改 UI/Content/Room/Mock API | ✓ |
| 不新增三方库 | ✓ |

## 验证命令

```bash
./gradlew :domain:auth:test
./gradlew :data:auth:test
./gradlew :app:testDebugUnitTest
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

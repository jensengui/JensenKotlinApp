# Architecture Boundary Rules

本文档定义 JensenKotlinApp 的架构边界规则，由 `scripts/check-architecture-boundaries.sh` 自动检查。

## 规则总览

| # | 规则 | 检查对象 |
|---|------|----------|
| 1 | feature 不得依赖 data / app | `feature/*/src/main/` |
| 2 | domain 不得依赖 Android / Retrofit / Room / Hilt / DataStore | `domain/*/src/main/` |
| 3 | data 不得依赖 feature / app | `data/*/src/main/` |
| 4 | core 不得依赖 app / feature / domain / data | `core/*/src/main/` |
| 5 | ViewModel 不得导入实现细节 | `feature/*/src/main/` |
| 6 | Screen / Route 不得导入实现细节 | `feature/*/src/main/` |
| 7 | Contract / Screen / Route / NavHost 不得包含 token 类型 | feature + app |
| 8 | android.util.Log 仅限 core:logging | 全量 src/main |
| 9 | 源代码中不得硬编码密钥/凭证 | *.kt + *.kts（排除 docs/） |

---

## 规则 1：feature → data / app

**限制**：feature 模块不得 `import com.example.jensenkotlinapp.data.*` 或 `import com.example.jensenkotlinapp.app.*`。

**原因**：feature 位于上层，只能依赖 domain 和 core。data 是实现细节，app 是装配层。

```text
# 允许
import com.example.jensenkotlinapp.domain.auth.LoginUseCase
import com.example.jensenkotlinapp.core.common.AppResult

# 禁止
import com.example.jensenkotlinapp.data.auth.FakeAuthRepository
import com.example.jensenkotlinapp.app.di.AuthModule
```

---

## 规则 2：domain → Android / Retrofit / Room / Hilt / DataStore

**限制**：domain 模块不得导入 Android 框架、Retrofit、OkHttp、Room、Hilt、DataStore 或 `javax.inject`。

**原因**：domain 是纯 Kotlin 层，不依赖任何框架实现细节。

```text
# 允许
import kotlinx.coroutines.flow.Flow

# 禁止
import android.content.Context
import retrofit2.http.GET
import androidx.room.Dao
import dagger.hilt.android.AndroidEntryPoint
import androidx.datastore.preferences.core.Preferences
```

---

## 规则 3：data → feature / app

**限制**：data 模块不得 `import com.example.jensenkotlinapp.feature.*` 或 `import com.example.jensenkotlinapp.app.*`。

**原因**：data 实现 domain 接口，不能反向依赖上层模块。

---

## 规则 4：core → app / feature / domain / data

**限制**：所有 core 模块（common, model, designsystem, navigation, network, database, datastore, security, logging）不得导入 app、feature、domain 或 data 模块。

**原因**：core 是最底层基础设施，不感知任何业务模块。

---

## 规则 5：ViewModel → 实现细节

**限制**：feature 模块中的 ViewModel 不得导入以下类型：

- `RepositoryImpl`（如 `FakeAuthRepository`）
- `NetworkResult`
- 以 `Dto` 结尾的类
- 以 `Entity` 结尾的类
- `ContentDao`
- `JensenDatabase`
- `retrofit2.*`
- `androidx.room.*`

**原因**：ViewModel 只应通过 UseCase / Repository 接口访问数据，不应感知 Retrofit、Room、DTO、Entity 等实现细节。

---

## 规则 6：Screen / Route → 实现细节

**限制**：feature 模块中的 Screen、Route 不得导入以下类型：

- 以 `Dto` 结尾的类
- 以 `Entity` 结尾的类
- `NetworkResult`
- `RepositoryImpl`
- `ContentDao`、`JensenDatabase`
- `ContentRemoteDataSource`、`ContentLocalDataSource`、`FakeContentDataSource`、`RoomContentLocalDataSource`、`RetrofitContentRemoteDataSource`
- `FakeAuthRepository`、`AuthRepository`
- `retrofit2.*`
- `androidx.room.*`

**原因**：UI 层只应接收 UiState 并发送 UiAction，不应直接接触数据源或仓库实现。

---

## 规则 7：Contract / Screen / Route / NavHost → token 类型

**限制**：Contract、Screen、Route、NavHost 文件中不得出现以下 token 相关标识符：

- `accessToken`
- `refreshToken`
- `AuthToken`
- `Authorization`
- `Bearer`
- `TokenStorage`
- `SecureTokenStorage`
- `DataStoreTokenStorage`

**原因**：token 是敏感数据，只能由 ViewModel 和 data 层处理，不应出现在 UI 合约、Screen 或导航代码中。

---

## 规则 8：android.util.Log 仅限 core:logging

**限制**：`android.util.Log` 只能在 `core/logging/src/main/.../AndroidAppLogger.kt` 中使用。

**原因**：所有日志必须通过 `AppLog` 门面，禁止直接使用 `android.util.Log`。

```kotlin
# 允许
AppLog.d("Tag", "message")

# 禁止
Log.d("Tag", "message")
```

---

## 规则 9：源代码中不得硬编码密钥/凭证

**限制**：`*.kt` 和 `*.kts` 文件中不得出现硬编码的密钥、API key、secret 等。扫描模式：

- `api_key` / `api_secret` / `client_secret` / `private_key` / `secret_key` 后跟 `: "..."` 或 `= "..."`（8+ 字符）

**排除范围**：`docs/`、`README.md`、`build/`、`.gradle/`、`.idea/`

**原因**：防止密钥泄露到版本控制。

---

## 本地运行

```bash
./scripts/check-architecture-boundaries.sh
```

CI 会在每次 push/PR 时自动执行此检查。

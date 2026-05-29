# Stage 21: Architecture Boundary Check

## 目标

建立自动化架构边界检查脚本，在 CI 和本地对 9 条架构规则进行静态验证，防止架构腐化。

## 背景

项目已演进到 19 个模块、4 个分层（app / feature / domain / data / core）。随着模块数量增长，仅靠人工 Code Review 无法保证架构规则不被违反。需要自动化检查在每次 push/PR 时验证架构边界。

## 设计原则

- **零依赖**：纯 bash + grep，不引入 detekt 或自定义 Gradle 插件
- **快速**：所有检查在 1 秒内完成
- **精确**：基于 import 语句和标识符匹配，避免误报
- **CI 集成**：作为 CI 流水线的第二个检查步骤

## 9 条架构规则

### 层级依赖规则（Rule 1-4）

| 规则 | 检查对象 | 禁止依赖 |
|------|----------|----------|
| 1 | feature | data, app |
| 2 | domain | Android, Retrofit, Room, Hilt, DataStore |
| 3 | data | feature, app |
| 4 | core | app, feature, domain, data |

### 实现细节隔离规则（Rule 5-6）

| 规则 | 检查对象 | 禁止导入 |
|------|----------|----------|
| 5 | ViewModel | RepositoryImpl, DTO, Entity, NetworkResult, DAO, Database, Retrofit, Room |
| 6 | Screen, Route | DTO, Entity, NetworkResult, RepositoryImpl, DataSource, Retrofit, Room |

### 安全与编码规范规则（Rule 7-9）

| 规则 | 检查内容 |
|------|----------|
| 7 | Contract / Screen / Route / NavHost 不得包含 token 类型（accessToken, refreshToken, AuthToken 等） |
| 8 | `android.util.Log` 仅限 `core:logging/AndroidAppLogger.kt` |
| 9 | 源代码（*.kt, *.kts）中不得硬编码密钥/凭证 |

## 产出

### 新增文件

| 文件 | 说明 |
|------|------|
| `scripts/check-architecture-boundaries.sh` | 架构边界检查脚本 |
| `docs/architecture/boundary-rules.md` | 架构规则文档 |
| `docs/stages/stage-21-architecture-boundary-check.md` | 本阶段文档 |

### 修改文件

| 文件 | 变更 |
|------|------|
| `.github/workflows/android-ci.yml` | 在 check-forbidden-files 后增加 architecture-boundary 步骤 |
| `README.md` | CI 流程图和本地命令新增架构检查 |
| `docs/stages/00-stage-index.md` | 增加 Stage 21 条目 |
| `docs/architecture/ci.md` | CI 流程图更新 |

## CI 流程（更新后）

```
check-forbidden-files.sh        # 禁止文件检查
  ↓
check-architecture-boundaries.sh # 架构边界检查 ← 新增
  ↓
quality-check.sh                # ktlint 代码风格检查
  ↓
ci-check.sh                     # assembleDebug + test + lintDebug
  ↓
release-check.sh                # assembleRelease (R8 + shrinkResources)
```

## 验证

```bash
# 本地运行架构边界检查
./scripts/check-architecture-boundaries.sh

# 完整验证流水线
./scripts/check-forbidden-files.sh
./scripts/check-architecture-boundaries.sh
./scripts/quality-check.sh
./scripts/ci-check.sh
./scripts/release-check.sh
```

## 架构合规

- 不引入新依赖
- 不修改业务代码
- 不升级版本
- 纯 bash 脚本，零外部依赖

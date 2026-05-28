# Stage 17 — CI / GitHub Actions

## 目标

新增 GitHub Actions CI 工作流，将手动执行的 `assembleDebug`、`test`、`lintDebug` 固化为自动化质量门禁，并增加 Git 提交物检查。

## 为什么 Stage 17 做 CI

前 16 个阶段建立了完整的多模块 Android 架构、网络层、本地存储、DI、错误处理、token 管理。验证命令（assembleDebug / test / lintDebug）一直通过手动执行，需要固化为 CI 管道以确保每次 push/PR 都通过质量门禁。

## 文件变更

### 新增（4 个文件）

| 文件 | 说明 |
|------|------|
| `.github/workflows/android-ci.yml` | GitHub Actions workflow |
| `scripts/ci-check.sh` | 本地 CI 脚本（assembleDebug + test + lintDebug） |
| `scripts/check-forbidden-files.sh` | 已跟踪文件合规检查 |
| `docs/stages/stage-17-ci-github-actions.md` | 本文档 |

### 修改（1 个文件）

| 文件 | 说明 |
|------|------|
| `docs/stages/00-stage-index.md` | 新增 Stage 17 |

### 删除文件

（无）

## Workflow 设计

### 触发条件

- push to `main`
- PR targeting `main`

### Job 结构（单 Job 串行）

| 步骤 | 说明 |
|------|------|
| `actions/checkout@v4` | 检出代码 |
| `actions/setup-java@v4` | JDK 17 Temurin |
| `gradle/actions/setup-gradle@v4` | Gradle 环境 + 缓存 |
| `check-forbidden-files.sh` | 检查是否提交了禁止文件 |
| `ci-check.sh` | assembleDebug + test + lintDebug |

### 设计决策

| 决策 | 选择 | 理由 |
|------|------|------|
| 单 Job vs 多 Job | 单 Job | 项目规模适中，缓存和日志更简单 |
| JDK 版本 | Temurin 17 | AGP 9.x / Gradle 9.x 最低要求 |
| 是否上传 artifact | 不上传 | 现阶段为门禁，非发布管道 |
| Gradle actions | setup-gradle@v4 | 官方推荐，自动缓存 |

## 脚本说明

### ci-check.sh

```bash
./gradlew assembleDebug --no-daemon --stacktrace
./gradlew test --no-daemon --stacktrace
./gradlew lintDebug --no-daemon --stacktrace
```

本地和 CI 共用同一脚本，避免维护两套命令。

### check-forbidden-files.sh

检查已跟踪（`git ls-files`）的文件中是否包含不应提交的构建产物和本地配置文件：

| 禁止模式 | 说明 |
|------|------|
| `.idea/` | IDE 个人配置 |
| `.claude/` | Claude Code 本地数据 |
| `.kotlin/` | Kotlin daemon 数据 |
| `.gradle/` | Gradle 缓存 |
| `build/` / `*/build/` | 构建产物 |
| `local.properties` | 本地 SDK 路径 |
| `*.class` / `*.dex` | 编译产物 |
| `*.jar` | JAR 包 |

排除：`gradle/wrapper/gradle-wrapper.jar`（Gradle Wrapper 必要组件）。

## 后续扩展

1. **Detekt / ktlint**：静态分析和代码风格检查
2. **多 Job 并行**：项目变大后拆分 build / test / lint
3. **Release build**：添加 `assembleRelease` 和签名验证
4. **Artifact 上传**：发布阶段上传 APK / AAB
5. **Matrix 构建**：多 JDK / AGP 版本兼容性测试

## 验证命令

```bash
chmod +x scripts/ci-check.sh
chmod +x scripts/check-forbidden-files.sh
./scripts/check-forbidden-files.sh
./scripts/ci-check.sh
```

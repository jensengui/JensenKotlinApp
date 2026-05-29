# CI Architecture

本文档描述 JensenKotlinApp 的 CI 架构。

## 1. 概览

CI 通过 GitHub Actions 实现，在每次 push/PR 到 `main` 分支时自动执行。

```
push / PR → main
  ├── checkout
  ├── JDK 17 Temurin
  ├── Gradle setup (cached)
  ├── check-forbidden-files.sh
  ├── check-architecture-boundaries.sh
  │    └── 9 architecture rules
  ├── quality-check.sh
  │    └── ktlintCheck
  ├── ci-check.sh
  │    ├── assembleDebug
  │    ├── test (276 tests)
  │    └── lintDebug
  └── release-check.sh
       └── assembleRelease
```

## 2. 触发条件

| 事件 | 触发 |
|------|------|
| push to main | 是 |
| PR to main | 是 |
| 其他分支 push | 否（仅 PR 时检查） |

## 3. Runner 环境

| 配置 | 值 |
|------|------|
| 操作系统 | ubuntu-latest |
| JDK | Temurin 17 |
| Gradle | setup-gradle@v4（自动缓存） |
| 超时 | 30 分钟 |

### 为什么 Temurin 17

- AGP 9.x 要求 JDK 17+
- Gradle 9.x 要求 JDK 17+
- Temurin 是 Eclipse Adoptium 官方发行版，CI 兼容性最好

### 为什么 setup-gradle@v4

- GitHub 官方推荐，替代手动 actions/cache
- 自动缓存 Gradle 依赖和 wrapper
- 生成构建执行摘要
- 避免手动配置缓存路径导致缓存失效

## 4. Job 结构

单 Job 串行执行：

```
build (ubuntu-latest, 30min)
  ├── Checkout
  ├── Setup JDK 17
  ├── Setup Gradle
  ├── check-forbidden-files.sh            (~1s)
  ├── check-architecture-boundaries.sh    (~1s)
  ├── quality-check.sh                    (ktlintCheck)
  ├── assembleDebug                       (编译 + 依赖)
  ├── test                                (276 tests)
  ├── lintDebug                           (静态分析)
  └── assembleRelease                     (R8 + shrinkResources)
```

### 为什么单 Job

- 当前项目 276 个测试，执行时间短
- 多 Job 需要重复拉取依赖，增加整体耗时
- 单 Job 日志线性，失败定位简单
- 后续项目变大后可根据瓶颈拆分

## 5. 本地脚本

### ci-check.sh

本地可执行的 CI 检查脚本，与 workflow 共用同一套命令。本地运行：

```bash
./scripts/ci-check.sh
```

### release-check.sh

本地 Release 构建验证脚本，验证 R8 和资源压缩。本地运行：

```bash
./scripts/release-check.sh
```

### quality-check.sh

运行 ktlint 代码风格检查。本地运行：

```bash
./scripts/quality-check.sh
```

### check-architecture-boundaries.sh

检查 9 条架构边界规则（层间依赖、实现细节隔离、token 安全、android.util.Log 限制、敏感内容扫描）。本地运行：

```bash
./scripts/check-architecture-boundaries.sh
```

### check-forbidden-files.sh

检查 git 已跟踪文件中是否存在不应提交的构建产物或本地配置文件。本地运行：

```bash
./scripts/check-forbidden-files.sh
```

禁止跟踪的文件模式：
- `.idea/` — IDE 个人配置
- `.claude/` — Claude Code 本地数据
- `.kotlin/` — Kotlin daemon 数据
- `.gradle/` — Gradle 缓存
- `build/` / `*/build/` — 构建产物
- `local.properties` — 本地 SDK 路径
- `*.class` — Java 编译产物
- `*.dex` — Android dex 产物
- `*.jar` — JAR 包

排除项：`gradle/wrapper/gradle-wrapper.jar`

## 6. 不上传 Artifact

当前 CI 为质量门禁，不做以下操作：
- 不上传 APK/AAB
- 不上传 lint report
- 不上传 test report

失败信息在 job 日志中可直接查看。后续发布阶段再接入 artifact 上传。

## 7. 权限

```yaml
permissions:
  contents: read
```

只读权限，最小权限原则。

## 8. 后续扩展

| 阶段 | 内容 |
|------|------|
| detekt | 语义级静态分析 |
| 多 Job 拆分 | build / test / lint 独立 Job 并行 |
| Matrix 构建 | 多 JDK 版本兼容性验证 |
| Artifact 上传 | 发布 APK/AAB 到 GitHub Releases |
| 覆盖率 | JaCoCo + Codecov 接入 |

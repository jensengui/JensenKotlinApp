# Stage 18 — Release Build / ProGuard / Build Hardening

## 目标

补齐 release build、ProGuard/R8、资源压缩和发布构建检查能力，让项目具备真实 Android 工程的发布构建基础。

## 为什么 Stage 18 做 Release Build Hardening

前 17 个阶段已完成完整的多模块架构、网络层、本地存储、DI、错误处理、token 管理和 CI。但 release buildType 一直保持 `isMinifyEnabled = false`，未验证 R8 兼容性和资源压缩。本阶段将其固化为自动化质量门禁。

## 文件变更

### 新增（3 个文件）

| 文件 | 说明 |
|------|------|
| `scripts/release-check.sh` | 本地 Release 构建脚本（assembleRelease） |
| `docs/stages/stage-18-release-build-hardening.md` | 本文档 |
| `docs/architecture/release-build.md` | Release 构建架构文档 |

### 修改（4 个文件）

| 文件 | 说明 |
|------|------|
| `app/build.gradle.kts` | release buildType 开启 minifyEnabled + shrinkResources |
| `app/proguard-rules.pro` | 替换默认注释模板为实际 R8 规则 |
| `.github/workflows/android-ci.yml` | 加入 release-check.sh |
| `docs/stages/00-stage-index.md` | 新增 Stage 18 |

### 删除文件

（无）

## Release BuildType 配置

```kotlin
release {
    isMinifyEnabled = true
    isShrinkResources = true
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )
}
```

不配置 `signingConfig`。

`assembleRelease` 仅用于验证 release 编译、R8 和资源压缩。当前产物不代表可分发安装包。正式发布阶段再接入 keystore.properties / CI secrets / signingConfig。

## ProGuard / R8 规则

### 原则

- 最小必要规则
- Hilt / Room / Compose 依赖库自带的 consumer rules（META-INF/proguard/）
- 仅对 Retrofit 反射调用和通用属性保留添加规则
- 如果新增 DTO 模块遇到 R8 裁剪 serializer，按需追加

### 规则清单

**通用：** `SourceFile` / `LineNumberTable` 保留行号用于堆栈调试。

**Retrofit：** 保留 `Signature`、`RuntimeVisibleAnnotations`、`*Annotation*` 属性；保留带 `@retrofit2.http.*` 注解的接口方法；抑制 Retrofit 相关编译告警。

**kotlinx.serialization：** 当前 3 个 DTO（`data:content`）通过 Retrofit 接口引用被 R8 自动保留，无需显式 keep 规则。规则文件中以注释形式保留了按包路径添加 keep serializer 的模板，供后续新增 DTO 时参考。

## CI 流程

```
check-forbidden-files.sh
→ ci-check.sh (assembleDebug + test + lintDebug)
→ release-check.sh (assembleRelease)
```

### 为什么 CI 加入 assembleRelease

- R8 / shrinkResources 问题只能在 release 构建中发现
- 当前项目规模可控，增量耗时约 30s
- Debug check 先跑提供快速反馈，Release check 后跑不阻塞常规错误发现

## 验证命令

```bash
chmod +x scripts/release-check.sh
./scripts/check-forbidden-files.sh
./scripts/ci-check.sh
./scripts/release-check.sh
```

## 不做什么

- 不提交 keystore / *.jks / *.keystore / keystore.properties
- 不配置真实 signingConfig
- 不配置真实 API URL
- 不新增 productFlavors
- 不新增 secrets 插件
- 不修改业务代码 / ViewModel / Repository / UseCase
- 不修改 Room schema / Mock API
- 不升级任何 SDK 或库版本
- 不引入新三方库

## 后续演变

1. **Signing Config**：接入 keystore.properties + CI secrets，正式签名 release APK/AAB
2. **bundleRelease**：接入 Android App Bundle 构建
3. **Baseline Profile**：接入 Macrobenchmark + Baseline Profile 生成
4. **Play/App Gallery 发布**：接入 Fastlane + 商店发布流水线
5. **多环境 BuildConfig**：通过 productFlavors 或 build variants 区分 dev/staging/prod

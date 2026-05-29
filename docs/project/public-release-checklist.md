# Public Release Checklist

本文档列出将 JensenKotlinApp 公开发布到 GitHub 前的检查项。

## 1. 敏感信息扫描

- [ ] 无硬编码 API key / secret / token
- [ ] 无真实 OAuth client secret
- [ ] 无真实服务端 URL（仅保留 example.invalid / 10.0.2.2 / localhost）
- [ ] 无真实 Authorization header 值
- [ ] 无硬编码密码（password / storePassword / keyPassword）
- [ ] 无 keystore 密码（keystorePassword / keyAliasPassword）
- [ ] `gradle/libs.versions.toml` 无不公开的私有仓库地址
- [ ] `build.gradle.kts` 无私有 maven 仓库 URL

验证命令：

```bash
grep -rn \
  --exclude-dir=build --exclude-dir=.gradle --exclude-dir=.kotlin --exclude-dir=.idea --exclude-dir=.claude \
  -E '(api[_-]?(key|secret)|client[_-]?secret|secret[_-]?key|password|token)\s*[:=]\s*"[A-Za-z0-9_\-]{8,}"' \
  . || echo "No hardcoded credentials found"
```

## 2. 禁止文件检查

- [ ] 未跟踪 `.idea/`（IDE 个人配置）
- [ ] 未跟踪 `.claude/`（Claude Code 本地数据）
- [ ] 未跟踪 `.kotlin/`（Kotlin daemon 数据）
- [ ] 未跟踪 `.gradle/`（Gradle 缓存）
- [ ] 未跟踪 `build/` / `*/build/`（构建产物）
- [ ] 未跟踪 `local.properties`（本地 SDK 路径）
- [ ] 未跟踪 `*.class` / `*.dex` / `*.jar`（编译产物）
- [ ] 允许 `gradle/wrapper/gradle-wrapper.jar`

验证命令：

```bash
./scripts/check-forbidden-files.sh
```

## 3. 凭证与密钥文件

- [ ] 未跟踪 `keystore.properties`
- [ ] 未跟踪 `*.jks`
- [ ] 未跟踪 `*.keystore`
- [ ] 未跟踪 `google-services.json`
- [ ] 未跟踪 `agconnect-services.json`
- [ ] 未跟踪 `.env` / `.env.*`

## 4. 构建产物

- [ ] 未跟踪任何 APK 文件（`*.apk`）
- [ ] 未跟踪任何 AAB 文件（`*.aab`）
- [ ] 未跟踪 `app/release/` 目录
- [ ] `.gitignore` 包含 `*.apk` / `*.aab` / `build/` / `*/build/`

## 5. 代码审查

- [ ] 无调试临时注释（如 `// TODO remove before release`）
- [ ] 无硬编码的调试开关（如 `val DEBUG = true` 在主代码中，BuildConfig 除外）
- [ ] 无被注释掉的旧代码块
- [ ] 无开发者本机绝对路径引用（如 `/Users/xxx/`）

## 6. 文档审查

- [ ] README 准确描述项目定位：architecture sample / learning project
- [ ] README 技术栈版本与 `gradle/libs.versions.toml` 一致
- [ ] 项目局限说明完整且清晰
- [ ] 无 "上线" / "千万用户" / "生产项目" 等不实表述
- [ ] 无真实公司名、真实项目名、真实用户数据
- [ ] DataStoreTokenStorage 明确标注为 sample 实现，非生产级加密
- [ ] 架构文档索引完整，无死链
- [ ] 文档中无 "面试官" / "求职" / "简历" / "offer" / "HR" 等个人求职向表述

## 7. CI 与质量门禁

- [ ] `check-forbidden-files.sh` 通过
- [ ] `check-architecture-boundaries.sh` 通过（49 项全 PASS）
- [ ] `quality-check.sh` 通过（ktlint 无 violation）
- [ ] `ci-check.sh` 通过（assembleDebug + 全量 test + lintDebug）
- [ ] `release-check.sh` 通过（assembleRelease R8 + shrinkResources）

## 8. 架构边界

- [ ] 所有 9 条架构规则通过（`check-architecture-boundaries.sh` 49 PASS）
- [ ] 无 feature 依赖 data/app
- [ ] 无 domain 依赖 Android/Retrofit/Room/Hilt/DataStore
- [ ] 无 ViewModel 持有实现细节引用
- [ ] 无 token 类型泄漏到 UI 层

## 9. 开源准备

- [ ] License 文件已添加（推荐 Apache 2.0 或 MIT）
- [ ] README 项目定位清晰，新访客能 1 分钟内理解项目是什么
- [ ] 构建与运行说明完整（前置要求 + 命令）
- [ ] Mock Server 使用说明清晰
- [ ] 无 AGENTS.md 被跟踪（AI 工具自动生成文件）

## 10. 附录：自动检查汇总

每次 push 前可一键运行：

```bash
./scripts/check-forbidden-files.sh
./scripts/check-architecture-boundaries.sh
./scripts/quality-check.sh
./scripts/ci-check.sh
./scripts/release-check.sh
```

全部通过即满足公开条件。

# Release Build Architecture

本文档描述 JensenKotlinApp 的 Release 构建架构。

## 1. Release BuildType 配置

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

### isMinifyEnabled

开启 R8 代码压缩、混淆和优化。R8 在 `full` 模式下运行（`proguard-android-optimize.txt`），不仅删除未使用代码，还会进行内联、死代码消除、类合并等优化。

### isShrinkResources

开启资源压缩。在 R8 移除未使用代码后，Android Gradle Plugin 移除未被引用的资源文件。仅当 `isMinifyEnabled = true` 时生效。

## 2. ProGuard / R8 规则

### 规则策略

采用最小必要原则：

- **Hilt / Dagger**：通过 AAR 的 `META-INF/proguard/` 自动包含 consumer rules，无需手动添加
- **Room**：自带 consumer rules
- **Compose**：R8 原生支持，无需规则
- **Retrofit**：依赖运行时反射读取接口方法注解和泛型签名，需要保留相关属性和接口
- **kotlinx.serialization**：编译器插件生成的 serializer 类，当前通过 Retrofit 接口的调用链被 R8 自动保留

### 当前规则说明

| 规则 | 原因 |
|------|------|
| `-keepattributes SourceFile,LineNumberTable` | 保留行号，release 堆栈可调试 |
| `-renamesourcefileattribute SourceFile` | 混淆堆栈中的源文件名 |
| `-keepattributes Signature` | Retrofit 泛型签名 |
| `-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations` | Retrofit 运行时注解 |
| `-keepattributes *Annotation*` | 所有注解保留 |
| `-keepclasseswithmembers interface * { @retrofit2.http.* <methods>; }` | Retrofit 接口方法不被移除 |
| `-dontwarn javax.annotation.**` | 抑制 JSR-305 告警 |
| `-dontwarn kotlin.Unit` | 抑制 Kotlin Unit 反射告警 |
| `-dontwarn retrofit2.KotlinExtensions` | 抑制 Retrofit Kotlin 扩展告警 |

### 新增 DTO 时如何补规则

如果新增 data 模块的 DTO 在 release 构建时因 R8 裁剪 serializer 失败，在 `proguard-rules.pro` 中追加：

```proguard
-keepclassmembers class <dto.package.name>.** {
    *** Companion;
}
-keepclasseswithmembers class <dto.package.name>.** {
    kotlinx.serialization.KSerializer serializer(...);
}
```

## 3. 签名配置

本阶段不配置 release `signingConfig`。

**原因：**
- `assembleRelease` 仅用于 CI 质量门禁，验证 R8 和资源压缩
- 签名密钥属于敏感信息，不应提交到仓库
- 当前产物不代表可分发安装包

**后续接入签名：**
```kotlin
// app/build.gradle.kts（示例，当前未启用）
signingConfigs {
    create("release") {
        val keystorePropertiesFile = rootProject.file("keystore.properties")
        val keystoreProperties = java.util.Properties()
        keystoreProperties.load(keystorePropertiesFile.inputStream())
        storeFile = file(keystoreProperties["storeFile"] as String)
        storePassword = keystoreProperties["storePassword"] as String
        keyAlias = keystoreProperties["keyAlias"] as String
        keyPassword = keystoreProperties["keyPassword"] as String
    }
}
```

`keystore.properties` 和 `*.jks` 已在 `.gitignore` 中排除。

## 4. BuildConfig 环境配置

| 属性 | Release 默认值 | 说明 |
|------|---------------|------|
| `CONTENT_REMOTE_MODE` | `fake` | Release 默认使用 Fake 数据源 |
| `CONTENT_BASE_URL` | `https://example.invalid/` | Release 默认不访问真实公网 |

后续真实环境应通过以下方式安全配置：

1. CI secrets 注入 Gradle properties
2. 独立配置文件（不入库）
3. productFlavors（如需区分 dev/staging/prod）

不通过 `build.gradle.kts` 硬编码真实 URL。

## 5. 本地运行

```bash
# Release 构建验证
./scripts/release-check.sh

# 或直接
./gradlew assembleRelease
```

## 6. CI 集成

Release 构建已集成到 GitHub Actions `android-ci.yml`，在 debug check 之后执行：

```
check-forbidden-files.sh → ci-check.sh → release-check.sh
```

## 7. 敏感文件保护

`.gitignore` 已排除：

- `*.jks` / `*.keystore` / `keystore.properties` — 签名文件
- `.env` / `.env.*` — 环境变量
- `google-services.json` / `agconnect-services.json` — 推送服务配置
- `local.properties` — 本地 SDK 路径

## 8. 后续演变

| 阶段 | 内容 |
|------|------|
| Signing Config | keystore.properties + CI secrets 接入，正式签名 |
| bundleRelease | Android App Bundle 构建 |
| Crash 符号上传 | ProGuard mapping 文件上传到监控平台 |
| Baseline Profile | Macrobenchmark + Baseline Profile 生成与集成 |
| App Distribution | Fastlane + Play Console / App Gallery Connect 发布流水线 |
| Multi-environment | productFlavors 区分 dev/staging/prod BuildConfig |

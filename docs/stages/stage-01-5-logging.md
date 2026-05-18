# Stage 01.5 — Logging 日志基础设施

## 1. 阶段目标

在 core 层建立统一的日志门面（logging facade），确保：

- 所有模块使用同一套日志 API，不直接调用 `android.util.Log`；
- Debug 构建输出详细日志，Release 构建不输出任何日志（No-Op）；
- 日志 API 以 message-first 为设计（消息在 tag 之前），减少每次调用冗余；
- 日志门面对外暴露为 `AppLog` 单例对象，使用简单，无需创建实例。

## 2. 用户原始要求

- 创建一个 `core:logging` 模块；
- 日志门面使用 `AppLog` 对象名；
- `object AppLog` 应当通过 `AppLogger` 接口的委托实现；
- 方法签名采用 message-first：`fun d(message: String, tag: String = DEFAULT_TAG)`；
- 日志在 Debug 构建下输出，Release 构建下自动 No-Op；
- 使用 `BuildConfig.DEBUG` 来判断构建类型；
- 不要在业务代码中创建 Logger 实例，直接用 `AppLog.i(...)` 即可；
- 为 AppLog 添加 main activity 的生命周期日志。

## 3. Claude Code 初始设计

### 3.1 新增模块

| 模块 | 类型 | 职责 |
|---|---|---|
| `core:logging` | Android Library | 日志接口、Android 实现、NoOp 实现、AppLog 门面 |

### 3.2 初始方案

- 创建一个 `AppLoggerFactory` 工厂类，根据 BuildConfig 返回不同的 Logger 实现；
- 方法签名采用 `tag-first` 风格（`Log.d("TAG", "message")` 风格）；
- 在 `MainActivity` 的 `onCreate` 中创建 Logger 实例并持有引用。

### 3.3 计划修改的文件

- `gradle/libs.versions.toml` — 添加必要依赖；
- `settings.gradle.kts` — 添加 `:core:logging`；
- `app/build.gradle.kts` — 添加依赖；
- `MainActivity.kt` — 添加日志调用。

## 4. 用户二次沟通与修正意见

- **AppLog 应为 object，非 factory**：「`object AppLog` 使用 `object AppLogger : AppLogger by createLogger()`」，通过 Kotlin 委托实现；
- **Message-first 签名**：message 参数必须在 tag 之前；
- **不得创建 Logger 实例**：用户在业务代码中不想做 `val logger = ...`，直接 `AppLog.i(...)`；
- **BuildConfig.DEBUG**：使用 `if (BuildConfig.DEBUG)` 来控制 Android 实现；
- **不暴露创建过程**：MainActivity 中不应出现 logger 创建逻辑；
- **toString 方法问题**：Stage 01.5 初期因 `AppLog.toString` 引用了不存在的 `delegate` 属性，后来移除了该覆盖。

## 5. 最终执行方案

### 5.1 核心类层次

```
AppLogger (interface)
├── AndroidAppLogger : AppLogger   — 输出到 android.util.Log，受 BuildConfig.DEBUG 控制
└── NoOpLogger : AppLogger         — 所有方法空实现

AppLog (object) : AppLogger by createLogger()
    — 根据 BuildConfig.DEBUG 选择委托给 AndroidAppLogger 或 NoOpLogger
```

### 5.2 AppLogger 接口设计

```kotlin
fun v(message: String, tag: String = DEFAULT_TAG)
fun d(message: String, tag: String = DEFAULT_TAG)
fun i(message: String, tag: String = DEFAULT_TAG)
fun w(message: String, tag: String = DEFAULT_TAG)
fun e(message: String, throwable: Throwable? = null, tag: String = DEFAULT_TAG)

companion object {
    internal const val DEFAULT_TAG = "JensenKotlinApp"
}
```

### 5.3 模块结构

```
core/logging/
├── build.gradle.kts
└── src/main/kotlin/.../logging/
    ├── AppLogger.kt        — 接口定义
    ├── AndroidAppLogger.kt — Android 实现（debug 输出）
    ├── NoOpLogger.kt       — 空实现（release 静默）
    ├── AppLog.kt           — 全局门面 object
    └── LogLevel.kt         — 日志级别枚举
```

## 6. 模块依赖关系

```
:core:logging
├── Android 平台（android.util.Log + BuildConfig）
└── 无业务模块依赖

:app ──→ :core:logging
:feature:login ──→ :core:logging
:data:auth ──→ :core:logging
```

## 7. 新增文件

| 文件 | 作用 |
|---|---|
| `core/logging/build.gradle.kts` | Android library 配置，gradle 8.7+ 允许纯 kotlin 源码 |
| `core/logging/.../LogLevel.kt` | 日志级别枚举：VERBOSE、DEBUG、INFO、WARN、ERROR、ASSERT |
| `core/logging/.../AppLogger.kt` | 日志接口，message-first 签名，DEFAULT_TAG = "JensenKotlinApp" |
| `core/logging/.../AndroidAppLogger.kt` | Android Log 实现，`if (BuildConfig.DEBUG)` 控制输出 |
| `core/logging/.../NoOpLogger.kt` | 所有方法 `return Unit`，Release 构建下零开销 |
| `core/logging/.../AppLog.kt` | 全局 `object`，通过 by 委托选择实现 |

## 8. 修改文件

| 文件 | 修改原因 |
|---|---|
| `app/src/.../MainActivity.kt` | 在 `onCreate` 中添加 `AppLog.i("MainActivity created")` |
| `gradle/libs.versions.toml` | 补充 compose-runtime（后移除）、buildConfig 支持 |
| `settings.gradle.kts` | 添加 `include(":core:logging")` |

## 9. 架构边界约束

- AppLog 在任何模块中均可直接调用，无需额外注入；
- 所有日志必须通过 AppLog 输出，不得直接调用 `android.util.Log`、`println` 或 `System.out`；
- 不得打印手机号、验证码、token、密码等敏感信息；
- Debug 构建输出日志，Release 构建日志完全静默（NoOp）；
- BuildConfig 是 Android library 模块自动生成的，无需额外配置；
- 日志门面不依赖任何业务模块，任何模块均可安全依赖 `core:logging`。

## 10. 验证命令与结果

```bash
./gradlew assembleDebug      # PASS
./gradlew test                # PASS
./gradlew lintDebug           # PASS
```

验证方式：`AppLog.i("MainActivity created")` 可在 Logcat 中过滤 `JensenKotlinApp` 标签查看。

## 11. 本阶段关键决策

### 为什么使用 object 委托而非工厂？

Kotlin 的 `by` 委托语法提供了最简洁的方式：`object AppLog : AppLogger by createLogger()`。调用方只需 `AppLog.i(...)`，无需创建、无需持有、无需传递实例。同时保留了接口实现的替换能力（debug/release 不同策略）。

### 为什么 message-first？

Android 原生 `Log` API 是 tag-first，但这导致每次调用都要重复写 tag。在业务代码中，message 是变化的部分，tag 通常是固定的。message-first 配合默认 tag 值，让最常见的调用变成 `AppLog.i("消息内容")`，更简洁。

### 为什么不用 Timber？

Timber 是优秀的日志库，但目前团队需要的是极简基础设施，而非外部依赖。通过自建日志门面，我们完全控制了 API 形状（message-first、无 vararg 格式化、BuildConfig.DEBUG 行为）。Timber 的引入可以留到后续阶段评估。

## 12. 遗留问题与后续计划

- 日志门面暂未支持格式化参数（如 `AppLog.i("User %s logged in", userId)`）；
- 暂未支持日志文件输出；
- 暂未接入三方崩溃收集平台（如 Firebase Crashlytics）；
- 暂未与协程调试上下文集成；
- 当前没有 Logcat 过滤策略文档。

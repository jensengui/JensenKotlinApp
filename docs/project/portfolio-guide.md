# Project Highlights & Demo Guide — JensenKotlinApp 架构亮点与演示指南

本文档介绍 JensenKotlinApp 的核心架构亮点、设计决策和演示方法，适合技术分享、代码审查或新贡献者快速了解项目。

## 项目概况（一句话描述）

> 一个基于 Kotlin、Jetpack Compose、Hilt、Retrofit、Room、DataStore 的现代 Android 多模块架构样板项目，展示了 Clean Architecture 风格的分层设计、Gradle 工程化、统一错误处理、数据源可切换、离线缓存和 CI 质量门禁等工程能力。

关键词：**Kotlin / Compose / Multi-module / Clean Architecture / MVVM / Hilt / Retrofit / Room / DataStore / Gradle Convention Plugins / CI**

## 核心亮点

### 1. 多模块分层架构（19 个模块）

**架构设计思路：**

项目采用 4 层架构（core / domain / data / feature），19 个模块单向依赖。Feature 不依赖 Data，Domain 不依赖 Android UI，Data 实现 Domain 接口——这是 Clean Architecture 的核心原则。

**技术要点：**
> "我把项目分成了四层：核心基础设施层、业务领域层、数据实现层和功能展示层。最关键的约束是依赖方向——Feature 只能依赖 Domain，不能直接依赖 Data；Domain 是纯 Kotlin 模块，不依赖 Android 框架、Retrofit 或 Room。这样当数据层替换实现时，上层完全不受影响。比如我们演示的数据源从 Fake 切换到 Retrofit，只需要在 App 组装层改一行 BuildConfig，UI 和 Domain 代码完全不碰。"

**代码位置：** `settings.gradle.kts`（19 个 include），各模块 `build.gradle.kts`（依赖声明）

---

### 2. Gradle Convention Plugins 工程化

**设计思路：**

通过 `:build-logic` 模块提供 3 个 Convention Plugin（Android Application、Android Library、Kotlin Library），将重复的 Gradle 配置集中管理，避免在每个模块中复制粘贴相同的 Android/Kotlin/Compose 配置。

**技术要点：**
> "我们用 Convention Plugins 解决了多模块项目中 Gradle 配置重复的问题。build-logic 里定义了三个插件：Android 应用插件、Android 库插件和纯 Kotlin 库插件。比如一个新 domain 模块只需要 `plugins { id('jensen.kotlin.library') }` 一行，Java 版本、测试配置等全部由插件自动注入。版本管理用 Version Catalog，所有依赖版本集中在 `libs.versions.toml` 里。"

**代码位置：** `build-logic/src/main/kotlin/com/example/buildlogic/`（3 个 Plugin）

---

### 3. 统一错误处理（10 种 AppError → 中文文案）

**设计思路：**

定义了密封类 `AppError`（10 种子类型：Network / Server / Unauthorized / Forbidden / NotFound / Validation / Business / Serialization / SessionExpired / Unknown），通过 `ErrorMessageMapper` 统一映射为用户可读的中文提示文案。网络层的 `NetworkError` 在数据层被转换为 `AppError`，绝不直接泄漏到 UI 层。

**技术要点：**
> "错误处理最容易做成混乱的 if-else 或者直接在 UI 里 catch Exception。我们的做法是分层转换：Retrofit 的 HTTP 异常在数据层被映射为语义化的 AppError——401 是 Unauthorized，403 是 Forbidden，404 是 NotFound。然后通过 ErrorMessageMapper 统一转为用户能看懂的中文提示。如果后端返回了自定义 message，优先展示；没有的话就走默认文案。ViewModel 不需要知道错误是怎么来的，只需要 `ErrorMessageMapper.toUserMessage(error)`。"

**代码位置：** `core/common/src/main/kotlin/.../AppResult.kt`、`ErrorMessageMapper.kt`

---

### 4. 数据源可切换设计（Fake ↔ Retrofit）

**设计思路：**

数据源通过 Gradle BuildConfig 控制，默认离线 Fake 数据，一行属性即可切换到 Retrofit + 本地 Mock Server。这使得开发调试和演示完全不需要依赖后端服务。

**技术要点：**
> "我们做了数据源的抽象层。ContentRepository 接口在 Domain 层定义，Data 层有两个实现：FakeContentDataSource 和 RetrofitContentRemoteDataSource。在 App 组装层通过 Hilt 的 @Binds 注入具体实现，而切换逻辑由 BuildConfig 的一个布尔字段控制。这意味着你在开发、测试、演示场景下完全不需要后端——运行就是假数据。对接真实接口时只需要把 CONTENT_REMOTE_MODE 改成 retrofit，代码一行不变。"

**代码位置：** `app/build.gradle.kts`（BuildConfig 字段）、`data/content/.../ContentDataSourceFactory.kt`

---

### 5. 离线缓存策略（remote → cache / remote error → fallback）

**设计思路：**

在 RepositoryImpl 中实现了简单的缓存策略：远程请求成功后写入 Room 本地缓存；远程请求失败时从 Room 缓存回退。这对用户体验的场景是：有网用最新数据，无网或网络异常时至少能看到上次缓存的内容。

**技术要点：**
> "我们没有引入复杂的离线优先架构，但实现了一个很实用的策略：Repository 先发远程请求，成功就把数据写入 Room 缓存并返回给 UI；如果远程失败（比如网络异常、超时），就回退读取 Room 缓存。这个策略在代码里只有十来行，但覆盖了最常见的弱网场景。数据缓存以 upsert 方式写入，不会产生重复记录。"

**代码位置：** `data/content/.../ContentRepositoryImpl.kt`

---

### 6. Hilt DI 演进路径（手动 DI → Hilt）

**设计思路：**

项目早期（Stage 02–10）使用手动 DI（AppContainer），依赖关系显式可见；Stage 11 迁移到 Hilt。这个演进路径本身就是架构决策的展示——先验证 Clean Architecture 层间依赖规则正确，再引入 DI 框架消除模板代码。

**技术要点：**
> "DI 这块我们有一个有意思的演进过程。前 10 个阶段我们用的是手动 DI，就是一个 AppContainer 类管理所有依赖的创建和注入。这样的好处是依赖关系一目了然，做架构评审时很容易发现问题——比如哪条依赖违反了分层规则。确认架构没问题之后，我们在 Stage 11 迁移到了 Hilt，把 DI 配置分散到各模块的 @Module 中。关键是 domain 层完全是纯 DI——UseCase 只需要 `@Inject constructor`，不需要接触 Hilt 注解。"

**代码位置：** `app/src/main/java/.../di/`（Hilt Modules），历史可追溯到 git log 中的 AppContainer 删除 commit

---

### 7. 安全抽象设计

**设计思路：**

定义了 `SecureTokenStorage` 接口（`core:security`），当前提供基于 DataStore 的 sample 实现。接口抽象层使得未来可以替换为 EncryptedSharedPreferences 或 Android Keystore 实现，上层 auth/session 模块无需改动。

**技术要点：**
> "Token 存储我们做了一个安全抽象层。SecureTokenStorage 接口定义在 core:security 模块，当前有一个基于 DataStore 的 sample 实现。这个实现明确标注了是非加密存储，仅用于演示。但正因为我们做了接口抽象，将来替换为 EncryptedSharedPreferences 只需要写一个新的实现类，改一行 Hilt 绑定，上层几十个依赖它的类完全不受影响。"

**代码位置：** `core/security/`（接口 + 实现）

---

### 8. CI 质量门禁

**设计思路：**

GitHub Actions 提供了 3 道质量门禁：禁止文件检查（确保未提交构建产物和本地配置文件）、debug 质量门禁（编译 + 276 tests + lint）、release 门禁（R8 代码混淆 + 资源压缩）。

**技术要点：**
> "CI 我们设计了三道检查。第一道是安全门禁——检查是否有不该提交的文件，比如 .idea 配置、构建产物、本地属性文件。第二道是 debug 质量门禁，编译、跑全部 276 个测试、lint 静态检查。第三道是 release 门禁，开启 R8 混淆和资源压缩来编译，确保 ProGuard 规则不会在发版时突然挂掉。这三道检查每次 push 和 PR 都会自动跑，30 分钟内出结果。"

**代码位置：** `.github/workflows/android-ci.yml`、`scripts/`

---

## 可演示的功能清单

在技术分享或 Demo 时，可以按以下顺序演示：

1. **项目结构**：Android Studio → Project 视图，展示 19 个模块的包结构
2. **登录流程**：输入任意用户名/密码 → 登录成功 → token 持久化
3. **首页**：登录态展示、退出登录
4. **内容列表**：搜索提交、下拉刷新、加载更多分页
5. **内容详情**：点击进入、参数化导航
6. **离线模式**：关闭 Mock Server → 仍然显示缓存数据
7. **错误处理**：展示网络异常时的中文错误提示
8. **数据源切换**：`-PCONTENT_REMOTE_MODE=retrofit` → 启动 Mock Server → 展示真实 HTTP 请求
9. **CI 结果**：GitHub Actions 页面展示全部通过

### 本地演示步骤

```bash
# 1. 运行全量测试
./gradlew test

# 2. 启动 Mock Server（新终端窗口）
python3 content_mock_server.py

# 3. 以 Retrofit 模式编译运行
./gradlew assembleDebug -PCONTENT_REMOTE_MODE=retrofit -PCONTENT_BASE_URL=http://10.0.2.2:8080/

# 4. 运行 CI 脚本
./scripts/check-forbidden-files.sh
./scripts/ci-check.sh
./scripts/release-check.sh
```

## 设计决策 FAQ

### Q: 为什么 Feature 不依赖 Data？

**A:** 这是 Clean Architecture 的核心——UI 层不应该知道数据从哪里来。如果 Feature 直接依赖 Data，那么当数据源从本地缓存切换到远程 API 时，UI 代码也需要改动。通过 Domain 层的 Repository 接口做依赖反转，Feature 只依赖抽象接口，Data 实现接口，两者在 App 层被 Hilt 组装在一起。

### Q: 为什么不全部用 Kotlin Library？

**A:** 有些模块确实需要 Android 依赖——比如 `:core:designsystem` 需要 Compose，`:core:database` 需要 Room。我们把这些 Android 依赖限制在必须的模块内，Domain 层和 `:core:common`、`:core:model`、`:core:network` 都是纯 Kotlin 模块，可以在 JVM 单元测试中直接运行，不需要 Robolectric。

### Q: 为什么 Fake 数据源不放在 test 目录？

**A:** Fake 数据源有两个用途：一是单元测试中的测试替身，二是开发调试期间的默认数据源。放在 main source set 中的 `FakeContentDataSource` 是后者——它让整个 App 在离线状态下也能完整运行。真正的测试替身（如测试专用的 Fake Repository）放在 `core:testing` 模块中。

### Q: DataStore 存 token 安全吗？

**A:** 当前不提供加密——项目中明确标注了 `DataStoreTokenStorage` 是 sample 实现。生产环境应该替换为 EncryptedSharedPreferences 或 Android Keystore 实现。`SecureTokenStorage` 接口已经定义好了，替换实现只需要改 Hilt Module 的一行绑定代码。

### Q: 为什么没做 Paging3？

**A:** 当前项目规模不需要。我们实现了一个简单的 pageSize+1 探测策略来判断是否还有更多数据，覆盖了 Fake、Retrofit 和 Room 三种数据源。这种策略代码量很小，更容易理解分页的本质。如果业务数据量真的很大，引入 Paging3 时因为我们的 Repository 接口已经抽象好了，改动只会局限在 Data 层。

## 项目描述

以下是一个简洁的项目描述，可用于 GitHub About 或个人简介：

> **JensenKotlinApp — Android 多模块架构样板项目**
>
> 基于 Kotlin、Jetpack Compose 和多模块架构构建的现代 Android 项目。采用 Clean Architecture 风格，将 19 个模块分为 core/domain/data/feature 四层，实现单向依赖和依赖反转。技术栈包括 Hilt DI、Retrofit+OkHttp 网络层、Room 本地缓存、DataStore 偏好存储。实现了统一错误处理（10 种 AppError → 中文文案映射）、数据源可切换（Fake/Retrofit，通过 BuildConfig 控制）、离线缓存策略（remote → write cache / remote error → fallback cache）和安全 token 存储抽象。Gradle 使用 Convention Plugins + Version Catalog 工程化。GitHub Actions CI 提供禁止文件检查、debug 编译测试 lint、R8 release 构建三道质量门禁，276+ unit tests。项目以 19 个阶段逐步演进，每个阶段有完整的设计文档和代码变更记录。

## 扩展阅读

以下文档提供了更深入的工程细节：

- [public-release-checklist.md](./public-release-checklist.md) — 公开前检查清单（敏感信息、CI、开源准备）
- [project-tradeoffs.md](../architecture/project-tradeoffs.md) — 10 个关键工程取舍的决策记录
- [project-overview.md](../architecture/project-overview.md) — 架构全景（分层、数据流、依赖规则）
- [ci.md](../architecture/ci.md) — CI 架构：GitHub Actions / 本地脚本
- [boundary-rules.md](../architecture/boundary-rules.md) — 架构边界规则：9 条规则 / 自动化检查

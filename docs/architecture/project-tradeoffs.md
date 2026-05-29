# Project Tradeoffs — 工程取舍说明

本文档记录 JensenKotlinApp 在架构演进过程中的关键工程决策与取舍。每个取舍包含：**选择** → **原因** → **替代方案** → **何时改变选择**。

本文档的目的不是为选择辩护，而是展示工程决策的思考框架：在给定资源和目标下，如何做务实的选择。

---

## 1. 为什么先做架构样板而不是复杂业务

**选择**：以分层架构、模块化、工程基础设施为核心，业务只做登录 + 内容列表的简单场景。

**原因**：
- 架构样板项目的目标是验证架构模式的可行性和模块边界的合理性
- 简单业务场景足以覆盖 Clean Architecture 的全链路：UI → ViewModel → UseCase → Repository → Remote/Local
- 复杂业务（如支付、IM、视频）会分散精力，且无法在无后端支持的情况下独立验证

**替代方案**：做一个真正的业务 App（如商城、社交）。这会引入后端依赖、产品需求变更、运营数据等与架构验证无关的变量。

**何时改变选择**：当架构样板已被充分验证，需要展示复杂业务场景下的架构表现时，可以引入更多业务模块。

---

## 2. 为什么不接真实公网接口

**选择**：默认使用 Fake 数据源 + 本地 Python Mock Server，不依赖任何真实后端。

**原因**：
- 真实公网 API 需要鉴权、稳定性和持续维护，超出个人样板项目的维护成本
- Fake 数据源使项目完全离线可用，降低新用户的尝试门槛
- Mock Server 可精确控制返回数据（正常/异常/边界），比真实 API 更适合展示错误处理
- 避免真实 API key 或 token 进入版本控制

**替代方案**：接入公开 API（如 GitHub API、JSONPlaceholder）。虽然免费，但仍依赖外部服务的可用性。

**何时改变选择**：有可长期维护的测试后端，或需要展示真实网络环境下的性能优化时。

---

## 3. 为什么不直接做完整 Authenticator

**选择**：AuthRepository 定义了 `refreshToken()` 接口并提供了 Fake 实现，但未接入 OkHttp Authenticator 做 401 自动重试。

**原因**：
- OkHttp Authenticator 的 401 自动重试涉及并发请求的 token 刷新互斥、无限重试保护、请求重放队列等复杂问题
- 当前项目没有真实后端来触发 401 场景，完整的 Authenticator 实现无法端到端验证
- 接口定义和基础实现已足够展示设计意图

**替代方案**：完整实现 OkHttp Authenticator + 401 重试 + 并发刷新互斥。这在生产项目中是必须的，但在样板项目中属于"做了但无法验证"的功能。

**何时改变选择**：有真实后端支持时，优先实现完整 Authenticator。

---

## 4. 为什么不直接上 Paging3

**选择**：使用 pageSize+1 探测策略做简单分页，未引入 Paging3。

**原因**：
- Paging3 的引入成本高（RemoteMediator、PagingSource、PagingData adapter），当前数据规模不需要
- pageSize+1 策略覆盖了 Fake、Retrofit、Room 三种数据源，代码量小、易理解
- Repository 接口（`ContentRepository`）已抽象好，未来引入 Paging3 时改动局限在 Data 层

**替代方案**：直接引入 Paging3。适合数据量大、需要增量加载的场景。

**何时改变选择**：当数据量达到数百条以上、需要 RemoteMediator 做端到端分页缓存时。

---

## 5. 为什么不做真实加密 token storage

**选择**：`SecureTokenStorage` 接口的当前实现 `DataStoreTokenStorage` 是明文存储的 sample 实现。

**原因**：
- 加密实现（EncryptedSharedPreferences / Android Keystore）强依赖 Android 平台，在纯 Kotlin 单元测试中需要 Robolectric
- 接口抽象已到位，替换实现只需新增一个类 + 改一行 Hilt 绑定
- 明确标注为 sample 实现，不误导使用者

**替代方案**：直接使用 EncryptedSharedPreferences。适合需要演示端到端安全存储的场景。

**何时改变选择**：需要演示完整的安全存储链路时，添加 `EncryptedTokenStorage` 实现。

---

## 6. 为什么不做 UI 自动化测试

**选择**：当前测试集中在单元测试层（ViewModel、UseCase、Repository、DataSource、Mapper），UI 层只做预览验证。

**原因**：
- UI 自动化测试（Compose UI test）维护成本高，且依赖稳定的 UI 设计
- 单元测试覆盖了核心业务逻辑和架构边界，性价比最高
- 276+ unit tests 已验证了数据流、错误处理、状态转换的正确性

**替代方案**：添加 Compose UI test + screenshot test。适合 UI 稳定、有设计规范、需要回归保护的场景。

**何时改变选择**：UI 复杂度显著增加，或需要做视觉回归测试时。

---

## 7. 为什么 ktlint 先于 detekt

**选择**：先接入 ktlint 做代码风格统一，暂未接入 detekt 做语义级静态分析。

**原因**：
- ktlint 专注于格式，配置简单（一个 `.editorconfig`），零误报
- detekt 需要对规则做大量调优，否则误报率高，在早期阶段会阻碍开发
- 代码风格统一是更基础的工程需求，语义规则可以在风格稳定后再引入

**替代方案**：同时引入 ktlint + detekt。适合已有成熟规则配置、团队认可的场景。

**何时改变选择**：代码风格稳定后，渐进引入 detekt 核心规则（如 TooManyFunctions、LongParameterList）。

---

## 8. 为什么 architecture boundary check 用 bash 而不是 detekt custom rule

**选择**：架构边界检查用纯 bash + grep 实现，49 项规则检查在 1 秒内完成。

**原因**：
- bash + grep 零依赖，不引入新 Gradle 插件或工具链
- 规则基于 import 语句和标识符匹配，grep 完全胜任
- 脚本可读可修改，维护成本极低
- 如果需要更复杂的 AST 级检查，detekt custom rule 是更好的选择

**替代方案**：用 detekt type resolution 做 AST 级 import 检查。可以更精确（如区分 import 的通配符和具体类），但需要完整的 classpath 解析，执行速度慢得多。

**何时改变选择**：当 grep 无法满足精度需求（如需要区分同一包下的不同类），或规则数量增长到难以用 bash 维护时。

---

## 9. 为什么文档分 stages / architecture / project 三类

**选择**：文档分为三个目录：`docs/stages/`（阶段记录）、`docs/architecture/`（架构专题）、`docs/project/`（项目元信息）。

**原因**：
- **stages**：线性演进历史，每个阶段对应一次设计-修正-执行闭环，适合回溯"为什么当时这样做"
- **architecture**：按主题组织的深度文档（network-layer.md、error-handling.md 等），适合快速了解某个子系统
- **project**：项目级元信息（portfolio-guide.md、public-release-checklist.md），适合新访客快速了解项目全貌

**替代方案**：所有文档放在一个目录，或按时间倒序组织。会导致"找特定主题文档困难"或"历史记录与专题文档混杂"。

**何时改变选择**：基本不需要改变。三类文档定位清晰，互不重叠。

---

## 10. 当前项目如何演进到生产工程

**当前状态**：架构样板项目，19 模块，22 个 stage 逐步演进，所有决策有记录可追溯。

**演进到生产工程的路径**：

| 阶段 | 内容 |
|------|------|
| 安全加固 | EncryptedSharedPreferences token storage、SSL pinning、混淆规则完善 |
| 网络完善 | OkHttp Authenticator 401 自动刷新、请求重试策略、离线队列 |
| 测试增强 | Compose UI test、screenshot test、flaky test 检测 |
| CI 扩展 | 多 Job 并行、matrix 构建、覆盖率报告、artifact 上传 |
| 业务扩展 | 真实 API 接入、业务模块拆分（按 bounded context） |
| 发布准备 | 正式签名、Baseline Profile、Play Store listing |

**核心原则**：每一步都可以在当前架构框架内完成，不需要推倒重来。这正是 Clean Architecture 与多模块设计的价值——架构框架稳定，细节可渐进增强。

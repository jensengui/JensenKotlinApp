# Stage 19 — README / Architecture Portfolio Packaging

## 目标

创建项目级 README 和架构展示文档，把当前项目包装成一个可用于 GitHub 展示、面试讲解、简历项目说明的现代 Android 多模块架构样板项目。

## 为什么 Stage 19 做文档包装

前 18 个阶段建立了完整的 19 模块架构、技术栈、CI 和 release build。但项目缺少一个面向新读者的入口——没有 README，架构文档散落在 `docs/architecture/` 下，面试讲解材料缺失。本阶段补齐项目展示和文档包装，不修改任何代码。

## 文件变更

### 新增（4 个文件）

| 文件 | 说明 |
|------|------|
| `README.md` | 项目第一入口：技术栈、架构图、运行方式、CI、Mock Server、局限说明 |
| `docs/architecture/project-overview.md` | 架构全景：分层图、依赖规则、数据流、Gradle 构建体系 |
| `docs/project/portfolio-guide.md` | 面试/简历项目亮点：8 个亮点 + 话术 + 常见追问 |
| `docs/stages/stage-19-readme-portfolio-packaging.md` | 本文档 |

### 修改（1 个文件）

| 文件 | 说明 |
|------|------|
| `docs/stages/00-stage-index.md` | 新增 Stage 19 条目和约束 |

### 删除文件

（无）

## README 设计

### 结构

1. 标题 + 一句话说明
2. 项目定位（architecture sample / learning project）
3. 技术栈（版本号来自 `gradle/libs.versions.toml`）
4. 架构总览（Mermaid flowchart，19 模块四层）
5. 模块结构（Core / Domain / Data / Feature / Build 五组表格）
6. 功能页面
7. 设计亮点（10 项）
8. 构建与运行
9. 测试
10. CI 流程
11. Mock Server
12. 环境切换
13. 项目局限（What This Is NOT）
14. 架构文档索引

### 关键表述约束

| 约束 | 说明 |
|------|------|
| 不声称生产级 App | 明确 "architecture sample / learning project" |
| Sample token 存储 | "DataStore-backed sample implementation" |
| 不做 refresh token | "未实现完整的 refresh token / 401 自动重试" |
| 不做真实 API | "默认 Fake 数据源，未接入真实公网" |
| 不做签名发布 | "assembleRelease 仅用于验证 R8 编译" |
| 环境示例 | 仅使用 fake / retrofit / example.invalid / 10.0.2.2:8080 |
| Mock Server | "零依赖 Python 标准库 http.server" |

## docs/architecture/project-overview.md

架构全景文档，面向想深入理解项目结构的读者：

- 项目概况（模块数 / 代码量 / 测试量）
- 分层架构图（ASCII art）
- 各层职责说明
- 依赖规则图 + 核心规则列表
- 标准数据流（UI Action → ViewModel → UseCase → Repository → DataSource → DTO/Entity → Mapper → Domain Model → UiState → UI）
- 错误处理分层图
- Gradle 构建体系（Convention Plugins + Version Catalog）
- 架构文档索引

## docs/project/portfolio-guide.md

面试/简历项目亮点文档：

- 项目概况（一句话 + 关键词）
- 8 个核心亮点 + 面试话术
- 可演示功能清单 + 演示步骤
- 常见面试追问及回答要点（5 个 Q&A）
- 简历项目描述模板

## 验证命令

```bash
./scripts/check-forbidden-files.sh
git status --short
git diff --name-status
```

## 不做什么

- 不修改 Kotlin/Java 源码
- 不修改 Gradle 配置
- 不修改 GitHub Actions
- 不修改 scripts
- 不修改 Room schema / Mock API
- 不新增三方依赖
- 不升级任何版本号
- 不提交 AGENTS.md

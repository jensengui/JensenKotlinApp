# Stage 22: GitHub Public Release Polish

## 目标

将项目整理为适合公开发布到 GitHub 的专业架构样板项目，包括公开前检查清单、工程取舍说明文档、以及现有文档的语气公开化调整。

## 背景

项目已完成 21 个 Stage 的架构演进，具备完整的模块分层、CI 门禁、静态分析和文档体系。本阶段作为最后的包装阶段，确保项目以专业面貌出现在公开仓库中。

## 设计原则

- **克制**：README 保持专业，突出 architecture sample / learning project 定位
- **诚实**：明确列出项目局限，不夸大
- **安全**：公开前确保无敏感信息泄露
- **可维护**：检查清单可复用，后续每次 push 前可自查

## 产出

### 新增文件

| 文件 | 说明 |
|------|------|
| `docs/project/public-release-checklist.md` | 公开前检查清单（敏感信息、禁止文件、构建产物、凭证、CI、开源准备） |
| `docs/architecture/project-tradeoffs.md` | 工程取舍说明（10 个关键取舍，纯工程视角） |
| `docs/stages/stage-22-github-public-release-polish.md` | 本阶段文档 |

### 修改文件

| 文件 | 变更 |
|------|------|
| `README.md` | 新增 "项目文档" 索引节，链接到新增文档 |
| `docs/project/portfolio-guide.md` | 语气公开化：去掉 "面试""简历""求职" 等词，改为技术/演示导向 |
| `docs/stages/00-stage-index.md` | Stage 22 条目 + 关键限制 + 后续阶段重命名 |

## 验证

```bash
./scripts/check-forbidden-files.sh
./scripts/check-architecture-boundaries.sh
```

## 架构合规

- 不修改 Kotlin/Java 源码
- 不修改 Gradle / CI / scripts
- 不新增依赖
- 不提交 AGENTS.md

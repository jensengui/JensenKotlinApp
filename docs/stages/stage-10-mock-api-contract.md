# Stage 10 — Mock API Contract / Local Mock Server Integration

## 目标

为 Content 模块建立本地 Mock API 合约与 Mock Server，使 Retrofit 模式可以在本地环境手动运行验证，同时支持通过 Gradle property 覆盖 BuildConfig 配置。

## 为什么不新增 UI

本阶段是基础设施增强（Mock API 合约、Mock Server、BuildConfig 覆盖能力、Debug 网络安全配置），不涉及任何页面、交互或业务逻辑变更。feature/domain/data 模块零改动。

## 为什么不接真实公网接口

当前阶段数据层已经具备完整的 Fake → Retrofit 切换能力，但尚无真实后端服务可供对接。本地 Mock Server 提供了与真实 API 结构一致的测试端点，让 Retrofit 模式可以在不依赖外部服务的条件下进行端到端手动验证。真实公网接口将在后续有实际后端时接入。

## 新增文件

### Mock API 数据文件

| 文件 | 用途 |
|---|---|
| `mock-api/content/contents.json` | 列表接口正常响应（3 条） |
| `mock-api/content/contents-empty.json` | 空列表（手动测试） |
| `mock-api/content/content-1.json` | id=1 详情 |
| `mock-api/content/content-2.json` | id=2 详情 |
| `mock-api/content/content-3.json` | id=3 详情 |
| `mock-api/content/content-404.json` | 404 响应 |
| `mock-api/content/content-500.json` | 500 响应 |
| `mock-api/content/malformed.json` | 非法 JSON |

### Mock Server

| 文件 | 用途 |
|---|---|
| `tools/mock-server/content_mock_server.py` | Python 标准库 mock server，固定路由映射表 |

### Debug Network Security

| 文件 | 用途 |
|---|---|
| `app/src/debug/AndroidManifest.xml` | Debug-only `networkSecurityConfig`，不影响 release |
| `app/src/debug/res/xml/network_security_config.xml` | 仅允许 `10.0.2.2`/`localhost`/`127.0.0.1` cleartext |

### 文档

| 文件 | 用途 |
|---|---|
| `docs/api/content-api.md` | Content API 合约文档 |
| `docs/stages/stage-10-mock-api-contract.md` | 本阶段文档 |

## 修改文件

| 文件 | 改动 |
|---|---|
| `app/build.gradle.kts` | BuildConfig 字段改用 `providers.gradleProperty().orElse()` 支持命令行覆盖 |
| `docs/stages/00-stage-index.md` | 新增 Stage 10 表格行 |
| `docs/architecture/app-configuration.md` | 补充 Gradle property 覆盖和 debug cleartext 说明 |

## Mock Server 设计

### 技术选型

- Python 3 标准库 `http.server`，零第三方依赖
- 默认绑定 `0.0.0.0:8080`
- `--port` 参数支持自定义端口

### 路由映射（固定路由表，不拼接文件路径）

| 路径 | 响应文件 | HTTP Status |
|---|---|---|
| `GET /contents` | `contents.json` | 200 |
| `GET /contents?empty=true` | `contents-empty.json` | 200 |
| `GET /contents/1` | `content-1.json` | 200 |
| `GET /contents/2` | `content-2.json` | 200 |
| `GET /contents/3` | `content-3.json` | 200 |
| `GET /contents/404` | `content-404.json` | 404 |
| `GET /contents/500` | `content-500.json` | 500 |
| `GET /contents/malformed` | `malformed.json` | 200 |

使用固定路由映射表，**不根据请求 path 拼接文件路径**，杜绝目录穿越风险。

### 日志

仅打印 `method path status`，不打印 header、body、敏感信息。

## Gradle BuildConfig 覆盖

### 实现方式

```kotlin
val contentRemoteMode = providers.gradleProperty("CONTENT_REMOTE_MODE").orElse("fake")
val contentBaseUrl = providers.gradleProperty("CONTENT_BASE_URL").orElse("https://example.invalid/")

buildConfigField("String", "CONTENT_REMOTE_MODE", "\"${contentRemoteMode.get()}\"")
buildConfigField("String", "CONTENT_BASE_URL", "\"${contentBaseUrl.get()}\"")
```

### 使用方式

```bash
# 默认 fake 模式
./gradlew assembleDebug

# Retrofit 模式 + 本地 mock server
./gradlew assembleDebug \
  -PCONTENT_REMOTE_MODE=retrofit \
  -PCONTENT_BASE_URL=http://10.0.2.2:8080/
```

### 值约束

- `CONTENT_REMOTE_MODE`：仅允许 `fake` 或 `retrofit`；其他值会被 `ContentRemoteMode.from()` 降级为 `Fake`
- `CONTENT_BASE_URL`：应为合法 URL 字符串；不应包含引号、换行、token、API key、Authorization、Cookie 等敏感内容
- 不传 Gradle property 时默认 `fake` + `https://example.invalid/`
- 修改后需重新构建 App（BuildConfig 是编译期常量）
- 不将真实 URL 写进 `gradle.properties`

## Debug Cleartext 配置

### 为什么需要

Android 9+ 默认禁止 HTTP 明文流量。本地 mock server 使用 `http://10.0.2.2:8080/`，需在 debug 环境下放行。

### 配置范围

仅允许三个本地开发地址：

- `10.0.2.2` — Android 模拟器到宿主机的映射
- `localhost` — 本机回环
- `127.0.0.1` — 本机回环 IP

### 生效范围

- `app/src/debug/` sourceSet，仅在 debug 构建时合并
- debug manifest 使用 `tools:replace="android:networkSecurityConfig"` 覆盖
- Release 构建不受影响，不允许 cleartext HTTP

## Mock API 与 RetrofitContentRemoteDataSource 对齐

Mock JSON 字段严格匹配以下 DTO 结构：

- `ContentListResponseDto { items: List<ContentDto> }`
- `ContentDetailResponseDto { item: ContentDto }`
- `ContentDto { id, title, summary, body }`

由 `kotlinx.serialization` 在反序列化时校验字段名匹配。字段不匹配会在 Retrofit 调用时直接报错，易于发现。

## 默认行为

- `CONTENT_REMOTE_MODE` 默认 `fake`，确保首次安装不发起网络请求
- `CONTENT_BASE_URL` 默认 `https://example.invalid/`（RFC 2606 保留域名）
- `AppContainer` 默认走 Fake 分支，不创建 OkHttpClient/Retrofit
- 即使通过 Gradle property 切换到 Retrofit，也需先启动 mock server 才能正确响应

## 架构边界

- `feature:content` 零改动——不依赖 mock server / BuildConfig / AppConfig
- `domain:content` 零改动——不依赖 mock server / BuildConfig
- `data:content` 零改动——DTO 已与 Mock API 对齐，无需修改
- `core:network` 零改动
- mock server 位于 `tools/`，不进入 Android source
- Mock JSON 不包含敏感信息
- 不修改 session/login / Room schema

## 后续扩展

1. **真实 dev/staging/prod 环境**：通过不同的 `CONTENT_BASE_URL` 和 `CONTENT_REMOTE_MODE` 切换
2. **productFlavors**：环境增多后考虑引入 `dev`/`staging`/`production` flavor
3. **Hilt**：将 `AppConfig` 改为 Hilt 注入，`ContentRemoteMode` 用于条件绑定
4. **secrets 插件**：接入真实 API 需要 API key 或 token 时引入
5. **Mock Server 增强**：支持 POST/PUT/DELETE、延迟模拟、错误率模拟

## 手动验证

### 1. 启动 mock server

```bash
python3 tools/mock-server/content_mock_server.py --port 8080
```

### 2. 测试 mock server（curl）

```bash
curl http://localhost:8080/contents
curl http://localhost:8080/contents/1
curl http://localhost:8080/contents/404
curl http://localhost:8080/contents/malformed
```

### 3. 构建 Retrofit 模式

```bash
./gradlew assembleDebug \
  -PCONTENT_REMOTE_MODE=retrofit \
  -PCONTENT_BASE_URL=http://10.0.2.2:8080/
```

### 4. 构建默认 Fake 模式

```bash
./gradlew assembleDebug
```

## 验证命令

```bash
./gradlew :app:testDebugUnitTest
./gradlew :data:content:test
./gradlew assembleDebug
./gradlew test
./gradlew lintDebug
```

# Content API Contract

本文档定义 Content API 的 Mock 合约，用于本地 Retrofit 模式开发和手动验证。

**当前阶段**：本地 Mock API，不接真实公网接口。

## 1. API 概览

| 方法 | 路径 | 说明 | 响应 DTO |
|---|---|---|---|
| GET | `/contents` | 获取内容列表 | `ContentListResponseDto` |
| GET | `/contents/{id}` | 获取单条内容详情 | `ContentDetailResponseDto` |

## 2. Base URL

| 环境 | Base URL | 说明 |
|---|---|---|
| 默认（fake 模式） | 不适用 | Fake 数据源不发起网络请求 |
| 本地 Mock Server（宿主机） | `http://localhost:8080/` | 直接在宿主机测试 |
| 本地 Mock Server（Android 模拟器） | `http://10.0.2.2:8080/` | 模拟器中 `10.0.2.2` 映射到宿主机 `localhost` |
| 生产环境 | 待定 | 本阶段不配置真实公网 URL |

> **重要**：Android 设备/模拟器中的 `127.0.0.1` 指向设备自身，无法访问宿主机服务。必须使用 `10.0.2.2`。

## 3. GET /contents

### 请求

```
GET /contents HTTP/1.1
Host: 10.0.2.2:8080
Accept: application/json
```

### 成功响应（200）

```json
{
  "items": [
    {
      "id": "1",
      "title": "Getting Started with Kotlin",
      "summary": "A beginner-friendly introduction to Kotlin programming language.",
      "body": "Kotlin is a modern, statically-typed programming language..."
    },
    {
      "id": "2",
      "title": "Jetpack Compose Basics",
      "summary": "Learn the fundamentals of building Android UIs with Jetpack Compose.",
      "body": "Jetpack Compose is Android's modern toolkit for building native UI..."
    },
    {
      "id": "3",
      "title": "Kotlin Coroutines Guide",
      "summary": "Understand structured concurrency in Kotlin with coroutines.",
      "body": "Coroutines are Kotlin's way of handling asynchronous programming..."
    }
  ]
}
```

### 空列表响应（200）

Mock server 支持 `/contents?empty=true` 作为手动测试入口。App 的 `ContentApiService` 不会主动请求此参数。

```json
{
  "items": []
}
```

## 4. GET /contents/{id}

### 请求

```
GET /contents/1 HTTP/1.1
Host: 10.0.2.2:8080
Accept: application/json
```

### 成功响应（200）

```json
{
  "item": {
    "id": "1",
    "title": "Getting Started with Kotlin",
    "summary": "A beginner-friendly introduction to Kotlin programming language.",
    "body": "Kotlin is a modern, statically-typed programming language..."
  }
}
```

### 404 响应

```json
{
  "error": "Content not found"
}
```

### 500 响应

```json
{
  "error": "Internal server error"
}
```

## 5. 非法 JSON 场景

`GET /contents/malformed` 返回 HTTP 200 但 body 为非法 JSON。用于测试 Retrofit 反序列化失败时的错误处理路径。

```
this is not valid json {{{
```

## 6. DTO 对应关系

### ContentDto（字段级）

| JSON 字段 | Kotlin 字段 | 类型 | 说明 |
|---|---|---|---|
| `id` | `id` | `String` | 简单安全字符串，如 "1" |
| `title` | `title` | `String` | 标题 |
| `summary` | `summary` | `String` | 摘要 |
| `body` | `body` | `String` | 正文 |

### ContentListResponseDto

| JSON 字段 | Kotlin 字段 | 类型 |
|---|---|---|
| `items` | `items` | `List<ContentDto>` |

```kotlin
@Serializable
internal data class ContentListResponseDto(
    val items: List<ContentDto>,
)
```

### ContentDetailResponseDto

| JSON 字段 | Kotlin 字段 | 类型 |
|---|---|---|
| `item` | `item` | `ContentDto` |

```kotlin
@Serializable
internal data class ContentDetailResponseDto(
    val item: ContentDto,
)
```

### ContentApiService

```kotlin
internal interface ContentApiService {
    @GET("contents")
    suspend fun getContentList(): ContentListResponseDto

    @GET("contents/{id}")
    suspend fun getContentDetail(
        @Path("id") id: String,
    ): ContentDetailResponseDto
}
```

### RetrofitContentRemoteDataSource 映射

```
Retrofit call
 → safeApiCall { apiService.getContentList() }
 → NetworkResult.Success(ContentListResponseDto)
 → .items: List<ContentDto>
 → Domain Mapper
 → List<ContentItem> (Domain Model)
```

## 7. Mock JSON 文件清单

| 文件 | 用途 | HTTP Status |
|---|---|---|
| `mock-api/content/contents.json` | 正常列表（3 条） | 200 |
| `mock-api/content/contents-empty.json` | 空列表（手动测试） | 200 |
| `mock-api/content/content-1.json` | id=1 详情 | 200 |
| `mock-api/content/content-2.json` | id=2 详情 | 200 |
| `mock-api/content/content-3.json` | id=3 详情 | 200 |
| `mock-api/content/content-404.json` | 不存在 | 404 |
| `mock-api/content/content-500.json` | 服务器错误 | 500 |
| `mock-api/content/malformed.json` | 非法 JSON | 200 |

## 8. Android 模拟器访问宿主机说明

```
┌─────────────────────────────┐
│        宿主机 (macOS)        │
│                              │
│  mock server                │
│  http://0.0.0.0:8080/       │
│  http://localhost:8080/     │
│                              │
└──────────┬──────────────────┘
           │
    10.0.2.2 (模拟器专用映射)
           │
┌──────────▼──────────────────┐
│    Android 模拟器             │
│                              │
│  App → http://10.0.2.2:8080/ │
│                              │
└──────────────────────────────┘
```

- `10.0.2.2` 是 Android 模拟器到宿主机的标准别名 IP
- `127.0.0.1` 在模拟器中指向模拟器自身，不能用于访问宿主机
- 真机需使用 USB 或 Wi-Fi 连接宿主机的局域网 IP

## 9. 安全约束

- 不提交真实公网 URL
- 不提交 token、API key、Authorization、Cookie
- Mock 数据均为示例技术文章，不含敏感信息
- Debug cleartext 仅限于 `10.0.2.2`、`localhost`、`127.0.0.1`
- Release 不允许 cleartext HTTP

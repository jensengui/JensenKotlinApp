package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.network.NetworkError
import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.dto.ContentDto
import com.example.jensenkotlinapp.domain.content.ContentQuery

/**
 * 假数据源实现，返回 25 条中文技术文章示例数据。
 *
 * 支持三种模式（由 [FakeContentMode] 控制）：
 * - Success：返回正常数据，支持关键词过滤和分页裁剪
 * - Empty：返回空列表，用于测试无数据场景
 * - Error：返回 NetworkError.Unknown，用于测试错误场景
 *
 * 此实现不依赖网络，是当前项目的默认数据源。
 */
internal class FakeContentRemoteDataSource(
    private val mode: FakeContentMode = FakeContentMode.Success,
) : ContentRemoteDataSource {
    private val sampleItems =
        listOf(
            ContentDto(
                "1",
                "Android 架构概览",
                "Jetpack 推荐的应用架构指南",
                "Android Jetpack 提供了一系列库和工具来帮助开发者构建健壮的应用程序。本文介绍 MVVM、UDF 和 Clean Architecture 等核心概念。",
            ),
            ContentDto(
                "2",
                "Kotlin 协程入门",
                "异步编程的新范式",
                "Kotlin 协程是 Kotlin 语言中处理异步操作的核心工具。与回调或 RxJava 不同，协程允许以顺序的方式编写异步代码。",
            ),
            ContentDto(
                "3",
                "Jetpack Compose 基础",
                "声明式 UI 开发实践",
                "Jetpack Compose 是 Android 的现代声明式 UI 工具包。它简化了 UI 开发流程，通过可组合函数来描述界面。",
            ),
            ContentDto("4", "Gradle 构建优化", "加速你的 Android 构建", "Gradle 构建速度直接影响开发效率。通过配置缓存、并行构建和依赖分析等技术，可以显著减少构建时间。"),
            ContentDto("5", "代码审查最佳实践", "提升团队代码质量的技巧", "有效的代码审查不仅能发现 bug，还能促进团队知识共享和技术成长。本文总结了代码审查的关键原则。"),
            ContentDto(
                "6",
                "Room 数据库入门",
                "Android 本地持久化方案",
                "Room 是 Android Jetpack 的持久化库，在 SQLite 之上提供了一个抽象层，支持编译时 SQL 验证。",
            ),
            ContentDto(
                "7",
                "Retrofit 网络请求",
                "类型安全的 HTTP 客户端",
                "Retrofit 将 HTTP API 转换为 Kotlin 接口，配合 OkHttp 和 Kotlin Serialization 实现高效网络通信。",
            ),
            ContentDto(
                "8",
                "DataStore 偏好存储",
                "替代 SharedPreferences",
                "Jetpack DataStore 提供了基于协程和 Flow 的异步数据存储方案，支持 Preferences 和 Proto 两种方式。",
            ),
            ContentDto(
                "9",
                "Navigation Compose",
                "声明式导航方案",
                "Navigation Compose 允许在 Composable 函数之间进行类型安全的导航，支持参数传递和深层链接。",
            ),
            ContentDto(
                "10",
                "Hilt 依赖注入",
                "简化 Android DI",
                "Hilt 基于 Dagger 为 Android 提供了标准化的依赖注入方案，支持 ViewModel、Activity、Fragment 等组件。",
            ),
            ContentDto(
                "11",
                "MVVM 架构模式",
                "Model-View-ViewModel",
                "MVVM 将 UI 逻辑与业务逻辑分离，ViewModel 管理 UI 状态并通过 StateFlow 驱动 Compose 重组。",
            ),
            ContentDto("12", "Kotlin Flow 入门", "响应式数据流", "Kotlin Flow 是协程库中的冷数据流，支持背压、操作符和异常处理，适用于实时数据更新场景。"),
            ContentDto(
                "13",
                "Material 3 设计",
                "Material You 适配指南",
                "Material 3 引入了动态取色、新的组件样式和自适应布局，是 Android 下一代设计语言。",
            ),
            ContentDto(
                "14",
                "Compose 性能优化",
                "减少重组和跳过",
                "理解 Compose 的重组机制、使用 remember、derivedStateOf 和 key 参数可以显著提升 UI 性能。",
            ),
            ContentDto(
                "15",
                "单元测试策略",
                "JUnit + MockK + Turbine",
                "Android 单元测试应覆盖 ViewModel、UseCase 和 Repository 层，使用 Fake 实现和 TestDispatcher。",
            ),
            ContentDto(
                "16",
                "CI/CD 流水线",
                "GitHub Actions + Gradle",
                "持续集成确保每次提交都通过测试和构建验证，配合 Gradle Build Cache 加速流水线执行。",
            ),
            ContentDto("17", "模块化架构设计", "多模块项目最佳实践", "合理的模块拆分可加速构建、隔离变更影响、强制执行依赖规则，是大型项目的架构基石。"),
            ContentDto(
                "18",
                "Kotlin 泛型与型变",
                "in / out 深入理解",
                "理解 Kotlin 的型变规则对于设计可复用的 API 和集合操作至关重要，是进阶 Kotlin 开发的基础。",
            ),
            ContentDto(
                "19",
                "Compose 动画系统",
                "过渡与手势动画",
                "Compose 提供了一套完整的动画 API，包括 animate*AsState、Transition 和 Modifier 手势检测。",
            ),
            ContentDto("20", "OkHttp 拦截器", "请求/响应拦截链", "OkHttp 拦截器可用于日志记录、请求重试、缓存控制和认证 Token 注入，是网络层的核心扩展点。"),
            ContentDto(
                "21",
                "安全性最佳实践",
                "加密与凭证管理",
                "Android 应用应使用 EncryptedSharedPreferences、Biometric 认证和网络安全配置保护用户数据。",
            ),
            ContentDto(
                "22",
                "App Startup 库",
                "延迟初始化优化",
                "App Startup 提供了一种简单高效的方式来初始化应用级组件，避免 Application.onCreate 过于臃肿。",
            ),
            ContentDto("23", "WorkManager 后台任务", "可靠的后台执行", "WorkManager 支持延迟任务和定期任务，即使在应用退出或设备重启后也能保证任务执行。"),
            ContentDto("24", "Paging 3 分页库", "大数据列表加载", "Paging 3 与 Compose 和 Room 集成，支持远程数据源、本地缓存和增量加载，适用于大数据集场景。"),
            ContentDto(
                "25",
                "Kotlin DSL 设计",
                "类型安全的构建器",
                "Kotlin DSL 利用带接收者的 lambda 和扩展函数，构建类型安全的声明式 API，如 Gradle Kotlin DSL。",
            ),
        )

    override suspend fun getContentList(query: ContentQuery): NetworkResult<List<ContentDto>> =
        when (mode) {
            FakeContentMode.Empty -> NetworkResult.Success(emptyList())
            FakeContentMode.Error ->
                NetworkResult.Error(
                    NetworkError.Unknown(message = "模拟网络错误"),
                )
            FakeContentMode.Success -> {
                val keyword = query.keyword.trim()
                val filtered =
                    if (keyword.isEmpty()) {
                        sampleItems
                    } else {
                        sampleItems.filter {
                            it.title.contains(keyword, ignoreCase = true) ||
                                it.summary.contains(keyword, ignoreCase = true)
                        }
                    }
                val offset = (query.page - 1) * query.pageSize
                val paged = filtered.drop(offset).take(query.pageSize + 1)
                NetworkResult.Success(paged)
            }
        }

    override suspend fun getContentDetail(id: String): NetworkResult<ContentDto> {
        if (mode == FakeContentMode.Error) {
            return NetworkResult.Error(NetworkError.Unknown(message = "模拟网络错误"))
        }
        return sampleItems
            .find { it.id == id }
            ?.let { NetworkResult.Success(it) }
            ?: NetworkResult.Error(NetworkError.NotFound(message = "内容不存在"))
    }
}

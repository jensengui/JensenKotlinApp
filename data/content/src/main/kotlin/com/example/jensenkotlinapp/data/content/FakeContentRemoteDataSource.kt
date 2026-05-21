package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.network.NetworkError
import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.dto.ContentDto

internal class FakeContentRemoteDataSource(
    private val mode: FakeContentMode = FakeContentMode.Success,
) : ContentRemoteDataSource {

    private val sampleItems = listOf(
        ContentDto("1", "Android 架构概览", "Jetpack 推荐的应用架构指南", "Android Jetpack 提供了一系列库和工具来帮助开发者构建健壮的应用程序。本文将介绍 MVVM、UDF 和 Clean Architecture 等核心概念。"),
        ContentDto("2", "Kotlin 协程入门", "异步编程的新范式", "Kotlin 协程是 Kotlin 语言中处理异步操作的核心工具。与回调或 RxJava 不同，协程允许以顺序的方式编写异步代码。"),
        ContentDto("3", "Jetpack Compose 基础", "声明式 UI 开发实践", "Jetpack Compose 是 Android 的现代声明式 UI 工具包。它简化了 UI 开发流程，通过可组合函数来描述界面。"),
        ContentDto("4", "Gradle 构建优化", "加速你的 Android 构建", "Gradle 构建速度直接影响开发效率。通过配置缓存、并行构建和依赖分析等技术，可以显著减少构建时间。"),
        ContentDto("5", "代码审查最佳实践", "提升团队代码质量的技巧", "有效的代码审查不仅能发现 bug，还能促进团队知识共享和技术成长。本文总结了代码审查的关键原则。"),
    )

    override suspend fun getContentList(): NetworkResult<List<ContentDto>> {
        return when (mode) {
            FakeContentMode.Empty -> NetworkResult.Success(emptyList())
            FakeContentMode.Error -> NetworkResult.Error(
                NetworkError.Unknown(message = "模拟网络错误"),
            )
            FakeContentMode.Success -> NetworkResult.Success(sampleItems)
        }
    }

    override suspend fun getContentDetail(id: String): NetworkResult<ContentDto> {
        if (mode == FakeContentMode.Error) {
            return NetworkResult.Error(NetworkError.Unknown(message = "模拟网络错误"))
        }
        return sampleItems.find { it.id == id }
            ?.let { NetworkResult.Success(it) }
            ?: NetworkResult.Error(NetworkError.NotFound(message = "内容不存在"))
    }
}

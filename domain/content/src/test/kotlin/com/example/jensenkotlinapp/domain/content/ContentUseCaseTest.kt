package com.example.jensenkotlinapp.domain.content

import com.example.jensenkotlinapp.core.common.AppResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeContentRepository : ContentRepository {
    var shouldReturnError = false
    private val sampleItems = listOf(
        ContentItem("1", "Title 1", "Summary 1", "Body 1"),
        ContentItem("2", "Title 2", "Summary 2", "Body 2"),
    )

    override suspend fun getContentList(): AppResult<List<ContentItem>> {
        return if (shouldReturnError) {
            AppResult.Error(com.example.jensenkotlinapp.core.common.AppError.Unknown("模拟错误"))
        } else {
            AppResult.Success(sampleItems)
        }
    }

    override suspend fun getContentDetail(id: String): AppResult<ContentItem> {
        return if (shouldReturnError) {
            AppResult.Error(com.example.jensenkotlinapp.core.common.AppError.Unknown("模拟错误"))
        } else {
            sampleItems.find { it.id == id }?.let { AppResult.Success(it) }
                ?: AppResult.Error(com.example.jensenkotlinapp.core.common.AppError.Unknown("未找到"))
        }
    }
}

class GetContentListUseCaseTest {

    private lateinit var repository: FakeContentRepository
    private lateinit var useCase: GetContentListUseCase

    @Before
    fun setUp() {
        repository = FakeContentRepository()
        useCase = GetContentListUseCase(repository)
    }

    @Test
    fun `invoke returns items from repository`() = runTest {
        val result = useCase()
        assertTrue(result is AppResult.Success)
        val items = (result as AppResult.Success).data
        assertEquals(2, items.size)
        assertEquals("Title 1", items[0].title)
    }

    @Test
    fun `invoke returns error from repository`() = runTest {
        repository.shouldReturnError = true
        val result = useCase()
        assertTrue(result is AppResult.Error)
    }
}

class GetContentDetailUseCaseTest {

    private lateinit var repository: FakeContentRepository
    private lateinit var useCase: GetContentDetailUseCase

    @Before
    fun setUp() {
        repository = FakeContentRepository()
        useCase = GetContentDetailUseCase(repository)
    }

    @Test
    fun `invoke returns item from repository`() = runTest {
        val result = useCase("1")
        assertTrue(result is AppResult.Success)
        val item = (result as AppResult.Success).data
        assertEquals("Title 1", item.title)
        assertEquals("Body 1", item.body)
    }

    @Test
    fun `invoke returns error from repository`() = runTest {
        repository.shouldReturnError = true
        val result = useCase("1")
        assertTrue(result is AppResult.Error)
    }
}

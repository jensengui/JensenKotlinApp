package com.example.jensenkotlinapp.feature.content

import androidx.lifecycle.SavedStateHandle
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.domain.content.ContentItem
import com.example.jensenkotlinapp.domain.content.ContentRepository
import com.example.jensenkotlinapp.domain.content.GetContentDetailUseCase
import com.example.jensenkotlinapp.domain.content.GetContentListUseCase
import com.example.jensenkotlinapp.feature.content.detail.ContentDetailUiAction
import com.example.jensenkotlinapp.feature.content.detail.ContentDetailUiState
import com.example.jensenkotlinapp.feature.content.detail.ContentDetailViewModel
import com.example.jensenkotlinapp.feature.content.list.ContentListUiAction
import com.example.jensenkotlinapp.feature.content.list.ContentListUiEffect
import com.example.jensenkotlinapp.feature.content.list.ContentListUiState
import com.example.jensenkotlinapp.feature.content.list.ContentListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private val sampleItems = listOf(
    ContentItem("1", "Title 1", "Summary 1", "Body 1"),
)

private class FakeContentRepository : ContentRepository {
    var shouldReturnError = false
    var returnEmpty = false

    override suspend fun getContentList(): AppResult<List<ContentItem>> {
        return when {
            shouldReturnError -> AppResult.Error(
                com.example.jensenkotlinapp.core.common.AppError.Unknown("模拟错误"),
            )
            returnEmpty -> AppResult.Success(emptyList())
            else -> AppResult.Success(sampleItems)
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

@OptIn(ExperimentalCoroutinesApi::class)
class ContentListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() {
        val repo = FakeContentRepository()
        val useCase = GetContentListUseCase(repo)
        val viewModel = ContentListViewModel(useCase)
        assertTrue(viewModel.uiState.value is ContentListUiState.Loading)
    }

    @Test
    fun `loads content successfully`() = runTest {
        val repo = FakeContentRepository()
        val useCase = GetContentListUseCase(repo)
        val viewModel = ContentListViewModel(useCase)
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state is ContentListUiState.Success)
        assertEquals(1, (state as ContentListUiState.Success).items.size)
        assertEquals("Title 1", state.items[0].title)
    }

    @Test
    fun `empty list shows Empty state`() = runTest {
        val repo = FakeContentRepository()
        repo.returnEmpty = true
        val useCase = GetContentListUseCase(repo)
        val viewModel = ContentListViewModel(useCase)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ContentListUiState.Empty)
    }

    @Test
    fun `error shows Error state`() = runTest {
        val repo = FakeContentRepository()
        repo.shouldReturnError = true
        val useCase = GetContentListUseCase(repo)
        val viewModel = ContentListViewModel(useCase)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ContentListUiState.Error)
    }

    @Test
    fun `retry after error loads content`() = runTest {
        val repo = FakeContentRepository()
        repo.shouldReturnError = true
        val useCase = GetContentListUseCase(repo)
        val viewModel = ContentListViewModel(useCase)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ContentListUiState.Error)

        repo.shouldReturnError = false
        viewModel.onAction(ContentListUiAction.RetryClicked)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ContentListUiState.Success)
    }

    @Test
    fun `itemClicked emits NavigateToDetail effect`() = runTest {
        val repo = FakeContentRepository()
        val useCase = GetContentListUseCase(repo)
        val viewModel = ContentListViewModel(useCase)
        advanceUntilIdle()

        viewModel.onAction(ContentListUiAction.ItemClicked("1"))
        advanceUntilIdle()

        val effect = viewModel.effect.first()
        assertTrue(effect is ContentListUiEffect.NavigateToDetail)
        assertEquals("1", (effect as ContentListUiEffect.NavigateToDetail).id)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ContentDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() {
        val repo = FakeContentRepository()
        val useCase = GetContentDetailUseCase(repo)
        val handle = SavedStateHandle(mapOf("contentId" to "1"))
        val viewModel = ContentDetailViewModel(handle, useCase)
        assertTrue(viewModel.uiState.value is ContentDetailUiState.Loading)
    }

    @Test
    fun `loads detail successfully with SavedStateHandle`() = runTest {
        val repo = FakeContentRepository()
        val useCase = GetContentDetailUseCase(repo)
        val handle = SavedStateHandle(mapOf("contentId" to "1"))
        val viewModel = ContentDetailViewModel(handle, useCase)
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state is ContentDetailUiState.Success)
        assertEquals("Title 1", (state as ContentDetailUiState.Success).item.title)
    }

    @Test
    fun `error shows Error state`() = runTest {
        val repo = FakeContentRepository()
        repo.shouldReturnError = true
        val useCase = GetContentDetailUseCase(repo)
        val handle = SavedStateHandle(mapOf("contentId" to "1"))
        val viewModel = ContentDetailViewModel(handle, useCase)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ContentDetailUiState.Error)
    }

    @Test
    fun `empty contentId in SavedStateHandle shows Error state`() = runTest {
        val repo = FakeContentRepository()
        val useCase = GetContentDetailUseCase(repo)
        val handle = SavedStateHandle()
        val viewModel = ContentDetailViewModel(handle, useCase)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ContentDetailUiState.Error)
    }

    @Test
    fun `retry after error loads detail`() = runTest {
        val repo = FakeContentRepository()
        repo.shouldReturnError = true
        val useCase = GetContentDetailUseCase(repo)
        val handle = SavedStateHandle(mapOf("contentId" to "1"))
        val viewModel = ContentDetailViewModel(handle, useCase)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ContentDetailUiState.Error)

        repo.shouldReturnError = false
        viewModel.onAction(ContentDetailUiAction.RetryClicked)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ContentDetailUiState.Success)
    }
}

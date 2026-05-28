package com.example.jensenkotlinapp.feature.home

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

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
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
    fun `initial state is correct`() {
        val viewModel = HomeViewModel()
        val state = viewModel.uiState.value
        assertEquals("Jensen Kotlin App", state.title)
        assertEquals("中大型 Android 架构样板工程", state.description)
    }

    @Test
    fun `logoutClicked emits Logout effect`() =
        runTest {
            val viewModel = HomeViewModel()
            viewModel.onAction(HomeUiAction.LogoutClicked)
            advanceUntilIdle()
            val effect = viewModel.effect.first()
            assertTrue(effect is HomeUiEffect.Logout)
        }

    @Test
    fun `state does not change after logout`() =
        runTest {
            val viewModel = HomeViewModel()
            val initialState = viewModel.uiState.value
            viewModel.onAction(HomeUiAction.LogoutClicked)
            advanceUntilIdle()
            assertEquals(initialState, viewModel.uiState.value)
        }

    @Test
    fun `openContentClicked emits OpenContent effect`() =
        runTest {
            val viewModel = HomeViewModel()
            viewModel.onAction(HomeUiAction.OpenContentClicked)
            advanceUntilIdle()
            val effect = viewModel.effect.first()
            assertTrue(effect is HomeUiEffect.OpenContent)
        }
}

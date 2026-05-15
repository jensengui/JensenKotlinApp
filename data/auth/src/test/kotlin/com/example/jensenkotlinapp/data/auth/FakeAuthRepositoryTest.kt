package com.example.jensenkotlinapp.data.auth

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAuthRepositoryTest {

    private val repository = FakeAuthRepository()

    @Test
    fun `correct credentials return success`() = runTest {
        val result = repository.login("13800138000", "123456")
        assertTrue(result is AppResult.Success)
        assertEquals("user_001", (result as AppResult.Success).data.userId)
    }

    @Test
    fun `wrong password returns business error`() = runTest {
        val result = repository.login("13800138000", "wrong")
        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).error is AppError.Business)
    }

    @Test
    fun `unknown phone returns business error`() = runTest {
        val result = repository.login("10000000000", "123456")
        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).error is AppError.Business)
    }
}

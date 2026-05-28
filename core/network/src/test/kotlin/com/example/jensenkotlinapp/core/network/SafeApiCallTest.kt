package com.example.jensenkotlinapp.core.network

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class SafeApiCallTest {
    @Test
    fun `success returns NetworkResult Success`() =
        runTest {
            val result = safeApiCall { "hello" }
            assertTrue(result is NetworkResult.Success)
            assertEquals("hello", (result as NetworkResult.Success).data)
        }

    @Test
    fun `IOException maps to NetworkUnavailable`() =
        runTest {
            val result = safeApiCall { throw IOException("network error") }
            assertTrue(result is NetworkResult.Error)
            assertTrue((result as NetworkResult.Error).error is NetworkError.NetworkUnavailable)
            assertEquals("network error", (result.error as NetworkError.NetworkUnavailable).message)
        }

    @Test
    fun `SocketTimeoutException maps to Timeout`() =
        runTest {
            val result = safeApiCall { throw SocketTimeoutException("timeout") }
            assertTrue(result is NetworkResult.Error)
            assertTrue((result as NetworkResult.Error).error is NetworkError.Timeout)
        }

    @Test
    fun `SerializationException maps to SerializationError`() =
        runTest {
            val result = safeApiCall { throw SerializationException("bad json") }
            assertTrue(result is NetworkResult.Error)
            assertTrue((result as NetworkResult.Error).error is NetworkError.SerializationError)
        }

    @Test
    fun `generic Exception maps to Unknown`() =
        runTest {
            val result = safeApiCall { throw IllegalArgumentException("unexpected") }
            assertTrue(result is NetworkResult.Error)
            assertTrue((result as NetworkResult.Error).error is NetworkError.Unknown)
        }

    @Test
    fun `IOException overrides take precedence over generic Exception`() =
        runTest {
            val result = safeApiCall { throw IOException() }
            assertTrue(result is NetworkResult.Error)
            assertTrue((result as NetworkResult.Error).error is NetworkError.NetworkUnavailable)
        }
}

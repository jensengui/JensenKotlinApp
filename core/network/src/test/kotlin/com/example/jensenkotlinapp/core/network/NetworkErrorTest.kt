package com.example.jensenkotlinapp.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkErrorTest {
    @Test
    fun `mapHttpCode 401 returns Unauthorized`() {
        val error = mapHttpCode(401, "Unauthorized")
        assertTrue(error is NetworkError.Unauthorized)
        assertEquals("Unauthorized", error.message)
    }

    @Test
    fun `mapHttpCode 403 returns Forbidden`() {
        val error = mapHttpCode(403, "Forbidden")
        assertTrue(error is NetworkError.Forbidden)
    }

    @Test
    fun `mapHttpCode 404 returns NotFound`() {
        val error = mapHttpCode(404, "Not Found")
        assertTrue(error is NetworkError.NotFound)
    }

    @Test
    fun `mapHttpCode 500 returns ServerError with code`() {
        val error = mapHttpCode(500, "Internal Server Error")
        assertTrue(error is NetworkError.ServerError)
        assertEquals(500, (error as NetworkError.ServerError).code)
    }

    @Test
    fun `mapHttpCode 503 returns ServerError`() {
        val error = mapHttpCode(503, "Service Unavailable")
        assertTrue(error is NetworkError.ServerError)
        assertEquals(503, (error as NetworkError.ServerError).code)
    }

    @Test
    fun `mapHttpCode 418 returns Unknown`() {
        val error = mapHttpCode(418, "I'm a teapot")
        assertTrue(error is NetworkError.Unknown)
    }

    @Test
    fun `NetworkError subclasses carry message`() {
        val errors: List<NetworkError> =
            listOf(
                NetworkError.NetworkUnavailable("no network"),
                NetworkError.Timeout("timeout"),
                NetworkError.Unauthorized("auth failed"),
                NetworkError.Forbidden("forbidden"),
                NetworkError.NotFound("not found"),
                NetworkError.ServerError(500, "server error"),
                NetworkError.SerializationError("bad json"),
                NetworkError.Unknown("unknown"),
            )
        errors.forEach { error ->
            assertTrue(error.message.isNotBlank())
        }
    }
}

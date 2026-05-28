package com.example.jensenkotlinapp.core.network

import com.example.jensenkotlinapp.core.network.interceptor.SensitiveHeaderInterceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SensitiveHeaderInterceptorTest {
    private val mockWebServer = MockWebServer()

    @Before
    fun setUp() {
        mockWebServer.start()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `Cookie header is removed from outgoing request`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(SensitiveHeaderInterceptor())
                .build()

        val request =
            Request
                .Builder()
                .url(mockWebServer.url("/test"))
                .header("Cookie", "session=abc123")
                .build()

        client.newCall(request).execute().close()

        val recorded = mockWebServer.takeRequest()
        assertNull("Cookie header should be removed", recorded.getHeader("Cookie"))
    }

    @Test
    fun `Set-Cookie header is removed from outgoing request`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(SensitiveHeaderInterceptor())
                .build()

        val request =
            Request
                .Builder()
                .url(mockWebServer.url("/test"))
                .header("Set-Cookie", "session=abc123")
                .build()

        client.newCall(request).execute().close()

        val recorded = mockWebServer.takeRequest()
        assertNull("Set-Cookie header should be removed", recorded.getHeader("Set-Cookie"))
    }

    @Test
    fun `normal headers pass through`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(SensitiveHeaderInterceptor())
                .build()

        val request =
            Request
                .Builder()
                .url(mockWebServer.url("/test"))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .build()

        client.newCall(request).execute().close()

        val recorded = mockWebServer.takeRequest()
        assertEquals("application/json", recorded.getHeader("Accept"))
        assertEquals("application/json", recorded.getHeader("Content-Type"))
    }

    @Test
    fun `Authorization header passes through`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(SensitiveHeaderInterceptor())
                .build()

        val request =
            Request
                .Builder()
                .url(mockWebServer.url("/test"))
                .header("Authorization", "Bearer some-token")
                .build()

        client.newCall(request).execute().close()

        val recorded = mockWebServer.takeRequest()
        assertEquals("Bearer some-token", recorded.getHeader("Authorization"))
    }

    @Test
    fun `default OkHttpClient has SensitiveHeaderInterceptor`() {
        val client = OkHttpClientFactory.create()
        // Verify the client is built without error
        // The interceptor is tested via the delegation chain
        val hasSensitiveInterceptor =
            client.interceptors.any {
                it is SensitiveHeaderInterceptor
            }
        assertEquals(true, hasSensitiveInterceptor)
    }
}

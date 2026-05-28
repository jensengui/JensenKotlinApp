package com.example.jensenkotlinapp.core.network

import com.example.jensenkotlinapp.core.network.interceptor.AuthorizationHeaderInterceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthorizationHeaderInterceptorTest {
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
    fun `null token does not add Authorization header`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(AuthorizationHeaderInterceptor { null })
                .build()

        val request =
            Request
                .Builder()
                .url(mockWebServer.url("/test"))
                .build()

        client.newCall(request).execute().close()

        val recorded = mockWebServer.takeRequest()
        assertNull(recorded.getHeader("Authorization"))
    }

    @Test
    fun `blank token does not add Authorization header`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(AuthorizationHeaderInterceptor { "  " })
                .build()

        val request =
            Request
                .Builder()
                .url(mockWebServer.url("/test"))
                .build()

        client.newCall(request).execute().close()

        val recorded = mockWebServer.takeRequest()
        assertNull(recorded.getHeader("Authorization"))
    }

    @Test
    fun `valid token adds Bearer Authorization header`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(AuthorizationHeaderInterceptor { "test-token" })
                .build()

        val request =
            Request
                .Builder()
                .url(mockWebServer.url("/test"))
                .build()

        client.newCall(request).execute().close()

        val recorded = mockWebServer.takeRequest()
        assertEquals("Bearer test-token", recorded.getHeader("Authorization"))
    }

    @Test
    fun `existing Authorization header is overwritten`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(AuthorizationHeaderInterceptor { "new-token" })
                .build()

        val request =
            Request
                .Builder()
                .url(mockWebServer.url("/test"))
                .header("Authorization", "Bearer old-token")
                .build()

        client.newCall(request).execute().close()

        val recorded = mockWebServer.takeRequest()
        assertEquals("Bearer new-token", recorded.getHeader("Authorization"))
    }
}

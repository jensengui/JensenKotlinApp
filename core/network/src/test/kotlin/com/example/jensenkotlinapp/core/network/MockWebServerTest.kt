package com.example.jensenkotlinapp.core.network

import com.example.jensenkotlinapp.core.network.mock.TestApiService
import com.example.jensenkotlinapp.core.network.mock.TestResponse
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MockWebServerTest {
    private val mockWebServer = MockWebServer()
    private lateinit var api: TestApiService

    @Before
    fun setUp() {
        mockWebServer.start()
        val okHttpClient = OkHttpClientFactory.create()
        val retrofit =
            RetrofitFactory.create(
                baseUrl = mockWebServer.url("/").toString(),
                okHttpClient = okHttpClient,
            )
        api = retrofit.create(TestApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `200 with valid JSON returns Success`() =
        runTest {
            mockWebServer.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setBody("""{"id":"1","name":"test"}"""),
            )

            val result = safeApiCall { api.getTest() }
            assertTrue(result is NetworkResult.Success)
            assertEquals("1", (result as NetworkResult.Success).data.id)
            assertEquals("test", result.data.name)
        }

    @Test
    fun `401 response returns Unauthorized`() =
        runTest {
            mockWebServer.enqueue(
                MockResponse().setResponseCode(401),
            )

            val result = safeApiCall { api.getTest() }
            assertTrue(result is NetworkResult.Error)
            assertTrue((result as NetworkResult.Error).error is NetworkError.Unauthorized)
        }

    @Test
    fun `500 response returns ServerError`() =
        runTest {
            mockWebServer.enqueue(
                MockResponse().setResponseCode(500),
            )

            val result = safeApiCall { api.getTest() }
            assertTrue(result is NetworkResult.Error)
            val error = (result as NetworkResult.Error).error as NetworkError.ServerError
            assertEquals(500, error.code)
        }

    @Test
    fun `200 with malformed JSON returns SerializationError`() =
        runTest {
            mockWebServer.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setBody("{invalid}"),
            )

            val result = safeApiCall { api.getTest() }
            assertTrue(result is NetworkResult.Error)
            assertTrue((result as NetworkResult.Error).error is NetworkError.SerializationError)
        }

    @Test
    fun `POST request succeeds with valid JSON`() =
        runTest {
            mockWebServer.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setBody("""{"id":"2","name":"posted"}"""),
            )

            val result = safeApiCall { api.postTest(TestResponse("2", "posted")) }
            assertTrue(result is NetworkResult.Success)
            assertEquals("posted", (result as NetworkResult.Success).data.name)
        }

    @Test
    fun `404 response returns NotFound`() =
        runTest {
            mockWebServer.enqueue(
                MockResponse().setResponseCode(404),
            )

            val result = safeApiCall { api.getTest() }
            assertTrue(result is NetworkResult.Error)
            assertTrue((result as NetworkResult.Error).error is NetworkError.NotFound)
        }
}

package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.network.NetworkError
import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.core.network.RetrofitFactory
import com.example.jensenkotlinapp.data.content.remote.ContentApiService
import com.example.jensenkotlinapp.data.content.remote.RetrofitContentRemoteDataSource
import com.example.jensenkotlinapp.domain.content.ContentQuery
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RetrofitContentRemoteDataSourceTest {
    private lateinit var mockWebServer: MockWebServer

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    private fun createDataSource(): ContentRemoteDataSource {
        val retrofit =
            RetrofitFactory.create(
                baseUrl = mockWebServer.url("/").toString(),
            )
        val apiService = retrofit.create(ContentApiService::class.java)
        return RetrofitContentRemoteDataSource(apiService)
    }

    @Test
    fun `getContentList returns Success on 200 with valid JSON`() =
        runTest {
            val json =
                """
                {
                    "items": [
                        {"id": "1", "title": "Title", "summary": "Summary", "body": "Body"}
                    ]
                }
                """.trimIndent()
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

            val dataSource = createDataSource()
            val result = dataSource.getContentList(ContentQuery())

            assertTrue(result is NetworkResult.Success)
            val items = (result as NetworkResult.Success).data
            assertEquals(1, items.size)
            assertEquals("1", items[0].id)
            assertEquals("Title", items[0].title)
        }

    @Test
    fun `getContentList returns Success with empty list on 200 and empty items`() =
        runTest {
            val json = """{"items": []}"""
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

            val dataSource = createDataSource()
            val result = dataSource.getContentList(ContentQuery())

            assertTrue(result is NetworkResult.Success)
            val items = (result as NetworkResult.Success).data
            assertTrue(items.isEmpty())
        }

    @Test
    fun `getContentList returns ServerError on 500`() =
        runTest {
            mockWebServer.enqueue(MockResponse().setResponseCode(500))

            val dataSource = createDataSource()
            val result = dataSource.getContentList(ContentQuery())

            assertTrue(result is NetworkResult.Error)
            val error = (result as NetworkResult.Error).error
            assertTrue(error is NetworkError.ServerError)
            assertEquals(500, (error as NetworkError.ServerError).code)
        }

    @Test
    fun `getContentList returns SerializationError on malformed JSON`() =
        runTest {
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("not json"))

            val dataSource = createDataSource()
            val result = dataSource.getContentList(ContentQuery())

            assertTrue(result is NetworkResult.Error)
            val error = (result as NetworkResult.Error).error
            assertTrue(
                "Expected SerializationError but got ${error::class.simpleName}",
                error is NetworkError.SerializationError,
            )
        }

    @Test
    fun `getContentDetail returns Success on 200 with valid JSON`() =
        runTest {
            val json =
                """
                {
                    "item": {"id": "1", "title": "Title", "summary": "Summary", "body": "Body"}
                }
                """.trimIndent()
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

            val dataSource = createDataSource()
            val result = dataSource.getContentDetail("1")

            assertTrue(result is NetworkResult.Success)
            val item = (result as NetworkResult.Success).data
            assertEquals("1", item.id)
            assertEquals("Title", item.title)
        }

    @Test
    fun `getContentDetail returns NotFound on 404`() =
        runTest {
            mockWebServer.enqueue(MockResponse().setResponseCode(404))

            val dataSource = createDataSource()
            val result = dataSource.getContentDetail("non_existent")

            assertTrue(result is NetworkResult.Error)
            val error = (result as NetworkResult.Error).error
            assertTrue("Expected NotFound but got ${error::class.simpleName}", error is NetworkError.NotFound)
        }

    @Test
    fun `getContentDetail returns SerializationError on malformed JSON`() =
        runTest {
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("{broken"))

            val dataSource = createDataSource()
            val result = dataSource.getContentDetail("1")

            assertTrue(result is NetworkResult.Error)
            val error = (result as NetworkResult.Error).error
            assertTrue(
                "Expected SerializationError but got ${error::class.simpleName}",
                error is NetworkError.SerializationError,
            )
        }
}

class RetrofitContentRepositoryIntegrationTest {
    private lateinit var mockWebServer: MockWebServer

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    private fun createRepository(): ContentRepositoryImpl {
        val retrofit =
            RetrofitFactory.create(
                baseUrl = mockWebServer.url("/").toString(),
            )
        val apiService = retrofit.create(ContentApiService::class.java)
        val remoteDataSource = RetrofitContentRemoteDataSource(apiService)
        return ContentRepositoryImpl(remoteDataSource, FakeContentLocalDataSource())
    }

    @Test
    fun `repository returns AppResult Success with Retrofit data source`() =
        runTest {
            val json =
                """
                {
                    "items": [
                        {"id": "1", "title": "T", "summary": "S", "body": "B"}
                    ]
                }
                """.trimIndent()
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

            val repo = createRepository()
            val result = repo.getContentList(ContentQuery())

            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            assertEquals(1, page.items.size)
            assertEquals("T", page.items[0].title)
        }

    @Test
    fun `repository returns AppResult Error with Retrofit data source on 404`() =
        runTest {
            mockWebServer.enqueue(MockResponse().setResponseCode(404))

            val repo = createRepository()
            val result = repo.getContentDetail("missing")

            assertTrue(result is AppResult.Error)
            val error = (result as AppResult.Error).error
            assertTrue("Expected AppError.NotFound but got ${error::class.simpleName}", error is AppError.NotFound)
        }
}

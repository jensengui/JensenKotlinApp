package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.database.entity.ContentEntity
import com.example.jensenkotlinapp.core.network.NetworkError
import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.dto.ContentDto
import com.example.jensenkotlinapp.data.content.mapper.toAppError
import com.example.jensenkotlinapp.data.content.mapper.toDomain
import com.example.jensenkotlinapp.data.content.mapper.toEntity
import com.example.jensenkotlinapp.domain.content.ContentItem
import com.example.jensenkotlinapp.domain.content.ContentQuery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentMapperTest {
    @Test
    fun `ContentDto toDomain maps all fields`() {
        val dto = ContentDto("1", "Title", "Summary", "Body")
        val domain = dto.toDomain()
        assertEquals("1", domain.id)
        assertEquals("Title", domain.title)
        assertEquals("Summary", domain.summary)
        assertEquals("Body", domain.body)
    }

    @Test
    fun `List ContentDto toDomain maps all items`() {
        val items =
            listOf(
                ContentDto("1", "A", "Sa", "Ba"),
                ContentDto("2", "B", "Sb", "Bb"),
            )
        val domain = items.toDomain()
        assertEquals(2, domain.size)
        assertTrue(domain.all { it is ContentItem })
    }
}

class NetworkErrorMapperTest {
    @Test
    fun `NetworkUnavailable maps to AppError Network`() {
        val error = NetworkError.NetworkUnavailable("no network")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Network)
        assertEquals("no network", appError.message)
    }

    @Test
    fun `Timeout maps to AppError Network`() {
        val error = NetworkError.Timeout("timeout")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Network)
    }

    @Test
    fun `Forbidden maps to AppError Forbidden`() {
        val error = NetworkError.Forbidden("forbidden")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Forbidden)
    }

    @Test
    fun `NotFound maps to AppError NotFound`() {
        val error = NetworkError.NotFound("not found")
        val appError = error.toAppError()
        assertTrue(appError is AppError.NotFound)
    }

    @Test
    fun `Unauthorized maps to AppError Unauthorized`() {
        val error = NetworkError.Unauthorized("unauthorized")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Unauthorized)
    }

    @Test
    fun `ServerError maps to AppError Server with code`() {
        val error = NetworkError.ServerError(500, "server error")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Server)
        assertEquals(500, (appError as AppError.Server).code)
    }

    @Test
    fun `Unknown maps to AppError Unknown`() {
        val error = NetworkError.Unknown("unknown")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Unknown)
    }

    @Test
    fun `SerializationError maps to AppError Serialization`() {
        val error = NetworkError.SerializationError("bad json")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Serialization)
    }
}

class FakeContentRemoteDataSourceTest {
    @Test
    fun `Success mode returns items`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val result = source.getContentList(ContentQuery())
            assertTrue(result is NetworkResult.Success)
            val items = (result as NetworkResult.Success).data
            assertTrue(items.isNotEmpty())
        }

    @Test
    fun `Empty mode returns empty list`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Empty)
            val result = source.getContentList(ContentQuery())
            assertTrue(result is NetworkResult.Success)
            val items = (result as NetworkResult.Success).data
            assertTrue(items.isEmpty())
        }

    @Test
    fun `Error mode returns error`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val result = source.getContentList(ContentQuery())
            assertTrue(result is NetworkResult.Error)
        }

    @Test
    fun `Error mode returns error for detail`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val result = source.getContentDetail("1")
            assertTrue(result is NetworkResult.Error)
        }

    @Test
    fun `Success mode detail returns item`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val result = source.getContentDetail("1")
            assertTrue(result is NetworkResult.Success)
        }

    @Test
    fun `Success mode detail returns Not Found for missing id`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val result = source.getContentDetail("non_existent")
            assertTrue(result is NetworkResult.Error)
            val error = (result as NetworkResult.Error).error
            assertTrue(error is NetworkError.NotFound)
        }

    @Test
    fun `getContentList filters by keyword`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val result = source.getContentList(ContentQuery(keyword = "协程"))
            assertTrue(result is NetworkResult.Success)
            val items = (result as NetworkResult.Success).data
            assertTrue(items.isNotEmpty())
            assertTrue(items.all { it.title.contains("协程") || it.summary.contains("协程") })
        }

    @Test
    fun `getContentList paginates with pageSize plus one`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val result = source.getContentList(ContentQuery(page = 1, pageSize = 5))
            assertTrue(result is NetworkResult.Success)
            val items = (result as NetworkResult.Success).data
            assertTrue(items.size <= 6) // pageSize + 1 probe
        }
}

class ContentRepositoryImplTest {
    private val emptyCache = FakeContentLocalDataSource()

    @Test
    fun `getContentList returns page from remote`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentList(ContentQuery())
            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            assertTrue(page.items.isNotEmpty())
            assertEquals("Android 架构概览", page.items[0].title)
        }

    @Test
    fun `getContentList returns empty page from remote`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Empty)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentList(ContentQuery())
            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            assertTrue(page.items.isEmpty())
        }

    @Test
    fun `getContentList returns error when remote fails and cache empty`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentList(ContentQuery())
            assertTrue(result is AppResult.Error)
        }

    @Test
    fun `getContentList reports hasMore correctly`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentList(ContentQuery(pageSize = 3))
            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            // Fake has 25 items, requesting 3 → get 4 (pageSize+1), so hasMore should be true
            assertTrue(page.hasMore)
            assertEquals(3, page.items.size)
        }

    @Test
    fun `getContentDetail returns item from remote`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentDetail("1")
            assertTrue(result is AppResult.Success)
            val item = (result as AppResult.Success).data
            assertEquals("Android 架构概览", item.title)
        }

    @Test
    fun `getContentDetail returns error for missing id from remote`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentDetail("non_existent")
            assertTrue(result is AppResult.Error)
            val error = (result as AppResult.Error).error
            assertTrue(error is AppError.NotFound)
        }

    @Test
    fun `getContentDetail returns error on remote error and cache empty`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentDetail("1")
            assertTrue(result is AppResult.Error)
        }

    // --- Cache strategy tests ---

    @Test
    fun `remote list success writes page items to cache`() =
        runTest {
            val cache = FakeContentLocalDataSource()
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val repo = ContentRepositoryImpl(source, cache)
            repo.getContentList(ContentQuery(pageSize = 5))
            val cached = cache.getContentList(keyword = "", limit = 100, offset = 0)
            assertTrue(cached.isNotEmpty())
            // Only pageSize items written, never the probe
            assertTrue(cached.size <= 5)
        }

    @Test
    fun `remote detail success writes item to cache`() =
        runTest {
            val cache = FakeContentLocalDataSource()
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val repo = ContentRepositoryImpl(source, cache)
            repo.getContentDetail("1")
            val cached = cache.getContentById("1")
            assertNotNull(cached)
            assertEquals("Android 架构概览", cached?.title)
        }

    @Test
    fun `remote list error falls back to cached items`() =
        runTest {
            val cache = FakeContentLocalDataSource()
            cache.replaceContents(
                listOf(ContentEntity("1", "Cached Title", "S", "B", 100L)),
            )
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val repo = ContentRepositoryImpl(source, cache)
            val result = repo.getContentList(ContentQuery())
            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            assertEquals("Cached Title", page.items[0].title)
        }

    @Test
    fun `remote detail error falls back to cached item`() =
        runTest {
            val cache = FakeContentLocalDataSource()
            cache.upsertContent(ContentEntity("1", "Cached Title", "S", "B", 100L))
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val repo = ContentRepositoryImpl(source, cache)
            val result = repo.getContentDetail("1")
            assertTrue(result is AppResult.Success)
            assertEquals("Cached Title", (result as AppResult.Success).data.title)
        }

    @Test
    fun `remote list error with empty cache returns error`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentList(ContentQuery())
            assertTrue(result is AppResult.Error)
        }

    @Test
    fun `remote detail error with empty cache returns error`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentDetail("1")
            assertTrue(result is AppResult.Error)
        }

    @Test
    fun `cache fallback supports keyword filter`() =
        runTest {
            val cache = FakeContentLocalDataSource()
            cache.replaceContents(
                listOf(
                    ContentEntity("1", "Android Guide", "Summary", "Body", 100L),
                    ContentEntity("2", "Kotlin Guide", "Summary", "Body", 200L),
                ),
            )
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val repo = ContentRepositoryImpl(source, cache)
            val result = repo.getContentList(ContentQuery(keyword = "Kotlin"))
            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            assertEquals(1, page.items.size)
            assertEquals("Kotlin Guide", page.items[0].title)
        }

    @Test
    fun `cache fallback paginates correctly`() =
        runTest {
            val cache = FakeContentLocalDataSource()
            val entities =
                (1..10).map { i ->
                    ContentEntity("$i", "Title $i", "Summary $i", "Body $i", i * 100L)
                }
            cache.replaceContents(entities)
            val source = FakeContentRemoteDataSource(FakeContentMode.Error)
            val repo = ContentRepositoryImpl(source, cache)
            val result = repo.getContentList(ContentQuery(page = 2, pageSize = 3))
            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            assertEquals(2, page.page)
            assertEquals(3, page.items.size)
        }

    @Test
    fun `getContentList returns correct page number`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentList(ContentQuery(page = 3, pageSize = 5))
            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            assertEquals(3, page.page)
            assertEquals(5, page.pageSize)
        }

    @Test
    fun `empty keyword search returns all items`() =
        runTest {
            val source = FakeContentRemoteDataSource(FakeContentMode.Success)
            val repo = ContentRepositoryImpl(source, emptyCache)
            val result = repo.getContentList(ContentQuery(keyword = "  "))
            assertTrue(result is AppResult.Success)
            val page = (result as AppResult.Success).data
            assertTrue(page.items.isNotEmpty())
        }
}

class ContentEntityMapperTest {
    @Test
    fun `ContentDto toEntity maps all fields and sets updatedAt`() {
        val dto = ContentDto("1", "Title", "Summary", "Body")
        val entity = dto.toEntity(updatedAt = 1000L)
        assertEquals("1", entity.id)
        assertEquals("Title", entity.title)
        assertEquals("Summary", entity.summary)
        assertEquals("Body", entity.body)
        assertEquals(1000L, entity.updatedAt)
    }

    @Test
    fun `ContentEntity toDomain maps all fields`() {
        val entity = ContentEntity("1", "Title", "Summary", "Body", updatedAt = 1000L)
        val item = entity.toDomain()
        assertEquals("1", item.id)
        assertEquals("Title", item.title)
        assertEquals("Summary", item.summary)
        assertEquals("Body", item.body)
    }
}

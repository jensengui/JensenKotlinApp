package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.common.AppError
import com.example.jensenkotlinapp.core.common.AppResult
import com.example.jensenkotlinapp.core.network.NetworkError
import com.example.jensenkotlinapp.core.network.NetworkResult
import com.example.jensenkotlinapp.data.content.dto.ContentDto
import com.example.jensenkotlinapp.data.content.mapper.toAppError
import com.example.jensenkotlinapp.data.content.mapper.toDomain
import com.example.jensenkotlinapp.domain.content.ContentItem
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
        val items = listOf(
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
    fun `Forbidden maps to AppError Server 403`() {
        val error = NetworkError.Forbidden("forbidden")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Server)
        assertEquals(403, (appError as AppError.Server).code)
    }

    @Test
    fun `NotFound maps to AppError Server 404`() {
        val error = NetworkError.NotFound("not found")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Server)
        assertEquals(404, (appError as AppError.Server).code)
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
    fun `SerializationError maps to AppError Unknown`() {
        val error = NetworkError.SerializationError("bad json")
        val appError = error.toAppError()
        assertTrue(appError is AppError.Unknown)
    }
}

class FakeContentRemoteDataSourceTest {

    @Test
    fun `Success mode returns items`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Success)
        val result = source.getContentList()
        assertTrue(result is NetworkResult.Success)
        val items = (result as NetworkResult.Success).data
        assertTrue(items.isNotEmpty())
    }

    @Test
    fun `Empty mode returns empty list`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Empty)
        val result = source.getContentList()
        assertTrue(result is NetworkResult.Success)
        val items = (result as NetworkResult.Success).data
        assertTrue(items.isEmpty())
    }

    @Test
    fun `Error mode returns error`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Error)
        val result = source.getContentList()
        assertTrue(result is NetworkResult.Error)
    }

    @Test
    fun `Error mode returns error for detail`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Error)
        val result = source.getContentDetail("1")
        assertTrue(result is NetworkResult.Error)
    }

    @Test
    fun `Success mode detail returns item`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Success)
        val result = source.getContentDetail("1")
        assertTrue(result is NetworkResult.Success)
    }

    @Test
    fun `Success mode detail returns Not Found for missing id`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Success)
        val result = source.getContentDetail("non_existent")
        assertTrue(result is NetworkResult.Error)
        val error = (result as NetworkResult.Error).error
        assertTrue(error is NetworkError.NotFound)
    }
}

class ContentRepositoryImplTest {

    @Test
    fun `getContentList returns items`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Success)
        val repo = ContentRepositoryImpl(source)
        val result = repo.getContentList()
        assertTrue(result is AppResult.Success)
        val items = (result as AppResult.Success).data
        assertTrue(items.isNotEmpty())
        assertEquals("Android 架构概览", items[0].title)
    }

    @Test
    fun `getContentList returns empty list`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Empty)
        val repo = ContentRepositoryImpl(source)
        val result = repo.getContentList()
        assertTrue(result is AppResult.Success)
        val items = (result as AppResult.Success).data
        assertTrue(items.isEmpty())
    }

    @Test
    fun `getContentList returns error`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Error)
        val repo = ContentRepositoryImpl(source)
        val result = repo.getContentList()
        assertTrue(result is AppResult.Error)
    }

    @Test
    fun `getContentDetail returns item`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Success)
        val repo = ContentRepositoryImpl(source)
        val result = repo.getContentDetail("1")
        assertTrue(result is AppResult.Success)
        val item = (result as AppResult.Success).data
        assertEquals("Android 架构概览", item.title)
    }

    @Test
    fun `getContentDetail returns error for missing id`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Success)
        val repo = ContentRepositoryImpl(source)
        val result = repo.getContentDetail("non_existent")
        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.Server)
        assertEquals(404, (error as AppError.Server).code)
    }

    @Test
    fun `getContentDetail returns error on data source error`() = runTest {
        val source = FakeContentRemoteDataSource(FakeContentMode.Error)
        val repo = ContentRepositoryImpl(source)
        val result = repo.getContentDetail("1")
        assertTrue(result is AppResult.Error)
    }
}

package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.database.dao.ContentDao
import com.example.jensenkotlinapp.data.content.local.RoomContentLocalDataSource
import com.example.jensenkotlinapp.data.content.remote.ContentApiService
import com.example.jensenkotlinapp.data.content.remote.RetrofitContentRemoteDataSource
import com.example.jensenkotlinapp.domain.content.ContentRepository
import retrofit2.Retrofit

object ContentDataSourceFactory {

    fun createFakeRepository(contentDao: ContentDao): ContentRepository {
        val remote = FakeContentRemoteDataSource(FakeContentMode.Success)
        val local = RoomContentLocalDataSource(contentDao)
        return ContentRepositoryImpl(remote, local)
    }

    fun createRetrofitRepository(
        retrofit: Retrofit,
        contentDao: ContentDao,
    ): ContentRepository {
        val apiService = retrofit.create(ContentApiService::class.java)
        val remote = RetrofitContentRemoteDataSource(apiService)
        val local = RoomContentLocalDataSource(contentDao)
        return ContentRepositoryImpl(remote, local)
    }
}

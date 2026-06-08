package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.core.database.dao.ContentDao
import com.example.jensenkotlinapp.data.content.local.RoomContentLocalDataSource
import com.example.jensenkotlinapp.data.content.remote.ContentApiService
import com.example.jensenkotlinapp.data.content.remote.RetrofitContentRemoteDataSource
import com.example.jensenkotlinapp.domain.content.ContentRepository
import retrofit2.Retrofit

/**
 * 内容数据仓储工厂，根据模式创建 Fake 或 Retrofit 实现。
 *
 * [createFakeRepository]：使用 FakeContentRemoteDataSource，无需网络，
 * 适用于 Demo 和本地开发。
 * [createRetrofitRepository]：使用 RetrofitContentRemoteDataSource +
 * ContentApiService，需真实后端或 Mock Server。
 *
 * 两个方法均注入 RoomContentLocalDataSource 作为缓存层。
 */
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

package com.example.jensenkotlinapp.data.content

import com.example.jensenkotlinapp.data.content.remote.ContentApiService
import com.example.jensenkotlinapp.data.content.remote.RetrofitContentRemoteDataSource
import com.example.jensenkotlinapp.domain.content.ContentRepository
import retrofit2.Retrofit

object ContentDataSourceFactory {

    fun createFakeRepository(mode: FakeContentMode = FakeContentMode.Success): ContentRepository {
        val dataSource = FakeContentRemoteDataSource(mode)
        return ContentRepositoryImpl(dataSource)
    }

    fun createRetrofitRepository(retrofit: Retrofit): ContentRepository {
        val apiService = retrofit.create(ContentApiService::class.java)
        val dataSource = RetrofitContentRemoteDataSource(apiService)
        return ContentRepositoryImpl(dataSource)
    }
}

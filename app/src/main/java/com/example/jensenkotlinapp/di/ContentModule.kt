package com.example.jensenkotlinapp.di

import com.example.jensenkotlinapp.config.AppConfig
import com.example.jensenkotlinapp.config.ContentRemoteMode
import com.example.jensenkotlinapp.core.database.dao.ContentDao
import com.example.jensenkotlinapp.core.network.OkHttpClientFactory
import com.example.jensenkotlinapp.core.network.RetrofitFactory
import com.example.jensenkotlinapp.data.content.ContentDataSourceFactory
import com.example.jensenkotlinapp.domain.content.ContentRepository
import com.example.jensenkotlinapp.domain.content.GetContentDetailUseCase
import com.example.jensenkotlinapp.domain.content.GetContentListUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ContentModule {
    @Provides
    @Singleton
    fun provideContentRepository(
        appConfig: AppConfig,
        contentDao: ContentDao,
    ): ContentRepository =
        when (appConfig.contentRemoteMode) {
            ContentRemoteMode.Fake ->
                ContentDataSourceFactory.createFakeRepository(
                    contentDao = contentDao,
                )
            ContentRemoteMode.Retrofit -> {
                val okHttpClient = OkHttpClientFactory.create()
                val retrofit =
                    RetrofitFactory.create(
                        baseUrl = appConfig.contentBaseUrl,
                        okHttpClient = okHttpClient,
                    )
                ContentDataSourceFactory.createRetrofitRepository(
                    retrofit = retrofit,
                    contentDao = contentDao,
                )
            }
        }

    @Provides
    @Singleton
    fun provideGetContentListUseCase(repo: ContentRepository): GetContentListUseCase = GetContentListUseCase(repo)

    @Provides
    @Singleton
    fun provideGetContentDetailUseCase(repo: ContentRepository): GetContentDetailUseCase = GetContentDetailUseCase(repo)
}

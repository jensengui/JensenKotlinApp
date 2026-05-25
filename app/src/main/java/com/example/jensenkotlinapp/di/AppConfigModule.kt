package com.example.jensenkotlinapp.di

import com.example.jensenkotlinapp.config.AppConfig
import com.example.jensenkotlinapp.config.AppConfigProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppConfigModule {

    @Provides
    @Singleton
    fun provideAppConfig(): AppConfig = AppConfigProvider.fromBuildConfig()
}

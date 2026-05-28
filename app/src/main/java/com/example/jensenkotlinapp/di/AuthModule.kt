package com.example.jensenkotlinapp.di

import com.example.jensenkotlinapp.data.auth.FakeAuthRepository
import com.example.jensenkotlinapp.domain.auth.AuthRepository
import com.example.jensenkotlinapp.domain.auth.LoginUseCase
import com.example.jensenkotlinapp.domain.auth.RefreshTokenUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideAuthRepository(): AuthRepository = FakeAuthRepository()

    @Provides
    @Singleton
    fun provideLoginUseCase(repo: AuthRepository): LoginUseCase = LoginUseCase(repo)

    @Provides
    @Singleton
    fun provideRefreshTokenUseCase(repo: AuthRepository): RefreshTokenUseCase =
        RefreshTokenUseCase(repo)
}

package com.example.jensenkotlinapp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.jensenkotlinapp.core.datastore.appPreferencesDataStore
import com.example.jensenkotlinapp.core.security.SecureTokenStorage
import com.example.jensenkotlinapp.data.session.SessionRepositoryImpl
import com.example.jensenkotlinapp.domain.session.ClearSessionUseCase
import com.example.jensenkotlinapp.domain.session.MarkLoggedInUseCase
import com.example.jensenkotlinapp.domain.session.ObserveSessionUseCase
import com.example.jensenkotlinapp.domain.session.SessionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SessionModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.appPreferencesDataStore

    @Provides
    @Singleton
    fun provideSessionRepository(
        tokenStorage: SecureTokenStorage,
    ): SessionRepository = SessionRepositoryImpl(tokenStorage)

    @Provides
    @Singleton
    fun provideObserveSessionUseCase(repo: SessionRepository): ObserveSessionUseCase =
        ObserveSessionUseCase(repo)

    @Provides
    @Singleton
    fun provideMarkLoggedInUseCase(repo: SessionRepository): MarkLoggedInUseCase =
        MarkLoggedInUseCase(repo)

    @Provides
    @Singleton
    fun provideClearSessionUseCase(repo: SessionRepository): ClearSessionUseCase =
        ClearSessionUseCase(repo)
}

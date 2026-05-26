package com.example.jensenkotlinapp.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.jensenkotlinapp.core.security.DataStoreTokenStorage
import com.example.jensenkotlinapp.core.security.SecureTokenStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideSecureTokenStorage(
        dataStore: DataStore<Preferences>,
    ): SecureTokenStorage = DataStoreTokenStorage(dataStore)
}

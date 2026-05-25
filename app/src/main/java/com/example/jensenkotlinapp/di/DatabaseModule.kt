package com.example.jensenkotlinapp.di

import android.content.Context
import com.example.jensenkotlinapp.core.database.DatabaseProvider
import com.example.jensenkotlinapp.core.database.JensenDatabase
import com.example.jensenkotlinapp.core.database.dao.ContentDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): JensenDatabase =
        DatabaseProvider.create(context)

    @Provides
    fun provideContentDao(database: JensenDatabase): ContentDao =
        database.contentDao()
}

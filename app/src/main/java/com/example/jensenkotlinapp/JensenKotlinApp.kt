package com.example.jensenkotlinapp

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.jensenkotlinapp.core.datastore.appPreferencesDataStore
import com.example.jensenkotlinapp.data.auth.FakeAuthRepository
import com.example.jensenkotlinapp.data.content.ContentRepositoryImpl
import com.example.jensenkotlinapp.data.content.FakeContentMode
import com.example.jensenkotlinapp.data.content.FakeContentRemoteDataSource
import com.example.jensenkotlinapp.data.session.SessionRepositoryImpl
import com.example.jensenkotlinapp.domain.auth.LoginUseCase
import com.example.jensenkotlinapp.domain.content.ContentRepository
import com.example.jensenkotlinapp.domain.content.GetContentDetailUseCase
import com.example.jensenkotlinapp.domain.content.GetContentListUseCase
import com.example.jensenkotlinapp.domain.session.ClearSessionUseCase
import com.example.jensenkotlinapp.domain.session.MarkLoggedInUseCase
import com.example.jensenkotlinapp.domain.session.ObserveSessionUseCase
import com.example.jensenkotlinapp.domain.session.SessionRepository

class JensenKotlinApp : Application() {

    val container: AppContainer by lazy { AppContainer() }

    inner class AppContainer {
        val dataStore: DataStore<Preferences> = this@JensenKotlinApp.appPreferencesDataStore

        val sessionRepository: SessionRepository = SessionRepositoryImpl(dataStore)
        val observeSessionUseCase = ObserveSessionUseCase(sessionRepository)
        val markLoggedInUseCase = MarkLoggedInUseCase(sessionRepository)
        val clearSessionUseCase = ClearSessionUseCase(sessionRepository)

        val authRepository = FakeAuthRepository()
        val loginUseCase = LoginUseCase(authRepository)

        val contentRemoteDataSource = FakeContentRemoteDataSource(mode = FakeContentMode.Success)
        val contentRepository: ContentRepository = ContentRepositoryImpl(contentRemoteDataSource)
        val getContentListUseCase = GetContentListUseCase(contentRepository)
        val getContentDetailUseCase = GetContentDetailUseCase(contentRepository)
    }
}

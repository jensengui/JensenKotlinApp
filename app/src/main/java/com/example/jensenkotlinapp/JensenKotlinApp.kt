package com.example.jensenkotlinapp

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.jensenkotlinapp.core.datastore.appPreferencesDataStore
import com.example.jensenkotlinapp.data.auth.FakeAuthRepository
import com.example.jensenkotlinapp.config.AppConfigProvider
import com.example.jensenkotlinapp.config.ContentRemoteMode
import com.example.jensenkotlinapp.core.database.DatabaseProvider
import com.example.jensenkotlinapp.core.network.OkHttpClientFactory
import com.example.jensenkotlinapp.core.network.RetrofitFactory
import com.example.jensenkotlinapp.data.content.ContentDataSourceFactory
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

        private val appConfig = AppConfigProvider.fromBuildConfig()

        val database = DatabaseProvider.create(this@JensenKotlinApp)
        val contentDao = database.contentDao()
        val contentRepository: ContentRepository = createContentRepository()
        val getContentListUseCase = GetContentListUseCase(contentRepository)
        val getContentDetailUseCase = GetContentDetailUseCase(contentRepository)

        private fun createContentRepository(): ContentRepository {
            return when (appConfig.contentRemoteMode) {
                ContentRemoteMode.Fake -> ContentDataSourceFactory.createFakeRepository(
                    contentDao = contentDao,
                )
                ContentRemoteMode.Retrofit -> {
                    val okHttpClient = OkHttpClientFactory.create()
                    val retrofit = RetrofitFactory.create(
                        baseUrl = appConfig.contentBaseUrl,
                        okHttpClient = okHttpClient,
                    )
                    ContentDataSourceFactory.createRetrofitRepository(
                        retrofit = retrofit,
                        contentDao = contentDao,
                    )
                }
            }
        }
    }
}

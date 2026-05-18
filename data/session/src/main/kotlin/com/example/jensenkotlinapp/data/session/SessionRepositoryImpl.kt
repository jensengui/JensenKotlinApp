package com.example.jensenkotlinapp.data.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.jensenkotlinapp.domain.session.SessionRepository
import com.example.jensenkotlinapp.domain.session.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : SessionRepository {

    override fun observeSession(): Flow<SessionState> {
        return dataStore.data.map { preferences ->
            SessionState(
                isLoggedIn = preferences[SessionKeys.IS_LOGGED_IN] ?: false,
            )
        }
    }

    override suspend fun markLoggedIn() {
        dataStore.edit { preferences ->
            preferences[SessionKeys.IS_LOGGED_IN] = true
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(SessionKeys.IS_LOGGED_IN)
        }
    }
}

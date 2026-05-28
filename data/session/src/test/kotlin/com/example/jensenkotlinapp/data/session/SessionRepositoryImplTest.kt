package com.example.jensenkotlinapp.data.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.example.jensenkotlinapp.core.model.AuthToken
import com.example.jensenkotlinapp.core.security.DataStoreTokenStorage
import com.example.jensenkotlinapp.core.security.SecureTokenStorage
import com.example.jensenkotlinapp.domain.session.SessionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class SessionRepositoryImplTest {
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var tokenStorage: SecureTokenStorage
    private lateinit var repository: SessionRepositoryImpl
    private lateinit var tempDir: File

    private val fixedNow = 1000000000000L
    private val validToken = AuthToken("access", "refresh", fixedNow + 3600_000L) // expires in 1h
    private val expiredToken = AuthToken("access", "refresh", fixedNow - 1L) // already expired
    private val fixedClock: () -> Long = { fixedNow }

    @Before
    fun setUp() {
        tempDir = createTempDir("session_test")
        dataStore =
            PreferenceDataStoreFactory.create(
                produceFile = { tempDir.resolve("test.preferences_pb") },
            )
        tokenStorage = DataStoreTokenStorage(dataStore)
        repository = SessionRepositoryImpl(tokenStorage, clock = fixedClock)
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `initial state is not logged in`() =
        runTest {
            val state = repository.observeSession().first()
            assertFalse(state.isLoggedIn)
            assertEquals(SessionStatus.LoggedOut, state.status)
        }

    @Test
    fun `valid token gives isLoggedIn true`() =
        runTest {
            repository.markLoggedIn(validToken)
            val state = repository.observeSession().first()
            assertTrue(state.isLoggedIn)
            assertTrue(state.hasValidToken)
            assertEquals(SessionStatus.LoggedIn, state.status)
        }

    @Test
    fun `expired token gives isLoggedIn false`() =
        runTest {
            repository.markLoggedIn(expiredToken)
            val state = repository.observeSession().first()
            assertFalse(state.isLoggedIn)
            assertFalse(state.hasValidToken)
            assertEquals(SessionStatus.Expired, state.status)
        }

    @Test
    fun `clearSession removes token and gives isLoggedIn false`() =
        runTest {
            repository.markLoggedIn(validToken)
            repository.clearSession()
            val state = repository.observeSession().first()
            assertFalse(state.isLoggedIn)
            assertEquals(SessionStatus.LoggedOut, state.status)
            assertNull(tokenStorage.observeToken().first())
        }

    @Test
    fun `clearSession on fresh session stays false`() =
        runTest {
            repository.clearSession()
            val state = repository.observeSession().first()
            assertFalse(state.isLoggedIn)
            assertEquals(SessionStatus.LoggedOut, state.status)
        }

    @Test
    fun `new instance reads persisted token from DataStore`() =
        runTest {
            tokenStorage.saveToken(validToken)
            val newRepo = SessionRepositoryImpl(DataStoreTokenStorage(dataStore), clock = fixedClock)
            val state = newRepo.observeSession().first()
            assertTrue(state.isLoggedIn)
            assertEquals(SessionStatus.LoggedIn, state.status)
        }

    @Test
    fun `token expiring right now gives isLoggedIn false`() =
        runTest {
            val exactlyNow = AuthToken("access", "refresh", fixedNow)
            repository.markLoggedIn(exactlyNow)
            val state = repository.observeSession().first()
            assertFalse(state.isLoggedIn)
            assertEquals(SessionStatus.Expired, state.status)
        }
}

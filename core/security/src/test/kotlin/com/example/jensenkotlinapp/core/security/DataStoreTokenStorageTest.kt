package com.example.jensenkotlinapp.core.security

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.jensenkotlinapp.core.model.AuthToken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.File

class DataStoreTokenStorageTest {
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var storage: DataStoreTokenStorage
    private lateinit var tempDir: File

    @Before
    fun setUp() {
        tempDir = createTempDir("security_test")
        dataStore =
            PreferenceDataStoreFactory.create(
                produceFile = { tempDir.resolve("test.preferences_pb") },
            )
        storage = DataStoreTokenStorage(dataStore)
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `observeToken emits null initially`() =
        runTest {
            assertNull(storage.observeToken().first())
        }

    @Test
    fun `saveToken then observeToken emits token`() =
        runTest {
            val token =
                AuthToken(
                    accessToken = "access-123",
                    refreshToken = "refresh-456",
                    expiresAtEpochMillis = 2000000000000L,
                )
            storage.saveToken(token)
            val emitted = storage.observeToken().first()
            assertNotNull(emitted)
            assertEquals("access-123", emitted?.accessToken)
            assertEquals("refresh-456", emitted?.refreshToken)
            assertEquals(2000000000000L, emitted?.expiresAtEpochMillis)
        }

    @Test
    fun `clearToken after saveToken emits null`() =
        runTest {
            val token = AuthToken("access-123", "refresh-456", 2000000000000L)
            storage.saveToken(token)
            storage.clearToken()
            assertNull(storage.observeToken().first())
        }

    @Test
    fun `saveToken overwrites previous token`() =
        runTest {
            storage.saveToken(AuthToken("old-access", "old-refresh", 1000L))
            storage.saveToken(AuthToken("new-access", "new-refresh", 2000L))
            val emitted = storage.observeToken().first()
            assertEquals("new-access", emitted?.accessToken)
            assertEquals("new-refresh", emitted?.refreshToken)
            assertEquals(2000L, emitted?.expiresAtEpochMillis)
        }

    @Test
    fun `partial token fields emits null — missing accessToken`() =
        runTest {
            // Write partial data directly via the same dataStore: only refreshToken and expiresAt, no accessToken
            dataStore.edit { prefs ->
                prefs[DataStoreTokenStorage.KEY_REFRESH_TOKEN] = "only-refresh"
                prefs[DataStoreTokenStorage.KEY_EXPIRES_AT] = 1000L
            }
            val emitted = storage.observeToken().first()
            assertNull(emitted)
        }

    @Test
    fun `partial token fields emits null — blank accessToken`() =
        runTest {
            storage.saveToken(AuthToken("ok", "ok", 1L))
            // Now save a token with blank accessToken — should clear via saveToken
            storage.saveToken(AuthToken("  ", "ok", 1L))
            assertNull(storage.observeToken().first())
        }

    @Test
    fun `partial token fields emits null — blank refreshToken`() =
        runTest {
            storage.saveToken(AuthToken("ok", "ok", 1L))
            storage.saveToken(AuthToken("ok", "", 1L))
            assertNull(storage.observeToken().first())
        }

    @Test
    fun `partial token fields emits null — missing expiresAt`() =
        runTest {
            dataStore.edit { prefs ->
                prefs[DataStoreTokenStorage.KEY_ACCESS_TOKEN] = "has-access"
                prefs[DataStoreTokenStorage.KEY_REFRESH_TOKEN] = "has-refresh"
                prefs.remove(DataStoreTokenStorage.KEY_EXPIRES_AT)
            }
            assertNull(storage.observeToken().first())
        }

    @Test
    fun `blank accessToken on saveToken triggers clearToken`() =
        runTest {
            storage.saveToken(AuthToken("ok", "ok", 1L))
            assertNotNull(storage.observeToken().first())
            storage.saveToken(AuthToken("  ", "ok", 1L))
            assertNull(storage.observeToken().first())
        }

    @Test
    fun `blank refreshToken on saveToken triggers clearToken`() =
        runTest {
            storage.saveToken(AuthToken("ok", "ok", 1L))
            assertNotNull(storage.observeToken().first())
            storage.saveToken(AuthToken("ok", "  ", 1L))
            assertNull(storage.observeToken().first())
        }
}

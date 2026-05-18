package com.example.jensenkotlinapp.data.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class SessionRepositoryImplTest {

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: SessionRepositoryImpl
    private lateinit var tempDir: File

    @Before
    fun setUp() {
        tempDir = createTempDir("datastore_test")
        dataStore = PreferenceDataStoreFactory.create(
            produceFile = { tempDir.resolve("test.preferences_pb") },
        )
        repository = SessionRepositoryImpl(dataStore)
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `initial state is not logged in`() = runTest {
        val state = repository.observeSession().first()
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun `markLoggedIn sets isLoggedIn to true`() = runTest {
        repository.markLoggedIn()
        val state = repository.observeSession().first()
        assertTrue(state.isLoggedIn)
    }

    @Test
    fun `clearSession resets isLoggedIn to false`() = runTest {
        repository.markLoggedIn()
        repository.clearSession()
        val state = repository.observeSession().first()
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun `clearSession on fresh session stays false`() = runTest {
        repository.clearSession()
        val state = repository.observeSession().first()
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun `observeSession emits updated state after markLoggedIn`() = runTest {
        assertEquals(false, repository.observeSession().first().isLoggedIn)
        repository.markLoggedIn()
        assertEquals(true, repository.observeSession().first().isLoggedIn)
    }

    @Test
    fun `observeSession emits updated state after clearSession`() = runTest {
        repository.markLoggedIn()
        assertEquals(true, repository.observeSession().first().isLoggedIn)
        repository.clearSession()
        assertEquals(false, repository.observeSession().first().isLoggedIn)
    }

    @Test
    fun `DataStore key isolation - other keys do not affect session`() = runTest {
        dataStore.edit { prefs ->
            prefs[booleanPreferencesKey("other_key")] = true
        }
        assertEquals(false, repository.observeSession().first().isLoggedIn)
        repository.markLoggedIn()
        assertEquals(true, repository.observeSession().first().isLoggedIn)
    }

    @Test
    fun `new instance reads persisted state from DataStore`() = runTest {
        repository.markLoggedIn()
        val newRepo = SessionRepositoryImpl(dataStore)
        assertTrue(newRepo.observeSession().first().isLoggedIn)
    }
}

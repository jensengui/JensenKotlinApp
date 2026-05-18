package com.example.jensenkotlinapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {

    @Test
    fun `initial state is not logged in`() {
        val sessionManager = SessionManager()
        assertFalse(sessionManager.isLoggedIn)
    }

    @Test
    fun `markLoggedIn sets isLoggedIn to true`() {
        val sessionManager = SessionManager()
        sessionManager.markLoggedIn()
        assertTrue(sessionManager.isLoggedIn)
    }

    @Test
    fun `clearSession resets isLoggedIn to false`() {
        val sessionManager = SessionManager()
        sessionManager.markLoggedIn()
        sessionManager.clearSession()
        assertFalse(sessionManager.isLoggedIn)
    }

    @Test
    fun `clearSession on fresh session stays false`() {
        val sessionManager = SessionManager()
        sessionManager.clearSession()
        assertFalse(sessionManager.isLoggedIn)
    }

    @Test
    fun `markLoggedIn called multiple times stays true`() {
        val sessionManager = SessionManager()
        sessionManager.markLoggedIn()
        sessionManager.markLoggedIn()
        assertTrue(sessionManager.isLoggedIn)
    }
}

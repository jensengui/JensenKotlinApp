package com.example.jensenkotlinapp.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class AppRouteTest {

    @Test
    fun `login route is login`() {
        assertEquals("login", AppRoute.Login.route)
    }

    @Test
    fun `home route is home`() {
        assertEquals("home", AppRoute.Home.route)
    }
}

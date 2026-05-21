package com.example.jensenkotlinapp.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test
    fun `contentList route is content`() {
        assertEquals("content", AppRoute.ContentList.route)
    }

    @Test
    fun `contentDetail route contains contentId parameter`() {
        val route = AppRoute.ContentDetail.route
        assertEquals("content/{contentId}", route)
        assertTrue(route.contains("{contentId}"))
    }

    @Test
    fun `contentDetail createRoute generates correct path`() {
        val route = AppRoute.ContentDetail.createRoute("sample_001")
        assertEquals("content/sample_001", route)
    }
}

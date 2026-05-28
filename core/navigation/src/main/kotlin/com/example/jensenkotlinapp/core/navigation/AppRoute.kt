package com.example.jensenkotlinapp.core.navigation

/**
 * Central route definitions used by [NavHost][andriodx.navigation.compose.NavHost].
 *
 * Each constant is the route string used in `composable(route = ...)`.
 */
sealed class AppRoute(
    val route: String,
) {
    object Login : AppRoute("login")

    object Home : AppRoute("home")

    object ContentList : AppRoute("content")

    object ContentDetail : AppRoute("content/{contentId}") {
        const val ARG_CONTENT_ID = "contentId"

        fun createRoute(contentId: String): String = "content/$contentId"
    }
}

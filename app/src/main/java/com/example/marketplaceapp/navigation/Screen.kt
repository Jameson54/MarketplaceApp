package com.example.marketplaceapp.navigation

import android.net.Uri
import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Screen(val route: String) {

    data object Login : Screen("login")

    data object Home : Screen("home/{$ARG_USER_ID}") {
        fun createRoute(userId: Long) = "home/$userId"
        val arguments = listOf(userIdArgument())
    }

    data object Listings : Screen("listings/{$ARG_USER_ID}") {
        fun createRoute(userId: Long) = "listings/$userId"
        val arguments = listOf(userIdArgument())
    }

    data object Create : Screen("create/{$ARG_USER_ID}") {
        fun createRoute(userId: Long) = "create/$userId"
        val arguments = listOf(userIdArgument())
    }

    data object Profile : Screen("profile/{$ARG_USER_ID}") {
        fun createRoute(userId: Long) = "profile/$userId"
        val arguments = listOf(userIdArgument())
    }

    data object EditProfile : Screen("edit_profile/{$ARG_USER_ID}") {
        fun createRoute(userId: Long) = "edit_profile/$userId"
        val arguments = listOf(userIdArgument())
    }

    data object Chat : Screen("chat/{$ARG_USER_ID}?$ARG_SERVERS={$ARG_SERVERS}") {
        fun createRoute(userId: Long, servers: String) =
            "chat/$userId?$ARG_SERVERS=${Uri.encode(servers)}"
        val arguments = listOf(
            userIdArgument(),
            navArgument(ARG_SERVERS) {
                type = NavType.StringType
                defaultValue = ""
            }
        )
    }

    data object Settings : Screen("settings/{$ARG_USER_ID}") {
        fun createRoute(userId: Long) = "settings/$userId"
        val arguments = listOf(userIdArgument())
    }

    companion object {
        const val ARG_USER_ID = "userId"
        const val ARG_SERVERS = "servers"

        // defaultValue = 0L позволяет безопасно использовать Screen.Home.route как startDestination в NavHost
        private fun userIdArgument() =
            navArgument(ARG_USER_ID) {
                type = NavType.LongType
                defaultValue = 0L
            }

        fun matches(route: String?, screen: Screen): Boolean {
            if (route == null) return false
            val base = screen.route.substringBefore('?').substringBefore('{')
            return route.startsWith(base)
        }
    }
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val route: (Long) -> String
)

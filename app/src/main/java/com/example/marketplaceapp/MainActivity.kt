package com.example.marketplaceapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.marketplaceapp.auth.LoginScreen
import com.example.marketplaceapp.chat.ChatScreen
import com.example.marketplaceapp.create.CreateScreen
import com.example.marketplaceapp.home.HomeScreen
import com.example.marketplaceapp.listings.ListingsScreen
import com.example.marketplaceapp.navigation.BottomNavItem
import com.example.marketplaceapp.navigation.Screen
import com.example.marketplaceapp.profile.EditProfileScreen
import com.example.marketplaceapp.profile.ProfileScreen
import com.example.marketplaceapp.session.SessionEvent
import com.example.marketplaceapp.session.SessionViewModel
import com.example.marketplaceapp.settings.SettingsScreen
import com.example.marketplaceapp.ui.theme.MarketplaceAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MarketplaceAppTheme {
                RootNavigation()
            }
        }
    }
}

@Composable
fun RootNavigation(
    viewModel: SessionViewModel = viewModel(factory = run {
        val app = LocalContext.current.applicationContext as MarketplaceApplication
        viewModelFactory {
            initializer {
                SessionViewModel(app.container.sessionRepository, app.container.userRepository)
            }
        }
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userId = uiState.userId

    when {
        uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        userId == null -> LoginScreen(
            onLoginSuccess = { id, nick, userServers ->
                viewModel.onEvent(SessionEvent.LoginSuccess(id, nick, userServers))
            }
        )

        else -> AppNavigation(
            userId = userId,
            nickname = uiState.nickname,
            servers = uiState.servers,
            onLogout = { viewModel.onEvent(SessionEvent.Logout) }
        )
    }
}

@Composable
fun AppNavigation(
    userId: Long,
    nickname: String,
    servers: String,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // 5 основных разделов по гайдлайнам Material 3; Настройки доступны из Профиля
    val navItems = listOf(
        BottomNavItem(Screen.Home, "Главная") { Screen.Home.createRoute(it) },
        BottomNavItem(Screen.Listings, "Каталог") { Screen.Listings.createRoute(it) },
        BottomNavItem(Screen.Create, "Создать") { Screen.Create.createRoute(it) },
        BottomNavItem(Screen.Chat, "Чат") { Screen.Chat.createRoute(it, servers) },
        BottomNavItem(Screen.Profile, "Профиль") { Screen.Profile.createRoute(it) }
    )

    val showBottomBar = !Screen.matches(currentRoute, Screen.EditProfile) &&
        !Screen.matches(currentRoute, Screen.Settings)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = Screen.matches(currentRoute, item.screen),
                            onClick = {
                                navController.navigate(item.route(userId)) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.screen.toIcon(), contentDescription = item.label) },
                            label = { Text(item.label, maxLines = 1) },
                            alwaysShowLabel = true
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(
                route = Screen.Home.route,
                arguments = Screen.Home.arguments
            ) { entry ->
                HomeScreen(userId = entry.argumentId(userId))
            }

            composable(
                route = Screen.Listings.route,
                arguments = Screen.Listings.arguments
            ) { entry ->
                ListingsScreen(userId = entry.argumentId(userId))
            }

            composable(
                route = Screen.Create.route,
                arguments = Screen.Create.arguments
            ) { entry ->
                CreateScreen(
                    userId = entry.argumentId(userId),
                    onSuccess = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Chat.route,
                arguments = Screen.Chat.arguments
            ) { entry ->
                val chatServers = entry.arguments?.getString(Screen.ARG_SERVERS)
                    ?.takeIf { it.isNotBlank() }
                    ?.let { Uri.decode(it) }
                    ?: servers
                ChatScreen(
                    userId = entry.argumentId(userId),
                    servers = chatServers,
                    nickname = nickname,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Profile.route,
                arguments = Screen.Profile.arguments
            ) { entry ->
                ProfileScreen(
                    userId = entry.argumentId(userId),
                    onEditClick = {
                        navController.navigate(Screen.EditProfile.createRoute(userId))
                    },
                    onSettingsClick = {
                        navController.navigate(Screen.Settings.createRoute(userId))
                    },
                    onChatClick = {
                        navController.navigate(Screen.Chat.createRoute(userId, servers))
                    },
                    onLogout = onLogout
                )
            }

            composable(
                route = Screen.EditProfile.route,
                arguments = Screen.EditProfile.arguments
            ) { entry ->
                EditProfileScreen(
                    userId = entry.argumentId(userId),
                    onSuccess = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Settings.route,
                arguments = Screen.Settings.arguments
            ) { entry ->
                SettingsScreen(
                    userId = entry.argumentId(userId),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun androidx.navigation.NavBackStackEntry.argumentId(fallback: Long): Long =
    arguments?.getLong(Screen.ARG_USER_ID)?.takeIf { it > 0 } ?: fallback

@Composable
private fun Screen.toIcon() = when (this) {
    Screen.Home -> Icons.Default.Home
    Screen.Listings -> Icons.AutoMirrored.Filled.List
    Screen.Create -> Icons.Default.Add
    Screen.Chat -> Icons.Default.Email
    Screen.Profile -> Icons.Default.Person
    Screen.Settings -> Icons.Default.Settings
    Screen.EditProfile, Screen.Login -> Icons.Default.Home
}

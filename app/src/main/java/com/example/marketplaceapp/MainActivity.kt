package com.example.marketplaceapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.example.marketplaceapp.ui.icons.AppIcons
import com.example.marketplaceapp.ui.theme.*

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
            CircularProgressIndicator(strokeWidth = 2.5.dp, color = BrandGold)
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

    val navItems = listOf(
        BottomNavItem(Screen.Home, stringResource(R.string.nav_home)) { Screen.Home.createRoute(it) },
        BottomNavItem(Screen.Listings, stringResource(R.string.nav_catalog)) { Screen.Listings.createRoute(it) },
        BottomNavItem(Screen.Create, stringResource(R.string.nav_create)) { Screen.Create.createRoute(it) },
        BottomNavItem(Screen.Chat, stringResource(R.string.nav_chat)) { Screen.Chat.createRoute(it, servers) },
        BottomNavItem(Screen.Profile, stringResource(R.string.nav_profile)) { Screen.Profile.createRoute(it) }
    )

    val showBottomBar = !Screen.matches(currentRoute, Screen.EditProfile) &&
        !Screen.matches(currentRoute, Screen.Settings)

    Scaffold(
        containerColor = ObsidianBg,
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = CarbonBorder)
                    NavigationBar(
                        containerColor = CarbonSurface,
                        tonalElevation = 0.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = Screen.matches(currentRoute, item.screen)
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route(userId)) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.screen.toIcon(),
                                        contentDescription = item.label,
                                        modifier = Modifier.size(21.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        ),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrandGold,
                                    selectedTextColor = BrandGold,
                                    indicatorColor = BrandGoldTint,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                alwaysShowLabel = true
                            )
                        }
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

private fun Screen.toIcon() = when (this) {
    Screen.Home -> AppIcons.Home
    Screen.Listings -> AppIcons.Catalog
    Screen.Create -> AppIcons.Add
    Screen.Chat -> AppIcons.Chat
    Screen.Profile -> AppIcons.Profile
    Screen.Settings -> AppIcons.Settings
    Screen.EditProfile, Screen.Login -> AppIcons.Home
}

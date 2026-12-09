package com.example.savora.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navArgument
import com.example.savora.AppContainer
import com.example.savora.ui.detail.DetailScreen
import com.example.savora.ui.favorites.FavoritesScreen
import com.example.savora.ui.home.HomeScreen
import com.example.savora.ui.settings.SettingsScreen

private data class Tab(val route: Route, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Route.Home, "Home", Icons.Default.Home),
    Tab(Route.Favorites, "Favorites", Icons.Default.Favorite),
    Tab(Route.Settings, "Settings", Icons.Default.Settings)
)

@Composable
fun AppNavigation(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBar = tabs.any { it.route.path == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route.path,
                            onClick = {
                                navController.navigate(tab.route.path) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Route.Home.path,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding())
        ) {
            composable(Route.Home.path) {
                HomeScreen(
                    viewModel = viewModel(factory = homeFactory(container)),
                    onMealClick = { navController.navigate(Route.Detail.create(it)) }
                )
            }
            composable(Route.Favorites.path) {
                FavoritesScreen(
                    viewModel = viewModel(factory = favoritesFactory(container)),
                    onMealClick = { navController.navigate(Route.Detail.create(it)) }
                )
            }
            composable(Route.Settings.path) {
                SettingsScreen(viewModel = viewModel(factory = settingsFactory(container)))
            }
            composable(
                route = Route.Detail.path,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) {
                DetailScreen(
                    viewModel = viewModel(factory = detailFactory(container)),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

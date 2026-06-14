package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.ui.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    private val clonerViewModel: ClonerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true) {
                AppScaffold(viewModel = clonerViewModel)
            }
        }
    }
}

sealed class NavigationItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : NavigationItem("home", "হোম", Icons.Default.Home)
    object InstalledApps : NavigationItem("apps", "অ্যাপস", Icons.Default.Apps)
    object CloneManager : NavigationItem("manager", "ক্লোন", Icons.Default.Dns)
    object MediaPreview : NavigationItem("media", "মিডিয়া", Icons.Default.Movie)
    object Settings : NavigationItem("settings", "সেটিংস", Icons.Default.Settings)
    object About : NavigationItem("about", "প্রজেক্ট", Icons.Default.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(viewModel: ClonerViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigationItems = listOf(
        NavigationItem.Home,
        NavigationItem.InstalledApps,
        NavigationItem.CloneManager,
        NavigationItem.MediaPreview,
        NavigationItem.Settings,
        NavigationItem.About
    )

    // Hide navigation bar when running inside an immersive sandbox emulator simulator
    val runningApp by viewModel.activeCloningApp.collectAsState()
    val shouldShowNavBar = runningApp == null

    Scaffold(
        topBar = {
            if (shouldShowNavBar) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (currentRoute) {
                                NavigationItem.Home.route -> "App Cloner Home"
                                NavigationItem.InstalledApps.route -> "Installed Apps"
                                NavigationItem.CloneManager.route -> "Clone Manager"
                                NavigationItem.MediaPreview.route -> "Bypass Video Portal"
                                NavigationItem.Settings.route -> "System Settings"
                                NavigationItem.About.route -> "About Project"
                                else -> "App Cloner"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextLight,
                            fontSize = 18.sp
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = CardBg
                    )
                )
            }
        },
        bottomBar = {
            if (shouldShowNavBar) {
                NavigationBar(
                    containerColor = CardBg,
                    tonalElevation = 8.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    navigationItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentNeoBlue,
                                selectedTextColor = AccentNeoBlue,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = Color(0xFF1E293B)
                            ),
                            modifier = Modifier.testTag("nav_btn_${item.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavigationItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavigationItem.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToApps = { navController.navigate(NavigationItem.InstalledApps.route) },
                    onNavigateToMedia = { navController.navigate(NavigationItem.MediaPreview.route) },
                    onNavigateToClones = { navController.navigate(NavigationItem.CloneManager.route) }
                )
            }
            composable(NavigationItem.InstalledApps.route) {
                InstalledAppsScreen(
                    viewModel = viewModel,
                    onNavigateToClones = { navController.navigate(NavigationItem.CloneManager.route) }
                )
            }
            composable(NavigationItem.CloneManager.route) {
                CloneManagerScreen(
                    viewModel = viewModel,
                    onNavigateToMedia = { navController.navigate(NavigationItem.MediaPreview.route) }
                )
            }
            composable(NavigationItem.MediaPreview.route) {
                MediaPreviewScreen(
                    viewModel = viewModel
                )
            }
            composable(NavigationItem.Settings.route) {
                SettingsScreen(
                    viewModel = viewModel
                )
            }
            composable(NavigationItem.About.route) {
                AboutScreen()
            }
        }
    }
}

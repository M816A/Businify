package com.example.businify

import android.app.Application
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import com.example.businify.data.repository.ThemeMode
import com.example.businify.ui.screens.*
import com.example.businify.ui.screens.auth.LoginScreen
import com.example.businify.ui.screens.auth.SignUpScreen
import com.example.businify.ui.theme.BusinifyTheme
import com.example.businify.viewmodel.AuthViewModel
import com.example.businify.viewmodel.AuthViewModelFactory
import com.example.businify.viewmodel.SettingsViewModel
import com.example.businify.viewmodel.SettingsViewModelFactory

// ... (Screen sealed class remains the same)
sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Idea : Screen("idea", "Idea", Icons.Default.AddCircle)
    object MyPlans : Screen("my_plans", "My Plans", Icons.Default.List)
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Analytics)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

val mainScreens = listOf(
    Screen.Idea,
    Screen.MyPlans,
    Screen.Dashboard,
    Screen.Settings
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun BusinifyApp(application: Application) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(application))
    val themeMode by settingsViewModel.themeMode.collectAsState()

    BusinifyTheme(
        darkTheme = when (themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
        }
    ) {
        val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
        val authState by authViewModel.uiState.collectAsState()

        Crossfade(targetState = authState.currentUser != null, label = "auth_state_animation") { isLoggedIn ->
            if (isLoggedIn) {
                MainAppScreen(application)
            } else {
                AuthFlow()
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthFlow() {
    val navController = rememberAnimatedNavController()
    AnimatedNavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(navController) }
        composable("signup") { SignUpScreen(navController) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun MainAppScreen(application: Application) {
    val navController = rememberAnimatedNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                mainScreens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.route?.startsWith(screen.route) == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        AnimatedNavHost(
            navController = navController,
            startDestination = Screen.Idea.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(300)) + slideInHorizontally(initialOffsetX = { 300 }) },
            exitTransition = { fadeOut(animationSpec = tween(300)) + slideOutHorizontally(targetOffsetX = { -300 }) },
            popEnterTransition = { fadeIn(animationSpec = tween(300)) + slideInHorizontally(initialOffsetX = { -300 }) },
            popExitTransition = { fadeOut(animationSpec = tween(300)) + slideOutHorizontally(targetOffsetX = { 300 }) }
        ) {
            composable(Screen.Idea.route) { IdeaInputScreen(navController) }
            composable(Screen.MyPlans.route) { MyPlansScreen(navController) }
            composable(Screen.Dashboard.route) { AnalyticsDashboard(navController) }
            composable(Screen.Settings.route) { SettingsScreen(navController, application) }

            composable("plan_detail/{planId}") { backStackEntry ->
                val planId = backStackEntry.arguments?.getString("planId") ?: ""
                PlanDetailScreen(navController, planId)
            }
            composable("feasibility/{planId}") {
                FeasibilityScreen(navController)
            }
        }
    }
}

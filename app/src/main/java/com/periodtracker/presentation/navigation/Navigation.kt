package com.periodtracker.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.periodtracker.ads.AdManager
import com.periodtracker.analytics.AnalyticsManager
import com.periodtracker.domain.model.UserPreferences
import com.periodtracker.presentation.ui.screens.period.*

sealed class Screen(val route: String) {
    data object Calendar : Screen("calendar")
    data object Log : Screen("log")
    data object Insights : Screen("insights")
    data object Settings : Screen("settings")
}

@Composable
fun PeriodTrackerNavHost(
    navController: NavHostController,
    adManager: AdManager,
    analyticsManager: AnalyticsManager,
    preferences: UserPreferences,
    startDestination: String = Screen.Calendar.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    AppLockGate {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    listOf(
                        Triple(Screen.Calendar.route, Icons.Default.CalendarMonth, "Calendar"),
                        Triple(Screen.Log.route, Icons.Default.Edit, "Log"),
                        Triple(Screen.Insights.route, Icons.Default.Insights, "Insights"),
                        Triple(Screen.Settings.route, Icons.Default.Settings, "Settings")
                    ).forEach { (route, icon, label) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, null) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(navController, startDestination, Modifier.padding(padding)) {
                composable(Screen.Calendar.route) { CalendarScreen() }
                composable(Screen.Log.route) { LogPeriodScreen() }
                composable(Screen.Insights.route) { InsightsScreen() }
                composable(Screen.Settings.route) { PeriodSettingsScreen() }
            }
        }
    }
}

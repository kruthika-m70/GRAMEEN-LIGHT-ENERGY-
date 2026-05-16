package com.grameenlight.energy.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.grameenlight.energy.ui.screens.ComplaintTrackerScreen
import com.grameenlight.energy.ui.screens.EnergySavingScreen
import com.grameenlight.energy.ui.screens.HomeDashboardScreen
import com.grameenlight.energy.ui.screens.PoleDetailScreen
import com.grameenlight.energy.ui.screens.PoleMapScreen
import com.grameenlight.energy.ui.screens.QuickReportScreen
import com.grameenlight.energy.ui.screens.SettingsScreen
import com.grameenlight.energy.ui.screens.SplashScreen
import com.grameenlight.energy.viewmodel.DashboardViewModel
import com.grameenlight.energy.viewmodel.ReportViewModel
import com.grameenlight.energy.viewmodel.SettingsViewModel
import com.grameenlight.energy.viewmodel.TrackerViewModel
import com.grameenlight.energy.viewmodel.ViewModelFactory

@Composable
fun GrameenLightNavHost(
    viewModelFactory: ViewModelFactory,
    settingsViewModel: SettingsViewModel,
    navController: NavHostController = rememberNavController()
) {
    val dashboardViewModel: DashboardViewModel = viewModel(factory = viewModelFactory)
    val reportViewModel: ReportViewModel = viewModel(factory = viewModelFactory)
    val trackerViewModel: TrackerViewModel = viewModel(factory = viewModelFactory)

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute != AppDestination.Splash.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigation(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Splash.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(AppDestination.Splash.route) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(AppDestination.Home.route) {
                            popUpTo(AppDestination.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(AppDestination.Home.route) {
                HomeDashboardScreen(
                    viewModel = dashboardViewModel,
                    onReportClick = { navController.navigate(AppDestination.Report.route) },
                    onMapClick = { navController.navigate(AppDestination.Map.route) },
                    onTrackerClick = { navController.navigate(AppDestination.Tracker.route) },
                    onEnergyClick = { navController.navigate(AppDestination.Energy.route) }
                )
            }
            composable(AppDestination.Map.route) {
                PoleMapScreen(
                    viewModel = dashboardViewModel,
                    onPoleClick = { navController.navigate(AppDestination.PoleDetail.routeFor(it)) }
                )
            }
            composable(AppDestination.PoleDetail.route) { entry ->
                PoleDetailScreen(
                    poleId = entry.arguments?.getString("poleId").orEmpty(),
                    viewModel = dashboardViewModel,
                    onReportClick = { poleId ->
                        reportViewModel.selectPole(poleId)
                        navController.navigate(AppDestination.Report.route)
                    }
                )
            }
            composable(AppDestination.Report.route) {
                QuickReportScreen(viewModel = reportViewModel)
            }
            composable(AppDestination.Tracker.route) {
                ComplaintTrackerScreen(viewModel = trackerViewModel)
            }
            composable(AppDestination.Energy.route) {
                EnergySavingScreen(viewModel = dashboardViewModel)
            }
            composable(AppDestination.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}

@Composable
private fun BottomNavigation(navController: NavHostController, currentRoute: String?) {
    val items = listOf(
        AppDestination.Home to ("Home" to Icons.Default.Dashboard),
        AppDestination.Map to ("Map" to Icons.Default.Map),
        AppDestination.Tracker to ("Track" to Icons.Default.Assignment),
        AppDestination.Energy to ("Energy" to Icons.Default.Bolt),
        AppDestination.Settings to ("Settings" to Icons.Default.Settings)
    )

    NavigationBar {
        items.forEach { (destination, labelIcon) ->
            val (label, icon) = labelIcon
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}

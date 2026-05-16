package com.grameenlight.energy.navigation

sealed class AppDestination(val route: String) {
    data object Splash : AppDestination("splash")
    data object Home : AppDestination("home")
    data object Map : AppDestination("map")
    data object Report : AppDestination("report")
    data object Tracker : AppDestination("tracker")
    data object Energy : AppDestination("energy")
    data object Settings : AppDestination("settings")
    data object PoleDetail : AppDestination("pole/{poleId}") {
        fun routeFor(poleId: String) = "pole/$poleId"
    }
}

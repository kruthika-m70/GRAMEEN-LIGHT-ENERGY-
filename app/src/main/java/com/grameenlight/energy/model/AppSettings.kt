package com.grameenlight.energy.model

data class AppSettings(
    val darkTheme: Boolean = false,
    val villageName: String = "Rampur Gram Panchayat",
    val offlineSyncEnabled: Boolean = true
)

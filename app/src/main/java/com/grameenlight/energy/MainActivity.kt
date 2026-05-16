package com.grameenlight.energy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.grameenlight.energy.navigation.GrameenLightNavHost
import com.grameenlight.energy.ui.theme.GrameenLightTheme
import com.grameenlight.energy.viewmodel.SettingsViewModel
import com.grameenlight.energy.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels {
        val app = application as GrameenLightApp
        ViewModelFactory(app.streetlightRepository, app.settingsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as GrameenLightApp
        val appFactory = ViewModelFactory(app.streetlightRepository, app.settingsRepository)

        setContent {
            val settings by settingsViewModel.settings.collectAsState()
            GrameenLightTheme(darkTheme = settings.darkTheme) {
                GrameenLightNavHost(
                    viewModelFactory = appFactory,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

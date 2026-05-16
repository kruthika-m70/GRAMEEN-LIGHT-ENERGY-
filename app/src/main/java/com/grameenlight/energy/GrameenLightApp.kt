package com.grameenlight.energy

import android.app.Application
import com.grameenlight.energy.data.repository.SettingsRepository
import com.grameenlight.energy.data.repository.StreetlightRepository

class GrameenLightApp : Application() {
    val streetlightRepository: StreetlightRepository by lazy {
        StreetlightRepository(applicationContext)
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(applicationContext)
    }
}

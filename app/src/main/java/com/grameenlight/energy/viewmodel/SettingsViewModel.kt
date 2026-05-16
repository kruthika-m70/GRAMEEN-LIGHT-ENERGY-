package com.grameenlight.energy.viewmodel

import androidx.lifecycle.ViewModel
import com.grameenlight.energy.data.repository.SettingsRepository
import com.grameenlight.energy.model.AppSettings
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {
    val settings: StateFlow<AppSettings> = repository.settings

    fun setDarkTheme(enabled: Boolean) = repository.setDarkTheme(enabled)
    fun setVillageName(name: String) = repository.setVillageName(name)
    fun setOfflineSyncEnabled(enabled: Boolean) = repository.setOfflineSyncEnabled(enabled)
}

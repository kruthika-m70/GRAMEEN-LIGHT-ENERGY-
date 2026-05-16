package com.grameenlight.energy.data.repository

import android.content.Context
import com.grameenlight.energy.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class SettingsRepository(context: Context) {
    private val preferences = context.getSharedPreferences("grameen_light_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings

    fun setDarkTheme(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
        _settings.update { it.copy(darkTheme = enabled) }
    }

    fun setVillageName(name: String) {
        preferences.edit().putString(KEY_VILLAGE_NAME, name).apply()
        _settings.update { it.copy(villageName = name.ifBlank { AppSettings().villageName }) }
    }

    fun setOfflineSyncEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_OFFLINE_SYNC, enabled).apply()
        _settings.update { it.copy(offlineSyncEnabled = enabled) }
    }

    private fun readSettings() = AppSettings(
        darkTheme = preferences.getBoolean(KEY_DARK_THEME, false),
        villageName = preferences.getString(KEY_VILLAGE_NAME, AppSettings().villageName) ?: AppSettings().villageName,
        offlineSyncEnabled = preferences.getBoolean(KEY_OFFLINE_SYNC, true)
    )

    companion object {
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_VILLAGE_NAME = "village_name"
        private const val KEY_OFFLINE_SYNC = "offline_sync"
    }
}

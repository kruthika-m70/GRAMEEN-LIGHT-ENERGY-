package com.grameenlight.energy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.grameenlight.energy.data.repository.SettingsRepository
import com.grameenlight.energy.data.repository.StreetlightRepository

class ViewModelFactory(
    private val repository: StreetlightRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(repository)
            modelClass.isAssignableFrom(ReportViewModel::class.java) -> ReportViewModel(repository)
            modelClass.isAssignableFrom(TrackerViewModel::class.java) -> TrackerViewModel(repository)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(settingsRepository)
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        } as T
    }
}

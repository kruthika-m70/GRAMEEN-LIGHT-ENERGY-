package com.grameenlight.energy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.energy.data.repository.StreetlightRepository
import com.grameenlight.energy.model.ComplaintStatus
import com.grameenlight.energy.model.DashboardStats
import com.grameenlight.energy.model.IssueType
import com.grameenlight.energy.model.Pole
import com.grameenlight.energy.model.PoleStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: StreetlightRepository
) : ViewModel() {
    val poles: StateFlow<List<Pole>> = repository.poles.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val stats: StateFlow<DashboardStats> = combine(repository.poles, repository.complaints) { poles, complaints ->
        val monthStart = StreetlightRepository.monthStartMillis()
        val thisMonth = complaints.filter { it.timestamp >= monthStart }
        val daytimeReports = thisMonth.count { it.issueType == IssueType.BurningInDay }
        val repaired = complaints.count { it.status == ComplaintStatus.Fixed }
        DashboardStats(
            totalPoles = poles.size,
            workingPoles = poles.count { it.status == PoleStatus.Working },
            faultyPoles = poles.count { it.status != PoleStatus.Working },
            energySavedKwh = daytimeReports * 18 + repaired * 12,
            reportsThisMonth = thisMonth.size,
            daytimeWastagePrevented = daytimeReports,
            repairedPoles = repaired
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardStats()
    )

    init {
        viewModelScope.launch {
            repository.seedSampleDataIfNeeded()
            repository.syncOfflineComplaints()
            repository.refreshFromFirebase()
        }
    }
}

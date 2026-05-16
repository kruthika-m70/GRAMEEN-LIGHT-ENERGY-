package com.grameenlight.energy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.energy.data.repository.StreetlightRepository
import com.grameenlight.energy.model.Complaint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrackerViewModel(
    private val repository: StreetlightRepository
) : ViewModel() {
    val complaints: StateFlow<List<Complaint>> = repository.complaints.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refreshFromFirebase()
        }
    }

    fun syncOffline() {
        viewModelScope.launch {
            repository.syncOfflineComplaints()
                .onSuccess { count -> _syncMessage.value = "$count offline complaint(s) synced" }
                .onFailure { _syncMessage.value = "You are offline. Sync will work when internet returns." }
        }
    }

    fun clearMessage() {
        _syncMessage.value = null
    }
}

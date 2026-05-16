package com.grameenlight.energy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.energy.data.repository.StreetlightRepository
import com.grameenlight.energy.model.IssueType
import com.grameenlight.energy.model.Pole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReportUiState(
    val selectedPoleId: String = "",
    val selectedIssue: IssueType = IssueType.Fused,
    val description: String = "",
    val loading: Boolean = false,
    val message: String? = null
)

class ReportViewModel(
    private val repository: StreetlightRepository
) : ViewModel() {
    val poles: StateFlow<List<Pole>> = repository.poles.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedSampleDataIfNeeded()
        }
    }

    fun selectPole(poleId: String) {
        _uiState.value = _uiState.value.copy(selectedPoleId = poleId)
    }

    fun selectIssue(issueType: IssueType) {
        _uiState.value = _uiState.value.copy(selectedIssue = issueType)
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun submit() {
        val state = _uiState.value
        if (state.selectedPoleId.isBlank()) {
            _uiState.value = state.copy(message = "Please select a pole number")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(loading = true, message = null)
            repository.submitComplaint(
                poleId = state.selectedPoleId,
                issueType = state.selectedIssue,
                description = state.description
            ).onSuccess { complaint ->
                val message = if (complaint.synced) {
                    "Complaint ${complaint.complaintId} submitted"
                } else {
                    "Complaint ${complaint.complaintId} saved offline"
                }
                _uiState.value = ReportUiState(message = message)
            }.onFailure {
                _uiState.value = state.copy(loading = false, message = "Saved offline. It will sync later.")
            }
        }
    }
}

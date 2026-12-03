package com.drodobyte.instagramhelper.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val lastImportDate: String = "Never",
    val unfollowersCount: Int = 0
)

class DashboardViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadSummary() {
        // In a real app, this would fetch data from a repository
        // For now, let's mock it
        viewModelScope.launch {
            _uiState.value = DashboardUiState(
                lastImportDate = "2023-10-27",
                unfollowersCount = 12
            )
        }
    }
}

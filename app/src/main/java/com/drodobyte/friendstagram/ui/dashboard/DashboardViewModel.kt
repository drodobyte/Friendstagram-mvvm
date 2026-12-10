package com.drodobyte.friendstagram.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drodobyte.friendstagram.data.repository.InstagramRepository
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.usecase.AddSnapshotUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.InputStream

data class DashboardUiState(
    val lastImport: String = "Never",
    val unfollowers: Int = 0,
    val instagram: Instagram? = null
)

class DashboardViewModel(
    private val addSnapshot: AddSnapshotUseCase,
    private val repository: InstagramRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadSummary() {
        // In a real app, this would fetch data from a repository
        // For now, let's mock it
        viewModelScope.launch {
            _uiState.value = DashboardUiState(
                lastImport = "2023-10-27",
                unfollowers = 12
            )
        }
    }

    fun importJsonFiles(
        stream1: InputStream,
        stream2: InputStream,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val p1 = addSnapshot(stream1, stream2)
            onResult(p1)
            _uiState.value = DashboardUiState(instagram = repository.get())
        }
    }
}

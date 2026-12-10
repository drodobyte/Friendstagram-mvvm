package com.drodobyte.friendstagram.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drodobyte.friendstagram.data.repository.InstagramRepository
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.usecase.AddSnapshotUseCase
import com.drodobyte.friendstagram.ui.common.dateLong
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.InputStream

data class DashboardUiState(
    private val instagram: Instagram? = null,
) {
    val lastImport = instagram?.latest?.timestamp?.dateLong ?: "Never"
    val newUnfollowers = instagram?.newUnfollowers?.size ?: 0
    val newFollowers = instagram?.newFollowers?.size ?: 0
    val snapshots = instagram?.timeline?.snapshots ?: emptyList()
}

class DashboardViewModel(
    private val addSnapshot: AddSnapshotUseCase,
    private val repository: InstagramRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadInstagram() {
        viewModelScope.launch {
            updateInstagramState()
        }
    }

    fun importJsonFiles(
        stream1: InputStream,
        stream2: InputStream,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(addSnapshot(stream1, stream2))
            updateInstagramState()
        }
    }

    private suspend fun updateInstagramState() {
        _uiState.value = DashboardUiState(repository.get())
    }
}

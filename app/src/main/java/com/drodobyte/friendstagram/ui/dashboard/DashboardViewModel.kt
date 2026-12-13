package com.drodobyte.friendstagram.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drodobyte.friendstagram.data.repository.InstagramRepository
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.usecase.AddSnapshotUseCase
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats
import com.drodobyte.friendstagram.ui.common.dateLong
import com.drodobyte.friendstagram.ui.common.epochDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.InputStream

data class DashboardUiState(
    private val instagram: Instagram? = null,
    val stats: List<Stats> = listOf(Stats()),
    val snapshotSelected: Snapshot? = null
) {
    val lastImport = instagram?.latest?.timestamp?.dateLong
    val newUnfollowers = stats[0].unfollowers.size
    val newFollowers = stats[0].followers.size
    val nonMutual = stats[0].nonMutual.size
    val snapshots = instagram?.snapshots ?: emptyList()
}

class DashboardViewModel(
    private val addSnapshot: AddSnapshotUseCase,
    private val stats: StatsUseCase,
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

    fun delete(snapshot: Snapshot) {
        viewModelScope.launch {
            repository.delete(snapshot)
            updateInstagramState()
        }
    }

    fun dateSelected(timestamp: Long) {
        viewModelScope.launch {
            val day = timestamp.epochDay
            repository.get().snapshots.find { it.timestamp.epochDay == day }?.let {
                _uiState.value = _uiState.value.copy(snapshotSelected = it)
            }
        }
    }

    private suspend fun updateInstagramState() {
        val instagram = repository.get()
        val stats = stats(instagram)
        _uiState.value = DashboardUiState(instagram, stats)
    }
}

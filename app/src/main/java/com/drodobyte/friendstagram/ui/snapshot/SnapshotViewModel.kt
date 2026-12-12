package com.drodobyte.friendstagram.ui.snapshot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drodobyte.friendstagram.data.repository.InstagramRepository
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SnapshotUiState(
    val snapshot: Snapshot? = null,
    val isLoading: Boolean = false,
    val url: String? = null,
    val query: String = "",
    val error: String? = null,
)

class SnapshotViewModel(
    private val repo: InstagramRepository,
) : ViewModel() {

    private val state = MutableStateFlow(SnapshotUiState())
    val uiState: StateFlow<SnapshotUiState> = state.asStateFlow()

    fun loadSnapshot(timestamp: Long) {
        viewModelScope.launch {
            state.value = state.value.copy(isLoading = true)
            try {
                repo.snapshot(timestamp)?.let {
                    state.value = state.value.copy(snapshot = it, isLoading = false)
                } ?: {
                    state.value = state.value.copy(error = "Snapshot not found", isLoading = false)
                }
            } catch (e: Exception) {
                state.value = state.value.copy(error = e.message, isLoading = false)
            }
        }
    }

    fun onSearch(query: String) {
        state.value = state.value.copy(query = query)
    }

    fun clicked(user: User) {
        if (user is Instagram.User)
            viewModelScope.launch {
                state.value = state.value.copy(url = user.url)
            }
    }
}

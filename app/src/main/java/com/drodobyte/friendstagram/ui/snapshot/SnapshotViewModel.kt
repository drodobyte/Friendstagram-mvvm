package com.drodobyte.friendstagram.ui.snapshot

import com.drodobyte.friendstagram.data.repository.InstagramRepository
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.model.User
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats
import com.drodobyte.friendstagram.ui.common.AppViewModel

data class SnapshotUiState(
    val snapshot: Snapshot? = null,
    val stats: Stats? = null,
    val url: String? = null,
    val query: String = "",
    val error: String? = null,
)

class SnapshotViewModel(
    private val repo: InstagramRepository,
    private val useCase: StatsUseCase
) : AppViewModel<SnapshotUiState>(SnapshotUiState()) {

    fun loadSnapshot(timestamp: Long) = launch {
        try {
            repo.snapshot(timestamp)?.let {
                val stats = useCase(repo.get(), it)
                state { copy(snapshot = it, stats = stats) }
            } ?: state { copy(error = "Snapshot not found") }
        } catch (e: Exception) {
            state { copy(error = e.message) }
        }
    }

    fun onSearch(query: String) = launch {
        state { copy(query = query) }
    }

    fun clicked(user: User) = launch {
        if (user is Instagram.User)
            state { copy(url = user.url) }
    }
}

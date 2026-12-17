package com.drodobyte.friendstagram.ui.dashboard

import android.net.Uri
import com.drodobyte.friendstagram.data.repository.InstagramRepository
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.usecase.ImportUseCase
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats
import com.drodobyte.friendstagram.ui.common.AppViewModel
import com.drodobyte.friendstagram.ui.common.dateLong
import com.drodobyte.friendstagram.ui.common.epochDay

data class DashboardUiState(
    val isLoading: Boolean = false,
    val instagram: Instagram? = null,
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
    private val importUseCase: ImportUseCase,
    private val stats: StatsUseCase,
    private val repository: InstagramRepository
) : AppViewModel<DashboardUiState>(DashboardUiState()) {

    fun loadInstagram() = launch {
        loading {
            refreshState()
        }
    }

    fun import(rootDir: Uri) = launch {
        loading {
            importUseCase(rootDir)
            refreshState()
        }
    }

    fun delete(snapshot: Snapshot) = launch {
        loading {
            repository.delete(snapshot)
            refreshState()
        }
    }

    fun dateSelected(timestamp: Long) = launch {
        val day = timestamp.epochDay
        repository.get().snapshots.find { it.timestamp.epochDay == day }?.let {
            state { copy(snapshotSelected = it) }
        }
    }

    private suspend fun refreshState() {
        val instagram = repository.get()
        state {
            copy(
                instagram = instagram,
                stats = stats(instagram)
            )
        }
    }

    private suspend fun loading(what: suspend () -> Unit) {
        state { copy(isLoading = true) }
        what()
        state { copy(isLoading = false) }
    }
}

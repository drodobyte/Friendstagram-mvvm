package com.drodobyte.instagramhelper.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drodobyte.instagramhelper.domain.model.InstagramUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ListUiState(
    val users: List<InstagramUser> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ListViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ListUiState())
    val uiState: StateFlow<ListUiState> = _uiState.asStateFlow()

    fun loadUsers(type: String) {
        viewModelScope.launch {
            _uiState.value = ListUiState(isLoading = true)

            // Simulate network/database delay
            kotlinx.coroutines.delay(1000)

            // Mock data
            val mockUsers = listOf(
                InstagramUser("user_1", "1"),
                InstagramUser("user_2", "2"),
                InstagramUser("user_3", "3"),
                InstagramUser("user_4", "4"),
                InstagramUser("user_5", "5")
            )

            _uiState.value = ListUiState(users = mockUsers)
        }
    }
}

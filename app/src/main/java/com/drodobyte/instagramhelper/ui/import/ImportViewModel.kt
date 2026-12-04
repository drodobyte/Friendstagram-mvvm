package com.drodobyte.instagramhelper.ui.import

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drodobyte.instagramhelper.domain.usecase.CreateSnapshotUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ImportUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ImportViewModel(
    private val createSnapshotUseCase: CreateSnapshotUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    fun importFile(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = ImportUiState(isLoading = true)

            createSnapshotUseCase(uri).fold(
                onSuccess = { ImportUiState(successMessage = "Data imported successfully!") },
                onFailure = { ImportUiState(errorMessage = it.message ?: "error occurred") }
            ).also { state ->
                _uiState.value = state
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}

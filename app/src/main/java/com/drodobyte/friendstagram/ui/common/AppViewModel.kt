package com.drodobyte.friendstagram.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

abstract class AppViewModel<T>(start: T) : ViewModel() {

    private val _uiState = MutableStateFlow(start)
    val uiState: StateFlow<T> = _uiState.asStateFlow()

    protected fun launch(what: suspend () -> Unit) {
        viewModelScope.launch { what() }
    }

    protected fun state(state: T.() -> T) =
        state(_uiState.value).let {
            _uiState.value = it
            it
        }
}

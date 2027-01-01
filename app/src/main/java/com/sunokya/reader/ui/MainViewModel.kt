package com.sunokya.reader.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sunokya.reader.ReaderService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isServiceRunning: Boolean = false,
    val isLensVisible: Boolean = false
)

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        MainUiState(
            isServiceRunning = ReaderService.running != null,
            isLensVisible = ReaderService.isLensVisibleFlow.value
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ReaderService.isRunningFlow.collect { running ->
                _uiState.update { it.copy(isServiceRunning = running) }
            }
        }
        viewModelScope.launch {
            ReaderService.isLensVisibleFlow.collect { visible ->
                _uiState.update { it.copy(isLensVisible = visible) }
            }
        }
    }

    fun onResumeSync() {
        val activeService = ReaderService.running
        if (activeService != null) {
            activeService.showLens()
        }
        _uiState.update {
            it.copy(
                isServiceRunning = activeService != null,
                isLensVisible = ReaderService.isLensVisibleFlow.value
            )
        }
    }
}

package com.sunokya.reader.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sunokya.reader.ChatReaderApp
import com.sunokya.reader.ReaderService
import com.sunokya.reader.ReadingLanguage
import com.sunokya.reader.VoiceSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isServiceRunning: Boolean = false,
    val isLensVisible: Boolean = false,
    val isSplashVisible: Boolean = true,
    val showDisclosureDialog: Boolean = false,
    val voiceSettings: VoiceSettings = VoiceSettings()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = (application as ChatReaderApp).preferences
    private var hasAutoPromptedDisclosure = false

    private val _uiState = MutableStateFlow(
        MainUiState(
            isServiceRunning = ReaderService.running != null,
            isLensVisible = ReaderService.isLensVisibleFlow.value,
            voiceSettings = preferences.voiceSettings.value
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ReaderService.isRunningFlow.collect { running ->
                _uiState.update { state ->
                    state.copy(
                        isServiceRunning = running,
                        showDisclosureDialog = if (running) false else state.showDisclosureDialog
                    )
                }
            }
        }
        viewModelScope.launch {
            ReaderService.isLensVisibleFlow.collect { visible ->
                _uiState.update { it.copy(isLensVisible = visible) }
            }
        }
        viewModelScope.launch {
            preferences.voiceSettings.collect { settings ->
                _uiState.update { it.copy(voiceSettings = settings) }
            }
        }
    }

    fun onSplashFinished() {
        val shouldShowDisclosure = !hasAutoPromptedDisclosure && ReaderService.running == null
        if (shouldShowDisclosure) {
            hasAutoPromptedDisclosure = true
        }
        _uiState.update {
            it.copy(
                isSplashVisible = false,
                showDisclosureDialog = shouldShowDisclosure || it.showDisclosureDialog
            )
        }
    }

    fun onResumeSync() {
        val activeService = ReaderService.running
        if (activeService != null) {
            activeService.showLens()
        }
        _uiState.update { state ->
            state.copy(
                isServiceRunning = activeService != null,
                isLensVisible = ReaderService.isLensVisibleFlow.value,
                showDisclosureDialog = if (activeService != null) false else state.showDisclosureDialog
            )
        }
    }

    fun requestDisclosureDialog() {
        _uiState.update { it.copy(showDisclosureDialog = true) }
    }

    fun dismissDisclosureDialog() {
        _uiState.update { it.copy(showDisclosureDialog = false) }
    }

    fun setLanguage(language: ReadingLanguage) {
        preferences.setLanguage(language)
    }

    fun setSpeedRate(rate: Float) {
        preferences.setSpeedRate(rate)
        ReaderService.running?.refreshVoiceSettings()
    }
}

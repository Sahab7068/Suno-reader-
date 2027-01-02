package com.sunokya.reader

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.sunokya.reader.ui.MainScreen
import com.sunokya.reader.ui.MainViewModel
import com.sunokya.reader.ui.theme.SunoReaderTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var previewTts: TextToSpeech? = null
    private var previewTtsReady = false

    private val app: ChatReaderApp
        get() = application as ChatReaderApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            runSplashAndAppOpenAd()
        } else {
            viewModel.onSplashFinished()
            app.markColdStartHandled()
        }

        setContent {
            SunoReaderTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                MainScreen(
                    uiState = uiState,
                    onRequestTurnOn = { viewModel.requestDisclosureDialog() },
                    onOpenSettingsDirect = ::openAccessibilitySettings,
                    onDeclineDisclosure = { viewModel.dismissDisclosureDialog() },
                    onAcceptDisclosure = {
                        viewModel.dismissDisclosureDialog()
                        openAccessibilitySettings()
                    },
                    onGoToChat = ::goToChatWithInterstitial,
                    onSelectLanguage = viewModel::setLanguage,
                    onSelectSpeedRate = viewModel::setSpeedRate,
                    onTestVoice = ::playVoicePreview
                )
            }
        }
    }

    private fun runSplashAndAppOpenAd() {
        lifecycleScope.launch {
            // Brief 1.6s branded splash, plus up to 0.7s extra if an App Open ad is finishing load.
            delay(1_600L)
            if (!app.adManager.appOpenReady.value) {
                var waited = 0L
                while (waited < 700L && !app.adManager.appOpenReady.value) {
                    delay(100L)
                    waited += 100L
                }
            }
            app.markColdStartHandled()
            app.adManager.showAppOpenIfAvailable(
                activity = this@MainActivity,
                isFromForegroundResume = false,
                onComplete = { viewModel.onSplashFinished() }
            )
        }
    }

    private fun goToChatWithInterstitial() {
        app.adManager.showInterstitialIfReady(this) {
            moveTaskToBack(true)
        }
    }

    private fun openAccessibilitySettings() {
        app.adManager.suppressNextForegroundAppOpen()
        Toast.makeText(
            this,
            getString(R.string.toast_enable_service),
            Toast.LENGTH_LONG
        ).show()
        runCatching {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    private fun playVoicePreview() {
        val sample = getString(R.string.sample_test_sentence)
        val service = ReaderService.running
        if (service != null) {
            service.speakPreview(sample)
            return
        }

        val settings = app.preferences.voiceSettings.value
        val existing = previewTts
        if (existing != null && previewTtsReady) {
            existing.language = Locale.forLanguageTag(settings.language.tag)
            existing.setSpeechRate(settings.speedRate)
            existing.speak(sample, TextToSpeech.QUEUE_FLUSH, null, "chat_reader_preview")
            return
        }

        if (existing == null) {
            previewTts = TextToSpeech(this) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    previewTtsReady = true
                    val currentSettings = app.preferences.voiceSettings.value
                    previewTts?.language = Locale.forLanguageTag(currentSettings.language.tag)
                    previewTts?.setSpeechRate(currentSettings.speedRate)
                    previewTts?.speak(sample, TextToSpeech.QUEUE_FLUSH, null, "chat_reader_preview")
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeSync()
    }

    override fun onDestroy() {
        previewTts?.shutdown()
        previewTts = null
        super.onDestroy()
    }
}

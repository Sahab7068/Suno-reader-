package com.sunokya.reader

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sunokya.reader.ui.MainScreen
import com.sunokya.reader.ui.MainViewModel
import com.sunokya.reader.ui.theme.SunoReaderTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SunoReaderTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                MainScreen(
                    uiState = uiState,
                    onOpenSettings = ::openAccessibilitySettings,
                    onGoToChat = { moveTaskToBack(true) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeSync()
    }

    private fun openAccessibilitySettings() {
        Toast.makeText(
            this,
            getString(R.string.toast_enable_service),
            Toast.LENGTH_LONG
        ).show()
        runCatching {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }
}

package com.example.watchtimer

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material.MaterialTheme
import com.example.watchtimer.ui.WatchTimerApp

class MainActivity : ComponentActivity() {

    private val timerViewModel: TimerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleTileIntent(intent)

        setContent {
            val uiState by timerViewModel.uiState.collectAsState()
            val context = LocalContext.current

            LaunchedEffect(uiState.isRunning, uiState.keepScreenOn) {
                if (uiState.isRunning && uiState.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            LaunchedEffect(uiState.statusMessage) {
                uiState.statusMessage?.let { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    timerViewModel.clearStatusMessage()
                }
            }

            MaterialTheme {
                WatchTimerApp(timerViewModel = timerViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleTileIntent(intent)
    }

    private fun handleTileIntent(intent: Intent?) {
        val preset = intent?.getIntExtra(EXTRA_PRESET_MINUTES, -1) ?: -1
        if (preset > 0) {
            timerViewModel.selectMinutes(preset)
            intent?.removeExtra(EXTRA_PRESET_MINUTES)
        }
    }

    companion object {
        const val EXTRA_PRESET_MINUTES = "preset_minutes"
    }
}

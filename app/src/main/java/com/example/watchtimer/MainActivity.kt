package com.example.watchtimer

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material.MaterialTheme
import com.example.watchtimer.ui.WatchTimerApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val timerViewModel: TimerViewModel = viewModel()
            val uiState by timerViewModel.uiState.collectAsState()
            val view = LocalView.current
            val context = LocalContext.current

            view.keepScreenOn = uiState.isRunning && uiState.keepScreenOn

            LaunchedEffect(uiState.statusMessage) {
                uiState.statusMessage?.let { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    timerViewModel.clearStatusMessage()
                }
            }

            MaterialTheme {
                WatchTimerApp(
                    uiState = uiState,
                    onSelectMinutes = timerViewModel::selectMinutes,
                    onToggleTimer = timerViewModel::toggleTimer,
                    onResetTimer = timerViewModel::resetTimer,
                    onApplyCustomMinutes = timerViewModel::applyCustomMinutes,
                    onToggleAutoRepeat = timerViewModel::toggleAutoRepeat,
                    onToggleKeepScreenOn = timerViewModel::toggleKeepScreenOn,
                    onSaveRecord = timerViewModel::saveRecord,
                    onDeleteRecord = timerViewModel::deleteRecord,
                    onClearAllRecords = timerViewModel::clearAllRecords
                )
            }
        }
    }
}

package com.example.watchtimer

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TimerRecord(
    val id: Long,
    val date: String,
    val time: String,
    val memo: String
)

data class TimerUiState(
    val remainingSeconds: Long = 0L,
    val initialSeconds: Long = 0L,
    val totalSeconds: Long = 0L,
    val isRunning: Boolean = false,
    val autoRepeat: Boolean = true,
    val keepScreenOn: Boolean = true,
    val resetTapCount: Int = 0,
    val records: List<TimerRecord> = emptyList(),
    val statusMessage: String? = null
)

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("flip_watch_timer", Context.MODE_PRIVATE)
    private val _uiState = MutableStateFlow(TimerUiState(records = loadRecords()))
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var targetEndElapsedMs: Long = 0L

    fun addMinutes(minutes: Int) {
        val addedSeconds = minutes * 60L
        var shouldStart = false
        _uiState.update { state ->
            shouldStart = !state.isRunning
            val newRemaining = state.remainingSeconds + addedSeconds
            if (state.isRunning) {
                targetEndElapsedMs += addedSeconds * 1000L
            }
            state.copy(
                remainingSeconds = newRemaining,
                initialSeconds = state.initialSeconds + addedSeconds,
                resetTapCount = 0
            )
        }
        if (shouldStart) {
            startTimer()
        }
    }

    fun toggleTimer() {
        val state = _uiState.value
        if (state.isRunning) {
            pauseTimer()
        } else if (state.remainingSeconds > 0) {
            startTimer()
        }
        _uiState.update { it.copy(resetTapCount = 0) }
    }

    private fun startTimer() {
        if (timerJob?.isActive == true) return
        val currentRemaining = _uiState.value.remainingSeconds
        if (currentRemaining <= 0L) return

        targetEndElapsedMs = SystemClock.elapsedRealtime() + currentRemaining * 1000L
        _uiState.update { it.copy(isRunning = true, resetTapCount = 0) }

        timerJob = viewModelScope.launch {
            while (isActive && _uiState.value.isRunning) {
                val now = SystemClock.elapsedRealtime()
                val diffMs = targetEndElapsedMs - now
                val nextRemaining = ((diffMs + 999L) / 1000L).coerceAtLeast(0L)

                if (diffMs <= 0L) {
                    var continueRunning = false
                    _uiState.update { state ->
                        if (!state.isRunning) return@update state
                        val nextTotal = state.totalSeconds + state.initialSeconds
                        if (state.autoRepeat && state.initialSeconds > 0L) {
                            continueRunning = true
                            targetEndElapsedMs = SystemClock.elapsedRealtime() + state.initialSeconds * 1000L
                            state.copy(
                                remainingSeconds = state.initialSeconds,
                                totalSeconds = nextTotal
                            )
                        } else {
                            state.copy(
                                remainingSeconds = 0L,
                                totalSeconds = nextTotal,
                                isRunning = false
                            )
                        }
                    }
                    triggerAlert()
                    if (!continueRunning) break
                } else {
                    _uiState.update { state ->
                        if (state.remainingSeconds != nextRemaining) {
                            state.copy(remainingSeconds = nextRemaining)
                        } else {
                            state
                        }
                    }
                }
                delay(250L)
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(isRunning = false) }
    }

    fun resetTimer() {
        if (_uiState.value.isRunning) {
            pauseTimer()
        }
        _uiState.update { state ->
            val nextCount = state.resetTapCount + 1
            if (nextCount >= 2) {
                state.copy(
                    remainingSeconds = 0L,
                    initialSeconds = 0L,
                    totalSeconds = 0L,
                    resetTapCount = 0,
                    statusMessage = "전체 초기화됨"
                )
            } else {
                state.copy(
                    remainingSeconds = state.initialSeconds,
                    resetTapCount = nextCount,
                    statusMessage = "한 번 더 누르면 전체 초기화"
                )
            }
        }
    }

    fun applyCustomMinutes(minutes: Int) {
        if (_uiState.value.isRunning) {
            pauseTimer()
        }
        val secs = minutes.coerceAtLeast(0) * 60L
        _uiState.update {
            it.copy(
                remainingSeconds = secs,
                initialSeconds = secs,
                resetTapCount = 0
            )
        }
    }

    fun toggleAutoRepeat() {
        _uiState.update { it.copy(autoRepeat = !it.autoRepeat) }
    }

    fun toggleKeepScreenOn() {
        _uiState.update { it.copy(keepScreenOn = !it.keepScreenOn) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun saveRecord(memo: String) {
        val currentTotal = _uiState.value.totalSeconds
        val dateStr = SimpleDateFormat("yy.MM.dd HH:mm", Locale.KOREA).format(Date())
        val record = TimerRecord(
            id = System.currentTimeMillis(),
            date = dateStr,
            time = formatTime(currentTotal),
            memo = memo.ifBlank { "타이머 기록" }
        )
        val updated = listOf(record) + _uiState.value.records
        persistRecords(updated)
        _uiState.update {
            it.copy(
                records = updated,
                statusMessage = "저장되었습니다"
            )
        }
    }

    fun deleteRecord(id: Long) {
        val updated = _uiState.value.records.filterNot { it.id == id }
        persistRecords(updated)
        _uiState.update { it.copy(records = updated) }
    }

    fun clearAllRecords() {
        prefs.edit().remove(KEY_RECORDS).apply()
        _uiState.update {
            it.copy(
                records = emptyList(),
                statusMessage = "모든 기록이 삭제되었습니다"
            )
        }
    }

    private fun persistRecords(records: List<TimerRecord>) {
        val arr = JSONArray()
        records.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("id", rec.id)
                    put("date", rec.date)
                    put("time", rec.time)
                    put("memo", rec.memo)
                }
            )
        }
        prefs.edit().putString(KEY_RECORDS, arr.toString()).apply()
    }

    private fun loadRecords(): List<TimerRecord> {
        val raw = prefs.getString(KEY_RECORDS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        TimerRecord(
                            id = obj.optLong("id", i.toLong()),
                            date = obj.optString("date", ""),
                            time = obj.optString("time", "00:00"),
                            memo = obj.optString("memo", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun triggerAlert() {
        val ctx = getApplication<Application>()
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        val effect = VibrationEffect.createWaveform(longArrayOf(0, 450, 200, 450, 200, 450), -1)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attrs = VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_ALARM)
                .build()
            vibrator?.vibrate(effect, attrs)
        } else {
            vibrator?.vibrate(effect)
        }

        viewModelScope.launch {
            runCatching {
                val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 90)
                repeat(3) {
                    toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
                    delay(550L)
                }
                toneGen.release()
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val KEY_RECORDS = "records_json"

        fun formatTime(seconds: Long): String {
            val safe = seconds.coerceAtLeast(0L)
            val h = safe / 3600
            val m = (safe % 3600) / 60
            val s = safe % 60
            return if (h > 0) {
                String.format(Locale.US, "%d:%02d:%02d", h, m, s)
            } else {
                String.format(Locale.US, "%02d:%02d", m, s)
            }
        }
    }
}

package com.example.watchtimer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.ToggleChip
import androidx.wear.compose.material.ToggleChipDefaults
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.example.watchtimer.TimerRecord
import com.example.watchtimer.TimerUiState
import com.example.watchtimer.TimerViewModel

private val CyanAccent = Color(0xFF00FFFF)
private val AmberTotal = Color(0xFFFFB300)
private val BlueStart = Color(0xFF0A84FF)
private val OrangePause = Color(0xFFFF9F0A)
private val RedReset = Color(0xFFFF453A)
private val DarkCard = Color(0xFF222222)
private val DarkButton = Color(0xFF333333)

@Composable
fun WatchTimerApp(timerViewModel: TimerViewModel) {
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            val uiState by timerViewModel.uiState.collectAsState()
            TimerMainScreen(
                uiState = uiState,
                onSelectMinutes = timerViewModel::selectMinutes,
                onToggleTimer = timerViewModel::toggleTimer,
                onResetTimer = timerViewModel::resetTimer,
                onOpenTimePicker = { navController.navigate("time_picker") },
                onOpenSettings = { navController.navigate("settings") }
            )
        }

        composable("settings") {
            val uiState by timerViewModel.uiState.collectAsState()
            SettingsAndMenuScreen(
                uiState = uiState,
                onToggleAutoRepeat = timerViewModel::toggleAutoRepeat,
                onToggleKeepScreenOn = timerViewModel::toggleKeepScreenOn,
                onOpenSave = { navController.navigate("save_memo") },
                onOpenRecords = { navController.navigate("records") }
            )
        }

        composable("time_picker") {
            val uiState by timerViewModel.uiState.collectAsState()
            TimePickerScreen(
                initialMinutes = (uiState.remainingSeconds / 60).toInt().coerceIn(0, 180),
                onApply = { mins ->
                    timerViewModel.applyCustomMinutes(mins)
                    navController.popBackStack()
                }
            )
        }

        composable("save_memo") {
            val uiState by timerViewModel.uiState.collectAsState()
            SaveMemoScreen(
                totalText = TimerViewModel.formatTime(uiState.totalSeconds),
                onSave = { memo ->
                    timerViewModel.saveRecord(memo)
                    navController.popBackStack()
                }
            )
        }

        composable("records") {
            val uiState by timerViewModel.uiState.collectAsState()
            RecordsScreen(
                records = uiState.records,
                onDeleteRecord = timerViewModel::deleteRecord,
                onClearAll = timerViewModel::clearAllRecords
            )
        }
    }
}

@Composable
private fun TimerMainScreen(
    uiState: TimerUiState,
    onSelectMinutes: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onOpenTimePicker: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 상단: 누적 시간 + 반복 표시
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Text(
                text = "누적 ${TimerViewModel.formatTime(uiState.totalSeconds)}" +
                    if (uiState.autoRepeat) " ↻" else "",
                color = AmberTotal,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 중앙: 남은 시간 (Wear Button으로 확실한 터치 지원)
        Button(
            onClick = onOpenTimePicker,
            colors = ButtonDefaults.buttonColors(backgroundColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = TimerViewModel.formatTime(uiState.remainingSeconds),
                color = CyanAccent,
                fontSize = if (uiState.remainingSeconds >= 3600) 30.sp else 38.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        // 중하단: 10분 / 20분 / 30분 타이머 선택 버튼 (Wear Button)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            listOf(10, 20, 30).forEach { mins ->
                val isSelected = uiState.initialSeconds == mins * 60L
                Button(
                    onClick = { onSelectMinutes(mins) },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (isSelected) BlueStart.copy(alpha = 0.55f) else DarkButton
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                ) {
                    Text(
                        text = "${mins}분",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        // 최하단: 리셋 / 시작(정지) / 설정·기록 버튼
        Row(
            modifier = Modifier.padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onResetTimer,
                colors = ButtonDefaults.buttonColors(backgroundColor = RedReset),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "리셋",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Button(
                onClick = onToggleTimer,
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (uiState.isRunning) OrangePause else BlueStart
                ),
                modifier = Modifier.size(46.dp)
            ) {
                if (uiState.isRunning) {
                    Text(
                        text = "❚❚",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "시작",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Button(
                onClick = onOpenSettings,
                colors = ButtonDefaults.buttonColors(backgroundColor = DarkButton),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "설정 및 기록",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsAndMenuScreen(
    uiState: TimerUiState,
    onToggleAutoRepeat: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onOpenSave: () -> Unit,
    onOpenRecords: () -> Unit
) {
    val listState = rememberScalingLazyListState()

    Scaffold(
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Text(
                    text = "설정 및 기록",
                    color = AmberTotal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            item {
                ToggleChip(
                    checked = uiState.autoRepeat,
                    onCheckedChange = { onToggleAutoRepeat() },
                    label = { Text("자동 반복", fontSize = 13.sp) },
                    secondaryLabel = { Text("0초 도달 시 반복", fontSize = 10.sp) },
                    toggleControl = {
                        Switch(checked = uiState.autoRepeat, onCheckedChange = null)
                    },
                    colors = ToggleChipDefaults.toggleChipColors(
                        checkedStartBackgroundColor = DarkCard,
                        checkedEndBackgroundColor = DarkCard,
                        uncheckedStartBackgroundColor = DarkCard,
                        uncheckedEndBackgroundColor = DarkCard
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                ToggleChip(
                    checked = uiState.keepScreenOn,
                    onCheckedChange = { onToggleKeepScreenOn() },
                    label = { Text("화면 켜짐 유지", fontSize = 13.sp) },
                    secondaryLabel = { Text("작동 중 화면 안 꺼짐", fontSize = 10.sp) },
                    toggleControl = {
                        Switch(checked = uiState.keepScreenOn, onCheckedChange = null)
                    },
                    colors = ToggleChipDefaults.toggleChipColors(
                        checkedStartBackgroundColor = DarkCard,
                        checkedEndBackgroundColor = DarkCard,
                        uncheckedStartBackgroundColor = DarkCard,
                        uncheckedEndBackgroundColor = DarkCard
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Chip(
                    onClick = onOpenSave,
                    label = { Text("누적 시간 저장", fontSize = 13.sp) },
                    secondaryLabel = {
                        Text(
                            text = "현재 ${TimerViewModel.formatTime(uiState.totalSeconds)}",
                            fontSize = 11.sp,
                            color = AmberTotal
                        )
                    },
                    colors = ChipDefaults.chipColors(backgroundColor = BlueStart.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Chip(
                    onClick = onOpenRecords,
                    label = { Text("기록 보기", fontSize = 13.sp) },
                    secondaryLabel = { Text("${uiState.records.size}건 저장됨", fontSize = 11.sp) },
                    colors = ChipDefaults.chipColors(backgroundColor = DarkCard),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun TimePickerScreen(
    initialMinutes: Int,
    onApply: (Int) -> Unit
) {
    var minutes by remember { mutableIntStateOf(initialMinutes.coerceIn(0, 180)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "시간 직접 설정",
            color = Color.LightGray,
            fontSize = 12.sp
        )

        Text(
            text = "${minutes}분",
            color = CyanAccent,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            listOf(-5, -1, 1, 5).forEach { delta ->
                Button(
                    onClick = { minutes = (minutes + delta).coerceIn(0, 180) },
                    colors = ButtonDefaults.buttonColors(backgroundColor = DarkButton),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                ) {
                    Text(
                        text = if (delta > 0) "+$delta" else "$delta",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Button(
            onClick = { onApply(minutes) },
            colors = ButtonDefaults.buttonColors(backgroundColor = BlueStart),
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "적용",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun SaveMemoScreen(
    totalText: String,
    onSave: (String) -> Unit
) {
    val listState = rememberScalingLazyListState()
    var customMemo by remember { mutableStateOf("") }
    val presets = listOf("집중", "공부", "운동", "휴식", "업무")

    Scaffold(
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("누적 $totalText", color = AmberTotal, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("메모를 선택하거나 입력", color = Color.LightGray, fontSize = 11.sp)
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkCard)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = customMemo,
                        onValueChange = { customMemo = it },
                        singleLine = true,
                        cursorBrush = SolidColor(CyanAccent),
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        decorationBox = { inner ->
                            if (customMemo.isEmpty()) {
                                Text("직접 입력...", color = Color.Gray, fontSize = 13.sp)
                            }
                            inner()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(BlueStart)
                            .clickable { onSave(customMemo) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "저장",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            items(presets) { preset ->
                Chip(
                    onClick = { onSave(preset) },
                    label = { Text(preset, fontSize = 13.sp) },
                    colors = ChipDefaults.chipColors(backgroundColor = DarkButton),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RecordsScreen(
    records: List<TimerRecord>,
    onDeleteRecord: (Long) -> Unit,
    onClearAll: () -> Unit
) {
    val listState = rememberScalingLazyListState()
    var confirmClear by remember { mutableStateOf(false) }

    Scaffold(
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Text(
                    text = "누적 기록",
                    color = AmberTotal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (records.isEmpty()) {
                item {
                    Text(
                        text = "저장된 기록이 없습니다.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            } else {
                items(records, key = { it.id }) { rec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkCard)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${rec.memo}  [${rec.time}]",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = rec.date,
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "삭제",
                            tint = RedReset,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onDeleteRecord(rec.id) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Chip(
                        onClick = {
                            if (confirmClear) {
                                onClearAll()
                                confirmClear = false
                            } else {
                                confirmClear = true
                            }
                        },
                        label = {
                            Text(
                                text = if (confirmClear) "한 번 더 누르면 전체 삭제" else "기록 전체 삭제",
                                fontSize = 12.sp
                            )
                        },
                        colors = ChipDefaults.chipColors(backgroundColor = RedReset.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

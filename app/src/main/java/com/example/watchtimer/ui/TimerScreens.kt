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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.wear.compose.material.HorizontalPageIndicator
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.PageIndicatorState
import androidx.wear.compose.material.Picker
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.ToggleChip
import androidx.wear.compose.material.ToggleChipDefaults
import androidx.wear.compose.material.rememberPickerState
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
fun WatchTimerApp(
    uiState: TimerUiState,
    onAddMinutes: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onApplyCustomMinutes: (Int) -> Unit,
    onToggleAutoRepeat: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onSaveRecord: (String) -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onClearAllRecords: () -> Unit
) {
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            val pagerState = rememberPagerState(pageCount = { 2 })
            val pageIndicatorState = remember(pagerState) {
                object : PageIndicatorState {
                    override val pageOffset: Float
                        get() = pagerState.currentPageOffsetFraction
                    override val selectedPage: Int
                        get() = pagerState.currentPage
                    override val pageCount: Int
                        get() = pagerState.pageCount
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> TimerMainScreen(
                            uiState = uiState,
                            onAddMinutes = onAddMinutes,
                            onToggleTimer = onToggleTimer,
                            onResetTimer = onResetTimer,
                            onOpenTimePicker = { navController.navigate("time_picker") }
                        )
                        else -> SettingsAndMenuScreen(
                            uiState = uiState,
                            onToggleAutoRepeat = onToggleAutoRepeat,
                            onToggleKeepScreenOn = onToggleKeepScreenOn,
                            onOpenSave = { navController.navigate("save_memo") },
                            onOpenRecords = { navController.navigate("records") }
                        )
                    }
                }

                HorizontalPageIndicator(
                    pageIndicatorState = pageIndicatorState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                )
            }
        }

        composable("time_picker") {
            TimePickerScreen(
                initialMinutes = (uiState.remainingSeconds / 60).toInt().coerceIn(0, 180),
                onApply = { mins ->
                    onApplyCustomMinutes(mins)
                    navController.popBackStack()
                }
            )
        }

        composable("save_memo") {
            SaveMemoScreen(
                totalText = TimerViewModel.formatTime(uiState.totalSeconds),
                onSave = { memo ->
                    onSaveRecord(memo)
                    navController.popBackStack()
                }
            )
        }

        composable("records") {
            RecordsScreen(
                records = uiState.records,
                onDeleteRecord = onDeleteRecord,
                onClearAll = onClearAllRecords
            )
        }
    }
}

@Composable
private fun TimerMainScreen(
    uiState: TimerUiState,
    onAddMinutes: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onOpenTimePicker: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 상단: 총 누적 시간 + 반복 상태 배지
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Text(
                text = "누적 ${TimerViewModel.formatTime(uiState.totalSeconds)}",
                color = AmberTotal,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            if (uiState.autoRepeat) {
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                    imageVector = Icons.Rounded.Repeat,
                    contentDescription = "자동 반복 켜짐",
                    tint = AmberTotal,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // 중앙: 남은 시간 (탭하면 시간 직접 설정)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenTimePicker)
                .padding(vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = TimerViewModel.formatTime(uiState.remainingSeconds),
                color = CyanAccent,
                fontSize = if (uiState.remainingSeconds >= 3600) 32.sp else 40.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        // 중하단: +10 / +20 / +30 퀵 추가 버튼
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            listOf(10, 20, 30).forEach { mins ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(DarkButton)
                        .clickable { onAddMinutes(mins) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+${mins}분",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 최하단: 리셋 & 시작/정지 원형 버튼
        Row(
            modifier = Modifier.padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onResetTimer,
                colors = ButtonDefaults.buttonColors(backgroundColor = RedReset),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "리셋",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Button(
                onClick = onToggleTimer,
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (uiState.isRunning) OrangePause else BlueStart
                ),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (uiState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (uiState.isRunning) "정지" else "시작",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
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
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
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
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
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
    val pickerState = rememberPickerState(
        initialNumberOfOptions = 181,
        initiallySelectedOption = initialMinutes.coerceIn(0, 180),
        repeatItems = false
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "시간 설정 (분)",
            color = Color.LightGray,
            fontSize = 12.sp
        )

        Picker(
            state = pickerState,
            contentDescription = "분 선택",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { option ->
            Text(
                text = "${option}분",
                color = if (option == pickerState.selectedOption) CyanAccent else Color.Gray,
                fontSize = if (option == pickerState.selectedOption) 26.sp else 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = { onApply(pickerState.selectedOption) },
            colors = ButtonDefaults.buttonColors(backgroundColor = BlueStart),
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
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
                            imageVector = Icons.Rounded.Check,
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
                            imageVector = Icons.Rounded.Delete,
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

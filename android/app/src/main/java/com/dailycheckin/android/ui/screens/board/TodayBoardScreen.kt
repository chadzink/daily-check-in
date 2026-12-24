package com.dailycheckin.android.ui.screens.board

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.dailycheckin.android.ui.components.VoiceAppendMode
import com.dailycheckin.android.ui.components.VoiceMicIconButton
import com.dailycheckin.android.ui.components.mergeDictatedText
import com.dailycheckin.android.ui.components.rememberVoiceInputLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailycheckin.android.data.local.UiPreferences
import com.dailycheckin.android.ui.components.ExecutionSectionCard
import com.dailycheckin.android.ui.components.TaskItemCard
import com.dailycheckin.android.ui.screens.taskdetail.TaskDetailBottomSheet
import com.dailycheckin.android.ui.theme.Amber
import com.dailycheckin.android.ui.theme.AmberLight
import com.dailycheckin.android.ui.theme.BrandIndigo
import com.dailycheckin.android.ui.theme.CoolSilver
import com.dailycheckin.android.ui.theme.CrispSnow
import com.dailycheckin.android.ui.theme.DangerGlassBg
import com.dailycheckin.android.ui.theme.DangerGlassBorder
import com.dailycheckin.android.ui.theme.DeepSlateCanvas
import com.dailycheckin.android.ui.theme.Emerald
import com.dailycheckin.android.ui.theme.EmeraldLight
import com.dailycheckin.android.ui.theme.IndigoBright
import com.dailycheckin.android.ui.theme.MidnightSurface
import com.dailycheckin.android.ui.theme.MutedSlate
import com.dailycheckin.android.ui.theme.PureWhite
import com.dailycheckin.android.ui.theme.Rose
import com.dailycheckin.android.ui.theme.SkyCta
import com.dailycheckin.android.ui.theme.SkyElectric
import com.dailycheckin.android.ui.theme.SkyLight
import com.dailycheckin.android.ui.theme.SurfaceContainer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayBoardScreen(
    modifier: Modifier = Modifier,
    selectedDate: String? = null,
    refreshTrigger: Int = 0,
    onSelectDate: (String) -> Unit = {},
    onStartCheckIn: () -> Unit = {},
    onStartCheckOut: () -> Unit = {},
    viewModel: TodayBoardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(selectedDate) {
        if (!selectedDate.isNullOrBlank() && selectedDate != state.selectedDate) {
            viewModel.selectDate(selectedDate)
        }
    }

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            viewModel.refresh()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepSlateCanvas,
        floatingActionButton = {
            if (!state.isReadOnly) {
                FloatingActionButton(
                    onClick = viewModel::openQuickAdd,
                    containerColor = BrandIndigo,
                    contentColor = PureWhite,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add Today task"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Compact Top App Bar
            Surface(
                color = MidnightSurface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, SurfaceContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(IndigoBright, SkyCta))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Layers,
                            contentDescription = "DailyCheckIn",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatDisplayDate(state.selectedDate),
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispSnow
                        )
                        Text(
                            text = when {
                                state.isReadOnly -> "Historical · Read-only"
                                state.isFutureDate -> "Planning Future Day"
                                else -> "Daily Execution Board"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                state.isReadOnly -> AmberLight
                                state.isFutureDate -> SkyLight
                                else -> MutedSlate
                            }
                        )
                    }
                    IconButton(onClick = viewModel::refresh) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh board",
                            tint = CoolSilver
                        )
                    }
                    IconButton(onClick = viewModel::signOut) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = CoolSilver
                        )
                    }
                }
            }

            if (state.isLoading && state.session == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = IndigoBright)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Error Banner
                    if (state.errorMessage != null) {
                        item(key = "error-banner") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DangerGlassBg,
                                border = BorderStroke(1.dp, DangerGlassBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = state.errorMessage.orEmpty(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CrispSnow,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = viewModel::refresh) {
                                        Text("Retry", color = Rose)
                                    }
                                }
                            }
                        }
                    }

                    // Board Day Selector Stepper (< Thu, Dec 18 > + Today reset chip)
                    item(key = "day-stepper") {
                        BoardDayStepper(
                            selectedDate = state.selectedDate,
                            isToday = state.selectedDate == state.todayDate,
                            onPreviousDay = {
                                val next = viewModel.stepDate(-1)
                                onSelectDate(next)
                            },
                            onNextDay = {
                                val next = viewModel.stepDate(1)
                                onSelectDate(next)
                            },
                            onJumpToToday = {
                                val today = viewModel.jumpToToday()
                                onSelectDate(today)
                            }
                        )
                    }

                    // Session Status Bar
                    item(key = "session-status") {
                        SessionStatusBar(
                            checkInAt = state.session?.checkInAt,
                            checkOutAt = state.session?.checkOutAt,
                            isReadOnly = state.isReadOnly,
                            isFutureDate = state.isFutureDate,
                            onStartCheckIn = onStartCheckIn,
                            onStartCheckOut = onStartCheckOut
                        )
                    }

                    // TODAY Row
                    item(key = "row-today") {
                        ExecutionSectionCard(
                            title = "Today",
                            count = state.todayTasks.size,
                            accentColor = SkyLight,
                            icon = Icons.Filled.Today,
                            isCollapsed = state.collapsedRows.todayCollapsed,
                            emptyMessage = "No tasks scheduled for Today yet. Tap + to add one.",
                            onToggleCollapse = { viewModel.toggleRowCollapsed(UiPreferences.ROW_TODAY) }
                        ) {
                            state.todayTasks.forEachIndexed { index, task ->
                                TaskItemCard(
                                    task = task,
                                    rankIndex = index,
                                    isInteractive = !state.isReadOnly,
                                    onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                                    onClick = { viewModel.openTaskDetail(task) },
                                    onToggleSubtask = { subId -> viewModel.toggleSubtaskCompletion(task, subId) },
                                    onMoveUp = if (!state.isReadOnly) {
                                        { viewModel.moveTodayTask(index, index - 1) }
                                    } else {
                                        null
                                    },
                                    onMoveDown = if (!state.isReadOnly) {
                                        { viewModel.moveTodayTask(index, index + 1) }
                                    } else {
                                        null
                                    },
                                    canMoveUp = index > 0,
                                    canMoveDown = index < state.todayTasks.lastIndex
                                )
                            }
                        }
                    }

                    // BLOCKED Row
                    item(key = "row-blocked") {
                        ExecutionSectionCard(
                            title = "Blocked",
                            count = state.blockedTasks.size,
                            accentColor = AmberLight,
                            icon = Icons.Filled.WarningAmber,
                            isCollapsed = state.collapsedRows.blockedCollapsed,
                            emptyMessage = "Nothing blocked — clear runway!",
                            onToggleCollapse = { viewModel.toggleRowCollapsed(UiPreferences.ROW_BLOCKED) }
                        ) {
                            state.blockedTasks.forEach { task ->
                                TaskItemCard(
                                    task = task,
                                    rankIndex = null,
                                    isInteractive = !state.isReadOnly,
                                    onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                                    onClick = { viewModel.openTaskDetail(task) },
                                    onToggleSubtask = { subId -> viewModel.toggleSubtaskCompletion(task, subId) }
                                )
                            }
                        }
                    }

                    // YESTERDAY Row (read-only accomplishments, collapsed by default)
                    item(key = "row-yesterday") {
                        ExecutionSectionCard(
                            title = "Yesterday",
                            subtitle = state.yesterdayDate?.let { formatShortDate(it) },
                            count = state.yesterdayTasks.size,
                            accentColor = EmeraldLight,
                            icon = Icons.Filled.CheckCircle,
                            isCollapsed = state.collapsedRows.yesterdayCollapsed,
                            emptyMessage = "No completed accomplishments recorded for the prior workday.",
                            onToggleCollapse = { viewModel.toggleRowCollapsed(UiPreferences.ROW_YESTERDAY) }
                        ) {
                            state.yesterdayTasks.forEach { task ->
                                TaskItemCard(
                                    task = task,
                                    rankIndex = null,
                                    isInteractive = false,
                                    onToggleComplete = {}
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isQuickAddOpen) {
        QuickAddTaskDialog(
            isSubmitting = state.isCreatingTask,
            onDismiss = viewModel::dismissQuickAdd,
            onSubmit = viewModel::createTodayTask
        )
    }

    state.selectedDetail?.let { target ->
        TaskDetailBottomSheet(
            target = target,
            todayIsoDate = state.todayDate,
            isSaving = state.isSavingDetail,
            onDismiss = viewModel::dismissTaskDetail,
            onSave = viewModel::saveTaskDetail,
            onReschedule = viewModel::rescheduleTask,
            onBlock = viewModel::blockSelectedTask,
            onUnblock = viewModel::unblockSelectedTask,
            onDemoteToBacklog = viewModel::demoteSelectedTask,
            onArchive = viewModel::archiveSelectedTask
        )
    }
}

@Composable
private fun BoardDayStepper(
    selectedDate: String,
    isToday: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToToday: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurface.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, SurfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousDay) {
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = "Previous day",
                    tint = CoolSilver
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = SkyLight,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = formatDisplayDate(selectedDate),
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispSnow
                )
                if (!isToday) {
                    Surface(
                        onClick = onJumpToToday,
                        shape = CircleShape,
                        color = BrandIndigo.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, IndigoBright.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispSnow,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onNextDay) {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Next day",
                    tint = CoolSilver
                )
            }
        }
    }
}

@Composable
private fun SessionStatusBar(
    checkInAt: String?,
    checkOutAt: String?,
    isReadOnly: Boolean,
    isFutureDate: Boolean,
    onStartCheckIn: () -> Unit,
    onStartCheckOut: () -> Unit
) {
    val isCheckedIn = !checkInAt.isNullOrBlank()
    val isCheckedOut = !checkOutAt.isNullOrBlank()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurface.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, SurfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isFutureDate) {
                    StatusPill(
                        text = "Future Day Plan",
                        accent = SkyElectric,
                        textColor = SkyLight,
                        icon = Icons.Filled.CalendarMonth
                    )
                } else if (isCheckedIn) {
                    StatusPill(
                        text = "Checked In at ${formatTime(checkInAt)}",
                        accent = Emerald,
                        textColor = EmeraldLight,
                        icon = Icons.Filled.WbSunny
                    )
                } else {
                    StatusPill(
                        text = if (isReadOnly) "No Check-in Recorded" else "Check-in Pending",
                        accent = Amber,
                        textColor = AmberLight,
                        icon = Icons.Filled.WbSunny
                    )
                }

                if (!isFutureDate) {
                    if (isCheckedOut) {
                        StatusPill(
                            text = "Out ${formatTime(checkOutAt)}",
                            accent = IndigoBright,
                            textColor = CoolSilver,
                            icon = Icons.Filled.NightsStay
                        )
                    } else if (isCheckedIn) {
                        StatusPill(
                            text = if (isReadOnly) "Closed" else "In Progress",
                            accent = SkyElectric,
                            textColor = SkyLight,
                            icon = Icons.Filled.CheckCircle
                        )
                    }
                }
            }

            if (!isReadOnly && !isFutureDate && (!isCheckedIn || !isCheckedOut)) {
                if (!isCheckedIn) {
                    Button(
                        onClick = onStartCheckIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandIndigo,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WbSunny,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Start Morning Check-In",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                } else {
                    Button(
                        onClick = onStartCheckOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceContainer,
                            contentColor = CrispSnow
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NightsStay,
                            contentDescription = null,
                            tint = IndigoBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "End-of-Day Check-Out",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    accent: Color,
    textColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        shape = CircleShape,
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = textColor
            )
        }
    }
}

@Composable
private fun QuickAddTaskDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    val launchVoiceInput = rememberVoiceInputLauncher(
        prompt = "Speak your task title",
        onResult = { dictated ->
            title = mergeDictatedText(title, dictated, VoiceAppendMode.SPACE)
        }
    )

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = MidnightSurface,
        titleContentColor = CrispSnow,
        textContentColor = CoolSilver,
        title = {
            Text(
                text = "Add Today Task",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("What are you shipping today?", color = MutedSlate) },
                    trailingIcon = {
                        VoiceMicIconButton(
                            contentDescription = "Dictate task title",
                            enabled = !isSubmitting,
                            onClick = launchVoiceInput
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DeepSlateCanvas,
                        unfocusedContainerColor = DeepSlateCanvas,
                        focusedBorderColor = IndigoBright,
                        unfocusedBorderColor = SurfaceContainer,
                        focusedTextColor = CrispSnow,
                        unfocusedTextColor = CrispSnow
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title) },
                enabled = title.isNotBlank() && !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandIndigo,
                    contentColor = PureWhite
                )
            ) {
                Text(if (isSubmitting) "Adding…" else "Add Task")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Cancel", color = CoolSilver)
            }
        }
    )
}

internal fun formatDisplayDate(isoDate: String): String {
    return runCatching {
        val parsed = LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE)
        parsed.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
    }.getOrDefault(isoDate)
}

internal fun formatShortDate(isoDate: String): String {
    return runCatching {
        val parsed = LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE)
        parsed.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))
    }.getOrDefault(isoDate)
}

internal fun formatTime(isoTimestamp: String?): String {
    if (isoTimestamp.isNullOrBlank()) return ""
    return runCatching {
        val instant = Instant.parse(isoTimestamp)
        val localTime = instant.atZone(ZoneId.systemDefault()).toLocalTime()
        localTime.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
    }.getOrDefault("")
}

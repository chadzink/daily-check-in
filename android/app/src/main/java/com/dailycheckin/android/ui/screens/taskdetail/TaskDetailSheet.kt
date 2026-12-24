package com.dailycheckin.android.ui.screens.taskdetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import com.dailycheckin.android.ui.components.VoiceAppendMode
import com.dailycheckin.android.ui.components.VoiceMicIconButton
import com.dailycheckin.android.ui.components.mergeDictatedText
import com.dailycheckin.android.ui.components.rememberVoiceInputLauncher
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.dailycheckin.android.data.remote.dto.SubtaskDto
import com.dailycheckin.android.ui.theme.Amber
import com.dailycheckin.android.ui.theme.AmberLight
import com.dailycheckin.android.ui.theme.BrandIndigo
import com.dailycheckin.android.ui.theme.CoolSilver
import com.dailycheckin.android.ui.theme.CrispSnow
import com.dailycheckin.android.ui.theme.DeepSlateCanvas
import com.dailycheckin.android.ui.theme.Emerald
import com.dailycheckin.android.ui.theme.EmeraldLight
import com.dailycheckin.android.ui.theme.IndigoBright
import com.dailycheckin.android.ui.theme.MidnightSurface
import com.dailycheckin.android.ui.theme.MonoCounterStyle
import com.dailycheckin.android.ui.theme.MutedSlate
import com.dailycheckin.android.ui.theme.PureWhite
import com.dailycheckin.android.ui.theme.Rose
import com.dailycheckin.android.ui.theme.SkyElectric
import com.dailycheckin.android.ui.theme.SkyLight
import com.dailycheckin.android.ui.theme.SurfaceContainer
import com.dailycheckin.android.ui.theme.SurfaceElevated
import com.dailycheckin.android.ui.theme.Violet
import com.dailycheckin.android.ui.theme.VioletLight
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

enum class TaskDetailSource {
    TODAY,
    BLOCKED,
    BACKLOG
}

data class TaskDetailTarget(
    val taskId: String,
    val dayTaskId: String? = null,
    val sourceDate: String? = null,
    val title: String,
    val description: String = "",
    val source: TaskDetailSource,
    val blockerReason: String? = null,
    val subtasks: List<SubtaskDto> = emptyList(),
    val isReadOnly: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailBottomSheet(
    target: TaskDetailTarget,
    todayIsoDate: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, subtasks: List<SubtaskDto>) -> Unit,
    onReschedule: (targetIsoDate: String) -> Unit,
    onBlock: ((reason: String) -> Unit)? = null,
    onUnblock: (() -> Unit)? = null,
    onDemoteToBacklog: (() -> Unit)? = null,
    onPullToToday: (() -> Unit)? = null,
    onArchive: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(target.taskId) { mutableStateOf(target.title) }
    var description by remember(target.taskId) { mutableStateOf(target.description) }
    var subtasks by remember(target.taskId) { mutableStateOf(target.subtasks) }
    var newSubtaskTitle by remember(target.taskId) { mutableStateOf("") }
    var isPreviewNotes by remember(target.taskId) { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showArchiveConfirm by remember { mutableStateOf(false) }

    val (statusLabel, statusAccent, statusTextColor) = when (target.source) {
        TaskDetailSource.TODAY -> Triple("Today", SkyElectric, SkyLight)
        TaskDetailSource.BLOCKED -> Triple("Blocked", Amber, AmberLight)
        TaskDetailSource.BACKLOG -> Triple("Backlog", Violet, VioletLight)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header row: status pill + reschedule chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = statusAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusTextColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                if (!target.isReadOnly) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceContainer,
                        border = BorderStroke(1.dp, SurfaceElevated),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) { showDatePicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = "Reschedule",
                                tint = SkyLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Reschedule",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispSnow
                            )
                        }
                    }
                }
            }

            // Editable Title
            OutlinedTextField(
                value = title,
                onValueChange = { if (!target.isReadOnly) title = it },
                enabled = !target.isReadOnly,
                label = { Text("Task Title") },
                singleLine = false,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = sheetInputColors()
            )

            // Active blocker callout if blocked
            if (target.source == TaskDetailSource.BLOCKED && !target.blockerReason.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Amber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Amber.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "Blocked",
                            tint = AmberLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Blocked: ${target.blockerReason}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberLight
                        )
                    }
                }
            }

            // Subtasks Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val doneCount = subtasks.count { it.isCompleted }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Subtasks",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispSnow
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (subtasks.isNotEmpty() && doneCount == subtasks.size) {
                            Emerald.copy(alpha = 0.14f)
                        } else {
                            SurfaceContainer
                        }
                    ) {
                        Text(
                            text = "$doneCount/${subtasks.size}",
                            style = MonoCounterStyle,
                            color = if (subtasks.isNotEmpty() && doneCount == subtasks.size) {
                                EmeraldLight
                            } else {
                                CoolSilver
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                subtasks.forEachIndexed { idx, subtask ->
                    SubtaskRowItem(
                        subtask = subtask,
                        enabled = !target.isReadOnly,
                        onToggle = {
                            subtasks = subtasks.mapIndexed { i, item ->
                                if (i == idx) item.copy(isCompleted = !item.isCompleted) else item
                            }
                        },
                        onDelete = {
                            subtasks = subtasks.filterIndexed { i, _ -> i != idx }
                                .mapIndexed { orderIdx, item -> item.copy(order = orderIdx + 1) }
                        }
                    )
                }

                if (!target.isReadOnly && subtasks.size < 50) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newSubtaskTitle,
                            onValueChange = { if (it.length <= 250) newSubtaskTitle = it },
                            placeholder = { Text("+ Add subtask", color = MutedSlate) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = sheetInputColors()
                        )
                        IconButton(
                            onClick = {
                                val trimmed = newSubtaskTitle.trim()
                                if (trimmed.isNotEmpty()) {
                                    subtasks = subtasks + SubtaskDto(
                                        id = UUID.randomUUID().toString(),
                                        title = trimmed,
                                        isCompleted = false,
                                        order = subtasks.size + 1
                                    )
                                    newSubtaskTitle = ""
                                }
                            },
                            enabled = newSubtaskTitle.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (newSubtaskTitle.isNotBlank()) BrandIndigo else SurfaceContainer
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add subtask",
                                tint = if (newSubtaskTitle.isNotBlank()) PureWhite else MutedSlate
                            )
                        }
                    }
                }
            }

            // Notes Section with Edit / Preview toggle
            val launchNotesVoiceInput = rememberVoiceInputLauncher(
                prompt = "Dictate task notes",
                onResult = { dictated ->
                    if (!target.isReadOnly) {
                        description = mergeDictatedText(
                            description,
                            dictated,
                            VoiceAppendMode.NEWLINE
                        )
                    }
                }
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Notes (Markdown)",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispSnow
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!isPreviewNotes && !target.isReadOnly) {
                            VoiceMicIconButton(
                                contentDescription = "Dictate task notes",
                                onClick = launchNotesVoiceInput
                            )
                        }
                        TextButton(onClick = { isPreviewNotes = !isPreviewNotes }) {
                            Text(
                                text = if (isPreviewNotes) "Edit" else "Preview",
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyLight
                            )
                        }
                    }
                }

                if (isPreviewNotes) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 84.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = DeepSlateCanvas.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, SurfaceContainer)
                    ) {
                        Text(
                            text = description.ifBlank { "No notes added yet." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (description.isBlank()) MutedSlate else CoolSilver,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (!target.isReadOnly) description = it },
                        enabled = !target.isReadOnly,
                        placeholder = { Text("Add context, links, or notes…", color = MutedSlate) },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = sheetInputColors()
                    )
                }
            }

            HorizontalDivider(color = SurfaceContainer)

            // Secondary Status / Lifecycle Actions
            if (!target.isReadOnly) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (target.source) {
                        TaskDetailSource.TODAY -> {
                            if (onBlock != null) {
                                OutlinedButton(
                                    onClick = { showBlockDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Amber.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Amber.copy(alpha = 0.1f),
                                        contentColor = AmberLight
                                    )
                                ) {
                                    Text("Block", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            if (onDemoteToBacklog != null) {
                                OutlinedButton(
                                    onClick = onDemoteToBacklog,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Violet.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Violet.copy(alpha = 0.1f),
                                        contentColor = VioletLight
                                    )
                                ) {
                                    Text("To Backlog", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        TaskDetailSource.BLOCKED -> {
                            if (onUnblock != null) {
                                OutlinedButton(
                                    onClick = onUnblock,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SkyElectric.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = SkyElectric.copy(alpha = 0.1f),
                                        contentColor = SkyLight
                                    )
                                ) {
                                    Text("Unblock", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            if (onDemoteToBacklog != null) {
                                OutlinedButton(
                                    onClick = onDemoteToBacklog,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Violet.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Violet.copy(alpha = 0.1f),
                                        contentColor = VioletLight
                                    )
                                ) {
                                    Text("To Backlog", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        TaskDetailSource.BACKLOG -> {
                            if (onPullToToday != null) {
                                OutlinedButton(
                                    onClick = onPullToToday,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SkyElectric.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = SkyElectric.copy(alpha = 0.12f),
                                        contentColor = SkyLight
                                    )
                                ) {
                                    Text("Pull to Today", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = { showArchiveConfirm = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Rose.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Archive task",
                            tint = Rose
                        )
                    }
                }

                // Primary Save Button
                Button(
                    onClick = { onSave(title.trim(), description, subtasks) },
                    enabled = title.isNotBlank() && !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandIndigo,
                        contentColor = PureWhite
                    )
                ) {
                    Text(
                        text = if (isSaving) "Saving…" else "Save Changes",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val tomorrowUtcMillis = remember(todayIsoDate) {
            val today = runCatching { LocalDate.parse(todayIsoDate) }
                .getOrDefault(LocalDate.now(java.time.ZoneId.systemDefault()))
            today.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = tomorrowUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= tomorrowUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .format(DateTimeFormatter.ISO_LOCAL_DATE)
                            showDatePicker = false
                            onReschedule(picked)
                        }
                    }
                ) {
                    Text("Move Task", color = SkyLight)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = CoolSilver)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showBlockDialog && onBlock != null) {
        var blockerReason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            containerColor = MidnightSurface,
            titleContentColor = CrispSnow,
            textContentColor = CoolSilver,
            title = { Text("Block Task") },
            text = {
                OutlinedTextField(
                    value = blockerReason,
                    onValueChange = { blockerReason = it },
                    placeholder = { Text("What is blocking this task?", color = MutedSlate) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = sheetInputColors()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBlockDialog = false
                        onBlock(blockerReason.trim())
                    },
                    enabled = blockerReason.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Amber,
                        contentColor = DeepSlateCanvas
                    )
                ) {
                    Text("Mark Blocked")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) {
                    Text("Cancel", color = CoolSilver)
                }
            }
        )
    }

    if (showArchiveConfirm) {
        AlertDialog(
            onDismissRequest = { showArchiveConfirm = false },
            containerColor = MidnightSurface,
            titleContentColor = CrispSnow,
            textContentColor = CoolSilver,
            title = { Text("Archive Task?") },
            text = { Text("This task will be removed from your active board and backlog.") },
            confirmButton = {
                Button(
                    onClick = {
                        showArchiveConfirm = false
                        onArchive()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Rose,
                        contentColor = PureWhite
                    )
                ) {
                    Text("Archive")
                }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveConfirm = false }) {
                    Text("Cancel", color = CoolSilver)
                }
            }
        )
    }
}

@Composable
private fun SubtaskRowItem(
    subtask: SubtaskDto,
    enabled: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = DeepSlateCanvas.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, SurfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .toggleable(
                        value = subtask.isCompleted,
                        enabled = enabled,
                        role = Role.Checkbox,
                        onValueChange = { onToggle() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (subtask.isCompleted) Emerald else SurfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (subtask.isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Subtask completed",
                            tint = PureWhite,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Text(
                text = subtask.title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (subtask.isCompleted) MutedSlate else CrispSnow,
                textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier.weight(1f)
            )
            if (enabled) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Remove subtask",
                        tint = MutedSlate,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun sheetInputColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DeepSlateCanvas.copy(alpha = 0.85f),
    unfocusedContainerColor = DeepSlateCanvas.copy(alpha = 0.85f),
    focusedBorderColor = IndigoBright,
    unfocusedBorderColor = SurfaceContainer,
    focusedTextColor = CrispSnow,
    unfocusedTextColor = CrispSnow,
    focusedLabelColor = CoolSilver,
    unfocusedLabelColor = MutedSlate,
    cursorColor = IndigoBright
)

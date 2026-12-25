package com.dailycheckin.android.ui.screens.backlog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailycheckin.android.data.remote.dto.TaskDto
import com.dailycheckin.android.ui.components.InlineSubtasksChecklist
import com.dailycheckin.android.ui.components.ReorderStepButtons
import com.dailycheckin.android.ui.screens.taskdetail.TaskDetailBottomSheet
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

@Composable
fun BacklogScreen(
    modifier: Modifier = Modifier,
    selectedDate: String? = null,
    onBoardMutated: () -> Unit = {},
    viewModel: BacklogViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(selectedDate) {
        if (!selectedDate.isNullOrBlank() && selectedDate != state.selectedDate) {
            viewModel.setSelectedDate(selectedDate)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepSlateCanvas,
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::openQuickAdd,
                containerColor = BrandIndigo,
                contentColor = PureWhite,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add backlog task"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Violet-accented Backlog Header
            Surface(
                color = MidnightSurface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, SurfaceContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Violet.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ViewList,
                            contentDescription = "Backlog",
                            tint = VioletLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Global Backlog",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispSnow
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = Violet.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Violet.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = state.allTasks.size.toString(),
                            style = MonoCounterStyle,
                            color = VioletLight,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = viewModel::refresh) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh backlog",
                            tint = CoolSilver
                        )
                    }
                }
            }

            // Search / Filter Input
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = { Text("Search backlog tasks…", color = MutedSlate) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MutedSlate
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MidnightSurface,
                    unfocusedContainerColor = MidnightSurface,
                    focusedBorderColor = Violet,
                    unfocusedBorderColor = SurfaceContainer,
                    focusedTextColor = CrispSnow,
                    unfocusedTextColor = CrispSnow,
                    cursorColor = VioletLight
                )
            )

            if (state.isLoading && state.allTasks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = VioletLight)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.errorMessage != null) {
                        item(key = "backlog-error") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DangerGlassBg,
                                border = BorderStroke(1.dp, DangerGlassBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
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

                    if (state.filteredTasks.isEmpty()) {
                        item(key = "backlog-empty") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MidnightSurface.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, SurfaceContainer)
                            ) {
                                Box(
                                    modifier = Modifier.padding(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (state.searchQuery.isBlank()) {
                                            "Your Global Backlog is empty. Tap + to capture an idea."
                                        } else {
                                            "No backlog tasks match \"${state.searchQuery}\"."
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MutedSlate
                                    )
                                }
                            }
                        }
                    } else {
                        val showReorder = state.searchQuery.isBlank()
                        itemsIndexed(
                            items = state.filteredTasks,
                            key = { _, task -> task.id }
                        ) { index, task ->
                            BacklogTaskCard(
                                task = task,
                                rank = index + 1,
                                isPulling = state.pullingTaskIds.contains(task.id),
                                isPullDisabled = state.isPullDisabled,
                                onClick = { viewModel.openTaskDetail(task) },
                                onToggleSubtask = { subId -> viewModel.toggleSubtaskCompletion(task, subId) },
                                showReorderControls = showReorder,
                                canMoveUp = index > 0,
                                canMoveDown = index < state.filteredTasks.lastIndex,
                                onMoveUp = { viewModel.moveBacklogTask(index, index - 1) },
                                onMoveDown = { viewModel.moveBacklogTask(index, index + 1) },
                                onPullToToday = {
                                    viewModel.pullToToday(task.id, onSuccess = onBoardMutated)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isQuickAddOpen) {
        AddBacklogTaskDialog(
            isSubmitting = state.isCreatingTask,
            onDismiss = viewModel::dismissQuickAdd,
            onSubmit = viewModel::createBacklogTask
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
            onPullToToday = if (!state.isPullDisabled) {
                {
                    viewModel.pullToToday(target.taskId, onSuccess = onBoardMutated)
                }
            } else {
                null
            },
            onArchive = viewModel::archiveTask
        )
    }
}

@Composable
private fun BacklogTaskCard(
    task: TaskDto,
    rank: Int,
    isPulling: Boolean,
    isPullDisabled: Boolean,
    onClick: () -> Unit,
    onToggleSubtask: (String) -> Unit,
    showReorderControls: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onPullToToday: () -> Unit
) {
    val completedSubtasks = task.subtasks.count { it.isCompleted }
    val totalSubtasks = task.subtasks.size
    var subtasksExpanded by rememberSaveable(task.id) { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SurfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "#$rank",
                    style = MonoCounterStyle,
                    color = VioletLight
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispSnow
                    )
                    if (task.description.isNotBlank()) {
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSlate,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (showReorderControls) {
                    ReorderStepButtons(
                        canMoveUp = canMoveUp,
                        canMoveDown = canMoveDown,
                        onMoveUp = onMoveUp,
                        onMoveDown = onMoveDown
                    )
                }
            }

            if (totalSubtasks > 0) {
                AnimatedVisibility(visible = subtasksExpanded) {
                    InlineSubtasksChecklist(
                        subtasks = task.subtasks,
                        isInteractive = true,
                        onToggleSubtask = onToggleSubtask
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (totalSubtasks > 0) {
                    val allDone = completedSubtasks == totalSubtasks
                    val chipColor = if (allDone) EmeraldLight else CoolSilver
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { subtasksExpanded = !subtasksExpanded },
                        shape = CircleShape,
                        color = if (allDone) Emerald.copy(alpha = 0.12f) else SurfaceContainer,
                        border = BorderStroke(1.dp, if (allDone) Emerald.copy(alpha = 0.25f) else SurfaceElevated)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Checklist,
                                contentDescription = null,
                                tint = chipColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$completedSubtasks/$totalSubtasks subtasks",
                                style = MonoCounterStyle,
                                color = chipColor
                            )
                            Icon(
                                imageVector = if (subtasksExpanded) Icons.Filled.ExpandMore else Icons.Filled.ChevronRight,
                                contentDescription = if (subtasksExpanded) "Collapse subtasks" else "Expand subtasks",
                                tint = chipColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                OutlinedButton(
                    onClick = onPullToToday,
                    enabled = !isPullDisabled && !isPulling,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, SkyElectric.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SkyElectric.copy(alpha = 0.12f),
                        contentColor = SkyLight
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPulling) "Pulling…" else "Pull to Today",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun AddBacklogTaskDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    val launchVoiceInput = rememberVoiceInputLauncher(
        prompt = "Speak your backlog task title",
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
                text = "Add Backlog Task",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Capture a task for later…", color = MutedSlate) },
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
                Text(if (isSubmitting) "Adding…" else "Add to Backlog")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Cancel", color = CoolSilver)
            }
        }
    )
}

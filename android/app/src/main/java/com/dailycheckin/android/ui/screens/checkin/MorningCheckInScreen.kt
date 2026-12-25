package com.dailycheckin.android.ui.screens.checkin

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import com.dailycheckin.android.ui.components.VoiceAppendMode
import com.dailycheckin.android.ui.components.VoiceMicIconButton
import com.dailycheckin.android.ui.components.mergeDictatedText
import com.dailycheckin.android.ui.components.rememberVoiceInputLauncher
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.RolloverAction
import com.dailycheckin.android.ui.components.ReorderStepButtons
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
import com.dailycheckin.android.ui.theme.MonoCounterStyle
import com.dailycheckin.android.ui.theme.MutedSlate
import com.dailycheckin.android.ui.theme.PureWhite
import com.dailycheckin.android.ui.theme.SkyElectric
import com.dailycheckin.android.ui.theme.SkyLight
import com.dailycheckin.android.ui.theme.SurfaceContainer
import com.dailycheckin.android.ui.theme.SurfaceElevated
import com.dailycheckin.android.ui.theme.Violet
import com.dailycheckin.android.ui.theme.VioletLight

@Composable
fun MorningCheckInScreen(
    onClose: () -> Unit,
    onCompleted: () -> Unit,
    viewModel: MorningCheckInViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted) {
            onCompleted()
        }
    }

    BackHandler(enabled = state.step > 1) {
        viewModel.previousStep()
    }

    val stepTitle = when (state.step) {
        1 -> "Step 1 of 3 · Review & Rollover"
        2 -> "Step 2 of 3 · Pull from Backlog"
        else -> "Step 3 of 3 · Prioritize Today"
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = DeepSlateCanvas,
        topBar = {
            Surface(
                color = MidnightSurface,
                border = BorderStroke(1.dp, SurfaceContainer)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Morning Check-In",
                                tint = CoolSilver
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Morning Check-In",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispSnow
                            )
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyLight
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { state.step / 3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = BrandIndigo,
                        trackColor = SurfaceContainer
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = MidnightSurface,
                border = BorderStroke(1.dp, SurfaceContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (state.step == 1) onClose() else viewModel.previousStep() },
                        enabled = !state.isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SurfaceElevated),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceContainer.copy(alpha = 0.6f),
                            contentColor = CoolSilver
                        )
                    ) {
                        Text(if (state.step == 1) "Cancel" else "Back")
                    }

                    Button(
                        onClick = {
                            if (state.step < 3) viewModel.nextStep() else viewModel.submitCheckIn()
                        },
                        enabled = !state.isLoading && !state.isSubmitting,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandIndigo,
                            contentColor = PureWhite
                        )
                    ) {
                        Text(
                            text = when {
                                state.isSubmitting -> "Checking In…"
                                state.step == 1 -> "Next: Backlog"
                                state.step == 2 -> "Continue to Prioritize"
                                else -> "Complete Check-In"
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = IndigoBright)
            }
        } else {
            val ctx = state.context
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.errorMessage != null) {
                    item(key = "checkin-error") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DangerGlassBg,
                            border = BorderStroke(1.dp, DangerGlassBorder)
                        ) {
                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispSnow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }
                    }
                }

                when (state.step) {
                    1 -> {
                        val yesterdayCount = ctx?.yesterdayTasks?.size ?: 0
                        item(key = "yesterday-banner") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = Emerald.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Emerald.copy(alpha = 0.28f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldLight
                                    )
                                    Text(
                                        text = "$yesterdayCount task(s) completed on your prior workday",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EmeraldLight
                                    )
                                }
                            }
                        }

                        val candidates = ctx?.rolloverCandidates.orEmpty()
                        item(key = "rollover-header") {
                            Text(
                                text = "Unfinished from Prior Workday (${candidates.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrispSnow
                            )
                        }

                        if (candidates.isEmpty()) {
                            item(key = "rollover-empty") {
                                EmptyCard("Clean slate! No unfinished tasks to roll over.")
                            }
                        } else {
                            items(items = candidates, key = { it.dayTaskId }) { candidate ->
                                val selectedAction = state.rolloverActions[candidate.dayTaskId]
                                    ?: if (candidate.status == DayStatus.BLOCKED) {
                                        RolloverAction.KEEP_BLOCKED
                                    } else {
                                        RolloverAction.ROLLOVER
                                    }
                                RolloverCandidateCard(
                                    candidate = candidate,
                                    selectedAction = selectedAction,
                                    onSelectAction = { viewModel.setRolloverAction(candidate.dayTaskId, it) }
                                )
                            }
                        }
                    }

                    2 -> {
                        val backlog = ctx?.backlogTasks.orEmpty()
                        item(key = "backlog-header") {
                            Text(
                                text = "Pull from Backlog (${state.selectedBacklogIds.size} selected)",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrispSnow
                            )
                        }

                        if (backlog.isEmpty()) {
                            item(key = "backlog-empty") {
                                EmptyCard("No unscheduled tasks in your Global Backlog.")
                            }
                        } else {
                            itemsIndexed(items = backlog, key = { _, task -> task.id }) { index, task ->
                                val isSelected = state.selectedBacklogIds.contains(task.id)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .toggleable(
                                            value = isSelected,
                                            role = Role.Checkbox,
                                            onValueChange = {
                                                viewModel.toggleBacklogSelection(task.id)
                                            }
                                        ),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) BrandIndigo.copy(alpha = 0.14f) else MidnightSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) IndigoBright else SurfaceContainer
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) BrandIndigo else SurfaceContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "Selected",
                                                    tint = PureWhite,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CrispSnow,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ReorderStepButtons(
                                            canMoveUp = index > 0,
                                            canMoveDown = index < backlog.lastIndex,
                                            onMoveUp = { viewModel.moveBacklogItem(index, index - 1) },
                                            onMoveDown = { viewModel.moveBacklogItem(index, index + 1) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item(key = "prioritize-header") {
                            Text(
                                text = "Today's Priority Order (${state.prioritizedToday.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrispSnow
                            )
                        }

                        if (state.prioritizedToday.isEmpty()) {
                            item(key = "prioritize-empty") {
                                EmptyCard("No tasks queued for Today yet. You can still check in and add tasks later.")
                            }
                        } else {
                            itemsIndexed(
                                items = state.prioritizedToday,
                                key = { _, item -> item.taskId }
                            ) { index, item ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MidnightSurface,
                                    border = BorderStroke(1.dp, SurfaceContainer)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "#${index + 1}",
                                            style = MonoCounterStyle,
                                            color = SkyLight
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = CrispSnow
                                            )
                                            Text(
                                                text = item.badge,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MutedSlate
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.movePrioritizedItem(index, index - 1) },
                                            enabled = index > 0
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ArrowUpward,
                                                contentDescription = "Move up",
                                                tint = if (index > 0) CoolSilver else SurfaceElevated
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.movePrioritizedItem(index, index + 1) },
                                            enabled = index < state.prioritizedToday.lastIndex
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ArrowDownward,
                                                contentDescription = "Move down",
                                                tint = if (index < state.prioritizedToday.lastIndex) CoolSilver else SurfaceElevated
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "morning-notes") {
                            val launchMorningVoiceInput = rememberVoiceInputLauncher(
                                prompt = "Dictate morning focus note",
                                onResult = { dictated ->
                                    viewModel.onNotesChanged(
                                        mergeDictatedText(
                                            state.notes,
                                            dictated,
                                            VoiceAppendMode.NEWLINE
                                        )
                                    )
                                }
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Morning Focus Note (Optional)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrispSnow
                                    )
                                    VoiceMicIconButton(
                                        contentDescription = "Dictate morning focus note",
                                        onClick = launchMorningVoiceInput
                                    )
                                }
                                OutlinedTextField(
                                    value = state.notes,
                                    onValueChange = viewModel::onNotesChanged,
                                    placeholder = { Text("Top theme or goal for today…", color = MutedSlate) },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MidnightSurface,
                                        unfocusedContainerColor = MidnightSurface,
                                        focusedBorderColor = IndigoBright,
                                        unfocusedBorderColor = SurfaceContainer,
                                        focusedTextColor = CrispSnow,
                                        unfocusedTextColor = CrispSnow,
                                        focusedLabelColor = CoolSilver,
                                        unfocusedLabelColor = MutedSlate
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RolloverCandidateCard(
    candidate: DayTaskWithDetailsDto,
    selectedAction: RolloverAction,
    onSelectAction: (RolloverAction) -> Unit
) {
    val isBlocked = candidate.status == DayStatus.BLOCKED

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, if (isBlocked) Amber.copy(alpha = 0.35f) else SurfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = candidate.title,
                style = MaterialTheme.typography.bodyMedium,
                color = CrispSnow
            )

            if (isBlocked && !candidate.blockerReason.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Amber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Amber.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "Blocked",
                            tint = AmberLight,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = candidate.blockerReason,
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberLight
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isBlocked) {
                    ActionChipButton(
                        label = "Keep Blocked",
                        selected = selectedAction == RolloverAction.KEEP_BLOCKED,
                        accent = Amber,
                        textColor = AmberLight,
                        onClick = { onSelectAction(RolloverAction.KEEP_BLOCKED) },
                        modifier = Modifier.weight(1f)
                    )
                    ActionChipButton(
                        label = "Unblock",
                        selected = selectedAction == RolloverAction.ROLLOVER,
                        accent = SkyElectric,
                        textColor = SkyLight,
                        onClick = { onSelectAction(RolloverAction.ROLLOVER) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    ActionChipButton(
                        label = "Keep Today",
                        selected = selectedAction == RolloverAction.ROLLOVER,
                        accent = SkyElectric,
                        textColor = SkyLight,
                        onClick = { onSelectAction(RolloverAction.ROLLOVER) },
                        modifier = Modifier.weight(1f)
                    )
                }
                ActionChipButton(
                    label = "Backlog",
                    selected = selectedAction == RolloverAction.DEMOTE,
                    accent = Violet,
                    textColor = VioletLight,
                    onClick = { onSelectAction(RolloverAction.DEMOTE) },
                    modifier = Modifier.weight(1f)
                )
                ActionChipButton(
                    label = "Done",
                    selected = selectedAction == RolloverAction.COMPLETE,
                    accent = Emerald,
                    textColor = EmeraldLight,
                    onClick = { onSelectAction(RolloverAction.COMPLETE) },
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun ActionChipButton(
    label: String,
    selected: Boolean,
    accent: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else SurfaceContainer.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (selected) accent else SurfaceElevated)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) textColor else MutedSlate,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurface.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, SurfaceContainer)
    ) {
        Box(
            modifier = Modifier.padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = MutedSlate
            )
        }
    }
}

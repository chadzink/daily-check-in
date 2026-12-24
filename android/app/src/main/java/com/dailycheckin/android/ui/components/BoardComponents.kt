package com.dailycheckin.android.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.SubtaskDto
import com.dailycheckin.android.ui.theme.Amber
import com.dailycheckin.android.ui.theme.AmberLight
import com.dailycheckin.android.ui.theme.CoolSilver
import com.dailycheckin.android.ui.theme.CrispSnow
import com.dailycheckin.android.ui.theme.Emerald
import com.dailycheckin.android.ui.theme.EmeraldLight
import com.dailycheckin.android.ui.theme.MidnightSurface
import com.dailycheckin.android.ui.theme.MonoCounterStyle
import com.dailycheckin.android.ui.theme.MutedSlate
import com.dailycheckin.android.ui.theme.PureWhite
import com.dailycheckin.android.ui.theme.SurfaceContainer
import com.dailycheckin.android.ui.theme.SurfaceElevated

@Composable
fun ExecutionSectionCard(
    title: String,
    subtitle: String? = null,
    count: Int,
    accentColor: Color,
    icon: ImageVector,
    isCollapsed: Boolean,
    emptyMessage: String,
    onToggleCollapse: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MidnightSurface.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, SurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onToggleCollapse)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isCollapsed) Icons.Filled.ChevronRight else Icons.Filled.ExpandMore,
                    contentDescription = if (isCollapsed) "Expand $title" else "Collapse $title",
                    tint = MutedSlate,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispSnow
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = " · $subtitle",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = count.toString(),
                        style = MonoCounterStyle,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            AnimatedVisibility(visible = !isCollapsed) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (count == 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainer.copy(alpha = 0.25f))
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = emptyMessage,
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSlate
                            )
                        }
                    } else {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItemCard(
    task: DayTaskWithDetailsDto,
    rankIndex: Int?,
    isInteractive: Boolean,
    onToggleComplete: () -> Unit,
    onClick: (() -> Unit)? = null,
    onToggleSubtask: ((String) -> Unit)? = null,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isBlocked = task.status == DayStatus.BLOCKED
    val borderColor = when {
        task.isCompleted -> SurfaceContainer.copy(alpha = 0.6f)
        isBlocked -> Amber.copy(alpha = 0.35f)
        else -> SurfaceContainer
    }
    val completedSubtasks = task.subtasks.count { it.isCompleted }
    val totalSubtasks = task.subtasks.size
    var subtasksExpanded by rememberSaveable(task.dayTaskId) { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (task.isCompleted) 0.72f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(12.dp),
        color = MidnightSurface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 48dp minimum touch target checkbox
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .toggleable(
                        value = task.isCompleted,
                        enabled = isInteractive,
                        role = Role.Checkbox,
                        onValueChange = { onToggleComplete() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (task.isCompleted) Emerald else Color.Transparent
                        )
                        .then(
                            if (!task.isCompleted) {
                                Modifier.background(SurfaceContainer.copy(alpha = 0.5f))
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Completed",
                            tint = PureWhite,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Transparent)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 10.dp, end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (rankIndex != null && !task.isCompleted) {
                        Text(
                            text = "#${rankIndex + 1}",
                            style = MonoCounterStyle,
                            color = MutedSlate
                        )
                    }
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (task.isCompleted) CoolSilver else CrispSnow,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                }

                if (isBlocked && !task.blockerReason.isNullOrBlank()) {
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
                                contentDescription = "Blocked reason",
                                tint = AmberLight,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = task.blockerReason,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberLight
                            )
                        }
                    }
                }

                if (totalSubtasks > 0) {
                    val allDone = completedSubtasks == totalSubtasks
                    val chipColor = if (allDone) EmeraldLight else CoolSilver
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(role = Role.Button) { subtasksExpanded = !subtasksExpanded },
                        shape = RoundedCornerShape(999.dp),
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

                    AnimatedVisibility(visible = subtasksExpanded) {
                        InlineSubtasksChecklist(
                            subtasks = task.subtasks,
                            isInteractive = isInteractive && onToggleSubtask != null,
                            onToggleSubtask = { subId -> onToggleSubtask?.invoke(subId) }
                        )
                    }
                }
            }

            if (isInteractive && (onMoveUp != null || onMoveDown != null)) {
                ReorderStepButtons(
                    canMoveUp = canMoveUp,
                    canMoveDown = canMoveDown,
                    onMoveUp = { onMoveUp?.invoke() },
                    onMoveDown = { onMoveDown?.invoke() }
                )
            }
        }
    }
}

@Composable
fun InlineSubtasksChecklist(
    subtasks: List<SubtaskDto>,
    isInteractive: Boolean,
    onToggleSubtask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        subtasks.forEach { subtask ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .then(
                        if (isInteractive) {
                            Modifier.toggleable(
                                value = subtask.isCompleted,
                                role = Role.Checkbox,
                                onValueChange = { onToggleSubtask(subtask.id) }
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            if (subtask.isCompleted) Emerald else SurfaceContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (subtask.isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Subtask completed",
                            tint = PureWhite,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = subtask.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (subtask.isCompleted) MutedSlate else CoolSilver,
                    textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ReorderStepButtons(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = onMoveUp,
            enabled = canMoveUp,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowUpward,
                contentDescription = "Move task up",
                tint = if (canMoveUp) CoolSilver else MutedSlate.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = onMoveDown,
            enabled = canMoveDown,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowDownward,
                contentDescription = "Move task down",
                tint = if (canMoveDown) CoolSilver else MutedSlate.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

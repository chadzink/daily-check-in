package com.dailycheckin.android.ui.screens.checkout

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NightsStay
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
import androidx.compose.material3.Text
import com.dailycheckin.android.ui.components.VoiceAppendMode
import com.dailycheckin.android.ui.components.VoiceMicIconButton
import com.dailycheckin.android.ui.components.mergeDictatedText
import com.dailycheckin.android.ui.components.rememberVoiceInputLauncher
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
import com.dailycheckin.android.ui.theme.SkyElectric
import com.dailycheckin.android.ui.theme.SkyLight
import com.dailycheckin.android.ui.theme.SurfaceContainer
import com.dailycheckin.android.ui.theme.SurfaceElevated
import com.dailycheckin.android.ui.theme.Violet
import com.dailycheckin.android.ui.theme.VioletLight

@Composable
fun EveningCheckOutScreen(
    onClose: () -> Unit,
    onCompleted: () -> Unit,
    viewModel: EveningCheckOutViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted) {
            onCompleted()
        }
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
                                contentDescription = "Close Evening Check-Out",
                                tint = CoolSilver
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Evening Check-Out",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispSnow
                            )
                            Text(
                                text = "Wrap Up Today & Reflect",
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyLight
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { 1f },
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
                        onClick = onClose,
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
                        Text("Cancel")
                    }

                    Button(
                        onClick = viewModel::submitCheckOut,
                        enabled = !state.isLoading && !state.isSubmitting,
                        modifier = Modifier
                            .weight(1.6f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandIndigo,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NightsStay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isSubmitting) "Checking Out…" else "Complete Check-Out",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.errorMessage != null) {
                    item(key = "checkout-error") {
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

                // Emerald accomplishment banner
                item(key = "completed-summary") {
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
                                text = "${state.completedCount} task(s) completed today",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldLight
                            )
                        }
                    }
                }

                item(key = "unfinished-header") {
                    Text(
                        text = "Unfinished Tasks (${state.unfinishedTasks.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispSnow
                    )
                }

                if (state.unfinishedTasks.isEmpty()) {
                    item(key = "unfinished-empty") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MidnightSurface.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, SurfaceContainer)
                        ) {
                            Box(
                                modifier = Modifier.padding(22.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "All Today tasks are complete! Great work.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                } else {
                    items(items = state.unfinishedTasks, key = { it.dayTaskId }) { task ->
                        val selected = state.dispositions[task.dayTaskId] ?: CheckOutTaskDisposition.ROLL_OVER
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MidnightSurface,
                            border = BorderStroke(1.dp, SurfaceContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrispSnow
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    DispositionChip(
                                        label = "Roll Over",
                                        selected = selected == CheckOutTaskDisposition.ROLL_OVER,
                                        accent = SkyElectric,
                                        textColor = SkyLight,
                                        onClick = {
                                            viewModel.setDisposition(
                                                task.dayTaskId,
                                                CheckOutTaskDisposition.ROLL_OVER
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    DispositionChip(
                                        label = "To Backlog",
                                        selected = selected == CheckOutTaskDisposition.DEMOTE_TO_BACKLOG,
                                        accent = Violet,
                                        textColor = VioletLight,
                                        onClick = {
                                            viewModel.setDisposition(
                                                task.dayTaskId,
                                                CheckOutTaskDisposition.DEMOTE_TO_BACKLOG
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    DispositionChip(
                                        label = "Done",
                                        selected = selected == CheckOutTaskDisposition.MARK_COMPLETE,
                                        accent = Emerald,
                                        textColor = EmeraldLight,
                                        onClick = {
                                            viewModel.setDisposition(
                                                task.dayTaskId,
                                                CheckOutTaskDisposition.MARK_COMPLETE
                                            )
                                        },
                                        modifier = Modifier.weight(0.8f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Daily Reflection Input
                item(key = "daily-reflection") {
                    val launchReflectionVoiceInput = rememberVoiceInputLauncher(
                        prompt = "Dictate daily reflection",
                        onResult = { dictated ->
                            viewModel.onReflectionChanged(
                                mergeDictatedText(
                                    state.reflectionNotes,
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
                                text = "Daily Reflection",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrispSnow
                            )
                            VoiceMicIconButton(
                                contentDescription = "Dictate daily reflection",
                                onClick = launchReflectionVoiceInput
                            )
                        }
                        OutlinedTextField(
                            value = state.reflectionNotes,
                            onValueChange = viewModel::onReflectionChanged,
                            placeholder = {
                                Text(
                                    "What went well today? Any blockers to flag for tomorrow?",
                                    color = MutedSlate
                                )
                            },
                            minLines = 4,
                            maxLines = 8,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MidnightSurface,
                                unfocusedContainerColor = MidnightSurface,
                                focusedBorderColor = IndigoBright,
                                unfocusedBorderColor = SurfaceContainer,
                                focusedTextColor = CrispSnow,
                                unfocusedTextColor = CrispSnow,
                                cursorColor = IndigoBright
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DispositionChip(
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

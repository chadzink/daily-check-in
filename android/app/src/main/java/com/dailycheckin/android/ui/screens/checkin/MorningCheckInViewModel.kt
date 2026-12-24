package com.dailycheckin.android.ui.screens.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailycheckin.android.data.remote.dto.CheckInContextResponseDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.ExecuteCheckInRequestDto
import com.dailycheckin.android.data.remote.dto.RolloverAction
import com.dailycheckin.android.data.remote.dto.RolloverDecisionDto
import com.dailycheckin.android.data.repository.BoardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class PrioritizeItem(
    val taskId: String,
    val title: String,
    val badge: String
)

data class MorningCheckInUiState(
    val targetDate: String = "",
    val step: Int = 1, // 1: Rollover, 2: Backlog Pull, 3: Prioritize
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val context: CheckInContextResponseDto? = null,
    val rolloverActions: Map<String, RolloverAction> = emptyMap(), // key = dayTaskId
    val selectedBacklogIds: Set<String> = emptySet(),
    val prioritizedToday: List<PrioritizeItem> = emptyList(),
    val notes: String = "",
    val isCompleted: Boolean = false
)

@HiltViewModel
class MorningCheckInViewModel @Inject constructor(
    private val boardRepository: BoardRepository
) : ViewModel() {

    private val localToday: String
        get() = LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_LOCAL_DATE)

    private val _uiState = MutableStateFlow(MorningCheckInUiState(targetDate = localToday))
    val uiState: StateFlow<MorningCheckInUiState> = _uiState.asStateFlow()

    init {
        loadContext(localToday)
    }

    fun loadContext(date: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(targetDate = date, isLoading = true, errorMessage = null) }
            boardRepository.getCheckInContext(date)
                .onSuccess { ctx ->
                    val defaults = ctx.rolloverCandidates.associate { candidate ->
                        val defaultAction = if (candidate.status == DayStatus.BLOCKED) {
                            RolloverAction.KEEP_BLOCKED
                        } else {
                            RolloverAction.ROLLOVER
                        }
                        candidate.dayTaskId to defaultAction
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            context = ctx,
                            rolloverActions = defaults
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Failed to load Morning Check-In context."
                        )
                    }
                }
        }
    }

    fun setRolloverAction(dayTaskId: String, action: RolloverAction) {
        _uiState.update { state ->
            state.copy(rolloverActions = state.rolloverActions + (dayTaskId to action))
        }
    }

    fun toggleBacklogSelection(taskId: String) {
        _uiState.update { state ->
            val next = if (state.selectedBacklogIds.contains(taskId)) {
                state.selectedBacklogIds - taskId
            } else {
                state.selectedBacklogIds + taskId
            }
            state.copy(selectedBacklogIds = next)
        }
    }

    fun onNotesChanged(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    fun nextStep() {
        val current = _uiState.value
        if (current.step == 1) {
            _uiState.update { it.copy(step = 2) }
        } else if (current.step == 2) {
            val prioritized = buildPrioritizedList(current)
            _uiState.update { it.copy(step = 3, prioritizedToday = prioritized) }
        }
    }

    fun previousStep() {
        _uiState.update { state ->
            if (state.step > 1) state.copy(step = state.step - 1) else state
        }
    }

    fun moveBacklogItem(fromIndex: Int, toIndex: Int) {
        val ctx = _uiState.value.context ?: return
        val previous = ctx.backlogTasks
        if (fromIndex !in previous.indices || toIndex !in previous.indices || fromIndex == toIndex) return

        val reordered = previous.toMutableList().apply {
            val moved = removeAt(fromIndex)
            add(toIndex, moved)
        }
        _uiState.update { state ->
            state.copy(context = state.context?.copy(backlogTasks = reordered))
        }

        viewModelScope.launch {
            boardRepository.reorderBacklog(reordered.map { it.id })
                .onFailure { err ->
                    _uiState.update { state ->
                        state.copy(
                            context = state.context?.copy(backlogTasks = previous),
                            errorMessage = err.message ?: "Failed to reorder backlog."
                        )
                    }
                }
        }
    }

    fun movePrioritizedItem(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val list = state.prioritizedToday.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices) return@update state
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            state.copy(prioritizedToday = list)
        }
    }

    fun submitCheckIn() {
        val state = _uiState.value
        val ctx = state.context ?: return
        if (state.isSubmitting) return

        val decisions = ctx.rolloverCandidates.map { candidate ->
            val action = state.rolloverActions[candidate.dayTaskId]
                ?: if (candidate.status == DayStatus.BLOCKED) RolloverAction.KEEP_BLOCKED else RolloverAction.ROLLOVER
            RolloverDecisionDto(
                dayTaskId = candidate.dayTaskId,
                taskId = candidate.taskId,
                action = action,
                blockerReason = if (action == RolloverAction.KEEP_BLOCKED) candidate.blockerReason else null
            )
        }

        val blockedIds = decisions
            .filter { it.action == RolloverAction.KEEP_BLOCKED }
            .map { it.taskId }

        val todayIds = state.prioritizedToday.map { it.taskId }
        val pullIds = state.selectedBacklogIds.toList()

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            boardRepository.executeCheckIn(
                date = state.targetDate,
                request = ExecuteCheckInRequestDto(
                    rolloverDecisions = decisions,
                    pullTaskIds = pullIds,
                    todayTaskIds = todayIds,
                    blockedTaskIds = blockedIds,
                    notes = state.notes.trim()
                )
            ).onSuccess {
                _uiState.update { it.copy(isSubmitting = false, isCompleted = true) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = err.message ?: "Failed to complete Morning Check-In."
                    )
                }
            }
        }
    }

    private fun buildPrioritizedList(state: MorningCheckInUiState): List<PrioritizeItem> {
        val ctx = state.context ?: return emptyList()
        val rolledOver = ctx.rolloverCandidates
            .filter { candidate ->
                val action = state.rolloverActions[candidate.dayTaskId]
                action == RolloverAction.ROLLOVER
            }
            .map { PrioritizeItem(taskId = it.taskId, title = it.title, badge = "Rolled Over") }

        val pulled = ctx.backlogTasks
            .filter { state.selectedBacklogIds.contains(it.id) }
            .map { PrioritizeItem(taskId = it.id, title = it.title, badge = "Backlog") }

        val combined = rolledOver + pulled
        val existingOrder = state.prioritizedToday.map { it.taskId }
        val byId = combined.associateBy { it.taskId }
        val preserved = existingOrder.mapNotNull { byId[it] }
        val newlyAdded = combined.filterNot { it.taskId in existingOrder }
        return preserved + newlyAdded
    }
}

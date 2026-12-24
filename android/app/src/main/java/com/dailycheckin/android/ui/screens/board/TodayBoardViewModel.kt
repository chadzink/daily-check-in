package com.dailycheckin.android.ui.screens.board

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailycheckin.android.data.local.CollapsedRowsState
import com.dailycheckin.android.data.local.UiPreferencesRepository
import com.dailycheckin.android.data.remote.dto.DaySessionDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.SubtaskDto
import com.dailycheckin.android.data.repository.AuthRepository
import com.dailycheckin.android.data.repository.BoardRepository
import com.dailycheckin.android.ui.screens.taskdetail.TaskDetailSource
import com.dailycheckin.android.ui.screens.taskdetail.TaskDetailTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class TodayBoardUiState(
    val selectedDate: String = "",
    val todayDate: String = "",
    val isReadOnly: Boolean = false,
    val isFutureDate: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val session: DaySessionDto? = null,
    val todayTasks: List<DayTaskWithDetailsDto> = emptyList(),
    val blockedTasks: List<DayTaskWithDetailsDto> = emptyList(),
    val yesterdayTasks: List<DayTaskWithDetailsDto> = emptyList(),
    val yesterdayDate: String? = null,
    val collapsedRows: CollapsedRowsState = CollapsedRowsState(),
    val isQuickAddOpen: Boolean = false,
    val isCreatingTask: Boolean = false,
    val selectedDetail: TaskDetailTarget? = null,
    val isSavingDetail: Boolean = false
)

@HiltViewModel
class TodayBoardViewModel @Inject constructor(
    private val boardRepository: BoardRepository,
    private val uiPreferences: UiPreferencesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val localToday: String
        get() = LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_LOCAL_DATE)

    private var refreshJob: Job? = null

    private val _boardState = MutableStateFlow(
        TodayBoardUiState(
            selectedDate = localToday,
            todayDate = localToday,
            isReadOnly = false
        )
    )

    val uiState: StateFlow<TodayBoardUiState> = combine(
        _boardState,
        uiPreferences.collapsedRows
    ) { state, collapsed ->
        state.copy(collapsedRows = collapsed)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = _boardState.value
    )

    init {
        refresh()
    }

    fun selectDate(isoDate: String) {
        val today = localToday
        val alreadySelected = _boardState.value.selectedDate == isoDate && _boardState.value.session != null
        _boardState.update {
            it.copy(
                selectedDate = isoDate,
                todayDate = today,
                isReadOnly = isoDate < today,
                isFutureDate = isoDate > today
            )
        }
        if (!alreadySelected) {
            refresh()
        }
    }

    fun stepDate(deltaDays: Long): String {
        val current = runCatching {
            LocalDate.parse(_boardState.value.selectedDate, DateTimeFormatter.ISO_LOCAL_DATE)
        }.getOrDefault(LocalDate.now(ZoneId.systemDefault()))
        val next = current.plusDays(deltaDays).format(DateTimeFormatter.ISO_LOCAL_DATE)
        selectDate(next)
        return next
    }

    fun jumpToToday(): String {
        val today = localToday
        selectDate(today)
        return today
    }

    fun refresh() {
        val date = _boardState.value.selectedDate
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _boardState.update { it.copy(isLoading = true, errorMessage = null) }
            boardRepository.getDaySession(date)
                .onSuccess { data ->
                    _boardState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            session = data.session,
                            todayTasks = data.tasks.today,
                            blockedTasks = data.tasks.blocked,
                            yesterdayTasks = data.tasks.yesterday,
                            yesterdayDate = data.yesterdayDate
                        )
                    }
                }
                .onFailure { err ->
                    _boardState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Unable to load daily board."
                        )
                    }
                }
        }
    }

    fun toggleTaskCompletion(task: DayTaskWithDetailsDto) {
        val current = _boardState.value
        if (current.isReadOnly) return

        val nextCompleted = !task.isCompleted
        // Optimistic update for instant UI feedback
        _boardState.update { state ->
            state.copy(
                todayTasks = state.todayTasks.map {
                    if (it.dayTaskId == task.dayTaskId) it.copy(isCompleted = nextCompleted) else it
                },
                blockedTasks = state.blockedTasks.map {
                    if (it.dayTaskId == task.dayTaskId) it.copy(isCompleted = nextCompleted) else it
                }
            )
        }

        viewModelScope.launch {
            boardRepository.toggleTaskCompletion(
                date = current.selectedDate,
                dayTaskId = task.dayTaskId,
                isCompleted = nextCompleted
            ).onFailure { err ->
                // Roll back optimistic state on error
                _boardState.update { state ->
                    state.copy(
                        todayTasks = state.todayTasks.map {
                            if (it.dayTaskId == task.dayTaskId) it.copy(isCompleted = task.isCompleted) else it
                        },
                        blockedTasks = state.blockedTasks.map {
                            if (it.dayTaskId == task.dayTaskId) it.copy(isCompleted = task.isCompleted) else it
                        },
                        errorMessage = err.message ?: "Failed to update task completion."
                    )
                }
            }
        }
    }

    fun toggleSubtaskCompletion(task: DayTaskWithDetailsDto, subtaskId: String) {
        val current = _boardState.value
        if (current.isReadOnly || task.status == DayStatus.YESTERDAY) return

        val previousSubtasks = task.subtasks
        val updatedSubtasks = task.subtasks.map { sub ->
            if (sub.id == subtaskId) sub.copy(isCompleted = !sub.isCompleted) else sub
        }
        if (updatedSubtasks == previousSubtasks) return

        _boardState.update { state ->
            state.copy(
                todayTasks = state.todayTasks.map {
                    if (it.dayTaskId == task.dayTaskId) it.copy(subtasks = updatedSubtasks) else it
                },
                blockedTasks = state.blockedTasks.map {
                    if (it.dayTaskId == task.dayTaskId) it.copy(subtasks = updatedSubtasks) else it
                }
            )
        }

        viewModelScope.launch {
            boardRepository.updateTask(
                taskId = task.taskId,
                subtasks = updatedSubtasks
            ).onFailure { err ->
                _boardState.update { state ->
                    state.copy(
                        todayTasks = state.todayTasks.map {
                            if (it.dayTaskId == task.dayTaskId) it.copy(subtasks = previousSubtasks) else it
                        },
                        blockedTasks = state.blockedTasks.map {
                            if (it.dayTaskId == task.dayTaskId) it.copy(subtasks = previousSubtasks) else it
                        },
                        errorMessage = err.message ?: "Failed to update subtask."
                    )
                }
            }
        }
    }

    fun moveTodayTask(fromIndex: Int, toIndex: Int) {
        val current = _boardState.value
        if (current.isReadOnly) return
        val previous = current.todayTasks
        if (fromIndex !in previous.indices || toIndex !in previous.indices || fromIndex == toIndex) return

        val reordered = previous.toMutableList().apply {
            val moved = removeAt(fromIndex)
            add(toIndex, moved)
        }.mapIndexed { idx, item -> item.copy(priorityOrder = idx + 1) }

        _boardState.update { it.copy(todayTasks = reordered) }

        viewModelScope.launch {
            boardRepository.reorderDayTasks(
                date = current.selectedDate,
                status = DayStatus.TODAY,
                orderedDayTaskIds = reordered.map { it.dayTaskId }
            ).onFailure { err ->
                _boardState.update {
                    it.copy(
                        todayTasks = previous,
                        errorMessage = err.message ?: "Failed to reorder tasks."
                    )
                }
            }
        }
    }

    fun toggleRowCollapsed(rowKey: String) {
        viewModelScope.launch {
            uiPreferences.toggleRowCollapsed(rowKey)
        }
    }

    fun openQuickAdd() {
        if (!_boardState.value.isReadOnly) {
            _boardState.update { it.copy(isQuickAddOpen = true) }
        }
    }

    fun dismissQuickAdd() {
        _boardState.update { it.copy(isQuickAddOpen = false) }
    }

    fun createTodayTask(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty() || _boardState.value.isReadOnly) return

        viewModelScope.launch {
            _boardState.update { it.copy(isCreatingTask = true) }
            boardRepository.createTodayTask(
                date = _boardState.value.selectedDate,
                title = trimmed
            ).onSuccess {
                _boardState.update { it.copy(isCreatingTask = false, isQuickAddOpen = false) }
                refresh()
            }.onFailure { err ->
                _boardState.update {
                    it.copy(
                        isCreatingTask = false,
                        errorMessage = err.message ?: "Failed to create task."
                    )
                }
            }
        }
    }

    fun openTaskDetail(task: DayTaskWithDetailsDto) {
        val source = when (task.status) {
            DayStatus.BLOCKED -> TaskDetailSource.BLOCKED
            else -> TaskDetailSource.TODAY
        }
        _boardState.update { state ->
            state.copy(
                selectedDetail = TaskDetailTarget(
                    taskId = task.taskId,
                    dayTaskId = task.dayTaskId,
                    sourceDate = state.selectedDate,
                    title = task.title,
                    description = task.description,
                    source = source,
                    blockerReason = task.blockerReason,
                    subtasks = task.subtasks,
                    isReadOnly = state.isReadOnly || task.status == DayStatus.YESTERDAY
                )
            )
        }
    }

    fun dismissTaskDetail() {
        _boardState.update { it.copy(selectedDetail = null) }
    }

    fun saveTaskDetail(title: String, description: String, subtasks: List<SubtaskDto>) {
        val target = _boardState.value.selectedDetail ?: return
        if (target.isReadOnly) return
        viewModelScope.launch {
            _boardState.update { it.copy(isSavingDetail = true) }
            boardRepository.updateTask(
                taskId = target.taskId,
                title = title,
                description = description,
                subtasks = subtasks
            ).onSuccess {
                _boardState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                refresh()
            }.onFailure { err ->
                _boardState.update {
                    it.copy(
                        isSavingDetail = false,
                        errorMessage = err.message ?: "Failed to save task changes."
                    )
                }
            }
        }
    }

    fun rescheduleTask(targetIsoDate: String) {
        val target = _boardState.value.selectedDetail ?: return
        if (target.isReadOnly) return
        viewModelScope.launch {
            _boardState.update { it.copy(isSavingDetail = true) }
            boardRepository.moveTaskToDate(
                taskId = target.taskId,
                targetDate = targetIsoDate,
                sourceDate = target.sourceDate,
                dayTaskId = target.dayTaskId,
                todayDate = _boardState.value.todayDate
            ).onSuccess {
                _boardState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                refresh()
            }.onFailure { err ->
                _boardState.update {
                    it.copy(
                        isSavingDetail = false,
                        errorMessage = err.message ?: "Failed to reschedule task."
                    )
                }
            }
        }
    }

    fun blockSelectedTask(reason: String) {
        val target = _boardState.value.selectedDetail ?: return
        if (target.isReadOnly) return
        val dayTaskId = target.dayTaskId ?: return
        viewModelScope.launch {
            _boardState.update { it.copy(isSavingDetail = true) }
            boardRepository.blockDayTask(
                date = _boardState.value.selectedDate,
                dayTaskId = dayTaskId,
                blockerReason = reason
            ).onSuccess {
                _boardState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                refresh()
            }.onFailure { err ->
                _boardState.update {
                    it.copy(
                        isSavingDetail = false,
                        errorMessage = err.message ?: "Failed to block task."
                    )
                }
            }
        }
    }

    fun unblockSelectedTask() {
        val target = _boardState.value.selectedDetail ?: return
        if (target.isReadOnly) return
        val dayTaskId = target.dayTaskId ?: return
        viewModelScope.launch {
            _boardState.update { it.copy(isSavingDetail = true) }
            boardRepository.unblockDayTask(
                date = _boardState.value.selectedDate,
                dayTaskId = dayTaskId
            ).onSuccess {
                _boardState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                refresh()
            }.onFailure { err ->
                _boardState.update {
                    it.copy(
                        isSavingDetail = false,
                        errorMessage = err.message ?: "Failed to unblock task."
                    )
                }
            }
        }
    }

    fun demoteSelectedTask() {
        val target = _boardState.value.selectedDetail ?: return
        if (target.isReadOnly) return
        val dayTaskId = target.dayTaskId ?: return
        viewModelScope.launch {
            _boardState.update { it.copy(isSavingDetail = true) }
            boardRepository.demoteDayTask(
                date = _boardState.value.selectedDate,
                dayTaskId = dayTaskId
            ).onSuccess {
                _boardState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                refresh()
            }.onFailure { err ->
                _boardState.update {
                    it.copy(
                        isSavingDetail = false,
                        errorMessage = err.message ?: "Failed to move task to backlog."
                    )
                }
            }
        }
    }

    fun archiveSelectedTask() {
        val target = _boardState.value.selectedDetail ?: return
        if (target.isReadOnly) return
        viewModelScope.launch {
            _boardState.update { it.copy(isSavingDetail = true) }
            boardRepository.archiveTask(target.taskId)
                .onSuccess {
                    _boardState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                    refresh()
                }
                .onFailure { err ->
                    _boardState.update {
                        it.copy(
                            isSavingDetail = false,
                            errorMessage = err.message ?: "Failed to archive task."
                        )
                    }
                }
        }
    }

    fun signOut() {
        authRepository.signOut()
    }
}

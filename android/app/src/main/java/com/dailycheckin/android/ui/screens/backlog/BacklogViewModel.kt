package com.dailycheckin.android.ui.screens.backlog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailycheckin.android.data.remote.dto.SubtaskDto
import com.dailycheckin.android.data.remote.dto.TaskDto
import com.dailycheckin.android.data.repository.BoardRepository
import com.dailycheckin.android.ui.screens.taskdetail.TaskDetailSource
import com.dailycheckin.android.ui.screens.taskdetail.TaskDetailTarget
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

data class BacklogUiState(
    val todayDate: String = "",
    val selectedDate: String = "",
    val isPullDisabled: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val allTasks: List<TaskDto> = emptyList(),
    val pullingTaskIds: Set<String> = emptySet(),
    val isQuickAddOpen: Boolean = false,
    val isCreatingTask: Boolean = false,
    val selectedDetail: TaskDetailTarget? = null,
    val isSavingDetail: Boolean = false
) {
    val filteredTasks: List<TaskDto>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return allTasks
            return allTasks.filter { task ->
                task.title.contains(q, ignoreCase = true) ||
                    task.description.contains(q, ignoreCase = true)
            }
        }
}

@HiltViewModel
class BacklogViewModel @Inject constructor(
    private val boardRepository: BoardRepository
) : ViewModel() {

    private val localToday: String
        get() = LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_LOCAL_DATE)

    private val _uiState = MutableStateFlow(
        BacklogUiState(
            todayDate = localToday,
            selectedDate = localToday,
            isPullDisabled = false
        )
    )
    val uiState: StateFlow<BacklogUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun setSelectedDate(isoDate: String) {
        val today = localToday
        _uiState.update {
            it.copy(
                todayDate = today,
                selectedDate = isoDate,
                isPullDisabled = isoDate < today
            )
        }
        refresh()
    }

    fun refresh() {
        val today = localToday
        viewModelScope.launch {
            _uiState.update { it.copy(todayDate = today, isLoading = true, errorMessage = null) }
            boardRepository.getBacklog(today)
                .onSuccess { tasks ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            allTasks = tasks
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Unable to load backlog."
                        )
                    }
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openQuickAdd() {
        _uiState.update { it.copy(isQuickAddOpen = true) }
    }

    fun dismissQuickAdd() {
        _uiState.update { it.copy(isQuickAddOpen = false) }
    }

    fun createBacklogTask(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingTask = true) }
            boardRepository.createBacklogTask(title = trimmed)
                .onSuccess {
                    _uiState.update { it.copy(isCreatingTask = false, isQuickAddOpen = false) }
                    refresh()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isCreatingTask = false,
                            errorMessage = err.message ?: "Failed to create backlog task."
                        )
                    }
                }
        }
    }

    fun pullToToday(taskId: String, onSuccess: () -> Unit = {}) {
        val state = _uiState.value
        if (state.isPullDisabled || state.pullingTaskIds.contains(taskId)) return

        viewModelScope.launch {
            _uiState.update { it.copy(pullingTaskIds = it.pullingTaskIds + taskId) }
            boardRepository.pullBacklogTask(
                date = state.selectedDate,
                taskId = taskId,
                today = state.todayDate
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        pullingTaskIds = it.pullingTaskIds - taskId,
                        allTasks = it.allTasks.filterNot { task -> task.id == taskId },
                        selectedDetail = if (it.selectedDetail?.taskId == taskId) null else it.selectedDetail
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        pullingTaskIds = it.pullingTaskIds - taskId,
                        errorMessage = err.message ?: "Failed to pull task to Today."
                    )
                }
            }
        }
    }

    fun openTaskDetail(task: TaskDto) {
        _uiState.update {
            it.copy(
                selectedDetail = TaskDetailTarget(
                    taskId = task.id,
                    title = task.title,
                    description = task.description,
                    source = TaskDetailSource.BACKLOG,
                    subtasks = task.subtasks,
                    isReadOnly = false
                )
            )
        }
    }

    fun dismissTaskDetail() {
        _uiState.update { it.copy(selectedDetail = null) }
    }

    fun saveTaskDetail(title: String, description: String, subtasks: List<SubtaskDto>) {
        val target = _uiState.value.selectedDetail ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingDetail = true) }
            boardRepository.updateTask(
                taskId = target.taskId,
                title = title,
                description = description,
                subtasks = subtasks
            ).onSuccess {
                _uiState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                refresh()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSavingDetail = false,
                        errorMessage = err.message ?: "Failed to save task changes."
                    )
                }
            }
        }
    }

    fun rescheduleTask(targetIsoDate: String) {
        val target = _uiState.value.selectedDetail ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingDetail = true) }
            boardRepository.moveTaskToDate(
                taskId = target.taskId,
                targetDate = targetIsoDate,
                todayDate = _uiState.value.todayDate
            ).onSuccess {
                _uiState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                refresh()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSavingDetail = false,
                        errorMessage = err.message ?: "Failed to reschedule task."
                    )
                }
            }
        }
    }

    fun archiveTask() {
        val target = _uiState.value.selectedDetail ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingDetail = true) }
            boardRepository.archiveTask(target.taskId)
                .onSuccess {
                    _uiState.update { it.copy(isSavingDetail = false, selectedDetail = null) }
                    refresh()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSavingDetail = false,
                            errorMessage = err.message ?: "Failed to archive task."
                        )
                    }
                }
        }
    }
}

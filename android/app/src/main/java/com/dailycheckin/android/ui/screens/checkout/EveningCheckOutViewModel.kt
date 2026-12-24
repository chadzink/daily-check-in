package com.dailycheckin.android.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.ExecuteCheckOutRequestDto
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

enum class CheckOutTaskDisposition {
    ROLL_OVER,
    DEMOTE_TO_BACKLOG,
    MARK_COMPLETE
}

data class EveningCheckOutUiState(
    val targetDate: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val completedCount: Int = 0,
    val unfinishedTasks: List<DayTaskWithDetailsDto> = emptyList(),
    val dispositions: Map<String, CheckOutTaskDisposition> = emptyMap(), // key = dayTaskId
    val reflectionNotes: String = "",
    val isCompleted: Boolean = false
)

@HiltViewModel
class EveningCheckOutViewModel @Inject constructor(
    private val boardRepository: BoardRepository
) : ViewModel() {

    private val localToday: String
        get() = LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_LOCAL_DATE)

    private val _uiState = MutableStateFlow(EveningCheckOutUiState(targetDate = localToday))
    val uiState: StateFlow<EveningCheckOutUiState> = _uiState.asStateFlow()

    init {
        loadSession(localToday)
    }

    fun loadSession(date: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(targetDate = date, isLoading = true, errorMessage = null) }
            boardRepository.getDaySession(date)
                .onSuccess { data ->
                    val allActive = data.tasks.today + data.tasks.blocked
                    val completed = allActive.count { it.isCompleted }
                    val unfinished = data.tasks.today.filterNot { it.isCompleted }
                    val defaults = unfinished.associate { it.dayTaskId to CheckOutTaskDisposition.ROLL_OVER }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            completedCount = completed,
                            unfinishedTasks = unfinished,
                            dispositions = defaults,
                            reflectionNotes = data.session.notes
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Failed to load today's session."
                        )
                    }
                }
        }
    }

    fun setDisposition(dayTaskId: String, disposition: CheckOutTaskDisposition) {
        _uiState.update { state ->
            state.copy(dispositions = state.dispositions + (dayTaskId to disposition))
        }
    }

    fun onReflectionChanged(notes: String) {
        _uiState.update { it.copy(reflectionNotes = notes) }
    }

    fun submitCheckOut() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val demoteIds = state.unfinishedTasks
            .filter { state.dispositions[it.dayTaskId] == CheckOutTaskDisposition.DEMOTE_TO_BACKLOG }
            .map { it.dayTaskId }

        val completeIds = state.unfinishedTasks
            .filter { state.dispositions[it.dayTaskId] == CheckOutTaskDisposition.MARK_COMPLETE }
            .map { it.dayTaskId }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            boardRepository.executeCheckOut(
                date = state.targetDate,
                request = ExecuteCheckOutRequestDto(
                    demoteTaskIds = demoteIds,
                    completeTaskIds = completeIds,
                    notes = state.reflectionNotes.trim()
                )
            ).onSuccess {
                _uiState.update { it.copy(isSubmitting = false, isCompleted = true) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = err.message ?: "Failed to complete Evening Check-Out."
                    )
                }
            }
        }
    }
}

package com.dailycheckin.android.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DaySummaryDto
import com.dailycheckin.android.data.repository.BoardRepository
import com.dailycheckin.android.util.StandupFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class CalendarUiState(
    val currentMonth: YearMonth = YearMonth.now(ZoneId.systemDefault()),
    val selectedDate: LocalDate = LocalDate.now(ZoneId.systemDefault()),
    val isLoadingMonth: Boolean = true,
    val isLoadingDay: Boolean = true,
    val errorMessage: String? = null,
    val daySummaries: Map<String, DaySummaryDto> = emptyMap(),
    val selectedDaySession: DaySessionWithTasksDto? = null,
    val standupMarkdown: String = ""
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val boardRepository: BoardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private var monthJob: Job? = null
    private var dayJob: Job? = null

    init {
        loadMonth(_uiState.value.currentMonth)
        loadDay(_uiState.value.selectedDate)
    }

    fun previousMonth() {
        val prev = _uiState.value.currentMonth.minusMonths(1)
        loadMonth(prev)
    }

    fun nextMonth() {
        val next = _uiState.value.currentMonth.plusMonths(1)
        loadMonth(next)
    }

    fun selectDate(date: LocalDate) {
        val targetMonth = YearMonth.from(date)
        if (targetMonth != _uiState.value.currentMonth) {
            loadMonth(targetMonth)
        }
        loadDay(date)
    }

    fun refresh() {
        loadMonth(_uiState.value.currentMonth)
        loadDay(_uiState.value.selectedDate)
    }

    private fun loadMonth(month: YearMonth) {
        val monthStr = month.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        monthJob?.cancel()
        monthJob = viewModelScope.launch {
            _uiState.update { it.copy(currentMonth = month, isLoadingMonth = true, errorMessage = null) }
            boardRepository.getCalendarSummary(monthStr)
                .onSuccess { summary ->
                    _uiState.update {
                        it.copy(
                            isLoadingMonth = false,
                            daySummaries = summary.days.associateBy { day -> day.date }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingMonth = false,
                            errorMessage = err.message ?: "Failed to load calendar summary."
                        )
                    }
                }
        }
    }

    private fun loadDay(date: LocalDate) {
        val isoDate = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        dayJob?.cancel()
        dayJob = viewModelScope.launch {
            _uiState.update { it.copy(selectedDate = date, isLoadingDay = true) }
            boardRepository.getDaySession(isoDate)
                .onSuccess { data ->
                    _uiState.update {
                        it.copy(
                            isLoadingDay = false,
                            selectedDaySession = data,
                            standupMarkdown = StandupFormatter.formatMarkdown(isoDate, data)
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingDay = false,
                            errorMessage = err.message ?: "Failed to load day details."
                        )
                    }
                }
        }
    }
}

package com.dailycheckin.android.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailycheckin.android.data.remote.dto.CompletedTaskReportItemDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.repository.BoardRepository
import com.dailycheckin.android.util.CsvFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

enum class ReportRange(val label: String) {
    LAST_7_DAYS("Last 7 Days"),
    LAST_30_DAYS("Last 30 Days"),
    THIS_MONTH("This Month")
}

data class ReportsUiState(
    val selectedRange: ReportRange = ReportRange.LAST_7_DAYS,
    val startDate: String = "",
    val endDate: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val items: List<CompletedTaskReportItemDto> = emptyList()
) {
    val totalCompleted: Int get() = items.size
    val activeDaysCount: Int get() = items.map { it.date }.distinct().size
    val unblockedCount: Int get() = items.count { it.status == DayStatus.BLOCKED }
    val groupedByDate: Map<String, List<CompletedTaskReportItemDto>>
        get() = items.groupBy { it.date }

    fun toCsv(): String = CsvFormatter.formatCompletedTasksCsv(items)
}

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val boardRepository: BoardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    private var reportJob: Job? = null

    init {
        selectRange(ReportRange.LAST_7_DAYS)
    }

    fun selectRange(range: ReportRange) {
        val today = LocalDate.now(ZoneId.systemDefault())
        val start = when (range) {
            ReportRange.LAST_7_DAYS -> today.minusDays(6)
            ReportRange.LAST_30_DAYS -> today.minusDays(29)
            ReportRange.THIS_MONTH -> today.withDayOfMonth(1)
        }
        val startStr = start.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val endStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)

        reportJob?.cancel()
        reportJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedRange = range,
                    startDate = startStr,
                    endDate = endStr,
                    isLoading = true,
                    errorMessage = null
                )
            }
            boardRepository.getCompletedTasksReport(startStr, endStr)
                .onSuccess { resp ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            items = resp.tasks
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Unable to load completed tasks report."
                        )
                    }
                }
        }
    }

    fun refresh() {
        selectRange(_uiState.value.selectedRange)
    }
}

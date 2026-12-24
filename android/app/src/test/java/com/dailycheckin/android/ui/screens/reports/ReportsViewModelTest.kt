package com.dailycheckin.android.ui.screens.reports

import com.dailycheckin.android.data.remote.dto.CompletedTaskReportItemDto
import com.dailycheckin.android.data.remote.dto.CompletedTasksReportResponseDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.repository.BoardRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var boardRepository: BoardRepository

    private val sampleItems = listOf(
        CompletedTaskReportItemDto(
            dayTaskId = "dt-1",
            taskId = "t-1",
            date = "2026-12-22",
            title = "Fix read-only guards",
            status = DayStatus.TODAY
        ),
        CompletedTaskReportItemDto(
            dayTaskId = "dt-2",
            taskId = "t-2",
            date = "2026-12-22",
            title = "Unblock CI build",
            status = DayStatus.BLOCKED
        ),
        CompletedTaskReportItemDto(
            dayTaskId = "dt-3",
            taskId = "t-3",
            date = "2026-12-21",
            title = "Add TalkBack semantics",
            status = DayStatus.TODAY
        )
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        boardRepository = mockk(relaxed = true)
        coEvery { boardRepository.getCompletedTasksReport(any(), any()) } returns
            Result.success(CompletedTasksReportResponseDto(tasks = sampleItems))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads last 7 days report and computes summary metrics`() = runTest {
        val today = LocalDate.now(ZoneId.systemDefault())
        val expectedStart = today.minusDays(6).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val expectedEnd = today.format(DateTimeFormatter.ISO_LOCAL_DATE)

        val viewModel = ReportsViewModel(boardRepository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(ReportRange.LAST_7_DAYS, state.selectedRange)
        assertEquals(expectedStart, state.startDate)
        assertEquals(expectedEnd, state.endDate)
        assertEquals(3, state.totalCompleted)
        assertEquals(2, state.activeDaysCount)
        assertEquals(1, state.unblockedCount)
        assertEquals(2, state.groupedByDate["2026-12-22"]?.size)
        coVerify(exactly = 1) { boardRepository.getCompletedTasksReport(expectedStart, expectedEnd) }
    }

    @Test
    fun `selectRange computes LAST_30_DAYS and THIS_MONTH date boundaries`() = runTest {
        val today = LocalDate.now(ZoneId.systemDefault())
        val endStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val viewModel = ReportsViewModel(boardRepository)
        advanceUntilIdle()

        viewModel.selectRange(ReportRange.LAST_30_DAYS)
        advanceUntilIdle()
        assertEquals(
            today.minusDays(29).format(DateTimeFormatter.ISO_LOCAL_DATE),
            viewModel.uiState.value.startDate
        )
        assertEquals(endStr, viewModel.uiState.value.endDate)

        viewModel.selectRange(ReportRange.THIS_MONTH)
        advanceUntilIdle()
        assertEquals(
            today.withDayOfMonth(1).format(DateTimeFormatter.ISO_LOCAL_DATE),
            viewModel.uiState.value.startDate
        )
    }

    @Test
    fun `report failure surfaces error message`() = runTest {
        coEvery { boardRepository.getCompletedTasksReport(any(), any()) } returns
            Result.failure(RuntimeException("Report unavailable"))

        val viewModel = ReportsViewModel(boardRepository)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Report unavailable", viewModel.uiState.value.errorMessage)
    }
}

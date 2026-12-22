package com.dailycheckin.android.ui.screens.calendar

import com.dailycheckin.android.data.remote.dto.CalendarSummaryResponseDto
import com.dailycheckin.android.data.remote.dto.DaySessionDto
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DaySummaryDto
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.DayTasksGroupedDto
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var boardRepository: BoardRepository

    private val sampleSession = DaySessionWithTasksDto(
        session = DaySessionDto(id = "sess-1", date = "2026-12-22", checkInAt = "2026-12-22T17:00:00Z"),
        tasks = DayTasksGroupedDto(
            today = listOf(
                DayTaskWithDetailsDto(
                    dayTaskId = "dt-1",
                    taskId = "t-1",
                    title = "Ship Android review fixes",
                    status = DayStatus.TODAY,
                    isCompleted = true
                )
            )
        )
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        boardRepository = mockk(relaxed = true)
        coEvery { boardRepository.getCalendarSummary(any()) } returns Result.success(
            CalendarSummaryResponseDto(
                days = listOf(DaySummaryDto(date = "2026-12-22", hasSession = true, hasCheckIn = true))
            )
        )
        coEvery { boardRepository.getDaySession(any()) } returns Result.success(sampleSession)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads initial month summary, day session, and standup markdown`() = runTest {
        val viewModel = CalendarViewModel(boardRepository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoadingMonth)
        assertFalse(state.isLoadingDay)
        assertTrue(state.daySummaries.containsKey("2026-12-22"))
        assertTrue(state.standupMarkdown.contains("Ship Android review fixes"))
    }

    @Test
    fun `previousMonth and nextMonth reload calendar summaries`() = runTest {
        val viewModel = CalendarViewModel(boardRepository)
        advanceUntilIdle()

        val initialMonth = viewModel.uiState.value.currentMonth
        val expectedPrev = initialMonth.minusMonths(1)
        val expectedPrevStr = expectedPrev.format(DateTimeFormatter.ofPattern("yyyy-MM"))

        viewModel.previousMonth()
        advanceUntilIdle()

        assertEquals(expectedPrev, viewModel.uiState.value.currentMonth)
        coVerify(exactly = 1) { boardRepository.getCalendarSummary(expectedPrevStr) }

        viewModel.nextMonth()
        advanceUntilIdle()

        assertEquals(initialMonth, viewModel.uiState.value.currentMonth)
    }

    @Test
    fun `selectDate across month boundary loads both new month and day`() = runTest {
        val viewModel = CalendarViewModel(boardRepository)
        advanceUntilIdle()

        val otherDate = LocalDate.of(2025, 6, 15)
        viewModel.selectDate(otherDate)
        advanceUntilIdle()

        assertEquals(otherDate, viewModel.uiState.value.selectedDate)
        assertEquals(YearMonth.of(2025, 6), viewModel.uiState.value.currentMonth)
        coVerify(exactly = 1) { boardRepository.getCalendarSummary("2025-06") }
        coVerify(exactly = 1) { boardRepository.getDaySession("2025-06-15") }
    }

    @Test
    fun `month summary failure surfaces error message`() = runTest {
        coEvery { boardRepository.getCalendarSummary(any()) } returns
            Result.failure(RuntimeException("Calendar offline"))

        val viewModel = CalendarViewModel(boardRepository)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoadingMonth)
        assertEquals("Calendar offline", viewModel.uiState.value.errorMessage)
    }
}

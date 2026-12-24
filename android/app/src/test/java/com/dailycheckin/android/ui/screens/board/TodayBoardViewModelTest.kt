package com.dailycheckin.android.ui.screens.board

import com.dailycheckin.android.data.local.CollapsedRowsState
import com.dailycheckin.android.data.local.UiPreferencesRepository
import com.dailycheckin.android.data.remote.dto.DaySessionDto
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DayTaskDto
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.DayTasksGroupedDto
import com.dailycheckin.android.data.remote.dto.TaskDto
import com.dailycheckin.android.data.repository.AuthRepository
import com.dailycheckin.android.data.repository.BoardRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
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

@OptIn(ExperimentalCoroutinesApi::class)
class TodayBoardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var boardRepository: BoardRepository
    private lateinit var uiPreferences: UiPreferencesRepository
    private lateinit var authRepository: AuthRepository
    private val collapsedFlow = MutableStateFlow(CollapsedRowsState())

    private val sampleTask = DayTaskWithDetailsDto(
        dayTaskId = "dt-1",
        taskId = "task-1",
        title = "Implement Android Today Board",
        status = DayStatus.TODAY,
        isCompleted = false,
        priorityOrder = 1
    )

    private val sampleSession = DaySessionWithTasksDto(
        session = DaySessionDto(id = "sess-1", date = "2026-12-18", checkInAt = "2026-12-18T17:05:00Z"),
        tasks = DayTasksGroupedDto(today = listOf(sampleTask))
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        boardRepository = mockk(relaxed = true)
        uiPreferences = mockk(relaxed = true)
        authRepository = mockk(relaxed = true)
        every { uiPreferences.collapsedRows } returns collapsedFlow
        coEvery { boardRepository.getDaySession(any()) } returns Result.success(sampleSession)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads day session tasks on initialization`() = runTest {
        val viewModel = TodayBoardViewModel(boardRepository, uiPreferences, authRepository)
        val job = launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(1, state.todayTasks.size)
        assertEquals("Implement Android Today Board", state.todayTasks.first().title)
        job.cancel()
    }

    @Test
    fun `toggleTaskCompletion optimistically updates task and rolls back on failure`() = runTest {
        coEvery {
            boardRepository.toggleTaskCompletion(any(), "dt-1", true)
        } returns Result.failure(RuntimeException("Network error"))

        val viewModel = TodayBoardViewModel(boardRepository, uiPreferences, authRepository)
        val job = launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        viewModel.toggleTaskCompletion(sampleTask)
        advanceUntilIdle()

        // Rolled back to false after API failure
        assertFalse(viewModel.uiState.value.todayTasks.first().isCompleted)
        assertEquals("Network error", viewModel.uiState.value.errorMessage)
        job.cancel()
    }

    @Test
    fun `historical date puts board into read-only mode and blocks mutations`() = runTest {
        val viewModel = TodayBoardViewModel(boardRepository, uiPreferences, authRepository)
        val job = launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        viewModel.selectDate("2020-01-01")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isReadOnly)
        viewModel.toggleTaskCompletion(sampleTask)
        viewModel.openQuickAdd()
        viewModel.openTaskDetail(sampleTask)
        viewModel.saveTaskDetail("Updated title", "Updated desc", emptyList())
        viewModel.rescheduleTask("2026-12-25")
        viewModel.blockSelectedTask("Waiting on API")
        viewModel.unblockSelectedTask()
        viewModel.demoteSelectedTask()
        viewModel.archiveSelectedTask()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isQuickAddOpen)
        assertTrue(viewModel.uiState.value.selectedDetail?.isReadOnly == true)
        coVerify(exactly = 0) { boardRepository.toggleTaskCompletion(any(), any(), any()) }
        coVerify(exactly = 0) { boardRepository.updateTask(any(), any(), any(), any()) }
        coVerify(exactly = 0) { boardRepository.moveTaskToDate(any(), any(), any(), any(), any()) }
        coVerify(exactly = 0) { boardRepository.blockDayTask(any(), any(), any()) }
        coVerify(exactly = 0) { boardRepository.unblockDayTask(any(), any()) }
        coVerify(exactly = 0) { boardRepository.demoteDayTask(any(), any()) }
        coVerify(exactly = 0) { boardRepository.archiveTask(any()) }
        job.cancel()
    }

    @Test
    fun `createTodayTask submits trimmed title and refreshes board`() = runTest {
        coEvery {
            boardRepository.createTodayTask(any(), "Ship M1", any())
        } returns Result.success(TaskDto(id = "task-2", title = "Ship M1"))

        val viewModel = TodayBoardViewModel(boardRepository, uiPreferences, authRepository)
        val job = launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        viewModel.openQuickAdd()
        viewModel.createTodayTask("  Ship M1  ")
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isQuickAddOpen)
        coVerify(exactly = 1) { boardRepository.createTodayTask(any(), "Ship M1", "") }
        coVerify(exactly = 2) { boardRepository.getDaySession(any()) }
        job.cancel()
    }

    @Test
    fun `stepDate navigates forward to future day and jumpToToday resets to today`() = runTest {
        val viewModel = TodayBoardViewModel(boardRepository, uiPreferences, authRepository)
        val job = launch { viewModel.uiState.collect() }
        advanceUntilIdle()

        val today = viewModel.uiState.value.todayDate
        val tomorrow = viewModel.stepDate(1)
        advanceUntilIdle()

        assertEquals(tomorrow, viewModel.uiState.value.selectedDate)
        assertTrue(viewModel.uiState.value.isFutureDate)
        assertFalse(viewModel.uiState.value.isReadOnly)

        val reset = viewModel.jumpToToday()
        advanceUntilIdle()

        assertEquals(today, reset)
        assertEquals(today, viewModel.uiState.value.selectedDate)
        assertFalse(viewModel.uiState.value.isFutureDate)
        job.cancel()
    }
}

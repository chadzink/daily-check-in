package com.dailycheckin.android.ui.screens.checkin

import com.dailycheckin.android.data.remote.dto.CheckInContextResponseDto
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.ExecuteCheckInRequestDto
import com.dailycheckin.android.data.remote.dto.RolloverAction
import com.dailycheckin.android.data.remote.dto.TaskDto
import com.dailycheckin.android.data.repository.BoardRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MorningCheckInViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var boardRepository: BoardRepository

    private val blockedCandidate = DayTaskWithDetailsDto(
        dayTaskId = "dt-blocked",
        taskId = "t-blocked",
        title = "Deploy staging",
        status = DayStatus.BLOCKED,
        blockerReason = "Waiting on QA creds"
    )
    private val todayCandidate = DayTaskWithDetailsDto(
        dayTaskId = "dt-today",
        taskId = "t-today",
        title = "Finish PR review",
        status = DayStatus.TODAY
    )
    private val backlogItem = TaskDto(id = "t-backlog", title = "Write Android M3 tests")

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        boardRepository = mockk(relaxed = true)
        coEvery { boardRepository.getCheckInContext(any()) } returns Result.success(
            CheckInContextResponseDto(
                targetDate = "2026-12-18",
                rolloverCandidates = listOf(blockedCandidate, todayCandidate),
                backlogTasks = listOf(backlogItem)
            )
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `blocked candidate defaults to KEEP_BLOCKED and is omitted from Today prioritization`() = runTest {
        val reqSlot = slot<ExecuteCheckInRequestDto>()
        coEvery {
            boardRepository.executeCheckIn(any(), capture(reqSlot))
        } returns Result.success(DaySessionWithTasksDto())

        val viewModel = MorningCheckInViewModel(boardRepository)
        advanceUntilIdle()

        assertEquals(RolloverAction.KEEP_BLOCKED, viewModel.uiState.value.rolloverActions["dt-blocked"])
        assertEquals(RolloverAction.ROLLOVER, viewModel.uiState.value.rolloverActions["dt-today"])

        // Step 1 -> Step 2 (select backlog) -> Step 3 (prioritize)
        viewModel.nextStep()
        viewModel.toggleBacklogSelection("t-backlog")
        viewModel.nextStep()

        // Blocked task must NOT be in Today prioritization
        val prioritizedIds = viewModel.uiState.value.prioritizedToday.map { it.taskId }
        assertEquals(listOf("t-today", "t-backlog"), prioritizedIds)

        viewModel.onNotesChanged("Focus on Android M3")
        viewModel.submitCheckIn()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isCompleted)
        coVerify(exactly = 1) { boardRepository.executeCheckIn(any(), any()) }

        val captured = reqSlot.captured
        assertEquals(listOf("t-blocked"), captured.blockedTaskIds)
        assertEquals(listOf("t-today", "t-backlog"), captured.todayTaskIds)
        assertEquals(listOf("t-backlog"), captured.pullTaskIds)
        val blockedDecision = captured.rolloverDecisions.first { it.taskId == "t-blocked" }
        assertEquals(RolloverAction.KEEP_BLOCKED, blockedDecision.action)
        assertEquals("Waiting on QA creds", blockedDecision.blockerReason)
    }
}

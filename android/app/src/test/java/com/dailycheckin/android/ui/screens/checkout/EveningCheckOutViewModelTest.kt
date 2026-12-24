package com.dailycheckin.android.ui.screens.checkout

import com.dailycheckin.android.data.remote.dto.DaySessionDto
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.DayTasksGroupedDto
import com.dailycheckin.android.data.remote.dto.ExecuteCheckOutRequestDto
import com.dailycheckin.android.data.repository.BoardRepository
import io.mockk.coEvery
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
class EveningCheckOutViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var boardRepository: BoardRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        boardRepository = mockk(relaxed = true)
        coEvery { boardRepository.getDaySession(any()) } returns Result.success(
            DaySessionWithTasksDto(
                session = DaySessionDto(id = "s-1", date = "2026-12-18", notes = "Good day"),
                tasks = DayTasksGroupedDto(
                    today = listOf(
                        DayTaskWithDetailsDto(dayTaskId = "dt-done", taskId = "t1", title = "Done", status = DayStatus.TODAY, isCompleted = true),
                        DayTaskWithDetailsDto(dayTaskId = "dt-demote", taskId = "t2", title = "Demote me", status = DayStatus.TODAY, isCompleted = false),
                        DayTaskWithDetailsDto(dayTaskId = "dt-finish", taskId = "t3", title = "Finish late", status = DayStatus.TODAY, isCompleted = false)
                    )
                )
            )
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `submitCheckOut maps dispositions to demoteTaskIds, completeTaskIds, and notes`() = runTest {
        val reqSlot = slot<ExecuteCheckOutRequestDto>()
        coEvery {
            boardRepository.executeCheckOut(any(), capture(reqSlot))
        } returns Result.success(DaySessionWithTasksDto())

        val viewModel = EveningCheckOutViewModel(boardRepository)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.completedCount)
        assertEquals(2, viewModel.uiState.value.unfinishedTasks.size)

        viewModel.setDisposition("dt-demote", CheckOutTaskDisposition.DEMOTE_TO_BACKLOG)
        viewModel.setDisposition("dt-finish", CheckOutTaskDisposition.MARK_COMPLETE)
        viewModel.onReflectionChanged("Shipped M3 wizards!")
        viewModel.submitCheckOut()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isCompleted)
        assertEquals(listOf("dt-demote"), reqSlot.captured.demoteTaskIds)
        assertEquals(listOf("dt-finish"), reqSlot.captured.completeTaskIds)
        assertEquals("Shipped M3 wizards!", reqSlot.captured.notes)
    }
}

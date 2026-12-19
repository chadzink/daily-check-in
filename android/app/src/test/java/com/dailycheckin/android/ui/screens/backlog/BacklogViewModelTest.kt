package com.dailycheckin.android.ui.screens.backlog

import com.dailycheckin.android.data.remote.dto.DayTaskDto
import com.dailycheckin.android.data.remote.dto.SubtaskDto
import com.dailycheckin.android.data.remote.dto.TaskDto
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BacklogViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var boardRepository: BoardRepository

    private val backlogTasks = listOf(
        TaskDto(id = "t-1", title = "Refactor Firestore batch queries", description = "Avoid N+1"),
        TaskDto(id = "t-2", title = "Add Compose bottom sheet", description = "Subtasks + reschedule")
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        boardRepository = mockk(relaxed = true)
        coEvery { boardRepository.getBacklog(any()) } returns Result.success(backlogTasks)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads backlog and filters by search query`() = runTest {
        val viewModel = BacklogViewModel(boardRepository)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.filteredTasks.size)

        viewModel.onSearchQueryChanged("firestore")
        assertEquals(1, viewModel.uiState.value.filteredTasks.size)
        assertEquals("t-1", viewModel.uiState.value.filteredTasks.first().id)
    }

    @Test
    fun `pullToToday removes pulled task from backlog list`() = runTest {
        coEvery {
            boardRepository.pullBacklogTask(any(), "t-1", any())
        } returns Result.success(DayTaskDto(id = "dt-1", taskId = "t-1"))

        val viewModel = BacklogViewModel(boardRepository)
        advanceUntilIdle()

        viewModel.pullToToday("t-1")
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.allTasks.size)
        assertEquals("t-2", viewModel.uiState.value.allTasks.first().id)
        coVerify(exactly = 1) { boardRepository.pullBacklogTask(any(), "t-1", any()) }
    }

    @Test
    fun `past selected date disables pullToToday`() = runTest {
        val viewModel = BacklogViewModel(boardRepository)
        advanceUntilIdle()

        viewModel.setSelectedDate("2020-01-01")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isPullDisabled)
        viewModel.pullToToday("t-1")
        advanceUntilIdle()

        coVerify(exactly = 0) { boardRepository.pullBacklogTask(any(), any(), any()) }
    }

    @Test
    fun `saveTaskDetail updates task title, notes, and subtasks`() = runTest {
        val subtasks = listOf(SubtaskDto(id = "s-1", title = "Write unit test", isCompleted = true, order = 1))
        coEvery {
            boardRepository.updateTask("t-2", "Updated title", "Notes", subtasks)
        } returns Result.success(backlogTasks[1].copy(title = "Updated title", subtasks = subtasks))

        val viewModel = BacklogViewModel(boardRepository)
        advanceUntilIdle()

        viewModel.openTaskDetail(backlogTasks[1])
        viewModel.saveTaskDetail("Updated title", "Notes", subtasks)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.selectedDetail)
        assertFalse(viewModel.uiState.value.isSavingDetail)
        coVerify(exactly = 1) { boardRepository.updateTask("t-2", "Updated title", "Notes", subtasks) }
    }

    @Test
    fun `rescheduleTask moves task to future date`() = runTest {
        coEvery {
            boardRepository.moveTaskToDate("t-1", "2027-01-15", null, null, any())
        } returns Result.success(DayTaskDto(id = "dt-9", taskId = "t-1"))

        val viewModel = BacklogViewModel(boardRepository)
        advanceUntilIdle()

        viewModel.openTaskDetail(backlogTasks[0])
        viewModel.rescheduleTask("2027-01-15")
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.selectedDetail)
        coVerify(exactly = 1) {
            boardRepository.moveTaskToDate("t-1", "2027-01-15", null, null, any())
        }
    }
}

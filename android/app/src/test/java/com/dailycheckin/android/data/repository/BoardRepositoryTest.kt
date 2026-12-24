package com.dailycheckin.android.data.repository

import com.dailycheckin.android.data.remote.DailyCheckInApi
import com.dailycheckin.android.data.remote.dto.CreateTaskRequestDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.TaskDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class BoardRepositoryTest {

    private lateinit var api: DailyCheckInApi
    private lateinit var repository: NetworkBoardRepository

    @Before
    fun setup() {
        api = mockk(relaxed = true)
        repository = NetworkBoardRepository(api)
    }

    @Test
    fun `createTodayTask trims title and description before calling API`() = runTest {
        coEvery { api.createTask(any()) } returns TaskDto(id = "t-1", title = "Clean code")

        val result = repository.createTodayTask(
            date = "2026-12-22",
            title = "  Clean code  ",
            description = "  Details  "
        )

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) {
            api.createTask(
                CreateTaskRequestDto(
                    title = "Clean code",
                    description = "Details",
                    targetDate = "2026-12-22",
                    status = DayStatus.TODAY
                )
            )
        }
    }

    @Test
    fun `reorderBacklog returns failure on non-2xx HTTP response`() = runTest {
        coEvery { api.reorderBacklog(any()) } returns Response.error(
            500,
            "error".toResponseBody("text/plain".toMediaType())
        )

        val result = repository.reorderBacklog(listOf("t-1", "t-2"))

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("500") == true)
    }

    @Test
    fun `demoteDayTask returns failure on non-2xx HTTP response`() = runTest {
        coEvery { api.demoteDayTask("2026-12-22", "dt-1") } returns Response.error(
            404,
            "missing".toResponseBody("text/plain".toMediaType())
        )

        val result = repository.demoteDayTask("2026-12-22", "dt-1")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("404") == true)
    }

    @Test
    fun `archiveTask returns failure on non-2xx HTTP response`() = runTest {
        coEvery { api.archiveTask("t-1") } returns Response.error(
            403,
            "forbidden".toResponseBody("text/plain".toMediaType())
        )

        val result = repository.archiveTask("t-1")

        assertTrue(result.isFailure)
        assertEquals("Failed to archive task (403)", result.exceptionOrNull()?.message)
    }

    @Test(expected = CancellationException::class)
    fun `getDaySession rethrows CancellationException instead of swallowing it`() = runTest {
        coEvery { api.getDaySession("2026-12-22") } throws CancellationException("cancelled")
        repository.getDaySession("2026-12-22")
    }
}

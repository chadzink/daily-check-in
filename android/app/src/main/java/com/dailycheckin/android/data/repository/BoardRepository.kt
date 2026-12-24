package com.dailycheckin.android.data.repository

import com.dailycheckin.android.data.remote.DailyCheckInApi
import com.dailycheckin.android.data.remote.dto.CalendarSummaryResponseDto
import com.dailycheckin.android.data.remote.dto.CheckInContextResponseDto
import com.dailycheckin.android.data.remote.dto.CompletedTasksReportResponseDto
import com.dailycheckin.android.data.remote.dto.CreateTaskRequestDto
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DayTaskDto
import com.dailycheckin.android.data.remote.dto.ExecuteCheckInRequestDto
import com.dailycheckin.android.data.remote.dto.ExecuteCheckOutRequestDto
import com.dailycheckin.android.data.remote.dto.MoveTaskToDateRequestDto
import com.dailycheckin.android.data.remote.dto.PullDayTaskRequestDto
import com.dailycheckin.android.data.remote.dto.ReorderBacklogRequestDto
import com.dailycheckin.android.data.remote.dto.ReorderDayTasksRequestDto
import com.dailycheckin.android.data.remote.dto.SubtaskDto
import com.dailycheckin.android.data.remote.dto.TaskDto
import com.dailycheckin.android.data.remote.dto.UpdateDayTaskRequestDto
import com.dailycheckin.android.data.remote.dto.UpdateTaskRequestDto
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

interface BoardRepository {
    suspend fun getDaySession(date: String): Result<DaySessionWithTasksDto>
    suspend fun toggleTaskCompletion(
        date: String,
        dayTaskId: String,
        isCompleted: Boolean
    ): Result<DayTaskDto>
    suspend fun createTodayTask(
        date: String,
        title: String,
        description: String = ""
    ): Result<TaskDto>
    suspend fun getBacklog(today: String): Result<List<TaskDto>>
    suspend fun createBacklogTask(title: String, description: String = ""): Result<TaskDto>
    suspend fun pullBacklogTask(date: String, taskId: String, today: String): Result<DayTaskDto>
    suspend fun reorderBacklog(orderedTaskIds: List<String>): Result<Unit>
    suspend fun reorderDayTasks(
        date: String,
        status: DayStatus,
        orderedDayTaskIds: List<String>
    ): Result<Unit>
    suspend fun updateTask(
        taskId: String,
        title: String? = null,
        description: String? = null,
        subtasks: List<SubtaskDto>? = null
    ): Result<TaskDto>
    suspend fun moveTaskToDate(
        taskId: String,
        targetDate: String,
        sourceDate: String? = null,
        dayTaskId: String? = null,
        todayDate: String
    ): Result<DayTaskDto>
    suspend fun blockDayTask(
        date: String,
        dayTaskId: String,
        blockerReason: String
    ): Result<DayTaskDto>
    suspend fun unblockDayTask(date: String, dayTaskId: String): Result<DayTaskDto>
    suspend fun demoteDayTask(date: String, dayTaskId: String): Result<Unit>
    suspend fun archiveTask(taskId: String): Result<Unit>
    suspend fun getCheckInContext(date: String): Result<CheckInContextResponseDto>
    suspend fun executeCheckIn(
        date: String,
        request: ExecuteCheckInRequestDto
    ): Result<DaySessionWithTasksDto>
    suspend fun executeCheckOut(
        date: String,
        request: ExecuteCheckOutRequestDto
    ): Result<DaySessionWithTasksDto>
    suspend fun getCalendarSummary(month: String): Result<CalendarSummaryResponseDto>
    suspend fun getCompletedTasksReport(
        start: String,
        end: String
    ): Result<CompletedTasksReportResponseDto>
}

@Singleton
class NetworkBoardRepository @Inject constructor(
    private val api: DailyCheckInApi
) : BoardRepository {

    private suspend inline fun <T> safeCall(block: () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    override suspend fun getDaySession(date: String): Result<DaySessionWithTasksDto> {
        return safeCall { api.getDaySession(date) }
    }

    override suspend fun toggleTaskCompletion(
        date: String,
        dayTaskId: String,
        isCompleted: Boolean
    ): Result<DayTaskDto> {
        return safeCall {
            api.updateDayTask(
                date = date,
                dayTaskId = dayTaskId,
                request = UpdateDayTaskRequestDto(isCompleted = isCompleted)
            )
        }
    }

    override suspend fun createTodayTask(
        date: String,
        title: String,
        description: String
    ): Result<TaskDto> {
        return safeCall {
            api.createTask(
                CreateTaskRequestDto(
                    title = title.trim(),
                    description = description.trim(),
                    targetDate = date,
                    status = DayStatus.TODAY
                )
            )
        }
    }

    override suspend fun getBacklog(today: String): Result<List<TaskDto>> {
        return safeCall { api.getBacklog(today).tasks }
    }

    override suspend fun createBacklogTask(title: String, description: String): Result<TaskDto> {
        return safeCall {
            api.createBacklogTask(
                CreateTaskRequestDto(
                    title = title.trim(),
                    description = description.trim()
                )
            )
        }
    }

    override suspend fun pullBacklogTask(
        date: String,
        taskId: String,
        today: String
    ): Result<DayTaskDto> {
        return safeCall {
            api.pullBacklogTask(
                date = date,
                request = PullDayTaskRequestDto(
                    taskId = taskId,
                    status = DayStatus.TODAY,
                    todayDate = today
                )
            )
        }
    }

    override suspend fun reorderBacklog(orderedTaskIds: List<String>): Result<Unit> {
        return safeCall {
            val res = api.reorderBacklog(ReorderBacklogRequestDto(orderedTaskIds))
            if (!res.isSuccessful) error("Failed to reorder backlog (${res.code()})")
        }
    }

    override suspend fun reorderDayTasks(
        date: String,
        status: DayStatus,
        orderedDayTaskIds: List<String>
    ): Result<Unit> {
        return safeCall {
            val res = api.reorderDayTasks(
                date = date,
                request = ReorderDayTasksRequestDto(
                    status = status,
                    orderedDayTaskIds = orderedDayTaskIds
                )
            )
            if (!res.isSuccessful) error("Failed to reorder day tasks (${res.code()})")
        }
    }

    override suspend fun updateTask(
        taskId: String,
        title: String?,
        description: String?,
        subtasks: List<SubtaskDto>?
    ): Result<TaskDto> {
        return safeCall {
            api.updateTask(
                taskId = taskId,
                request = UpdateTaskRequestDto(
                    title = title?.trim(),
                    description = description,
                    subtasks = subtasks
                )
            )
        }
    }

    override suspend fun moveTaskToDate(
        taskId: String,
        targetDate: String,
        sourceDate: String?,
        dayTaskId: String?,
        todayDate: String
    ): Result<DayTaskDto> {
        return safeCall {
            api.moveTaskToDate(
                taskId = taskId,
                request = MoveTaskToDateRequestDto(
                    targetDate = targetDate,
                    sourceDate = sourceDate,
                    dayTaskId = dayTaskId,
                    todayDate = todayDate
                )
            )
        }
    }

    override suspend fun blockDayTask(
        date: String,
        dayTaskId: String,
        blockerReason: String
    ): Result<DayTaskDto> {
        return safeCall {
            api.updateDayTask(
                date = date,
                dayTaskId = dayTaskId,
                request = UpdateDayTaskRequestDto(
                    status = DayStatus.BLOCKED,
                    blockerReason = blockerReason.trim()
                )
            )
        }
    }

    override suspend fun unblockDayTask(date: String, dayTaskId: String): Result<DayTaskDto> {
        return safeCall {
            api.updateDayTask(
                date = date,
                dayTaskId = dayTaskId,
                request = UpdateDayTaskRequestDto(
                    status = DayStatus.TODAY,
                    blockerReason = ""
                )
            )
        }
    }

    override suspend fun demoteDayTask(date: String, dayTaskId: String): Result<Unit> {
        return safeCall {
            val res = api.demoteDayTask(date, dayTaskId)
            if (!res.isSuccessful) error("Failed to move task to backlog (${res.code()})")
        }
    }

    override suspend fun archiveTask(taskId: String): Result<Unit> {
        return safeCall {
            val res = api.archiveTask(taskId)
            if (!res.isSuccessful) error("Failed to archive task (${res.code()})")
        }
    }

    override suspend fun getCheckInContext(date: String): Result<CheckInContextResponseDto> {
        return safeCall { api.getCheckInContext(date) }
    }

    override suspend fun executeCheckIn(
        date: String,
        request: ExecuteCheckInRequestDto
    ): Result<DaySessionWithTasksDto> {
        return safeCall { api.executeCheckIn(date, request) }
    }

    override suspend fun executeCheckOut(
        date: String,
        request: ExecuteCheckOutRequestDto
    ): Result<DaySessionWithTasksDto> {
        return safeCall { api.executeCheckOut(date, request) }
    }

    override suspend fun getCalendarSummary(month: String): Result<CalendarSummaryResponseDto> {
        return safeCall { api.getCalendarSummary(month) }
    }

    override suspend fun getCompletedTasksReport(
        start: String,
        end: String
    ): Result<CompletedTasksReportResponseDto> {
        return safeCall { api.getCompletedTasksReport(start, end) }
    }
}

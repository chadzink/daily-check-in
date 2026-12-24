package com.dailycheckin.android.data.remote

import com.dailycheckin.android.data.remote.dto.BacklogResponseDto
import com.dailycheckin.android.data.remote.dto.CalendarSummaryResponseDto
import com.dailycheckin.android.data.remote.dto.CheckInContextResponseDto
import com.dailycheckin.android.data.remote.dto.CompletedTasksReportResponseDto
import com.dailycheckin.android.data.remote.dto.CreateTaskRequestDto
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DayTaskDto
import com.dailycheckin.android.data.remote.dto.ExecuteCheckInRequestDto
import com.dailycheckin.android.data.remote.dto.ExecuteCheckOutRequestDto
import com.dailycheckin.android.data.remote.dto.MoveTaskToDateRequestDto
import com.dailycheckin.android.data.remote.dto.PullDayTaskRequestDto
import com.dailycheckin.android.data.remote.dto.ReorderBacklogRequestDto
import com.dailycheckin.android.data.remote.dto.ReorderDayTasksRequestDto
import com.dailycheckin.android.data.remote.dto.TaskDto
import com.dailycheckin.android.data.remote.dto.UpdateDayTaskRequestDto
import com.dailycheckin.android.data.remote.dto.UpdateTaskRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface DailyCheckInApi {

    @GET("days/{date}")
    suspend fun getDaySession(@Path("date") date: String): DaySessionWithTasksDto

    @POST("tasks")
    suspend fun createTask(@Body request: CreateTaskRequestDto): TaskDto

    @PATCH("tasks/{id}")
    suspend fun updateTask(
        @Path("id") taskId: String,
        @Body request: UpdateTaskRequestDto
    ): TaskDto

    @DELETE("tasks/{id}")
    suspend fun archiveTask(@Path("id") taskId: String): Response<Unit>

    @POST("tasks/{id}/move")
    suspend fun moveTaskToDate(
        @Path("id") taskId: String,
        @Body request: MoveTaskToDateRequestDto
    ): DayTaskDto

    @PATCH("days/{date}/tasks/{id}")
    suspend fun updateDayTask(
        @Path("date") date: String,
        @Path("id") dayTaskId: String,
        @Body request: UpdateDayTaskRequestDto
    ): DayTaskDto

    @POST("days/{date}/pull")
    suspend fun pullBacklogTask(
        @Path("date") date: String,
        @Body request: PullDayTaskRequestDto
    ): DayTaskDto

    @POST("days/{date}/tasks/{id}/demote")
    suspend fun demoteDayTask(
        @Path("date") date: String,
        @Path("id") dayTaskId: String
    ): Response<Unit>

    @PUT("days/{date}/reorder")
    suspend fun reorderDayTasks(
        @Path("date") date: String,
        @Body request: ReorderDayTasksRequestDto
    ): Response<Unit>

    @GET("backlog")
    suspend fun getBacklog(@Query("today") today: String): BacklogResponseDto

    @POST("backlog/tasks")
    suspend fun createBacklogTask(@Body request: CreateTaskRequestDto): TaskDto

    @PUT("backlog/reorder")
    suspend fun reorderBacklog(@Body request: ReorderBacklogRequestDto): Response<Unit>

    @GET("days/{date}/check-in/context")
    suspend fun getCheckInContext(@Path("date") date: String): CheckInContextResponseDto

    @POST("days/{date}/check-in")
    suspend fun executeCheckIn(
        @Path("date") date: String,
        @Body request: ExecuteCheckInRequestDto
    ): DaySessionWithTasksDto

    @POST("days/{date}/check-out")
    suspend fun executeCheckOut(
        @Path("date") date: String,
        @Body request: ExecuteCheckOutRequestDto
    ): DaySessionWithTasksDto

    @GET("calendar/summary")
    suspend fun getCalendarSummary(@Query("month") month: String): CalendarSummaryResponseDto

    @GET("reports/completed")
    suspend fun getCompletedTasksReport(
        @Query("start") start: String,
        @Query("end") end: String
    ): CompletedTasksReportResponseDto
}

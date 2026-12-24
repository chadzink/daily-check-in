package com.dailycheckin.android.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class DayStatus {
    @SerialName("YESTERDAY") YESTERDAY,
    @SerialName("TODAY") TODAY,
    @SerialName("BLOCKED") BLOCKED
}

@Serializable
data class SubtaskDto(
    val id: String = "",
    val title: String = "",
    @SerialName("is_completed") val isCompleted: Boolean = false,
    val order: Int = 0
)

@Serializable
data class DaySessionDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val date: String = "",
    @SerialName("check_in_at") val checkInAt: String? = null,
    @SerialName("check_out_at") val checkOutAt: String? = null,
    val notes: String = ""
)

@Serializable
data class DayTaskWithDetailsDto(
    @SerialName("day_task_id") val dayTaskId: String = "",
    @SerialName("task_id") val taskId: String = "",
    val title: String = "",
    val description: String = "",
    val status: DayStatus = DayStatus.TODAY,
    @SerialName("is_completed") val isCompleted: Boolean = false,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("priority_order") val priorityOrder: Int = 0,
    @SerialName("blocker_reason") val blockerReason: String? = null,
    val subtasks: List<SubtaskDto> = emptyList()
)

@Serializable
data class DayTasksGroupedDto(
    val yesterday: List<DayTaskWithDetailsDto> = emptyList(),
    val today: List<DayTaskWithDetailsDto> = emptyList(),
    val blocked: List<DayTaskWithDetailsDto> = emptyList()
)

@Serializable
data class DaySessionWithTasksDto(
    val session: DaySessionDto = DaySessionDto(),
    val tasks: DayTasksGroupedDto = DayTasksGroupedDto(),
    @SerialName("yesterday_date") val yesterdayDate: String? = null
)

@Serializable
data class CreateTaskRequestDto(
    val title: String,
    val description: String = "",
    @SerialName("backlog_order") val backlogOrder: Int = 0,
    @SerialName("target_date") val targetDate: String? = null,
    val status: DayStatus? = null
)

@Serializable
data class TaskDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val title: String = "",
    val description: String = "",
    @SerialName("is_completed") val isCompleted: Boolean = false,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("backlog_order") val backlogOrder: Int = 0,
    val subtasks: List<SubtaskDto> = emptyList()
)

@Serializable
data class UpdateDayTaskRequestDto(
    val status: DayStatus? = null,
    @SerialName("is_completed") val isCompleted: Boolean? = null,
    @SerialName("priority_order") val priorityOrder: Int? = null,
    @SerialName("blocker_reason") val blockerReason: String? = null
)

@Serializable
data class DayTaskDto(
    val id: String = "",
    @SerialName("day_session_id") val daySessionId: String = "",
    @SerialName("task_id") val taskId: String = "",
    val status: DayStatus = DayStatus.TODAY,
    @SerialName("is_completed") val isCompleted: Boolean = false,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("priority_order") val priorityOrder: Int = 0,
    @SerialName("blocker_reason") val blockerReason: String? = null
)

@Serializable
data class BacklogResponseDto(
    val tasks: List<TaskDto> = emptyList()
)

@Serializable
data class PullDayTaskRequestDto(
    @SerialName("task_id") val taskId: String,
    val status: DayStatus = DayStatus.TODAY,
    @SerialName("priority_order") val priorityOrder: Int = 0,
    @SerialName("today_date") val todayDate: String? = null
)

@Serializable
data class UpdateTaskRequestDto(
    val title: String? = null,
    val description: String? = null,
    @SerialName("is_completed") val isCompleted: Boolean? = null,
    @SerialName("backlog_order") val backlogOrder: Int? = null,
    @SerialName("is_archived") val isArchived: Boolean? = null,
    val subtasks: List<SubtaskDto>? = null
)

@Serializable
data class MoveTaskToDateRequestDto(
    @SerialName("target_date") val targetDate: String,
    @SerialName("source_date") val sourceDate: String? = null,
    @SerialName("day_task_id") val dayTaskId: String? = null,
    @SerialName("today_date") val todayDate: String? = null
)

@Serializable
data class ReorderBacklogRequestDto(
    @SerialName("ordered_task_ids") val orderedTaskIds: List<String>
)

@Serializable
data class ReorderDayTasksRequestDto(
    val status: DayStatus? = null,
    @SerialName("ordered_day_task_ids") val orderedDayTaskIds: List<String>
)

@Serializable
enum class RolloverAction {
    @SerialName("ROLLOVER") ROLLOVER,
    @SerialName("KEEP_BLOCKED") KEEP_BLOCKED,
    @SerialName("DEMOTE") DEMOTE,
    @SerialName("COMPLETE") COMPLETE
}

@Serializable
data class RolloverDecisionDto(
    @SerialName("day_task_id") val dayTaskId: String,
    @SerialName("task_id") val taskId: String,
    val action: RolloverAction,
    @SerialName("blocker_reason") val blockerReason: String? = null
)

@Serializable
data class CheckInContextResponseDto(
    @SerialName("target_date") val targetDate: String = "",
    @SerialName("previous_date") val previousDate: String? = null,
    @SerialName("yesterday_date") val yesterdayDate: String? = null,
    @SerialName("yesterday_tasks") val yesterdayTasks: List<DayTaskWithDetailsDto> = emptyList(),
    @SerialName("rollover_candidates") val rolloverCandidates: List<DayTaskWithDetailsDto> = emptyList(),
    @SerialName("backlog_tasks") val backlogTasks: List<TaskDto> = emptyList(),
    @SerialName("is_already_checked_in") val isAlreadyCheckedIn: Boolean = false
)

@Serializable
data class ExecuteCheckInRequestDto(
    @SerialName("rollover_decisions") val rolloverDecisions: List<RolloverDecisionDto>,
    @SerialName("pull_task_ids") val pullTaskIds: List<String>,
    @SerialName("today_task_ids") val todayTaskIds: List<String>,
    @SerialName("blocked_task_ids") val blockedTaskIds: List<String> = emptyList(),
    val notes: String = ""
)

@Serializable
data class ExecuteCheckOutRequestDto(
    @SerialName("demote_task_ids") val demoteTaskIds: List<String>,
    @SerialName("complete_task_ids") val completeTaskIds: List<String>,
    val notes: String = ""
)

@Serializable
data class DaySummaryDto(
    val date: String = "",
    @SerialName("has_session") val hasSession: Boolean = false,
    @SerialName("has_check_in") val hasCheckIn: Boolean = false,
    @SerialName("has_check_out") val hasCheckOut: Boolean = false,
    @SerialName("completed_task_count") val completedTaskCount: Int = 0,
    @SerialName("total_task_count") val totalTaskCount: Int = 0
)

@Serializable
data class CalendarSummaryResponseDto(
    val month: String = "",
    val days: List<DaySummaryDto> = emptyList()
)

@Serializable
data class CompletedTaskReportItemDto(
    @SerialName("day_task_id") val dayTaskId: String = "",
    @SerialName("task_id") val taskId: String = "",
    val date: String = "",
    val title: String = "",
    val description: String = "",
    val status: DayStatus = DayStatus.TODAY,
    @SerialName("is_completed") val isCompleted: Boolean = true,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("priority_order") val priorityOrder: Int = 0,
    @SerialName("blocker_reason") val blockerReason: String? = null
)

@Serializable
data class CompletedTasksReportResponseDto(
    @SerialName("start_date") val startDate: String = "",
    @SerialName("end_date") val endDate: String = "",
    @SerialName("total_count") val totalCount: Int = 0,
    val tasks: List<CompletedTaskReportItemDto> = emptyList()
)

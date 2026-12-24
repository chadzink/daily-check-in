package com.dailycheckin.android.util

import com.dailycheckin.android.data.remote.dto.CompletedTaskReportItemDto
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto

object StandupFormatter {

    fun formatMarkdown(date: String, data: DaySessionWithTasksDto): String {
        val sb = StringBuilder()
        sb.appendLine("**Daily Standup — $date**")
        sb.appendLine()

        sb.appendLine("**Yesterday:**")
        if (data.tasks.yesterday.isEmpty()) {
            sb.appendLine("- None")
        } else {
            data.tasks.yesterday.forEach { appendTaskWithSubtasks(sb, it, includeCheckbox = false) }
        }
        sb.appendLine()

        sb.appendLine("**Today:**")
        if (data.tasks.today.isEmpty()) {
            sb.appendLine("- None")
        } else {
            data.tasks.today.forEach { appendTaskWithSubtasks(sb, it, includeCheckbox = true) }
        }
        sb.appendLine()

        sb.appendLine("**Blocked:**")
        if (data.tasks.blocked.isEmpty()) {
            sb.appendLine("- None")
        } else {
            data.tasks.blocked.forEach { task ->
                val reason = task.blockerReason?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""
                sb.appendLine("- ${task.title}$reason")
                task.subtasks.forEach { sub ->
                    val mark = if (sub.isCompleted) "x" else " "
                    sb.appendLine("  - [$mark] ${sub.title}")
                }
            }
        }
        return sb.toString().trimEnd()
    }

    private fun appendTaskWithSubtasks(
        sb: StringBuilder,
        task: DayTaskWithDetailsDto,
        includeCheckbox: Boolean
    ) {
        if (includeCheckbox) {
            val mark = if (task.isCompleted) "x" else " "
            sb.appendLine("- [$mark] ${task.title}")
        } else {
            sb.appendLine("- ${task.title}")
        }
        task.subtasks.forEach { sub ->
            val mark = if (sub.isCompleted) "x" else " "
            sb.appendLine("  - [$mark] ${sub.title}")
        }
    }
}

object CsvFormatter {

    fun formatCompletedTasksCsv(items: List<CompletedTaskReportItemDto>): String {
        val sb = StringBuilder()
        sb.appendLine("date,title,status,completed_at,blocker_reason")
        items.forEach { item ->
            sb.appendLine(
                listOf(
                    escapeCsv(item.date),
                    escapeCsv(item.title),
                    escapeCsv(item.status.name),
                    escapeCsv(item.completedAt.orEmpty()),
                    escapeCsv(item.blockerReason.orEmpty())
                ).joinToString(",")
            )
        }
        return sb.toString().trimEnd()
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        if (!needsQuotes) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}

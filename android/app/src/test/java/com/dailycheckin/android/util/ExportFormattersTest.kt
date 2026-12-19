package com.dailycheckin.android.util

import com.dailycheckin.android.data.remote.dto.CompletedTaskReportItemDto
import com.dailycheckin.android.data.remote.dto.DaySessionDto
import com.dailycheckin.android.data.remote.dto.DaySessionWithTasksDto
import com.dailycheckin.android.data.remote.dto.DayStatus
import com.dailycheckin.android.data.remote.dto.DayTaskWithDetailsDto
import com.dailycheckin.android.data.remote.dto.DayTasksGroupedDto
import com.dailycheckin.android.data.remote.dto.SubtaskDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportFormattersTest {

    @Test
    fun `StandupFormatter renders Yesterday, Today with subtasks, and Blocked with reasons`() {
        val data = DaySessionWithTasksDto(
            session = DaySessionDto(id = "s1", date = "2026-12-18"),
            tasks = DayTasksGroupedDto(
                yesterday = listOf(
                    DayTaskWithDetailsDto(dayTaskId = "y1", taskId = "t1", title = "Ship M1", status = DayStatus.YESTERDAY, isCompleted = true)
                ),
                today = listOf(
                    DayTaskWithDetailsDto(
                        dayTaskId = "td1",
                        taskId = "t2",
                        title = "Ship M4",
                        status = DayStatus.TODAY,
                        isCompleted = true,
                        subtasks = listOf(
                            SubtaskDto(id = "s1", title = "Calendar UI", isCompleted = true, order = 1),
                            SubtaskDto(id = "s2", title = "CSV export", isCompleted = false, order = 2)
                        )
                    )
                ),
                blocked = listOf(
                    DayTaskWithDetailsDto(
                        dayTaskId = "b1",
                        taskId = "t3",
                        title = "Play Store upload",
                        status = DayStatus.BLOCKED,
                        blockerReason = "Waiting on signing key"
                    )
                )
            )
        )

        val md = StandupFormatter.formatMarkdown("2026-12-18", data)

        assertTrue(md.contains("**Daily Standup — 2026-12-18**"))
        assertTrue(md.contains("- Ship M1"))
        assertTrue(md.contains("- [x] Ship M4"))
        assertTrue(md.contains("  - [x] Calendar UI"))
        assertTrue(md.contains("  - [ ] CSV export"))
        assertTrue(md.contains("- Play Store upload — Waiting on signing key"))
    }

    @Test
    fun `CsvFormatter escapes commas and quotes properly`() {
        val csv = CsvFormatter.formatCompletedTasksCsv(
            listOf(
                CompletedTaskReportItemDto(
                    dayTaskId = "d1",
                    taskId = "t1",
                    date = "2026-12-18",
                    title = "Fix \"auth\", refresh",
                    status = DayStatus.TODAY,
                    completedAt = "2026-12-18T18:00:00Z"
                )
            )
        )

        val lines = csv.lines()
        assertEquals("date,title,status,completed_at,blocker_reason", lines[0])
        assertEquals("2026-12-18,\"Fix \"\"auth\"\", refresh\",TODAY,2026-12-18T18:00:00Z,", lines[1])
    }
}

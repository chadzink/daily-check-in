package com.dailycheckin.android.data.remote.dto

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardDtosSerializationTest {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Test
    fun `decodes Go backend DaySessionWithTasks JSON including subtasks and nullable blocker`() {
        val payload = """
            {
              "session": {
                "id": "u1_2026-12-18",
                "user_id": "u1",
                "date": "2026-12-18",
                "check_in_at": "2026-12-18T17:05:00Z",
                "check_out_at": null,
                "notes": "Focus on M1"
              },
              "yesterday_date": "2026-12-17",
              "tasks": {
                "yesterday": [],
                "today": [
                  {
                    "day_task_id": "dt-1",
                    "task_id": "t-1",
                    "title": "Build Today Board",
                    "description": "",
                    "status": "TODAY",
                    "is_completed": false,
                    "completed_at": null,
                    "priority_order": 1,
                    "blocker_reason": null,
                    "subtasks": [
                      {"id": "s1", "title": "Theme", "is_completed": true, "order": 1},
                      {"id": "s2", "title": "Cards", "is_completed": false, "order": 2}
                    ]
                  }
                ],
                "blocked": [
                  {
                    "day_task_id": "dt-2",
                    "task_id": "t-2",
                    "title": "Deploy staging",
                    "description": "",
                    "status": "BLOCKED",
                    "is_completed": false,
                    "completed_at": null,
                    "priority_order": 1,
                    "blocker_reason": "Waiting on QA creds",
                    "subtasks": []
                  }
                ]
              }
            }
        """.trimIndent()

        val decoded = json.decodeFromString<DaySessionWithTasksDto>(payload)

        assertEquals("2026-12-18", decoded.session.date)
        assertEquals("2026-12-17", decoded.yesterdayDate)
        assertEquals(1, decoded.tasks.today.size)
        assertEquals(2, decoded.tasks.today.first().subtasks.size)
        assertTrue(decoded.tasks.today.first().subtasks.first().isCompleted)
        assertNull(decoded.tasks.today.first().blockerReason)
        assertEquals("Waiting on QA creds", decoded.tasks.blocked.first().blockerReason)
    }
}

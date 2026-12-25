package com.dailycheckin.android.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceInputTest {

    @Test
    fun `mergeDictatedText returns dictated when existing is blank`() {
        assertEquals(
            "Ship API timeout fix",
            mergeDictatedText("", "  Ship API timeout fix  ", VoiceAppendMode.SPACE)
        )
        assertEquals(
            "Checked logs.",
            mergeDictatedText("   ", "Checked logs.", VoiceAppendMode.NEWLINE)
        )
    }

    @Test
    fun `mergeDictatedText appends with space for task titles`() {
        assertEquals(
            "Refactor auth token refresh",
            mergeDictatedText("Refactor auth", "token refresh", VoiceAppendMode.SPACE)
        )
        assertEquals(
            "Refactor auth token refresh",
            mergeDictatedText("Refactor auth   ", "  token refresh ", VoiceAppendMode.SPACE)
        )
    }

    @Test
    fun `mergeDictatedText appends with newline for notes and reflections`() {
        assertEquals(
            "Checked logs.\nFound null pointer in parser",
            mergeDictatedText(
                "Checked logs.",
                "Found null pointer in parser",
                VoiceAppendMode.NEWLINE
            )
        )
        assertEquals(
            "Wrapped up sprint tasks.\nFlagged CI flakiness",
            mergeDictatedText(
                "Wrapped up sprint tasks.  ",
                "  Flagged CI flakiness  ",
                VoiceAppendMode.NEWLINE
            )
        )
    }

    @Test
    fun `mergeDictatedText preserves existing when dictated is blank`() {
        assertEquals(
            "Keep me intact",
            mergeDictatedText("Keep me intact", "", VoiceAppendMode.SPACE)
        )
        assertEquals(
            "Keep me intact",
            mergeDictatedText("Keep me intact", "   \n  ", VoiceAppendMode.NEWLINE)
        )
    }

    @Test
    fun `extractFirstTranscript returns trimmed first match or null`() {
        assertNull(extractFirstTranscript(null))
        assertNull(extractFirstTranscript(emptyList()))
        assertNull(extractFirstTranscript(listOf("   ")))
        assertEquals(
            "Ship API timeout fix",
            extractFirstTranscript(listOf("  Ship API timeout fix ", "ship api"))
        )
    }
}

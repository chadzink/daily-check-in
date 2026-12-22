package com.dailycheckin.android.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class UiPreferencesTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `defaults match design and toggles update expected rows`() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(tempFolder.root, "ui_prefs_test.preferences_pb") }
        )
        val prefs = UiPreferences(dataStore)

        val initial = prefs.collapsedRows.first()
        assertFalse(initial.todayCollapsed)
        assertFalse(initial.blockedCollapsed)
        assertTrue(initial.yesterdayCollapsed)

        prefs.toggleRowCollapsed(UiPreferences.ROW_YESTERDAY)
        prefs.toggleRowCollapsed(UiPreferences.ROW_TODAY)
        prefs.toggleRowCollapsed("UNKNOWN_ROW")

        val updated = prefs.collapsedRows.first()
        assertEquals(true, updated.todayCollapsed)
        assertEquals(false, updated.blockedCollapsed)
        assertEquals(false, updated.yesterdayCollapsed)
    }
}

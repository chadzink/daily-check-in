package com.dailycheckin.android.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class CollapsedRowsState(
    val todayCollapsed: Boolean = false,
    val blockedCollapsed: Boolean = false,
    val yesterdayCollapsed: Boolean = true
)

interface UiPreferencesRepository {
    val collapsedRows: Flow<CollapsedRowsState>
    suspend fun toggleRowCollapsed(rowKey: String)
}

@Singleton
class UiPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UiPreferencesRepository {
    override val collapsedRows: Flow<CollapsedRowsState> = dataStore.data.map { prefs ->
        CollapsedRowsState(
            todayCollapsed = prefs[KEY_TODAY_COLLAPSED] ?: false,
            blockedCollapsed = prefs[KEY_BLOCKED_COLLAPSED] ?: false,
            yesterdayCollapsed = prefs[KEY_YESTERDAY_COLLAPSED] ?: true
        )
    }

    override suspend fun toggleRowCollapsed(rowKey: String) {
        val key = when (rowKey) {
            ROW_TODAY -> KEY_TODAY_COLLAPSED
            ROW_BLOCKED -> KEY_BLOCKED_COLLAPSED
            ROW_YESTERDAY -> KEY_YESTERDAY_COLLAPSED
            else -> return
        }
        val defaultCollapsed = rowKey == ROW_YESTERDAY
        dataStore.edit { prefs ->
            val current = prefs[key] ?: defaultCollapsed
            prefs[key] = !current
        }
    }

    companion object {
        const val ROW_TODAY = "TODAY"
        const val ROW_BLOCKED = "BLOCKED"
        const val ROW_YESTERDAY = "YESTERDAY"

        private val KEY_TODAY_COLLAPSED = booleanPreferencesKey("row_today_collapsed")
        private val KEY_BLOCKED_COLLAPSED = booleanPreferencesKey("row_blocked_collapsed")
        private val KEY_YESTERDAY_COLLAPSED = booleanPreferencesKey("row_yesterday_collapsed")
    }
}

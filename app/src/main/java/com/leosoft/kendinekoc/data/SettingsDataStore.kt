package com.leosoft.kendinekoc.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val dataStore = context.settingsDataStore

    object Keys {
        val theme = stringPreferencesKey("theme")
        val reminderEnabled = booleanPreferencesKey("reminder_enabled")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val netRule = intPreferencesKey("net_rule")
        val demoEnabled = booleanPreferencesKey("demo_enabled")
    }

    val themeFlow: Flow<String> = dataStore.data.map { it[Keys.theme] ?: "LIGHT" }
    val reminderEnabledFlow: Flow<Boolean> = dataStore.data.map { it[Keys.reminderEnabled] ?: true }
    val reminderHourFlow: Flow<Int> = dataStore.data.map { it[Keys.reminderHour] ?: 20 }
    val reminderMinuteFlow: Flow<Int> = dataStore.data.map { it[Keys.reminderMinute] ?: 0 }
    val netRuleFlow: Flow<Int> = dataStore.data.map { it[Keys.netRule] ?: 4 }
    val demoEnabledFlow: Flow<Boolean> = dataStore.data.map { it[Keys.demoEnabled] ?: true }

    suspend fun setTheme(value: String) {
        dataStore.edit { prefs -> prefs[Keys.theme] = value }
    }

    suspend fun setReminderEnabled(value: Boolean) {
        dataStore.edit { prefs -> prefs[Keys.reminderEnabled] = value }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.reminderHour] = hour
            prefs[Keys.reminderMinute] = minute
        }
    }

    suspend fun setNetRule(value: Int) {
        dataStore.edit { prefs -> prefs[Keys.netRule] = value }
    }

    suspend fun setDemoEnabled(value: Boolean) {
        dataStore.edit { prefs -> prefs[Keys.demoEnabled] = value }
    }
}

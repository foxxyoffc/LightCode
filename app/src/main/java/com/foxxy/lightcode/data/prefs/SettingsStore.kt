package com.foxxy.lightcode.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.foxxy.lightcode.domain.model.AppSettings
import com.foxxy.lightcode.domain.model.AppTheme
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.lightCodeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lightcode_settings",
)

class SettingsStore(private val context: Context) {

    private val store = context.lightCodeDataStore

    val settings: Flow<AppSettings> = store.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            AppSettings(
                theme = preferences[Keys.THEME]?.let { runCatching { AppTheme.valueOf(it) }.getOrNull() }
                    ?: AppTheme.DEFAULT,
                animationsEnabled = preferences[Keys.ANIMATIONS] ?: true,
                soundEnabled = preferences[Keys.SOUND] ?: true,
                inAppNotificationsEnabled = preferences[Keys.IN_APP_NOTIFICATIONS] ?: true,
                reminderEnabled = preferences[Keys.REMINDER_ENABLED] ?: false,
                reminderHour = (preferences[Keys.REMINDER_HOUR] ?: 19).coerceIn(0, 23),
                reminderMinute = (preferences[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
                onboardingSeen = preferences[Keys.ONBOARDING_SEEN] ?: false,
                languageTag = preferences[Keys.LANGUAGE] ?: "id",
                sessionUserId = preferences[Keys.SESSION_USER],
                sessionExpiresAt = preferences[Keys.SESSION_EXPIRES] ?: 0L,
                rememberMe = preferences[Keys.REMEMBER_ME] ?: false,
            )
        }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setTheme(theme: AppTheme) = edit { it[Keys.THEME] = theme.name }

    suspend fun setAnimations(enabled: Boolean) = edit { it[Keys.ANIMATIONS] = enabled }

    suspend fun setSound(enabled: Boolean) = edit { it[Keys.SOUND] = enabled }

    suspend fun setInAppNotifications(enabled: Boolean) =
        edit { it[Keys.IN_APP_NOTIFICATIONS] = enabled }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) = edit {
        it[Keys.REMINDER_ENABLED] = enabled
        it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
        it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
    }

    suspend fun setOnboardingSeen(seen: Boolean) = edit { it[Keys.ONBOARDING_SEEN] = seen }

    suspend fun setLanguageTag(tag: String) = edit { it[Keys.LANGUAGE] = tag }

    suspend fun setSession(userId: String, expiresAt: Long, rememberMe: Boolean) = edit {
        it[Keys.SESSION_USER] = userId
        it[Keys.SESSION_EXPIRES] = expiresAt
        it[Keys.REMEMBER_ME] = rememberMe
    }

    suspend fun clearSession() = edit {
        it.remove(Keys.SESSION_USER)
        it.remove(Keys.SESSION_EXPIRES)
        it.remove(Keys.REMEMBER_ME)
    }

    fun trackLanguage(trackId: String): Flow<String?> =
        store.data.map { it[stringPreferencesKey("track_language_$trackId")] }

    suspend fun setTrackLanguage(trackId: String, languageId: String) = edit {
        it[stringPreferencesKey("track_language_$trackId")] = languageId
    }

    private suspend fun edit(block: (MutablePreferences) -> Unit) {
        store.edit(block)
    }

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val ANIMATIONS = booleanPreferencesKey("animations")
        val SOUND = booleanPreferencesKey("sound")
        val IN_APP_NOTIFICATIONS = booleanPreferencesKey("in_app_notifications")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")
        val LANGUAGE = stringPreferencesKey("language")
        val SESSION_USER = stringPreferencesKey("session_user")
        val SESSION_EXPIRES = longPreferencesKey("session_expires")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
    }
}

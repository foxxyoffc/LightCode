package com.foxxy.lightcode.presentation.settings

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.core.notifications.ReminderScheduler
import com.foxxy.lightcode.data.prefs.SettingsStore
import com.foxxy.lightcode.domain.model.AppSettings
import com.foxxy.lightcode.domain.model.AppTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsStore: SettingsStore,
    private val appContext: Context,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsStore.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings(),
    )

    fun setTheme(theme: AppTheme) = viewModelScope.launch { settingsStore.setTheme(theme) }

    fun setAnimations(enabled: Boolean) = viewModelScope.launch { settingsStore.setAnimations(enabled) }

    fun setSound(enabled: Boolean) = viewModelScope.launch { settingsStore.setSound(enabled) }

    fun setInAppNotifications(enabled: Boolean) =
        viewModelScope.launch { settingsStore.setInAppNotifications(enabled) }

    fun setLanguage(tag: String) {
        viewModelScope.launch {
            settingsStore.setLanguageTag(tag)
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsStore.setReminder(enabled, hour, minute)
            if (enabled) ReminderScheduler.schedule(appContext, hour, minute)
            else ReminderScheduler.cancel(appContext)
        }
    }

    fun rescheduleIfNeeded(settings: AppSettings) {
        viewModelScope.launch {
            if (settings.reminderEnabled) {
                ReminderScheduler.schedule(appContext, settings.reminderHour, settings.reminderMinute)
            } else {
                ReminderScheduler.cancel(appContext)
            }
        }
    }
}

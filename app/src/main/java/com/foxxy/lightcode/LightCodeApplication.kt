package com.foxxy.lightcode

import android.app.Application
import com.foxxy.lightcode.core.notifications.NotificationHelper
import com.foxxy.lightcode.core.notifications.ReminderScheduler
import com.foxxy.lightcode.di.AppContainer
import kotlinx.coroutines.launch

class LightCodeApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
        container.initialize()
        container.appScope.launch {
            val settings = container.settingsStore.current()
            if (settings.reminderEnabled) {
                ReminderScheduler.schedule(this@LightCodeApplication, settings.reminderHour, settings.reminderMinute)
            }
        }
    }
}

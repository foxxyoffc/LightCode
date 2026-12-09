package com.foxxy.lightcode.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class LearningReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.showLearningReminder(context)
    }
}

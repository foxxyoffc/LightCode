package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.data.local.NotificationDao
import com.foxxy.lightcode.data.local.NotificationEntity
import com.foxxy.lightcode.data.local.toDomain
import com.foxxy.lightcode.data.prefs.SettingsStore
import com.foxxy.lightcode.domain.model.AppNotification
import com.foxxy.lightcode.domain.model.NotificationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class NotificationRepository(
    private val notificationDao: NotificationDao,
    private val settingsStore: SettingsStore,
) {
    fun notifications(userId: String): Flow<List<AppNotification>> = combine(
        notificationDao.observeForUser(userId),
        settingsStore.settings,
    ) { rows, settings ->
        if (!settings.inAppNotificationsEnabled) emptyList()
        else rows.map { it.toDomain() }
    }

    fun unreadCount(userId: String): Flow<Int> = combine(
        notificationDao.observeUnreadCount(userId),
        settingsStore.settings,
    ) { count, settings -> if (settings.inAppNotificationsEnabled) count else 0 }

    suspend fun markAllRead(userId: String) = notificationDao.markAllRead(userId)

    suspend fun markRead(userId: String, id: Long) = notificationDao.markRead(id, userId)

    suspend fun clear(userId: String) = notificationDao.clear(userId)

    suspend fun notify(
        userId: String,
        type: NotificationType,
        referenceId: String,
        meta: String? = null,
    ) {
        val settings = settingsStore.current()
        if (!settings.inAppNotificationsEnabled) return
        notificationDao.insert(
            NotificationEntity(
                userId = userId,
                type = type.name,
                referenceId = referenceId,
                meta = meta,
                createdAt = System.currentTimeMillis(),
                isRead = false,
                isShown = false,
            ),
        )
    }
}

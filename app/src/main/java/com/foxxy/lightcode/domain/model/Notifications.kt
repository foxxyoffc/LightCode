package com.foxxy.lightcode.domain.model

import androidx.compose.runtime.Immutable

enum class NotificationType {
    LEVEL_COMPLETED,
    QUEST_COMPLETED,
    ACHIEVEMENT_UNLOCKED,
    TITLE_OBTAINED,
    EXAM_PASSED,
    MASTER_UNLOCKED,
    LAB_COMPLETED,
    LOGIC_COMPLETED,
    SYSTEM,
}

@Immutable
data class AppNotification(
    val id: Long,
    val type: NotificationType,
    val referenceId: String,
    val meta: String?,
    val createdAt: Long,
    val isRead: Boolean,
    val isShown: Boolean,
)

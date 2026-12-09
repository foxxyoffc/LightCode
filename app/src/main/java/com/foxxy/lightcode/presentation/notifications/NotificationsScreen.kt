package com.foxxy.lightcode.presentation.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.AppNotification
import com.foxxy.lightcode.domain.model.NotificationType
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.ConfirmDialog
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.GlassIconButton
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.relativeTime
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun NotificationsScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel {
        NotificationsViewModel(container.authRepository, container.notificationRepository)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val context = LocalContext.current
    var clearConfirm by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = T.notifications.text(),
            subtitle = if (state.unreadCount > 0) "${state.unreadCount} ${T.notifications.text()}" else null,
            onBack = onBack,
            actions = {
                if (state.notifications.isNotEmpty()) {
                    GlassIconButton(
                        icon = Icons.Rounded.DoneAll,
                        contentDescription = T.markAllRead.text(),
                        onClick = viewModel::markAllRead,
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(
                        icon = Icons.Rounded.DeleteSweep,
                        contentDescription = T.clearAll.text(),
                        onClick = { clearConfirm = true },
                        tint = palette.danger,
                    )
                }
            },
        )
        if (state.loading) {
            LoadingPane()
            return@Column
        }
        if (state.notifications.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Notifications,
                title = T.noNotifications.text(),
                message = T.inAppNotificationsDesc.text(),
            )
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            items(state.notifications, key = { it.id }) { notification ->
                NotificationRow(
                    notification = notification,
                    time = relativeTime(context, notification.createdAt),
                    onClick = { viewModel.markRead(notification.id) },
                )
            }
        }
    }
    if (clearConfirm) {
        ConfirmDialog(
            title = T.clearAll.text(),
            message = T.clearNotificationsConfirm.text(),
            confirmLabel = T.clear.text(),
            onConfirm = {
                clearConfirm = false
                viewModel.clearAll()
            },
            onDismiss = { clearConfirm = false },
            destructive = true,
        )
    }
}

@Composable
private fun NotificationRow(
    notification: AppNotification,
    time: String,
    onClick: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    val accent = when (notification.type) {
        NotificationType.LEVEL_COMPLETED -> palette.secondary
        NotificationType.QUEST_COMPLETED -> palette.success
        NotificationType.ACHIEVEMENT_UNLOCKED -> palette.warning
        NotificationType.TITLE_OBTAINED -> palette.tertiary
        NotificationType.EXAM_PASSED -> palette.primary
        NotificationType.MASTER_UNLOCKED -> palette.warning
        NotificationType.LAB_COMPLETED -> palette.success
        NotificationType.LOGIC_COMPLETED -> palette.tertiary
        NotificationType.SYSTEM -> palette.textMuted
    }
    val icon = when (notification.type) {
        NotificationType.LEVEL_COMPLETED -> Icons.Rounded.TaskAlt
        NotificationType.QUEST_COMPLETED -> Icons.Rounded.Stars
        NotificationType.ACHIEVEMENT_UNLOCKED -> Icons.Rounded.EmojiEvents
        NotificationType.TITLE_OBTAINED -> Icons.Rounded.WorkspacePremium
        NotificationType.EXAM_PASSED -> Icons.Rounded.TaskAlt
        NotificationType.MASTER_UNLOCKED -> Icons.Rounded.EmojiEvents
        NotificationType.LAB_COMPLETED -> Icons.Rounded.Science
        NotificationType.LOGIC_COMPLETED -> Icons.Rounded.Psychology
        NotificationType.SYSTEM -> Icons.Rounded.Info
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (notification.isRead) palette.surfaceGlass else palette.primary.copy(alpha = 0.09f))
            .border(
                1.dp,
                if (notification.isRead) palette.border else palette.primary.copy(alpha = 0.28f),
                RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(13.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(accent.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = T.notificationTypeName(notification.type).text(),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!notification.isRead) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.secondary),
                    )
                }
            }
            if (!notification.meta.isNullOrBlank()) {
                Text(
                    text = notification.meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = palette.textMuted,
            )
        }
    }
}

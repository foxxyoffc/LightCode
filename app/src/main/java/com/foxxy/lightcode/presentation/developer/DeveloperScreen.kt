package com.foxxy.lightcode.presentation.developer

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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.BuildConfig
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.User
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.CodeBlock
import com.foxxy.lightcode.presentation.common.ConfirmDialog
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.MessageBanner
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.SectionHeader
import com.foxxy.lightcode.presentation.common.StatCard
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.formatNumber
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun DeveloperScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel {
        DeveloperViewModel(container.authRepository, container.developerRepository)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    var resetUser by remember { mutableStateOf<User?>(null) }
    val user = state.user
    val verification = state.verification
    val verified = verification?.verified == true
    val stats = state.stats

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = T.developerPanelTitle.text(), onBack = onBack)
        when {
            user == null -> LoadingPane()
            !user.isDeveloper -> EmptyState(
                icon = Icons.Rounded.Lock,
                title = T.noDeveloperAccess.text(),
                message = T.developerAccess.text(),
                action = T.back.text(),
                onAction = onBack,
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.warning.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.DeveloperMode, contentDescription = null, tint = palette.warning)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(T.developerAccess.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Text(
                                    text = user.username + " · " + user.publicId,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFamily),
                                    color = palette.textMuted,
                                )
                            }
                            Pill(
                                text = if (BuildConfig.DEBUG) T.debugBuild.text() else T.productionBuild.text(),
                                color = if (BuildConfig.DEBUG) palette.warning else palette.success,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (verified) palette.success.copy(alpha = 0.10f) else palette.danger.copy(alpha = 0.10f),
                                )
                                .border(
                                    1.dp,
                                    if (verified) palette.success.copy(alpha = 0.3f) else palette.danger.copy(alpha = 0.3f),
                                    RoundedCornerShape(16.dp),
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = if (verified) Icons.Rounded.Verified else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (verified) palette.success else palette.danger,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = when (verification?.source) {
                                        "LOCAL_DEBUG_DEMO" -> T.verifiedLocal.text()
                                        "BACKEND" -> T.verifiedBackend.text()
                                        else -> T.unverified.text()
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (verified) palette.success else palette.danger,
                                )
                                Text(
                                    text = verification?.message ?: T.loading.text(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                                Text(
                                    text = "source=${verification?.source ?: "-"}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                                    color = palette.textMuted,
                                )
                            }
                        }
                        if (!verified) {
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.danger, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = T.destructiveLocked.text(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.danger,
                                )
                            }
                        }
                    }
                }
                item {
                    GlassCard(padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(T.backendStatus.text(), style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                                Text(
                                    text = state.backendStatus.ifBlank { T.notConfigured.text() },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                            }
                            Pill(
                                text = if (state.backendConfigured) T.backendRequired.text() else T.notConfigured.text(),
                                color = if (state.backendConfigured) palette.success else palette.warning,
                            )
                        }
                    }
                }
                state.message?.let { message ->
                    item {
                        MessageBanner(
                            message = T.error(message)?.text(),
                            isError = false,
                            onDismiss = viewModel::clearMessage,
                        )
                    }
                }
                item { SectionHeader(title = T.databaseStats.text()) }
                if (stats == null) {
                    item { LoadingPane(modifier = Modifier.height(120.dp)) }
                } else {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(Icons.Rounded.AdminPanelSettings, "${stats.users}", T.users.text(), Modifier.weight(1f), palette.primary)
                            StatCard(Icons.Rounded.Code, "${stats.progressRows}", T.progressLabel.text(), Modifier.weight(1f), palette.secondary)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(Icons.Rounded.Verified, "${stats.exams}", T.examsLabel.text(), Modifier.weight(1f), palette.success)
                            StatCard(Icons.Rounded.AdminPanelSettings, "${stats.quests}", T.quests.text(), Modifier.weight(1f), palette.warning)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(Icons.Rounded.AdminPanelSettings, "${stats.achievements}", T.achievements.text(), Modifier.weight(1f), palette.tertiary)
                            StatCard(Icons.Rounded.AdminPanelSettings, "${stats.titles}", T.titles.text(), Modifier.weight(1f), palette.primary)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(Icons.Rounded.AdminPanelSettings, "${stats.labs}", T.labsLabel.text(), Modifier.weight(1f), palette.secondary)
                            StatCard(Icons.Rounded.AdminPanelSettings, "${stats.logicAttempts}", T.logicChallenge.text(), Modifier.weight(1f), palette.tertiary)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatCard(Icons.Rounded.AdminPanelSettings, "${stats.notifications}", T.notifications.text(), Modifier.weight(1f), palette.warning)
                            StatCard(Icons.Rounded.AdminPanelSettings, "${stats.activities}", T.activitiesLabel.text(), Modifier.weight(1f), palette.success)
                        }
                    }
                }
                item { SectionHeader(title = T.diagnostics.text()) }
                item {
                    CodeBlock(
                        code = state.diagnostics.ifBlank { T.loading.text() },
                        title = T.diagnostics.text().uppercase(),
                    )
                }
                item { SectionHeader(title = T.localUsers.text()) }
                if (state.users.isEmpty()) {
                    item {
                        Text(T.noUsers.text(), style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                    }
                } else {
                    items(state.users, key = { it.id }) { localUser ->
                        DeveloperUserCard(
                            user = localUser,
                            verified = verified,
                            onReset = { resetUser = localUser },
                            onClearNotifications = { viewModel.clearNotifications(localUser.id) },
                        )
                    }
                }
                item {
                    Text(
                        text = T.destructiveLocked.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    )
                }
            }
        }
    }
    resetUser?.let { target ->
        ConfirmDialog(
            title = T.resetProgress.text(),
            message = T.resetProgressConfirm.text(),
            confirmLabel = T.reset.text(),
            onConfirm = {
                viewModel.resetProgress(target.id)
                resetUser = null
            },
            onDismiss = { resetUser = null },
            destructive = true,
        )
    }
}

@Composable
private fun DeveloperUserCard(
    user: User,
    verified: Boolean,
    onReset: () -> Unit,
    onClearNotifications: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    GlassCard(padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (user.isDeveloper) palette.warning.copy(alpha = 0.16f) else palette.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = user.initials,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (user.isDeveloper) palette.warning else palette.primary,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.username,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(5.dp))
                    if (user.isDeveloper) {
                        Pill(text = T.developer.text(), color = palette.warning)
                    }
                    if (user.localDemo) {
                        Spacer(Modifier.width(4.dp))
                        Pill(text = T.localDemoAccount.text(), color = palette.tertiary)
                    }
                }
                Text(
                    text = "${user.publicId} · ${formatNumber(user.totalXp)} XP · ${user.email}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionChip(
                icon = Icons.Rounded.RestartAlt,
                label = T.resetProgress.text(),
                enabled = verified,
                color = palette.danger,
                onClick = onReset,
            )
            ActionChip(
                icon = Icons.Rounded.DeleteSweep,
                label = T.clearNotifications.text(),
                enabled = verified,
                color = palette.warning,
                onClick = onClearNotifications,
            )
        }
    }
}

@Composable
private fun ActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    color: Color,
    onClick: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier
            .clip(PillShape)
            .background(if (enabled) color.copy(alpha = 0.10f) else palette.surfaceElevated)
            .border(1.dp, if (enabled) color.copy(alpha = 0.3f) else palette.border, PillShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) color else palette.textMuted, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (enabled) color else palette.textMuted,
            maxLines = 1,
        )
    }
}

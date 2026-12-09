package com.foxxy.lightcode.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.logic.LevelProgression
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.Avatar
import com.foxxy.lightcode.presentation.common.ConfirmDialog
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.GlassIconButton
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.MenuRow
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.SecondaryButton
import com.foxxy.lightcode.presentation.common.SectionHeader
import com.foxxy.lightcode.presentation.common.StatCard
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.formatDate
import com.foxxy.lightcode.presentation.common.formatNumber
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun ProfileScreen(
    container: AppContainer,
    onSettings: () -> Unit,
    onEditAccount: () -> Unit,
    onAchievements: () -> Unit,
    onTitles: () -> Unit,
    onLeaderboard: () -> Unit,
    onNotifications: () -> Unit,
    onDeveloper: () -> Unit,
    onPlayground: () -> Unit,
    onAbout: () -> Unit,
    onLogout: () -> Unit,
) {
    val viewModel = appViewModel {
        ProfileViewModel(
            authRepository = container.authRepository,
            rewardsRepository = container.rewardsRepository,
            progressDao = container.database.progressDao(),
            labDao = container.database.labDao(),
            logicDao = container.database.logicDao(),
        )
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    var logoutConfirm by remember { mutableStateOf(false) }
    val user = state.user

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = T.profile.text(),
            actions = {
                GlassIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = T.settings.text(),
                    onClick = onSettings,
                )
            },
        )
        if (state.loading || user == null) {
            LoadingPane()
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard(padding = PaddingValues(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(user.initials, size = 68.dp, seed = user.publicId)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = user.username,
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(7.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Pill(
                                    text = user.publicId,
                                    color = palette.secondary,
                                )
                                if (user.isDeveloper) {
                                    Pill(text = T.developer.text(), color = palette.warning)
                                }
                                if (user.localDemo) {
                                    Pill(text = T.localDemoAccount.text(), color = palette.tertiary)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.primary.copy(alpha = 0.13f), palette.secondary.copy(alpha = 0.06f)),
                                ),
                            )
                            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = palette.warning, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(T.activeTitle.text(), style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                            Text(
                                text = state.activeTitle?.title?.name?.text() ?: T.noTitle.text(),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                            )
                        }
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.success, modifier = Modifier.size(19.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${T.memberSince.text()} ${formatDate(user.createdAt)} · ${T.offlineMode.text()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        icon = Icons.Rounded.Insights,
                        value = LevelProgression.levelLabel(LevelProgression.levelForXp(user.totalXp)),
                        label = T.level.text(),
                        modifier = Modifier.weight(1f),
                        accent = palette.primary,
                    )
                    StatCard(
                        icon = Icons.Rounded.Star,
                        value = formatNumber(user.totalXp),
                        label = T.totalXp.text(),
                        modifier = Modifier.weight(1f),
                        accent = palette.warning,
                    )
                    StatCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "${user.streakCount}",
                        label = "${T.streak.text()} ${T.days.text()}",
                        modifier = Modifier.weight(1f),
                        accent = palette.danger,
                    )
                }
            }
            item {
                SectionHeader(title = T.learningStats.text())
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        icon = Icons.Rounded.TaskAlt,
                        value = "${state.completedLevels}",
                        label = T.completedLessons.text(),
                        modifier = Modifier.weight(1f),
                        accent = palette.success,
                    )
                    StatCard(
                        icon = Icons.Rounded.EmojiEvents,
                        value = "${state.achievementCount}",
                        label = T.achievements.text(),
                        modifier = Modifier.weight(1f),
                        accent = palette.warning,
                    )
                    StatCard(
                        icon = Icons.Rounded.WorkspacePremium,
                        value = "${state.titleCount}",
                        label = T.titles.text(),
                        modifier = Modifier.weight(1f),
                        accent = palette.tertiary,
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        icon = Icons.Rounded.Science,
                        value = "${state.labCount}",
                        label = T.labsCompleted.text(),
                        modifier = Modifier.weight(1f),
                        accent = palette.secondary,
                    )
                    StatCard(
                        icon = Icons.Rounded.Psychology,
                        value = "${state.logicBest}",
                        label = T.logicBest.text(),
                        modifier = Modifier.weight(1f),
                        accent = palette.primary,
                    )
                    StatCard(
                        icon = Icons.Rounded.Verified,
                        value = "${state.perfectScores}",
                        label = T.perfectScores.text(),
                        modifier = Modifier.weight(1f),
                        accent = palette.success,
                    )
                }
            }
            item { SectionHeader(title = T.profileAndAccount.text()) }
            item {
                MenuRow(
                    icon = Icons.Rounded.Edit,
                    title = T.editAccount.text(),
                    subtitle = T.accountSecurity.text(),
                    onClick = onEditAccount,
                )
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.EmojiEvents,
                    title = T.achievements.text(),
                    subtitle = "${state.achievementCount} ${T.earned.text()}",
                    onClick = onAchievements,
                    accent = palette.warning,
                )
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = T.titles.text(),
                    subtitle = state.activeTitle?.title?.name?.text() ?: T.noTitle.text(),
                    onClick = onTitles,
                    accent = palette.tertiary,
                )
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.Leaderboard,
                    title = T.leaderboard.text(),
                    subtitle = T.leaderboardLocalBanner.text(),
                    onClick = onLeaderboard,
                    accent = palette.primary,
                )
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.Notifications,
                    title = T.notifications.text(),
                    subtitle = T.inAppNotificationsDesc.text(),
                    onClick = onNotifications,
                )
            }
            item { SectionHeader(title = T.settings.text()) }
            item {
                MenuRow(
                    icon = Icons.Rounded.Settings,
                    title = T.settings.text(),
                    subtitle = T.appearance.text() + " · " + T.language.text(),
                    onClick = onSettings,
                )
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.Terminal,
                    title = T.playground.text(),
                    subtitle = T.playgroundSubtitle.text(),
                    onClick = onPlayground,
                    accent = palette.secondary,
                )
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.Info,
                    title = T.aboutLightCode.text(),
                    subtitle = T.version.text() + " 1.0.0",
                    onClick = onAbout,
                    accent = palette.tertiary,
                )
            }
            if (user.isDeveloper) {
                item {
                    MenuRow(
                        icon = Icons.Rounded.Lock,
                        title = T.developerPanel.text(),
                        subtitle = if (user.localDemo) T.verifiedLocal.text() else T.roleVerification.text(),
                        onClick = onDeveloper,
                        accent = palette.warning,
                    )
                }
            }
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surfaceGlass)
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = T.localAccountNote.text(),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                    }
                }
            }
            item {
                SecondaryButton(
                    text = T.logoutAccount.text(),
                    onClick = { logoutConfirm = true },
                    icon = Icons.Rounded.Logout,
                )
            }
        }
    }
    if (logoutConfirm) {
        ConfirmDialog(
            title = T.logoutConfirmTitle.text(),
            message = T.logoutConfirmBody.text(),
            confirmLabel = T.logout.text(),
            onConfirm = {
                logoutConfirm = false
                onLogout()
            },
            onDismiss = { logoutConfirm = false },
            destructive = true,
        )
    }
}

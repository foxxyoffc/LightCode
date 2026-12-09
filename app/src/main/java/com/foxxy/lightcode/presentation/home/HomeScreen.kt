package com.foxxy.lightcode.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.CardShape
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.ContinueLearning
import com.foxxy.lightcode.domain.model.DashboardData
import com.foxxy.lightcode.domain.model.QuestProgress
import com.foxxy.lightcode.presentation.common.Avatar
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.SectionHeader
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.TrackGlyph
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.formatNumber
import com.foxxy.lightcode.presentation.common.startColor
import com.foxxy.lightcode.presentation.common.txt
import java.util.Calendar

@Composable
fun HomeScreen(
    container: AppContainer,
    onNotifications: () -> Unit,
    onQuests: () -> Unit,
    onTrack: (String) -> Unit,
    onLevel: (String, String, Int) -> Unit,
    onLabs: () -> Unit,
    onLogic: () -> Unit,
    onPlayground: () -> Unit,
    onLeaderboard: () -> Unit,
    onAchievements: () -> Unit,
) {
    val viewModel = appViewModel { HomeViewModel(container.authRepository, container.settingsStore, container.dashboardRepository, container.refreshBus) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    LaunchedEffect(Unit) { viewModel.refresh() }
    val dashboard = state.dashboard
    if (state.loading || dashboard == null) {
        com.foxxy.lightcode.presentation.common.LoadingPane()
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(dashboard.user.initials, size = 48.dp, seed = dashboard.user.publicId)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = greeting(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                    Text(
                        text = dashboard.user.username,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box {
                    com.foxxy.lightcode.presentation.common.GlassIconButton(
                        icon = Icons.Rounded.Notifications,
                        contentDescription = T.notifications.text(),
                        onClick = onNotifications,
                    )
                    if (dashboard.notificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(palette.danger)
                                .border(2.dp, palette.background, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (dashboard.notificationCount > 9) "9+" else dashboard.notificationCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
        item { HeroCard(dashboard, onQuests) }
        if (!dashboard.backendConfigured) {
            item { OfflineBanner() }
        }
        item {
            SectionHeader(
                title = T.continueLearning.text(),
                action = if (dashboard.continueLearning != null) T.seeAll.text() else null,
                onAction = if (dashboard.continueLearning != null) {
                    { dashboard.continueLearning?.let { onTrack(it.track.id) } }
                } else null,
            )
        }
        item {
            dashboard.continueLearning?.let { continueLearning ->
                ContinueCard(
                    continueLearning = continueLearning,
                    onClick = {
                        onLevel(
                            continueLearning.track.id,
                            continueLearning.language.id,
                            continueLearning.level.number,
                        )
                    },
                )
            } ?: GlassCard {
                Text(
                    text = T.startLearning.text(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                )
                Text(
                    text = T.allTracks.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(
                    title = T.dailyQuests.text(),
                    action = T.seeAll.text(),
                    onAction = onQuests,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        items(dashboard.dailyQuests.take(3)) { quest ->
            QuestPreview(quest, onClick = onQuests)
        }
        item { SectionHeader(title = T.quickActions.text()) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction(
                        icon = Icons.Rounded.Security,
                        title = T.securityLab.text(),
                        subtitle = T.cyberLabSubtitle.text(),
                        accent = palette.tertiary,
                        modifier = Modifier.weight(1f),
                        onClick = onLabs,
                    )
                    QuickAction(
                        icon = Icons.Rounded.Psychology,
                        title = T.logicChallenge.text(),
                        subtitle = T.logicSubtitle.text(),
                        accent = palette.secondary,
                        modifier = Modifier.weight(1f),
                        onClick = onLogic,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction(
                        icon = Icons.Rounded.Terminal,
                        title = T.playground.text(),
                        subtitle = T.playgroundSubtitle.text(),
                        accent = palette.primary,
                        modifier = Modifier.weight(1f),
                        onClick = onPlayground,
                    )
                    QuickAction(
                        icon = Icons.Rounded.EmojiEvents,
                        title = T.leaderboard.text(),
                        subtitle = T.leaderboardLocalBanner.text(),
                        accent = palette.warning,
                        modifier = Modifier.weight(1f),
                        onClick = onLeaderboard,
                    )
                }
            }
        }
        if (dashboard.recommendedTracks.isNotEmpty()) {
            item {
                SectionHeader(
                    title = T.recommended.text(),
                    action = T.seeAll.text(),
                    onAction = { onTrack(dashboard.recommendedTracks.first().id) },
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(dashboard.recommendedTracks, key = { it.id }) { track ->
                        RecommendedCard(track, onClick = { onTrack(track.id) })
                    }
                }
            }
        }
        dashboard.latestAchievement?.let { achievement ->
            item { SectionHeader(title = T.achievements.text(), action = T.seeAll.text(), onAction = onAchievements) }
            item {
                GlassCard(onClick = onAchievements) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.warning.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.warning)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = achievement.name.text(),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                            )
                            Text(
                                text = achievement.description.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                    }
                }
            }
        }
        if (dashboard.leaderboardPreview.isNotEmpty()) {
            item {
                SectionHeader(
                    title = T.leaderboard.text(),
                    action = T.seeAll.text(),
                    onAction = onLeaderboard,
                )
            }
            item {
                GlassCard(padding = PaddingValues(vertical = 6.dp)) {
                    dashboard.leaderboardPreview.take(3).forEachIndexed { index, entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onLeaderboard)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "#${entry.rank}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                                color = if (entry.isCurrentUser) palette.secondary else palette.textMuted,
                                modifier = Modifier.width(34.dp),
                            )
                            Avatar(entry.username.take(2), size = 30.dp, seed = entry.avatarSeed)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = entry.username,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${formatNumber(entry.xp)} XP",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                                color = palette.textMuted,
                            )
                        }
                    }
                }
            }
        }
        item {
            Text(
                text = T.honestLocal.text(),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 11 -> T.goodMorning.text()
        hour < 18 -> T.goodAfternoon.text()
        else -> T.goodEvening.text()
    }
}

@Composable
private fun HeroCard(dashboard: DashboardData, onQuests: () -> Unit) {
    val palette = LightCodeTheme.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        palette.primary.copy(alpha = 0.30f),
                        palette.tertiary.copy(alpha = 0.14f),
                        palette.surfaceGlassStrong,
                    ),
                ),
            )
            .border(1.dp, palette.primary.copy(alpha = 0.30f), CardShape)
            .padding(20.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = T.level.text().uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily, letterSpacing = 1.4.sp),
                        color = palette.secondary,
                    )
                    Text(
                        text = dashboard.level.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = palette.textPrimary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = palette.warning,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${dashboard.streak} ${T.days.text()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary,
                        )
                    }
                    Text(
                        text = dashboard.activeTitle?.name?.text() ?: T.noTitle.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${formatNumber(dashboard.xpInLevel)} / ${formatNumber(dashboard.xpForNextLevel)} XP",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = palette.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${formatNumber(dashboard.user.totalXp)} ${T.totalXp.text()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                )
            }
            Spacer(Modifier.height(8.dp))
            ProgressBar(progress = dashboard.levelProgress)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroStat(
                    icon = Icons.Rounded.TrendingUp,
                    value = "${(dashboard.overallProgress * 100).toInt()}%",
                    label = T.overallProgress.text(),
                    modifier = Modifier.weight(1f),
                )
                HeroStat(
                    icon = Icons.Rounded.EmojiEvents,
                    value = dashboard.dailyQuests.count { it.completed && !it.claimed }.toString(),
                    label = T.claimable.text(),
                    modifier = Modifier.weight(1f),
                    onClick = onQuests,
                )
            }
        }
    }
}

@Composable
private fun HeroStat(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.backgroundDeep.copy(alpha = 0.28f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFamily), color = palette.textPrimary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun OfflineBanner() {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.warning.copy(alpha = 0.09f))
            .border(1.dp, palette.warning.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(palette.warning),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(T.offlineMode.text(), style = MaterialTheme.typography.labelMedium, color = palette.warning)
            Text(T.offlineBanner.text(), style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
        }
    }
}

@Composable
private fun ContinueCard(continueLearning: ContinueLearning, onClick: () -> Unit) {
    val palette = LightCodeTheme.palette
    val track = continueLearning.track
    val accent = track.startColor()
    GlassCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TrackGlyph(track, size = 50.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = track.name.text(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                )
                Text(
                    text = "${T.level.text()} ${continueLearning.level.number} · ${continueLearning.level.title.text()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(14.dp))
        ProgressBar(progress = continueLearning.progress, color = accent)
        Spacer(Modifier.height(8.dp))
        Row {
            Text(
                text = "${(continueLearning.progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = accent,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${continueLearning.level.estimatedMinutes} min · +${continueLearning.level.xpReward} XP",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = palette.textMuted,
            )
        }
    }
}

@Composable
private fun QuestPreview(quest: QuestProgress, onClick: () -> Unit) {
    val palette = LightCodeTheme.palette
    GlassCard(onClick = onClick, padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = quest.quest.title.text(),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )
                Text(
                    text = quest.quest.description.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Pill(text = "+${quest.quest.rewardXp} XP", color = palette.warning)
        }
        Spacer(Modifier.height(10.dp))
        ProgressBar(progress = quest.progressFraction, height = 6.dp)
        Spacer(Modifier.height(5.dp))
        Row {
            Text(
                text = "${quest.current.coerceAtMost(quest.quest.target)} / ${quest.quest.target}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = palette.textMuted,
            )
            Spacer(Modifier.weight(1f))
            if (quest.claimed) {
                Text(T.claimed.text(), style = MaterialTheme.typography.labelSmall, color = palette.success)
            } else if (quest.completed) {
                Text(T.claim.text(), style = MaterialTheme.typography.labelSmall, color = palette.secondary)
            }
        }
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    GlassCard(modifier = modifier, onClick = onClick, padding = PaddingValues(14.dp)) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RecommendedCard(track: com.foxxy.lightcode.domain.model.LearningTrack, onClick: () -> Unit) {
    val palette = LightCodeTheme.palette
    val accent = track.startColor()
    GlassCard(
        modifier = Modifier.width(250.dp),
        onClick = onClick,
        padding = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TrackGlyph(track, size = 42.dp, iconSize = 20.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = track.name.text(),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${track.totalLevels} ${T.levels.text()} · ${track.estimatedHours} ${T.hours.text()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = track.tagline.text(),
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(12.dp))
        Pill(text = T.difficultyName(track.difficulty).text(), color = accent)
    }
}

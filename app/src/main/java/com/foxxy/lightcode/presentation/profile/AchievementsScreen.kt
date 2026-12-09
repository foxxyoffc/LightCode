package com.foxxy.lightcode.presentation.profile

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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.Achievement
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.formatDate
import com.foxxy.lightcode.presentation.common.rarityColor
import com.foxxy.lightcode.presentation.common.rarityLabel
import com.foxxy.lightcode.presentation.common.txt
import com.foxxy.lightcode.presentation.common.vector

private enum class AchievementFilter { ALL, EARNED, LOCKED }

@Composable
fun AchievementsScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel {
        AchievementsViewModel(container.authRepository, container.rewardsRepository)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    var filter by remember { mutableStateOf(AchievementFilter.ALL) }
    val visible = remember(state.rows, filter) {
        when (filter) {
            AchievementFilter.ALL -> state.rows
            AchievementFilter.EARNED -> state.rows.filter { it.earned }
            AchievementFilter.LOCKED -> state.rows.filter { !it.earned }
        }
    }
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = T.achievements.text(),
            subtitle = "${state.earnedCount}/${state.rows.size} ${T.earned.text()}",
            onBack = onBack,
        )
        if (state.loading) {
            LoadingPane()
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                GlassCard(padding = PaddingValues(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(palette.warning.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = palette.warning)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(T.achievementsEarned.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                text = "${state.earnedCount} ${T.logicOf.text()} ${state.rows.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                        Text(
                            text = if (state.rows.isEmpty()) "0%" else "${state.earnedCount * 100 / state.rows.size}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.warning,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    ProgressBar(
                        progress = if (state.rows.isEmpty()) 0f else state.earnedCount.toFloat() / state.rows.size,
                        color = palette.warning,
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AchievementChip(T.all.text(), filter == AchievementFilter.ALL) { filter = AchievementFilter.ALL }
                    AchievementChip(T.earned.text(), filter == AchievementFilter.EARNED) { filter = AchievementFilter.EARNED }
                    AchievementChip(T.locked.text(), filter == AchievementFilter.LOCKED) { filter = AchievementFilter.LOCKED }
                }
            }
            if (visible.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.EmojiEvents,
                        title = T.empty.text(),
                        message = T.noAchievements.text(),
                    )
                }
            } else {
                items(visible, key = { it.achievement.id }) { row ->
                    AchievementCard(row.achievement, earnedAt = row.earnedAt)
                }
            }
        }
    }
}

@Composable
private fun AchievementChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LightCodeTheme.palette
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) palette.backgroundDeep else palette.textSecondary,
        modifier = Modifier
            .clip(PillShape)
            .background(if (selected) palette.secondary else palette.surfaceGlass)
            .border(1.dp, if (selected) palette.secondary else palette.border, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun AchievementCard(achievement: Achievement, earnedAt: Long?) {
    val palette = LightCodeTheme.palette
    val accent = rarityColor(achievement.rarity)
    GlassCard(
        modifier = Modifier.alpha(if (earnedAt != null) 1f else 0.72f),
        padding = PaddingValues(15.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(accent.copy(alpha = 0.13f))
                    .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    achievement.icon.vector(),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = achievement.name.text(),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Pill(text = rarityLabel(achievement.rarity), color = accent)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = achievement.description.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (earnedAt != null) {
                        Box(
                            Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(palette.success.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = palette.success, modifier = Modifier.size(10.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${T.earned.text()} ${formatDate(earnedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.success,
                        )
                    } else {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${T.requirement.text()}: ${achievement.requirement.text()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                    }
                }
            }
        }
    }
}

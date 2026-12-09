package com.foxxy.lightcode.presentation.leaderboard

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
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.LeaderboardEntry
import com.foxxy.lightcode.domain.model.LeaderboardScope
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.Avatar
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.formatNumber
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun LeaderboardScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel {
        LeaderboardViewModel(
            authRepository = container.authRepository,
            settingsStore = container.settingsStore,
            leaderboardRepository = container.leaderboardRepository,
        )
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = T.leaderboard.text(), onBack = onBack)
        if (state.loading) {
            LoadingPane()
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard(padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.warning, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = T.leaderboardLocalBanner.text(),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                            )
                            Text(
                                text = T.remoteUnavailable.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScopeChip(T.global.text(), state.scope == LeaderboardScope.GLOBAL) {
                        viewModel.setScope(LeaderboardScope.GLOBAL)
                    }
                    ScopeChip(T.weekly.text(), state.scope == LeaderboardScope.WEEKLY) {
                        viewModel.setScope(LeaderboardScope.WEEKLY)
                    }
                    ScopeChip(T.monthly.text(), state.scope == LeaderboardScope.MONTHLY) {
                        viewModel.setScope(LeaderboardScope.MONTHLY)
                    }
                }
            }
            if (state.entries.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.Leaderboard,
                        title = T.noLeaderboard.text(),
                        message = T.honestLocal.text(),
                    )
                }
            } else {
                if (state.entries.size >= 3) {
                    item {
                        Podium(state.entries.take(3))
                    }
                }
                val rest = if (state.entries.size >= 3) state.entries.drop(3) else state.entries
                items(rest, key = { it.userId }) { entry ->
                    LeaderboardRow(entry)
                }
            }
            item {
                Text(
                    text = T.noFakeSync.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ScopeChip(label: String, selected: Boolean, onClick: () -> Unit) {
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun Podium(entries: List<LeaderboardEntry>) {
    val palette = LightCodeTheme.palette
    val ordered = listOf(entries[1], entries[0], entries[2])
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        ordered.forEachIndexed { index, entry ->
            val place = when (index) {
                0 -> 2
                1 -> 1
                else -> 3
            }
            val accent = when (place) {
                1 -> palette.warning
                2 -> palette.textSecondary
                else -> Color(0xFFD89262)
            }
            val height = when (place) {
                1 -> 170.dp
                2 -> 146.dp
                else -> 134.dp
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(height)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accent.copy(alpha = if (entry.isCurrentUser) 0.22f else 0.12f),
                                palette.surfaceGlass,
                            ),
                        ),
                    )
                    .border(
                        1.dp,
                        if (entry.isCurrentUser) palette.secondary.copy(alpha = 0.5f) else accent.copy(alpha = 0.25f),
                        RoundedCornerShape(20.dp),
                    )
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "#$place",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily, fontWeight = FontWeight.Bold),
                    color = accent,
                )
                Spacer(Modifier.height(5.dp))
                Avatar(entry.username.take(2), size = if (place == 1) 48.dp else 40.dp, seed = entry.avatarSeed)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = entry.username,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${formatNumber(entry.xp)} XP",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = accent,
                )
                if (place == 1) {
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(entry: LeaderboardEntry) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (entry.isCurrentUser) palette.primary.copy(alpha = 0.12f) else palette.surfaceGlass)
            .border(
                1.dp,
                if (entry.isCurrentUser) palette.primary.copy(alpha = 0.4f) else palette.border,
                RoundedCornerShape(18.dp),
            )
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (entry.isCurrentUser) palette.primary.copy(alpha = 0.2f) else palette.surfaceElevated),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "${entry.rank}",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                color = if (entry.isCurrentUser) palette.secondary else palette.textMuted,
            )
        }
        Spacer(Modifier.width(10.dp))
        Avatar(entry.username.take(2), size = 38.dp, seed = entry.avatarSeed)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.username,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.isCurrentUser) {
                    Spacer(Modifier.width(5.dp))
                    Pill(text = T.you.text(), color = palette.secondary)
                }
                if (entry.isDeveloper) {
                    Spacer(Modifier.width(5.dp))
                    Pill(text = T.developer.text(), color = palette.warning)
                }
            }
            Text(
                text = entry.activeTitle ?: T.localOnly.text(),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatNumber(entry.xp),
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFamily),
                color = palette.textPrimary,
            )
            Text(
                text = "XP",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
            )
        }
    }
}

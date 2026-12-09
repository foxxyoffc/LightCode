package com.foxxy.lightcode.presentation.quest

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.QuestAction
import com.foxxy.lightcode.domain.model.QuestCategory
import com.foxxy.lightcode.domain.model.QuestProgress
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.MessageBanner
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.formatNumber
import com.foxxy.lightcode.presentation.common.rememberClickSound
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun QuestScreen(
    container: AppContainer,
    onAction: (QuestAction) -> Unit,
) {
    val viewModel = appViewModel {
        QuestViewModel(container.authRepository, container.rewardsRepository)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val categories = listOf(
        QuestCategory.DAILY,
        QuestCategory.WEEKLY,
        QuestCategory.LEARNING,
        QuestCategory.CHALLENGE,
        QuestCategory.MASTER,
    )
    if (state.loading) {
        LoadingPane()
        return
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(T.quests.text(), style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Text(
                    text = if (state.claimableCount > 0) {
                        "${state.claimableCount} ${T.claimable.text()} · ${state.totalClaimed} ${T.claimed.text()}"
                    } else {
                        T.questProgress.text() + " · " + T.honestLocal.text()
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(palette.warning.copy(alpha = 0.13f))
                    .border(1.dp, palette.warning.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Stars, contentDescription = null, tint = palette.warning)
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(categories) { category ->
                QuestCategoryChip(
                    label = T.questCategoryName(category).text(),
                    selected = state.category == category,
                    onClick = { viewModel.setCategory(category) },
                )
            }
        }
        MessageBanner(
            message = state.message?.let { T.error(it)?.text() },
            isError = state.messageIsError,
            onDismiss = viewModel::clearMessage,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
        )
        if (state.visible.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Explore,
                title = T.questEmpty.text(),
                message = T.honestLocal.text(),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.visible, key = { it.quest.id }) { quest ->
                    QuestCard(
                        quest = quest,
                        claiming = state.claimingId == quest.quest.id,
                        onClaim = { viewModel.claim(quest.quest.id) },
                        onOpen = { onAction(quest.quest.action) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestCategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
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
private fun QuestCard(
    quest: QuestProgress,
    claiming: Boolean,
    onClaim: () -> Unit,
    onOpen: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    val sound = rememberClickSound()
    val accent = when (quest.quest.category) {
        QuestCategory.DAILY -> palette.secondary
        QuestCategory.WEEKLY -> palette.primary
        QuestCategory.LEARNING -> palette.success
        QuestCategory.CHALLENGE -> palette.tertiary
        QuestCategory.MASTER -> palette.warning
        QuestCategory.ACHIEVEMENT -> palette.warning
    }
    GlassCard(
        onClick = onOpen,
        padding = PaddingValues(16.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (quest.claimed) Icons.Rounded.Check else Icons.Rounded.Stars,
                    contentDescription = null,
                    tint = if (quest.claimed) palette.success else accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = quest.quest.title.text(),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Pill(text = "+${quest.quest.rewardXp} XP", color = palette.warning)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = quest.quest.description.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        ProgressBar(
            progress = quest.progressFraction,
            height = 7.dp,
            color = if (quest.claimed) palette.success else accent,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${quest.current.coerceAtMost(quest.quest.target)}/${quest.quest.target}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = palette.textMuted,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = T.questProgress.text(),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted,
            )
            Spacer(Modifier.weight(1f))
            when {
                quest.claimed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.success, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(T.claimed.text(), style = MaterialTheme.typography.labelMedium, color = palette.success)
                    }
                }
                quest.completed -> {
                    Box(
                        Modifier
                            .clip(PillShape)
                            .background(palette.success.copy(alpha = 0.16f))
                            .border(1.dp, palette.success.copy(alpha = 0.4f), PillShape)
                            .clickable {
                                sound()
                                onClaim()
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (claiming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = palette.success,
                            )
                        } else {
                            Text(
                                text = T.claim.text(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.success,
                            )
                        }
                    }
                }
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(T.questNotComplete.text(), style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                    }
                }
            }
        }
    }
}

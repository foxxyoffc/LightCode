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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.data.content.CurriculumFactory
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.LearningTrack
import com.foxxy.lightcode.domain.model.TrackTitle
import com.foxxy.lightcode.domain.model.UserTitle
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.MessageBanner
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.startColor
import com.foxxy.lightcode.presentation.common.txt
import com.foxxy.lightcode.presentation.common.endColor

private data class TitleRow(
    val title: TrackTitle,
    val trackName: LText,
    val track: LearningTrack,
    val earned: UserTitle?,
)

@Composable
fun TitlesScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel {
        TitlesViewModel(container.authRepository, container.rewardsRepository)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val rows = remember(state.titles) {
        val earnedById = state.titles.associateBy { it.title.id }
        CurriculumFactory.allTracks().flatMap { track ->
            track.titles.map { title ->
                TitleRow(
                    title = title,
                    trackName = track.name,
                    track = track,
                    earned = earnedById[title.id],
                )
            }
        }.sortedWith(compareBy<TitleRow> { it.earned == null }.thenBy { it.title.tierOrder })
    }
    val earnedCount = rows.count { it.earned != null }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = T.titles.text(),
            subtitle = "$earnedCount/${rows.size} ${T.earned.text()}",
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
                GlassCard(padding = PaddingValues(17.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(palette.warning.copy(alpha = 0.25f), palette.tertiary.copy(alpha = 0.12f)),
                                    ),
                                )
                                .border(1.dp, palette.warning.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = palette.warning, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(T.activeTitle.text(), style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                            Text(
                                text = state.equipped?.title?.name?.text() ?: T.noTitle.text(),
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = state.equipped?.trackName?.text() ?: T.trackTitlesDesc.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ProgressBar(
                        progress = if (rows.isEmpty()) 0f else earnedCount.toFloat() / rows.size,
                        color = palette.warning,
                    )
                }
            }
            item {
                MessageBanner(
                    message = state.message?.let { T.error(it)?.text() },
                    isError = false,
                    onDismiss = viewModel::clearMessage,
                )
            }
            if (rows.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.Star,
                        title = T.noTitles.text(),
                        message = T.trackTitlesDesc.text(),
                    )
                }
            } else {
                items(rows, key = { it.title.id }) { row ->
                    TitleCard(
                        row = row,
                        busy = state.busy,
                        onToggle = { row.earned?.let(viewModel::toggle) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TitleCard(
    row: TitleRow,
    busy: Boolean,
    onToggle: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    val start = row.track.startColor()
    val end = row.track.endColor()
    val earned = row.earned
    GlassCard(
        padding = PaddingValues(14.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (earned != null) {
                            Brush.linearGradient(listOf(start.copy(alpha = 0.35f), end.copy(alpha = 0.15f)))
                        } else {
                            Brush.linearGradient(listOf(palette.surfaceElevated, palette.surfaceGlass))
                        },
                    )
                    .border(1.dp, if (earned != null) start.copy(alpha = 0.5f) else palette.border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (earned != null) Icons.Rounded.Star else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (earned != null) start else palette.textMuted,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = row.title.name.text(),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (earned != null) palette.textPrimary else palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (earned?.equipped == true) {
                        Pill(text = T.equipped.text(), color = palette.success)
                    }
                }
                Text(
                    text = row.trackName.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (earned != null) Icons.Rounded.Check else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (earned != null) palette.success else palette.textMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (earned != null) {
                            T.earned.text()
                        } else {
                            "${T.requirement.text()}: ${T.level.text()} ${row.title.levelRequired}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                        color = if (earned != null) palette.success else palette.textMuted,
                    )
                }
            }
            if (earned != null) {
                Box(
                    Modifier
                        .clip(PillShape)
                        .background(
                            if (earned.equipped) palette.surfaceElevated else palette.primary.copy(alpha = 0.15f),
                        )
                        .border(
                            1.dp,
                            if (earned.equipped) palette.border else palette.primary.copy(alpha = 0.45f),
                            PillShape,
                        )
                        .clickable(enabled = !busy, onClick = onToggle)
                        .padding(horizontal = 13.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = palette.primary)
                    } else {
                        Text(
                            text = if (earned.equipped) T.unequip.text() else T.equip.text(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (earned.equipped) palette.textMuted else palette.primary,
                        )
                    }
                }
            }
        }
    }
}

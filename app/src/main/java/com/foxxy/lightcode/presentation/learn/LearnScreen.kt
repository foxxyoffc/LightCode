package com.foxxy.lightcode.presentation.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.Difficulty
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LightTextField
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.TrackGlyph
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.startColor
import com.foxxy.lightcode.presentation.common.txt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.ui.draw.clip

@Composable
fun LearnScreen(
    container: AppContainer,
    onTrack: (String) -> Unit,
) {
    val viewModel = appViewModel { LearnViewModel(container.authRepository, container.database.progressDao(), container.refreshBus) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    if (state.loading) {
        LoadingPane()
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(T.learn.text(), style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Text(
                    text = T.allTracks.text() + " · " + T.curriculum.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
                Spacer(Modifier.height(14.dp))
                LightTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    label = T.search.text(),
                    placeholder = T.searchTrack.text(),
                    leadingIcon = Icons.Rounded.Search,
                    imeAction = androidx.compose.ui.text.input.ImeAction.Search,
                )
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    DifficultyChip(
                        label = T.all.text(),
                        selected = state.difficulty == null,
                        onClick = { viewModel.setDifficulty(null) },
                    )
                }
                items(Difficulty.entries) { difficulty ->
                    DifficultyChip(
                        label = T.difficultyName(difficulty).text(),
                        selected = state.difficulty == difficulty,
                        onClick = { viewModel.setDifficulty(difficulty) },
                    )
                }
            }
        }
        if (state.filtered.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Rounded.FilterList,
                    title = T.empty.text(),
                    message = T.searchTrack.text(),
                )
            }
        } else {
            items(state.filtered, key = { it.track.id }) { card ->
                TrackCard(card, onClick = { onTrack(card.track.id) })
            }
        }
    }
}

@Composable
private fun DifficultyChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LightCodeTheme.palette
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) palette.backgroundDeep else palette.textSecondary,
        modifier = Modifier
            .clip(PillShape)
            .background(if (selected) palette.secondary else palette.surfaceGlass)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun TrackCard(card: TrackCardState, onClick: () -> Unit) {
    val palette = LightCodeTheme.palette
    val track = card.track
    val accent = track.startColor()
    GlassCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TrackGlyph(track, size = 52.dp)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = track.name.text(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.tagline.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Pill(text = T.difficultyName(track.difficulty).text(), color = accent)
        }
        Spacer(Modifier.height(14.dp))
        ProgressBar(progress = card.progress, color = accent)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${card.completedLevels}/${card.totalLevels} ${T.levels.text()}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = accent,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${track.languages.size} ${T.chooseLanguage.text().lowercase()} · ${track.estimatedHours} ${T.hours.text()}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = palette.textMuted,
                maxLines = 1,
            )
        }
    }
}

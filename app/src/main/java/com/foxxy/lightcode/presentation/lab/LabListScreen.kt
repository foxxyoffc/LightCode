package com.foxxy.lightcode.presentation.lab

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
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.foxxy.lightcode.data.repository.LabStatus
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.Difficulty
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun LabListScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onLab: (String) -> Unit,
) {
    val viewModel = appViewModel {
        LabListViewModel(container.authRepository, container.labRepository)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = T.cyberLabTitle.text(), onBack = onBack)
        if (state.loading) {
            LoadingPane()
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            item {
                GlassCard(padding = PaddingValues(17.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(palette.tertiary.copy(alpha = 0.3f), palette.primary.copy(alpha = 0.12f)),
                                    ),
                                )
                                .border(1.dp, palette.tertiary.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = palette.tertiary, modifier = Modifier.size(25.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(T.cyberLabTitle.text(), style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                            Text(
                                text = T.cyberLabSubtitle.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                        Text(
                            text = "${state.completed}/${state.statuses.size}",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFamily),
                            color = palette.success,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    ProgressBar(
                        progress = if (state.statuses.isEmpty()) 0f else state.completed.toFloat() / state.statuses.size,
                        color = palette.tertiary,
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(
                        text = T.labNoNetwork.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }
            }
            if (state.statuses.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.Science,
                        title = T.empty.text(),
                        message = T.cyberLabSubtitle.text(),
                    )
                }
            } else {
                items(state.statuses, key = { it.lab.id }) { status ->
                    LabCard(status = status, onClick = { onLab(status.lab.id) })
                }
            }
        }
    }
}

@Composable
private fun LabCard(status: LabStatus, onClick: () -> Unit) {
    val palette = LightCodeTheme.palette
    val lab = status.lab
    val accent = when (lab.difficulty) {
        Difficulty.BEGINNER -> palette.success
        Difficulty.INTERMEDIATE -> palette.warning
        Difficulty.ADVANCED -> palette.danger
    }
    GlassCard(
        onClick = onClick,
        padding = PaddingValues(15.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (status.completed) palette.success.copy(alpha = 0.13f) else accent.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (status.completed) Icons.Rounded.Check else Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = if (status.completed) palette.success else accent,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = lab.title.text(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = lab.story.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(9.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(text = T.difficultyName(lab.difficulty).text(), color = accent)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${lab.minutes} min",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                        color = palette.textMuted,
                    )
                    if (status.completed) {
                        Spacer(Modifier.width(8.dp))
                        Pill(text = "${status.score}/100", color = palette.success)
                    }
                }
            }
            Text(
                text = if (status.completed) T.replayLab.text() else T.openLab.text(),
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondary,
                modifier = Modifier
                    .clip(PillShape)
                    .background(palette.secondary.copy(alpha = 0.10f))
                    .padding(horizontal = 11.dp, vertical = 7.dp),
            )
        }
    }
}

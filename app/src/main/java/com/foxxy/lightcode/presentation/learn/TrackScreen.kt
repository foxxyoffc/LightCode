package com.foxxy.lightcode.presentation.learn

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
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.CardShape
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.LearningLevel
import com.foxxy.lightcode.domain.model.LearningTier
import com.foxxy.lightcode.domain.model.LearningTrack
import com.foxxy.lightcode.domain.model.LevelState
import com.foxxy.lightcode.domain.model.TrackProgress
import com.foxxy.lightcode.domain.model.TrackTitle
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.SectionHeader
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.TrackGlyph
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.startColor
import com.foxxy.lightcode.presentation.common.txt
import com.foxxy.lightcode.presentation.common.endColor
import com.foxxy.lightcode.presentation.common.formatNumber

@Composable
fun TrackScreen(
    trackId: String,
    container: AppContainer,
    onBack: () -> Unit,
    onLevel: (String, String, Int) -> Unit,
    onExam: (String, String, String) -> Unit,
) {
    val viewModel = appViewModel(key = "track-$trackId") {
        TrackViewModel(
            trackId = trackId,
            settingsStore = container.settingsStore,
            authRepository = container.authRepository,
            learningRepository = container.learningRepository,
            refreshBus = container.refreshBus,
        )
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val track = state.track
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = track?.name?.text() ?: T.learn.text(),
            subtitle = track?.tagline?.text(),
            onBack = onBack,
        )
        if (state.loading || track == null) {
            LoadingPane()
        } else {
            val progress = state.progress
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { TrackHero(track, progress, state.languageId) }
                item {
                    Column {
                        Text(
                            text = T.chooseLanguage.text(),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textMuted,
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(track.languages, key = { it.id }) { language ->
                                LanguageChip(
                                    label = language.name,
                                    selected = language.id == state.languageId,
                                    onClick = { viewModel.selectLanguage(language.id) },
                                )
                            }
                        }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = T.curriculum.text(),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        if (progress != null) {
                            Text(
                                text = "${progress.completedLevels}/${progress.totalLevels}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                                color = palette.secondary,
                            )
                        }
                    }
                }
                LearningTier.entries.forEach { tier ->
                    val levels = track.levels.filter { it.tier == tier }
                    if (levels.isNotEmpty()) {
                        item(key = "tier-${tier.name}") {
                            TierHeader(tier, levels)
                        }
                        items(levels, key = { it.id }) { level ->
                            val levelState = progress?.levelStates?.get(level.number)
                            LevelRow(
                                level = level,
                                state = levelState,
                                unlocked = levelState?.unlocked == true,
                                onClick = {
                                    if (levelState?.unlocked == true) {
                                        onLevel(track.id, state.languageId, level.number)
                                    }
                                },
                            )
                        }
                    }
                }
                item {
                    SectionHeader(title = T.academicExam.text(), modifier = Modifier.padding(top = 10.dp))
                }
                item {
                    ExamCard(
                        title = T.academicExam.text(),
                        description = T.academicExamDesc.text(),
                        icon = Icons.Rounded.School,
                        unlocked = progress?.academicUnlocked == true,
                        passed = progress?.academicPassed == true,
                        accent = palette.primary,
                        onClick = { onExam(track.id, state.languageId, "ACADEMIC") },
                    )
                }
                item {
                    ExamCard(
                        title = T.practicalExam.text(),
                        description = T.practicalExamDesc.text(),
                        icon = Icons.Rounded.Science,
                        unlocked = progress?.practicalUnlocked == true,
                        passed = progress?.practicalPassed == true,
                        accent = palette.tertiary,
                        onClick = { onExam(track.id, state.languageId, "PRACTICAL") },
                    )
                }
                item {
                    SectionHeader(title = T.trackTitles.text(), modifier = Modifier.padding(top = 10.dp))
                }
                item {
                    Text(
                        text = T.trackTitlesDesc.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(track.titles, key = { it.id }) { title ->
                            val unlocked = progress?.levelStates
                                ?.filterValues { it.completed }
                                ?.keys
                                ?.any { it >= title.levelRequired } == true
                            TitleChip(title, unlocked, track)
                        }
                    }
                }
                item {
                    val masterUnlocked = progress?.masterUnlocked == true
                    GlassCard(
                        modifier = Modifier.padding(top = 8.dp),
                        onClick = null,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.warning.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = palette.warning)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = track.titles.lastOrNull()?.name?.text() ?: T.master.text(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = if (masterUnlocked) T.unlocked.text() else T.examLocked.text(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (masterUnlocked) palette.success else palette.textMuted,
                                )
                            }
                            if (!masterUnlocked) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.textMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackHero(track: LearningTrack, progress: TrackProgress?, languageId: String) {
    val palette = LightCodeTheme.palette
    val start = track.startColor()
    val end = track.endColor()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(
                Brush.linearGradient(
                    listOf(start.copy(alpha = 0.26f), end.copy(alpha = 0.12f), palette.surfaceGlassStrong),
                ),
            )
            .border(1.dp, start.copy(alpha = 0.28f), CardShape)
            .padding(18.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrackGlyph(track, size = 58.dp, iconSize = 27.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = track.name.text(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = track.description.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(text = T.difficultyName(track.difficulty).text(), color = start)
                Pill(text = "${track.totalLevels} ${T.levels.text()}", color = palette.secondary)
                Pill(text = "${track.estimatedHours} ${T.hours.text()}", color = palette.tertiary)
            }
            Spacer(Modifier.height(16.dp))
            val fraction = progress?.progressFraction ?: 0f
            ProgressBar(progress = fraction, color = start)
            Spacer(Modifier.height(7.dp))
            Row {
                Text(
                    text = "${(fraction * 100).toInt()}% ${T.overallProgress.text()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = start,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = languageId.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                )
            }
        }
    }
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LightCodeTheme.palette
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) palette.backgroundDeep else palette.textSecondary,
        modifier = Modifier
            .clip(PillShape)
            .background(if (selected) palette.secondary else palette.surfaceGlass)
            .border(1.dp, if (selected) Color.Transparent else palette.border, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
    )
}

@Composable
private fun TierHeader(tier: LearningTier, levels: List<LearningLevel>) {
    val palette = LightCodeTheme.palette
    val accent = tierAccent(tier)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = T.tierName(tier).text(),
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${levels.first().number}–${levels.last().number}",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
            color = palette.textMuted,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "${levels.size} ${T.levels.text()}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
        )
    }
}

@Composable
private fun tierAccent(tier: LearningTier): Color {
    val palette = LightCodeTheme.palette
    return when (tier) {
        LearningTier.FOUNDATION -> palette.primary
        LearningTier.BASIC -> palette.secondary
        LearningTier.MEDIUM -> palette.tertiary
        LearningTier.PRO -> palette.warning
        LearningTier.MASTER -> palette.danger
    }
}

@Composable
private fun LevelRow(
    level: LearningLevel,
    state: LevelState?,
    unlocked: Boolean,
    onClick: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    val accent = tierAccent(level.tier)
    val completed = state?.completed == true
    GlassCard(
        modifier = Modifier.alpha(if (unlocked) 1f else 0.56f),
        onClick = if (unlocked) onClick else null,
        padding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (completed) palette.success.copy(alpha = 0.15f) else accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                if (completed) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.success, modifier = Modifier.size(20.dp))
                } else {
                    Text(
                        text = level.number.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFamily),
                        color = accent,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = level.title.text(),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (level.isEvaluation) {
                        Pill(text = T.evaluation.text(), color = palette.warning)
                    }
                    if (level.project != null) {
                        Pill(text = T.project.text(), color = palette.tertiary)
                    }
                    Text(
                        text = "${level.estimatedMinutes} min",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                        color = palette.textMuted,
                    )
                    if ((state?.bestScore ?: 0) > 0) {
                        Text(
                            text = "${T.bestScore.text()} ${state?.bestScore}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                            color = palette.success,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = if (unlocked) Icons.Rounded.ArrowForward else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (unlocked) accent else palette.textMuted,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun ExamCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    unlocked: Boolean,
    passed: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    GlassCard(
        modifier = Modifier.alpha(if (unlocked) 1f else 0.58f),
        onClick = if (unlocked) onClick else null,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                    )
                    if (passed) {
                        Spacer(Modifier.width(6.dp))
                        Pill(text = T.passed.text(), color = palette.success)
                    }
                }
                Text(
                    text = if (unlocked) description else T.examLocked.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (unlocked) Icons.Rounded.ArrowForward else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (unlocked) accent else palette.textMuted,
            )
        }
    }
}

@Composable
private fun TitleChip(title: TrackTitle, unlocked: Boolean, track: LearningTrack) {
    val palette = LightCodeTheme.palette
    val accent = track.startColor()
    Column(
        modifier = Modifier
            .width(176.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceGlass)
            .border(1.dp, if (unlocked) accent.copy(alpha = 0.3f) else palette.border, RoundedCornerShape(18.dp))
            .padding(14.dp)
            .alpha(if (unlocked) 1f else 0.55f),
    ) {
        Icon(
            imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
            contentDescription = null,
            tint = if (unlocked) accent else palette.textMuted,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(9.dp))
        Text(
            text = title.name.text(),
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${T.level.text()} ${title.levelRequired}",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
            color = palette.textMuted,
        )
    }
}

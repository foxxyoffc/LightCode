package com.foxxy.lightcode.presentation.learn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TaskAlt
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
import com.foxxy.lightcode.domain.logic.RubricScore
import com.foxxy.lightcode.domain.model.Exercise
import com.foxxy.lightcode.domain.model.LevelCompletion
import com.foxxy.lightcode.domain.model.LearningLevel
import com.foxxy.lightcode.domain.model.ProjectTask
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.CodeBlock
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.MessageBanner
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.PrimaryButton
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.ScoreRing
import com.foxxy.lightcode.presentation.common.SecondaryButton
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.txt
import com.foxxy.lightcode.presentation.common.formatNumber

@Composable
fun LevelScreen(
    trackId: String,
    languageId: String,
    levelNumber: Int,
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel(key = "level-$trackId-$languageId-$levelNumber") {
        LevelViewModel(
            trackId = trackId,
            languageId = languageId,
            levelNumber = levelNumber,
            authRepository = container.authRepository,
            learningRepository = container.learningRepository,
        )
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val level = state.level
    val track = state.track

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (level != null) "${T.level.text()} ${level.number}" else T.lesson.text(),
            subtitle = track?.name?.text(),
            onBack = onBack,
        )
        when {
            level == null || track == null -> {
                EmptyState(
                    icon = Icons.Rounded.Lock,
                    title = T.error(state.error)?.text() ?: T.empty.text(),
                    message = T.back.text(),
                    action = T.back.text(),
                    onAction = onBack,
                )
            }
            state.completion != null -> {
                LevelResult(
                    completion = state.completion!!,
                    level = level,
                    onBack = onBack,
                    onRetry = viewModel::retry,
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        LevelIntro(level)
                    }
                    item {
                        MessageBanner(
                            message = T.error(state.error)?.text(),
                            isError = true,
                            onDismiss = viewModel::clearError,
                        )
                    }
                    itemsIndexed(level.sections) { index, section ->
                        GlassCard {
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(palette.primary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = (index + 1).toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                                        color = palette.secondary,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = section.title.text(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                    )
                                    Spacer(Modifier.height(7.dp))
                                    Text(
                                        text = section.body.text(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary,
                                    )
                                }
                            }
                            section.code?.let { code ->
                                Spacer(Modifier.height(12.dp))
                                CodeBlock(code = code, title = "MINISCRIPT / ${languageId.uppercase()}")
                            }
                        }
                    }
                    if (level.project != null) {
                        item {
                            ProjectSection(
                                project = level.project,
                                response = state.projectResponse,
                                onResponse = viewModel::updateProjectResponse,
                                rubricScore = state.projectScore,
                                submitting = state.submitting,
                                onApplyRubric = viewModel::submitProject,
                            )
                        }
                    } else {
                        item {
                            ExerciseSection(
                                state = state,
                                onSelect = viewModel::selectOption,
                                onCheck = viewModel::checkAnswer,
                                onNext = viewModel::nextExercise,
                                onFinish = viewModel::finishLesson,
                                onHint = viewModel::toggleHint,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelIntro(level: LearningLevel) {
    val palette = LightCodeTheme.palette
    val accent = when (level.tier) {
        com.foxxy.lightcode.domain.model.LearningTier.FOUNDATION -> palette.primary
        com.foxxy.lightcode.domain.model.LearningTier.BASIC -> palette.secondary
        com.foxxy.lightcode.domain.model.LearningTier.MEDIUM -> palette.tertiary
        com.foxxy.lightcode.domain.model.LearningTier.PRO -> palette.warning
        com.foxxy.lightcode.domain.model.LearningTier.MASTER -> palette.danger
    }
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(text = T.tierName(level.tier).text(), color = accent)
            Pill(text = "${level.estimatedMinutes} min", color = palette.textSecondary)
            Pill(text = "+${level.xpReward} XP", color = palette.warning)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = level.title.text(),
            style = MaterialTheme.typography.headlineMedium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(7.dp))
        Text(
            text = level.summary.text(),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(14.dp))
        GlassCard(padding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(9.dp))
                Column {
                    Text(T.objective.text(), style = MaterialTheme.typography.labelMedium, color = accent)
                    Text(
                        text = level.objective.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExerciseSection(
    state: LevelUiState,
    onSelect: (Int) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onHint: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    val exercise = state.currentExercise ?: return
    val selected = state.selectedOption
    val revealed = state.currentAnswered
    val revealedAnswer = state.revealed[state.exerciseIndex]
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = T.exercise.text().uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = palette.secondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${state.exerciseIndex + 1} / ${state.totalExercises}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                color = palette.textMuted,
            )
        }
        Spacer(Modifier.height(8.dp))
        ProgressBar(progress = (state.exerciseIndex + 1f) / state.totalExercises.coerceAtLeast(1), height = 5.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = exercise.prompt.text(),
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(14.dp))
        exercise.options.forEachIndexed { index, option ->
            val isCorrect = revealed && index == exercise.correctIndex
            val isWrongSelection = revealed && index == revealedAnswer && index != exercise.correctIndex
            val isSelected = index == selected
            val border = when {
                isCorrect -> palette.success
                isWrongSelection -> palette.danger
                isSelected -> palette.primary
                else -> palette.border
            }
            val background = when {
                isCorrect -> palette.success.copy(alpha = 0.12f)
                isWrongSelection -> palette.danger.copy(alpha = 0.10f)
                isSelected -> palette.primary.copy(alpha = 0.12f)
                else -> palette.surfaceGlass
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(background)
                    .border(1.dp, border, RoundedCornerShape(14.dp))
                    .clickable(enabled = !revealed) { onSelect(index) }
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(border.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCorrect) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.success, modifier = Modifier.size(15.dp))
                    } else if (isWrongSelection) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.danger, modifier = Modifier.size(15.dp))
                    } else {
                        Text(
                            text = ('A' + index).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                            color = if (isSelected) palette.primary else palette.textMuted,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = option.text(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        AnimatedVisibility(visible = revealed, enter = fadeIn(), exit = fadeOut()) {
            Column {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (revealedAnswer == exercise.correctIndex) T.correct.text() else T.incorrect.text(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (revealedAnswer == exercise.correctIndex) palette.success else palette.danger,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = exercise.explanation.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
        if (!revealed) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = T.hint.text(),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.secondary,
                    modifier = Modifier
                        .clip(PillShape)
                        .clickable(onClick = onHint)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                )
                Spacer(Modifier.weight(1f))
                Box(Modifier.width(150.dp)) {
                    PrimaryButton(
                        text = T.checkAnswer.text(),
                        onClick = onCheck,
                        enabled = selected != null,
                    )
                }
            }
            AnimatedVisibility(visible = state.showHint) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.warning.copy(alpha = 0.10f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = palette.warning, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(exercise.hint.text(), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
        } else {
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = if (state.isLastExercise) {
                    if (state.allAnswered) T.finishLevel.text() else T.next.text()
                } else T.next.text(),
                onClick = {
                    if (state.isLastExercise && state.allAnswered) onFinish() else onNext()
                },
                icon = if (state.isLastExercise && state.allAnswered) Icons.Rounded.Check else Icons.Rounded.ArrowForward,
            )
        }
    }
}

@Composable
private fun ProjectSection(
    project: ProjectTask,
    response: String,
    onResponse: (String) -> Unit,
    rubricScore: RubricScore?,
    submitting: Boolean,
    onApplyRubric: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    GlassCard {
        Text(
            text = T.projectBrief.text().uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
            color = palette.tertiary,
        )
        Spacer(Modifier.height(8.dp))
        Text(project.brief.text(), style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        Spacer(Modifier.height(14.dp))
        Text(T.deliverables.text(), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        Spacer(Modifier.height(6.dp))
        project.deliverables.forEach { deliverable ->
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 3.dp)) {
                Box(
                    Modifier
                        .padding(top = 6.dp)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(palette.tertiary),
                )
                Spacer(Modifier.width(8.dp))
                Text(deliverable.label.text(), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(T.rubric.text(), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        Spacer(Modifier.height(6.dp))
        project.rubric.forEach { criterion ->
            val score = rubricScore?.criteria?.firstOrNull { it.criterion.id == criterion.id }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (score?.met == true) Icons.Rounded.Check else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (score?.met == true) palette.success else palette.textMuted,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = criterion.label.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${criterion.weight}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = T.localRubricNote.text(),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = T.projectResponse.text(),
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(8.dp))
        androidx.compose.material3.OutlinedTextField(
            value = response,
            onValueChange = onResponse,
            modifier = Modifier.fillMaxWidth(),
            minLines = 8,
            textStyle = MaterialTheme.typography.bodyMedium,
            placeholder = { Text(T.projectHint.text(), style = MaterialTheme.typography.bodySmall) },
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${response.length} / ${project.minimumResponseLength} ${T.characters.text()}",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
            color = if (response.length >= project.minimumResponseLength) palette.success else palette.textMuted,
        )
        if (rubricScore != null) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScoreRing(score = rubricScore.score, size = 70.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = "${rubricScore.metCount}/${rubricScore.criteria.size} ${T.criteriaMet.text()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = if (rubricScore.passed) T.passed.text() else T.notPassed.text(),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (rubricScore.passed) palette.success else palette.danger,
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            text = T.submit.text(),
            onClick = onApplyRubric,
            loading = submitting,
            enabled = response.trim().length >= project.minimumResponseLength,
        )
    }
}

@Composable
private fun LevelResult(
    completion: LevelCompletion,
    level: LearningLevel,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ScoreRing(score = completion.score, size = 150.dp, label = T.score.text())
        Spacer(Modifier.height(20.dp))
        Text(
            text = if (completion.passed) T.levelPassed.text() else T.levelFailed.text(),
            style = MaterialTheme.typography.headlineMedium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${level.title.text()} · +${formatNumber(completion.xpAwarded)} XP",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
        )
        if (completion.newAchievementIds.isNotEmpty() || completion.newTitleIds.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = palette.warning)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        if (completion.newAchievementIds.isNotEmpty()) {
                            Text(
                                text = "${completion.newAchievementIds.size} ${T.newAchievements.text()}",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                            )
                        }
                        if (completion.newTitleIds.isNotEmpty()) {
                            Text(
                                text = "${completion.newTitleIds.size} ${T.newTitles.text()}",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        PrimaryButton(text = T.backToTrack.text(), onClick = onBack)
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = T.tryAgain.text(), onClick = onRetry)
    }
}

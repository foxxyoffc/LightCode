package com.foxxy.lightcode.presentation.logic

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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.LogicQuestion
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.MessageBanner
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.PrimaryButton
import com.foxxy.lightcode.presentation.common.ProgressBar
import com.foxxy.lightcode.presentation.common.ScoreRing
import com.foxxy.lightcode.presentation.common.SecondaryButton
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun LogicScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel {
        LogicViewModel(container.authRepository, container.logicRepository)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = T.logicTitle.text(), onBack = onBack)
        when {
            !state.started -> LogicIntro(onStart = viewModel::start)
            state.outcome != null -> LogicResult(state, viewModel::restart)
            else -> LogicQuestions(state, viewModel)
        }
    }
}

@Composable
private fun LogicIntro(onStart: () -> Unit) {
    val palette = LightCodeTheme.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(112.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(
                    Brush.linearGradient(
                        listOf(palette.tertiary.copy(alpha = 0.35f), palette.primary.copy(alpha = 0.1f)),
                    ),
                )
                .border(1.dp, palette.tertiary.copy(alpha = 0.4f), RoundedCornerShape(34.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Psychology, contentDescription = null, tint = palette.tertiary, modifier = Modifier.size(52.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = T.logicTitle.text(),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = T.logicSubtitle.text(),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(text = "15 ${T.question.text()}", color = palette.secondary)
            Pill(text = T.noTimeLimit.text(), color = palette.success)
            Pill(text = T.localOnly.text(), color = palette.tertiary)
        }
        Spacer(Modifier.height(30.dp))
        PrimaryButton(
            text = T.logicStart.text(),
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = T.honestLocal.text(),
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
private fun LogicQuestions(state: LogicUiState, viewModel: LogicViewModel) {
    val palette = LightCodeTheme.palette
    val question = state.current ?: return
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${T.logicQuestion.text()} ${state.index + 1} ${T.logicOf.text()} ${state.questions.size}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${state.answeredCount}/${state.questions.size}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                    color = palette.secondary,
                )
            }
            Spacer(Modifier.height(9.dp))
            ProgressBar(progress = state.progress, color = palette.tertiary)
        }
        item {
            GlassCard {
                Text(
                    text = question.prompt.text(),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(14.dp))
                question.options.forEachIndexed { index, option ->
                    val selected = state.selected == index
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.tertiary.copy(alpha = 0.15f) else palette.surfaceGlass)
                            .border(
                                1.dp,
                                if (selected) palette.tertiary.copy(alpha = 0.55f) else palette.border,
                                RoundedCornerShape(14.dp),
                            )
                            .clickable { viewModel.select(index) }
                            .padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (selected) palette.tertiary.copy(alpha = 0.25f) else palette.surfaceElevated),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ('A'.code + index).toChar().toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) palette.tertiary else palette.textMuted,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = option.text(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                        )
                    }
                }
            }
        }
        state.error?.let { code ->
            item {
                MessageBanner(
                    message = T.error(code)?.text(),
                    isError = true,
                    onDismiss = viewModel::clearError,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (state.index > 0) {
                    Box(Modifier.weight(1f)) {
                        SecondaryButton(
                            text = T.previous.text(),
                            onClick = viewModel::previous,
                            icon = Icons.Rounded.ArrowBack,
                        )
                    }
                }
                Box(Modifier.weight(1f)) {
                    if (state.index < state.questions.lastIndex) {
                        PrimaryButton(
                            text = T.next.text(),
                            onClick = viewModel::next,
                            icon = Icons.Rounded.ArrowForward,
                            enabled = state.selected != null,
                        )
                    } else {
                        PrimaryButton(
                            text = T.logicFinish.text(),
                            onClick = viewModel::submit,
                            loading = state.submitting,
                            enabled = state.selected != null,
                        )
                    }
                }
            }
        }
        item {
            Text(
                text = T.answerRequired.text(),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LogicResult(state: LogicUiState, onRestart: () -> Unit) {
    val palette = LightCodeTheme.palette
    val outcome = state.outcome ?: return
    val attempt = outcome.attempt
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ScoreRing(score = attempt.score, size = 136.dp, label = T.score.text())
                    Spacer(Modifier.height(14.dp))
                    Pill(
                        text = if (attempt.score >= 80) T.passed.text() else T.notPassed.text(),
                        color = if (attempt.score >= 80) palette.success else palette.warning,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(T.logicResult.text(), style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                    Text(
                        text = "${attempt.correctCount}/${attempt.total} ${T.logicCorrect.text()} · +${outcome.xpAwarded} XP",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFamily),
                        color = palette.textMuted,
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ResultPill(
                    icon = Icons.Rounded.Check,
                    value = "${attempt.correctCount}",
                    label = T.logicCorrect.text(),
                    color = palette.success,
                    modifier = Modifier.weight(1f),
                )
                ResultPill(
                    icon = Icons.Rounded.Close,
                    value = "${attempt.total - attempt.correctCount}",
                    label = T.incorrect.text(),
                    color = palette.danger,
                    modifier = Modifier.weight(1f),
                )
                ResultPill(
                    icon = Icons.Rounded.EmojiEvents,
                    value = "+${outcome.xpAwarded}",
                    label = T.logicXp.text(),
                    color = palette.warning,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Text(T.logicReview.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        }
        items(state.questions.size) { index ->
            val question = state.questions[index]
            val answer = state.answers[index]
            ReviewCard(question = question, selected = answer)
        }
        item {
            SecondaryButton(
                text = T.logicRestart.text(),
                onClick = onRestart,
                icon = Icons.Rounded.Refresh,
            )
        }
    }
}

@Composable
private fun ResultPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LightCodeTheme.palette
    GlassCard(modifier = modifier, padding = PaddingValues(12.dp), shape = RoundedCornerShape(18.dp)) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFamily, fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
        )
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
    }
}

@Composable
private fun ReviewCard(question: LogicQuestion, selected: Int?) {
    val palette = LightCodeTheme.palette
    val correct = selected == question.correctIndex
    GlassCard(padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (correct) palette.success.copy(alpha = 0.18f) else palette.danger.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (correct) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    tint = if (correct) palette.success else palette.danger,
                    modifier = Modifier.size(13.dp),
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = question.prompt.text(),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "${T.logicYourAnswer.text()}: ${selected?.let { question.options.getOrNull(it)?.text() } ?: T.logicNoAnswer.text()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (correct) palette.success else palette.danger,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!correct) {
                    Text(
                        text = "${T.logicCorrectAnswer.text()}: ${question.options.getOrNull(question.correctIndex)?.text() ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.success,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = question.explanation.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
            }
        }
    }
}

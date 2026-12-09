package com.foxxy.lightcode.presentation.exam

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.CodeTextStyle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.ExamType
import com.foxxy.lightcode.domain.model.Exercise
import com.foxxy.lightcode.domain.model.RubricCriterion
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

@Composable
fun ExamScreen(
    trackId: String,
    languageId: String,
    type: ExamType,
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel(key = "exam-$trackId-$languageId-${type.name}") {
        ExamViewModel(
            trackId = trackId,
            languageId = languageId,
            type = type,
            authRepository = container.authRepository,
            learningRepository = container.learningRepository,
        )
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val title = if (type == ExamType.ACADEMIC) T.academicExam.text() else T.practicalExam.text()

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = title,
            subtitle = state.track?.name?.text(),
            onBack = onBack,
        )
        when {
            state.loading -> LoadingPane()
            state.track == null || state.language == null -> EmptyState(
                icon = Icons.Rounded.Science,
                title = T.empty.text(),
                message = T.error(state.error)?.text() ?: T.examLocked.text(),
                action = T.back.text(),
                onAction = onBack,
            )
            state.outcome != null -> ExamResult(
                state = state,
                onRetry = viewModel::retry,
                onBack = onBack,
            )
            type == ExamType.ACADEMIC -> AcademicExamContent(state, viewModel)
            else -> PracticalExamContent(state, viewModel)
        }
    }
}

@Composable
private fun AcademicExamContent(
    state: ExamUiState,
    viewModel: ExamViewModel,
) {
    val palette = LightCodeTheme.palette
    val question = state.currentQuestion ?: return
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${T.question.text()} ${state.index + 1} ${T.logicOf.text()} ${state.questions.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFamily),
                        color = palette.textMuted,
                        modifier = Modifier.weight(1f),
                    )
                    Pill(text = T.passScore.text() + " 80", color = palette.warning)
                }
                Spacer(Modifier.height(10.dp))
                ProgressBar(progress = (state.index + 1f) / state.questions.size.coerceAtLeast(1))
            }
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
                    val answered = state.currentAnswered
                    val correct = index == question.correctIndex
                    val selected = index == state.selectedOption
                    val background = when {
                        answered && correct -> palette.success.copy(alpha = 0.16f)
                        answered && selected && !correct -> palette.danger.copy(alpha = 0.14f)
                        selected -> palette.primary.copy(alpha = 0.15f)
                        else -> palette.surfaceGlass
                    }
                    val border = when {
                        answered && correct -> palette.success.copy(alpha = 0.55f)
                        answered && selected && !correct -> palette.danger.copy(alpha = 0.5f)
                        selected -> palette.primary.copy(alpha = 0.6f)
                        else -> palette.border
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(background)
                            .border(1.dp, border, RoundedCornerShape(14.dp))
                            .clickable(enabled = !answered) { viewModel.selectOption(index) }
                            .padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (selected || (answered && correct)) palette.primary.copy(alpha = 0.22f) else palette.surfaceElevated),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ('A'.code + index).toChar().toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textPrimary,
                            )
                        }
                        Spacer(Modifier.width(11.dp))
                        Text(
                            text = option.text(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        if (answered && (correct || selected)) {
                            Icon(
                                imageVector = if (correct) Icons.Rounded.Check else Icons.Rounded.Close,
                                contentDescription = null,
                                tint = if (correct) palette.success else palette.danger,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
        if (state.currentAnswered) {
            item {
                GlassCard(
                    padding = PaddingValues(14.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(
                        text = T.explanation.text(),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.secondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = question.explanation.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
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
            when {
                !state.currentAnswered -> {
                    PrimaryButton(
                        text = T.checkAnswer.text(),
                        onClick = viewModel::checkAnswer,
                        enabled = state.selectedOption != null,
                    )
                }
                !state.isLastQuestion -> {
                    PrimaryButton(text = T.next.text(), onClick = viewModel::nextQuestion)
                }
                else -> {
                    PrimaryButton(
                        text = T.submit.text(),
                        onClick = viewModel::submitAcademic,
                        loading = state.submitting,
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticalExamContent(
    state: ExamUiState,
    viewModel: ExamViewModel,
) {
    val palette = LightCodeTheme.palette
    val exam = state.track?.practicalExam ?: return
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(palette.warning.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = palette.warning)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column {
                        Text(T.practicalExam.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text(
                            text = T.localRubricNote.text(),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = exam.prompt.text(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
            }
        }
        if (exam.starterCode.isNotBlank()) {
            item {
                CodeBlock(
                    code = exam.starterCode,
                    title = T.starterCode.text(),
                )
            }
        }
        item {
            GlassCard {
                Text(T.rubric.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(8.dp))
                exam.rubric.forEach { criterion ->
                    RubricRow(criterion, met = null)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = T.localRubricNote.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
            }
        }
        item {
            OutlinedTextField(
                value = state.practicalResponse,
                onValueChange = viewModel::updatePracticalResponse,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(T.practicePrompt.text()) },
                placeholder = { Text(T.projectHint.text()) },
                minLines = 8,
                textStyle = CodeTextStyle,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Default,
                ),
                shape = RoundedCornerShape(16.dp),
            )
            Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                Text(
                    text = "${state.practicalResponse.length} ${T.characters.text()}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFamily),
                    color = if (state.practicalResponse.length >= 80) palette.success else palette.textMuted,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = T.passScore.text() + " 80",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                )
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
            PrimaryButton(
                text = T.submit.text(),
                onClick = viewModel::submitPractical,
                loading = state.submitting,
                enabled = state.practicalResponse.trim().length >= 80,
            )
        }
    }
}

@Composable
private fun RubricRow(criterion: RubricCriterion, met: Boolean?) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier
                .padding(top = 3.dp)
                .size(17.dp)
                .clip(CircleShape)
                .background(
                    when (met) {
                        true -> palette.success.copy(alpha = 0.2f)
                        false -> palette.danger.copy(alpha = 0.2f)
                        null -> palette.surfaceElevated
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (met != null) {
                Icon(
                    imageVector = if (met) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    tint = if (met) palette.success else palette.danger,
                    modifier = Modifier.size(11.dp),
                )
            }
        }
        Spacer(Modifier.width(9.dp))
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

@Composable
private fun ExamResult(
    state: ExamUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    val outcome = state.outcome ?: return
    val passScore = if (state.type == ExamType.ACADEMIC) {
        state.track?.academicExam?.passScore ?: 80
    } else {
        state.track?.practicalExam?.passScore ?: 80
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ScoreRing(score = outcome.score, size = 132.dp, label = T.score.text())
                    Spacer(Modifier.height(14.dp))
                    Pill(
                        text = if (outcome.passed) T.passed.text() else T.notPassed.text(),
                        color = if (outcome.passed) palette.success else palette.danger,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = T.examResult.text(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "${T.passScore.text()} $passScore · ${T.score.text()} ${outcome.score}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ResultMetric(
                    icon = Icons.Rounded.EmojiEvents,
                    value = "+${outcome.xpAwarded}",
                    label = T.xpEarned.text(),
                    accent = palette.warning,
                    modifier = Modifier.weight(1f),
                )
                if (state.type == ExamType.ACADEMIC) {
                    ResultMetric(
                        icon = Icons.Rounded.Check,
                        value = "${state.correctCount}/${state.questions.size}",
                        label = T.correct.text(),
                        accent = palette.success,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    ResultMetric(
                        icon = Icons.Rounded.Science,
                        value = "${state.practicalScore?.metCount ?: 0}/${state.track?.practicalExam?.rubric?.size ?: 0}",
                        label = T.criteriaMet.text(),
                        accent = palette.secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (outcome.newAchievementIds.isNotEmpty() || outcome.newTitleIds.isNotEmpty()) {
            item {
                GlassCard(padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
                    Text(T.newAchievements.text(), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    Text(
                        text = "${outcome.newAchievementIds.size} ${T.achievements.text()} · ${outcome.newTitleIds.size} ${T.titles.text()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }
            }
        }
        state.practicalScore?.let { score ->
            item {
                GlassCard {
                    Text(T.rubric.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    score.criteria.forEach { criterion ->
                        Column(Modifier.padding(vertical = 4.dp)) {
                            RubricRow(criterion.criterion, met = criterion.met)
                            if (criterion.matchedKeywords.isNotEmpty()) {
                                Text(
                                    text = criterion.matchedKeywords.joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                                    color = palette.success,
                                    modifier = Modifier.padding(start = 26.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            GlassCard(padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
                Text(
                    text = T.localRubricNote.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(text = T.backToTrack.text(), onClick = onBack)
                SecondaryButton(text = T.tryAgain.text(), onClick = onRetry)
            }
        }
    }
}

@Composable
private fun ResultMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LightCodeTheme.palette
    GlassCard(modifier = modifier, padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFamily, fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
        )
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
    }
}

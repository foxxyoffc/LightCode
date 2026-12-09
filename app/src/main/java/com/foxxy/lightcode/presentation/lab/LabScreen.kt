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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.CodeTextStyle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.Difficulty
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.EmptyState
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.GlassIconButton
import com.foxxy.lightcode.presentation.common.LightTextField
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.MessageBanner
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.PrimaryButton
import com.foxxy.lightcode.presentation.common.ScoreRing
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.rememberClickSound
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun LabScreen(
    labId: String,
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel(key = "lab-$labId") {
        LabViewModel(
            labId = labId,
            authRepository = container.authRepository,
            labRepository = container.labRepository,
            labDao = container.database.labDao(),
        )
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val lab = state.lab
    val terminalScroll = rememberScrollState()
    val sound = rememberClickSound()
    var flag by remember { mutableStateOf("") }
    LaunchedEffect(state.lines.size) {
        runCatching { terminalScroll.scrollTo(terminalScroll.maxValue) }
    }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = lab?.title?.text() ?: T.cyberLabTitle.text(),
            subtitle = T.cyberLabSubtitle.text(),
            onBack = onBack,
        )
        if (lab == null) {
            EmptyState(
                icon = Icons.Rounded.Science,
                title = T.empty.text(),
                message = T.error(state.error)?.text() ?: T.cyberLabSubtitle.text(),
                action = T.back.text(),
                onAction = onBack,
            )
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            item {
                GlassCard(padding = PaddingValues(16.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.tertiary.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Terminal, contentDescription = null, tint = palette.tertiary, modifier = Modifier.size(21.dp))
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Pill(text = T.difficultyName(lab.difficulty).text(), color = difficultyColor(lab.difficulty))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${lab.minutes} min",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                                    color = palette.textMuted,
                                )
                                if (state.completed) {
                                    Spacer(Modifier.width(7.dp))
                                    Pill(text = T.labCompleted.text(), color = palette.success)
                                }
                            }
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = T.labScenario.text(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondary,
                            )
                            Text(
                                text = lab.story.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                            Spacer(Modifier.height(9.dp))
                            Text(
                                text = T.labObjective.text(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondary,
                            )
                            Text(
                                text = lab.objective.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = palette.warning, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${T.hintsUsed.text()}: ${state.hintsUsed}/${lab.hints.size} · ${T.labNoNetwork.text()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                    }
                }
            }
            item {
                GlassCard(padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = T.labHints.text(),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.hintsUsed < lab.hints.size) {
                            Text(
                                text = T.hint.text(),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.warning,
                                modifier = Modifier
                                    .clip(PillShape)
                                    .background(palette.warning.copy(alpha = 0.12f))
                                    .border(1.dp, palette.warning.copy(alpha = 0.3f), PillShape)
                                    .clickable {
                                        sound()
                                        viewModel.revealHint()
                                    }
                                    .padding(horizontal = 13.dp, vertical = 7.dp),
                            )
                        }
                    }
                    lab.hints.take(state.hintsUsed).forEachIndexed { index, hint ->
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = "${index + 1}. ${hint.text()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                        )
                    }
                    if (state.hintsUsed == 0) {
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = T.labHints.text() + " · " + T.hint.text() + " -10",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.backgroundDeep.copy(alpha = 0.9f))
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surfaceGlass)
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (state.completed) palette.success else palette.secondary),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = T.labTerminal.text(),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                            color = palette.textMuted,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "simulated",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                            color = palette.textMuted,
                        )
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .verticalScroll(terminalScroll)
                            .padding(12.dp),
                    ) {
                        Column {
                            state.lines.forEach { line ->
                                Text(
                                    text = line.text,
                                    style = CodeTextStyle,
                                    color = when (line.kind) {
                                        TerminalLine.Kind.COMMAND -> palette.secondary
                                        TerminalLine.Kind.SUCCESS -> palette.success
                                        TerminalLine.Kind.ERROR -> palette.danger
                                        TerminalLine.Kind.MUTED -> palette.textMuted
                                        TerminalLine.Kind.NORMAL -> palette.textSecondary
                                    },
                                )
                            }
                            if (state.lines.isEmpty()) {
                                Text(
                                    text = "Ketik `help` untuk melihat perintah simulasi.",
                                    style = CodeTextStyle,
                                    color = palette.textMuted,
                                )
                            }
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LightTextField(
                        value = state.input,
                        onValueChange = viewModel::updateInput,
                        label = T.command.text(),
                        placeholder = "ls",
                        modifier = Modifier.weight(1f),
                        imeAction = ImeAction.Done,
                        singleLine = true,
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(
                        icon = Icons.Rounded.PlayArrow,
                        contentDescription = T.send.text(),
                        onClick = viewModel::runCommand,
                        tint = palette.secondary,
                        size = 48.dp,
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
                GlassCard(padding = PaddingValues(15.dp)) {
                    Text(
                        text = T.labFlag.text(),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = T.labFlagHint.text(),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFamily),
                        color = palette.textMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    LightTextField(
                        value = flag,
                        onValueChange = { flag = it },
                        label = T.labFlag.text(),
                        placeholder = "LC{...}",
                        singleLine = true,
                        imeAction = ImeAction.Done,
                    )
                    Spacer(Modifier.height(9.dp))
                    PrimaryButton(
                        text = T.labSubmitFlag.text(),
                        onClick = {
                            viewModel.submitFlag(flag)
                            flag = ""
                        },
                        loading = state.submitting,
                        enabled = flag.isNotBlank(),
                    )
                }
            }
            if (state.completed) {
                item {
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ScoreRing(score = state.score, size = 92.dp, label = T.score.text())
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.success, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(T.labCompleted.text(), style = MaterialTheme.typography.titleMedium, color = palette.success)
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = lab.explanation.text(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun difficultyColor(difficulty: Difficulty): Color {
    val palette = LightCodeTheme.palette
    return when (difficulty) {
        Difficulty.BEGINNER -> palette.success
        Difficulty.INTERMEDIATE -> palette.warning
        Difficulty.ADVANCED -> palette.danger
    }
}

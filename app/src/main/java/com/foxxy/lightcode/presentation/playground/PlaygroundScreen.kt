package com.foxxy.lightcode.presentation.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.CodeTextStyle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.core.localization.currentLanguageTag
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.GlassIconButton
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.PrimaryButton
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun PlaygroundScreen(onBack: () -> Unit) {
    val viewModel = appViewModel { PlaygroundViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val languageTag = currentLanguageTag()

    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = T.playgroundTitle.text(),
            subtitle = T.playgroundSubtitle.text(),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            item {
                GlassCard(padding = PaddingValues(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(palette.primary.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, tint = palette.primary)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(T.playgroundTitle.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                text = T.playgroundSubtitle.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                        Pill(text = "MiniScript", color = palette.secondary)
                    }
                }
            }
            item {
                Text(T.samples.text(), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Spacer(Modifier.height(7.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(PlaygroundViewModel.SAMPLES) { index, sample ->
                        val selected = state.code == sample.code
                        Text(
                            text = if (languageTag.startsWith("en")) sample.titleEn else sample.titleId,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) palette.backgroundDeep else palette.textSecondary,
                            modifier = Modifier
                                .clip(PillShape)
                                .background(if (selected) palette.secondary else palette.surfaceGlass)
                                .border(1.dp, if (selected) palette.secondary else palette.border, PillShape)
                                .clickable { viewModel.loadSample(index) }
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.surfaceGlass)
                        .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(palette.success),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = T.editor.text() + " · MiniScript",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                            color = palette.textMuted,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${state.code.lines().size} lines",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                            color = palette.textMuted,
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    OutlinedTextField(
                        value = state.code,
                        onValueChange = viewModel::updateCode,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = CodeTextStyle,
                        minLines = 10,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Default,
                        ),
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        PrimaryButton(
                            text = T.run.text(),
                            onClick = viewModel::run,
                            loading = state.running,
                            icon = Icons.Rounded.PlayArrow,
                        )
                    }
                    Spacer(Modifier.width(9.dp))
                    GlassIconButton(
                        icon = Icons.Rounded.DeleteSweep,
                        contentDescription = T.clearOutput.text(),
                        onClick = viewModel::clearOutput,
                        size = 48.dp,
                    )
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
                        Icon(Icons.Rounded.Terminal, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = T.output.text(),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                            color = palette.textMuted,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.steps > 0) {
                            Pill(text = "${state.steps} ${T.steps.text()}", color = palette.textMuted)
                        }
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp),
                    ) {
                        when {
                            state.running -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center).size(22.dp),
                                    color = palette.secondary,
                                    strokeWidth = 2.dp,
                                )
                            }
                            !state.hasRun -> {
                                Text(T.noOutput.text(), style = CodeTextStyle, color = palette.textMuted)
                            }
                            else -> {
                                Column {
                                    state.output.forEach { line ->
                                        Text(text = line, style = CodeTextStyle, color = palette.textSecondary)
                                    }
                                    state.error?.let { error ->
                                        Text(
                                            text = "${T.errorLabel.text()}: $error",
                                            style = CodeTextStyle,
                                            color = palette.danger,
                                        )
                                        state.errorLine?.let { line ->
                                            Text(
                                                text = "line $line",
                                                style = CodeTextStyle,
                                                color = palette.danger.copy(alpha = 0.7f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    text = T.playgroundSubtitle.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

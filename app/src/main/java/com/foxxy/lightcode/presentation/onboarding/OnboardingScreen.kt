package com.foxxy.lightcode.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.presentation.common.AppBackground
import com.foxxy.lightcode.presentation.common.BrandMark
import com.foxxy.lightcode.presentation.common.LanguageToggle
import com.foxxy.lightcode.presentation.common.PrimaryButton
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.txt

private data class OnboardingPage(
    val title: LText,
    val body: LText,
    val icon: ImageVector,
    val accent: Color,
)

@Composable
fun OnboardingScreen(
    languageTag: String,
    onLanguage: (String) -> Unit,
    onDone: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    var page by remember { mutableIntStateOf(0) }
    val pages = remember {
        listOf(
            OnboardingPage(
                title = LText("Belajar dengan struktur", "Learn with structure"),
                body = LText(
                    "10 track teknologi, 30 level per track, lima tier dari Foundation sampai Master. Setiap level punya materi, latihan, dan evaluasi yang jelas.",
                    "10 technology tracks, 30 levels per track, five tiers from Foundation to Master. Every level has clear lessons, exercises, and evaluation.",
                ),
                icon = Icons.Rounded.School,
                accent = palette.primary,
            ),
            OnboardingPage(
                title = LText("Latihan yang terasa nyata", "Practice that feels real"),
                body = LText(
                    "Coding playground sandbox, simulasi Cyber Security Lab, Logic Challenge, quest, pencapaian, dan gelar. Semua berjalan tanpa akun server.",
                    "A sandbox coding playground, simulated Cyber Security Labs, Logic Challenge, quests, achievements, and titles. All without a server account.",
                ),
                icon = Icons.Rounded.Terminal,
                accent = palette.secondary,
            ),
            OnboardingPage(
                title = LText("Progres lokal yang jujur", "Honest local progress"),
                body = LText(
                    "Build ini menyimpan progres di perangkat dan tidak mengklaim leaderboard global atau sinkronisasi. Backend dapat ditambahkan kemudian tanpa mengubah kurikulum.",
                    "This build stores progress on-device and claims no global leaderboard or sync. A backend can be added later without changing the curriculum.",
                ),
                icon = Icons.Rounded.Security,
                accent = palette.tertiary,
            ),
        )
    }
    val current = pages[page]
    AppBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(size = 42.dp)
                Spacer(Modifier.width(10.dp))
                Text("LightCode", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Spacer(Modifier.weight(1f))
                LanguageToggle(languageTag, onLanguage)
            }
            Spacer(Modifier.weight(1f))
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally(tween(360)) { it / 3 } + fadeIn(tween(360))) togetherWith
                            (slideOutHorizontally(tween(300)) { -it / 4 } + fadeOut(tween(240)))
                    } else {
                        (slideInHorizontally(tween(360)) { -it / 3 } + fadeIn(tween(360))) togetherWith
                            (slideOutHorizontally(tween(300)) { it / 4 } + fadeOut(tween(240)))
                    }
                },
                label = "onboarding",
            ) { index ->
                val item = pages[index]
                Column(horizontalAlignment = Alignment.Start) {
                    Box(
                        Modifier
                            .size(108.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(item.accent.copy(alpha = 0.28f), item.accent.copy(alpha = 0.06f)),
                                ),
                            )
                            .border(1.dp, item.accent.copy(alpha = 0.35f), RoundedCornerShape(32.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(item.icon, contentDescription = null, tint = item.accent, modifier = Modifier.size(48.dp))
                    }
                    Spacer(Modifier.height(30.dp))
                    Text(
                        text = item.title.resolve(languageTag),
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = item.body.resolve(languageTag),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textSecondary,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pages.indices.forEach { index ->
                    Box(
                        Modifier
                            .height(6.dp)
                            .width(if (index == page) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (index == page) palette.secondary else palette.borderStrong),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = T.skip.text(),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textMuted,
                    modifier = Modifier
                        .clip(PillShape)
                        .clickable(onClick = onDone)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                )
                Spacer(Modifier.weight(1f))
                Box(Modifier.width(190.dp)) {
                    PrimaryButton(
                        text = if (page == pages.lastIndex) T.onboardingStart.text() else T.onboardingNext.text(),
                        onClick = {
                            if (page == pages.lastIndex) onDone() else page++
                        },
                    )
                }
            }
        }
    }
}


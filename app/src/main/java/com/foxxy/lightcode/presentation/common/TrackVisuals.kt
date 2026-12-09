package com.foxxy.lightcode.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.foxxy.lightcode.domain.model.AchievementIcon
import com.foxxy.lightcode.domain.model.LearningTrack
import com.foxxy.lightcode.domain.model.Rarity
import com.foxxy.lightcode.domain.model.TrackIcon

fun TrackIcon.vector(): ImageVector = when (this) {
    TrackIcon.CODE -> Icons.Rounded.Code
    TrackIcon.WEB -> Icons.Rounded.Language
    TrackIcon.SHIELD -> Icons.Rounded.Security
    TrackIcon.GAME -> Icons.Rounded.SportsEsports
    TrackIcon.ANDROID -> Icons.Rounded.Smartphone
    TrackIcon.GEAR -> Icons.Rounded.Settings
    TrackIcon.CHART -> Icons.Rounded.BarChart
    TrackIcon.AI -> Icons.Rounded.AutoAwesome
    TrackIcon.DATABASE -> Icons.Rounded.Storage
    TrackIcon.NETWORK -> Icons.Rounded.Wifi
}

fun LearningTrack.startColor(): Color = Color(colorStart)
fun LearningTrack.endColor(): Color = Color(colorEnd)

@Composable
fun TrackGlyph(
    track: LearningTrack,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconSize: Dp = 22.dp,
) {
    val start = track.startColor()
    val end = track.endColor()
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(Brush.linearGradient(listOf(start.copy(alpha = 0.30f), end.copy(alpha = 0.12f))))
            .border(1.dp, start.copy(alpha = 0.35f), RoundedCornerShape(size * 0.32f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(track.icon.vector(), contentDescription = null, tint = start, modifier = Modifier.size(iconSize))
    }
}

fun AchievementIcon.vector(): ImageVector = when (this) {
    AchievementIcon.SPARK -> Icons.Rounded.AutoAwesome
    AchievementIcon.CODE -> Icons.Rounded.Code
    AchievementIcon.TARGET -> Icons.Rounded.SportsEsports
    AchievementIcon.FLAME -> Icons.Rounded.AutoAwesome
    AchievementIcon.SHIELD -> Icons.Rounded.Security
    AchievementIcon.BOLT -> Icons.Rounded.AutoAwesome
    AchievementIcon.CROWN -> Icons.Rounded.AutoAwesome
    AchievementIcon.COMPASS -> Icons.Rounded.Language
    AchievementIcon.TROPHY -> Icons.Rounded.AutoAwesome
    AchievementIcon.DIAMOND -> Icons.Rounded.Storage
    AchievementIcon.LAB -> Icons.Rounded.Security
    AchievementIcon.BRAIN -> Icons.Rounded.AutoAwesome
}

@Composable
fun rarityColor(rarity: Rarity): Color {
    val palette = com.foxxy.lightcode.core.designsystem.LightCodeTheme.palette
    return when (rarity) {
        Rarity.COMMON -> palette.textSecondary
        Rarity.UNCOMMON -> palette.success
        Rarity.RARE -> palette.primary
        Rarity.EPIC -> palette.tertiary
        Rarity.LEGENDARY -> palette.warning
        Rarity.MYTHIC -> palette.danger
    }
}

@Composable
fun rarityLabel(rarity: Rarity): String = when (rarity) {
    Rarity.COMMON -> "COMMON"
    Rarity.UNCOMMON -> "UNCOMMON"
    Rarity.RARE -> "RARE"
    Rarity.EPIC -> "EPIC"
    Rarity.LEGENDARY -> "LEGENDARY"
    Rarity.MYTHIC -> "MYTHIC"
}

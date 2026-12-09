package com.foxxy.lightcode.core.designsystem

import android.app.Activity
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.foxxy.lightcode.domain.model.AppTheme

@Immutable
data class LightCodePalette(
    val background: Color,
    val backgroundDeep: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceGlass: Color,
    val surfaceGlassStrong: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primary: Color,
    val primarySoft: Color,
    val secondary: Color,
    val tertiary: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val isGlass: Boolean,
    val glowA: Color,
    val glowB: Color,
    val glowC: Color,
)

private val DefaultPalette = LightCodePalette(
    background = RawColors.Navy900,
    backgroundDeep = RawColors.Navy950,
    surface = RawColors.Navy850,
    surfaceElevated = RawColors.Navy800,
    surfaceGlass = Color(0xCC0C1C37),
    surfaceGlassStrong = Color(0xEE0E2142),
    border = Color(0xFF193459),
    borderStrong = Color(0xFF2A4C7C),
    textPrimary = RawColors.Ice,
    textSecondary = RawColors.Mist,
    textMuted = RawColors.Slate,
    primary = RawColors.ElectricBlue,
    primarySoft = RawColors.ElectricBlueSoft,
    secondary = RawColors.Cyan,
    tertiary = RawColors.Violet,
    success = RawColors.Green,
    warning = RawColors.Amber,
    danger = RawColors.Coral,
    isGlass = false,
    glowA = Color(0x552F7BFF),
    glowB = Color(0x2E00E5FF),
    glowC = Color(0x237C6BFF),
)

private val GlassPalette = LightCodePalette(
    background = Color(0xFF050D1C),
    backgroundDeep = Color(0xFF020712),
    surface = Color(0x99101F3A),
    surfaceElevated = Color(0xB3152948),
    surfaceGlass = Color(0x8AFFFFFF).copy(alpha = 0.08f),
    surfaceGlassStrong = Color(0x24FFFFFF),
    border = Color(0x29FFFFFF),
    borderStrong = Color(0x52FFFFFF),
    textPrimary = Color(0xFFF7FAFF),
    textSecondary = Color(0xFFD0DCEF),
    textMuted = Color(0xFF98AAC7),
    primary = Color(0xFF72A8FF),
    primarySoft = Color(0xFF9CC4FF),
    secondary = Color(0xFF5FF3FF),
    tertiary = Color(0xFFA99BFF),
    success = Color(0xFF66F0BC),
    warning = Color(0xFFFFD77A),
    danger = Color(0xFFFF8D9E),
    isGlass = true,
    glowA = Color(0x774A8DFF),
    glowB = Color(0x5530F4FF),
    glowC = Color(0x554C36FF),
)

val LocalLightCodePalette = staticCompositionLocalOf { DefaultPalette }
val LocalAnimationsEnabled = staticCompositionLocalOf { true }
val LocalSoundEnabled = staticCompositionLocalOf { true }
val LocalThemeMode = staticCompositionLocalOf { AppTheme.DEFAULT }

object LightCodeTheme {
    val palette: LightCodePalette
        @Composable @ReadOnlyComposable get() = LocalLightCodePalette.current
    val colors: LightCodePalette
        @Composable @ReadOnlyComposable get() = LocalLightCodePalette.current
    val animationsEnabled: Boolean
        @Composable @ReadOnlyComposable get() = LocalAnimationsEnabled.current
}

private fun materialColorScheme(palette: LightCodePalette) = darkColorScheme(
    primary = palette.primary,
    onPrimary = Color.White,
    primaryContainer = palette.primary.copy(alpha = 0.18f),
    onPrimaryContainer = palette.textPrimary,
    secondary = palette.secondary,
    onSecondary = RawColors.Navy950,
    secondaryContainer = palette.secondary.copy(alpha = 0.15f),
    onSecondaryContainer = palette.textPrimary,
    tertiary = palette.tertiary,
    onTertiary = Color.White,
    background = palette.background,
    onBackground = palette.textPrimary,
    surface = palette.surface,
    onSurface = palette.textPrimary,
    surfaceVariant = palette.surfaceElevated,
    onSurfaceVariant = palette.textSecondary,
    outline = palette.borderStrong,
    outlineVariant = palette.border,
    error = palette.danger,
    onError = RawColors.Navy950,
    scrim = Color.Black.copy(alpha = 0.6f),
)

@Composable
fun LightCodeTheme(
    theme: AppTheme,
    animationsEnabled: Boolean,
    soundEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = if (theme == AppTheme.LIQUID_GLASS) GlassPalette else DefaultPalette
    val view = LocalView.current
    val systemDark = isSystemInDarkTheme()

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
                window.isStatusBarContrastEnforced = false
            }
        }
    }

    CompositionLocalProvider(
        LocalLightCodePalette provides palette,
        LocalAnimationsEnabled provides animationsEnabled,
        LocalSoundEnabled provides soundEnabled,
        LocalThemeMode provides theme,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme(palette),
            typography = LightCodeTypography,
            shapes = LightCodeShapes,
            content = content,
        )
    }
}

@Composable
fun animatedAlpha(target: Float, durationMillis: Int = 320): Float {
    return animateFloatAsState(
        targetValue = if (LocalAnimationsEnabled.current) target else target,
        animationSpec = tween(durationMillis),
        label = "alpha",
    ).value
}

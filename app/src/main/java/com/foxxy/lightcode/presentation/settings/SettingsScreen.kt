package com.foxxy.lightcode.presentation.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.AppSettings
import com.foxxy.lightcode.domain.model.AppTheme
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.ConfirmDialog
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.MenuRow
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.SectionHeader
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.ToggleRow
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.txt
import java.util.Locale

@Composable
fun SettingsScreen(
    container: AppContainer,
    isDeveloper: Boolean,
    onBack: () -> Unit,
    onEditAccount: () -> Unit,
    onAbout: () -> Unit,
    onDeveloper: () -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel = appViewModel {
        SettingsViewModel(container.settingsStore, context.applicationContext)
    }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    var logoutConfirm by remember { mutableStateOf(false) }
    var permissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            viewModel.setReminder(true, settings.reminderHour, settings.reminderMinute)
        }
    }
    val requestReminder: (Boolean) -> Unit = { enabled ->
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setReminder(enabled, settings.reminderHour, settings.reminderMinute)
        }
    }
    val showTimePicker = {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                viewModel.setReminder(settings.reminderEnabled, hour, minute)
            },
            settings.reminderHour,
            settings.reminderMinute,
            true,
        ).show()
    }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = T.settings.text(), onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { SectionHeader(title = T.appearance.text()) }
            item {
                GlassCard(padding = PaddingValues(14.dp)) {
                    Text(T.theme.text(), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    Spacer(Modifier.height(10.dp))
                    ThemeOption(
                        title = T.defaultTheme.text(),
                        description = T.defaultThemeDesc.text(),
                        selected = settings.theme == AppTheme.DEFAULT,
                        colors = listOf(Color(0xFF0B1F3A), Color(0xFF2F7BFF), Color(0xFF00E5FF)),
                        onClick = { viewModel.setTheme(AppTheme.DEFAULT) },
                    )
                    Spacer(Modifier.height(8.dp))
                    ThemeOption(
                        title = T.liquidGlass.text(),
                        description = T.liquidGlassDesc.text(),
                        selected = settings.theme == AppTheme.LIQUID_GLASS,
                        colors = listOf(Color(0xFF050D1C), Color(0xFF72A8FF), Color(0xFF5FF3FF)),
                        onClick = { viewModel.setTheme(AppTheme.LIQUID_GLASS) },
                    )
                }
            }
            item {
                ToggleRow(
                    icon = Icons.Rounded.Animation,
                    title = T.animations.text(),
                    subtitle = T.animationsDesc.text(),
                    checked = settings.animationsEnabled,
                    onCheckedChange = viewModel::setAnimations,
                    accent = palette.primary,
                )
            }
            item {
                ToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = T.sound.text(),
                    subtitle = T.soundDesc.text(),
                    checked = settings.soundEnabled,
                    onCheckedChange = viewModel::setSound,
                    accent = palette.secondary,
                )
            }
            item {
                ToggleRow(
                    icon = Icons.Rounded.Notifications,
                    title = T.inAppNotifications.text(),
                    subtitle = T.inAppNotificationsDesc.text(),
                    checked = settings.inAppNotificationsEnabled,
                    onCheckedChange = viewModel::setInAppNotifications,
                    accent = palette.tertiary,
                )
            }
            item { SectionHeader(title = T.language.text()) }
            item {
                GlassCard(padding = PaddingValues(14.dp)) {
                    Text(
                        text = T.languageDesc.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LanguageOption(
                            label = T.indonesian.text(),
                            tag = "ID",
                            selected = !settings.languageTag.startsWith("en"),
                            onClick = { viewModel.setLanguage("id") },
                        )
                        LanguageOption(
                            label = T.english.text(),
                            tag = "EN",
                            selected = settings.languageTag.startsWith("en"),
                            onClick = { viewModel.setLanguage("en") },
                        )
                    }
                }
            }
            item { SectionHeader(title = T.reminders.text()) }
            item {
                ToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = T.reminders.text(),
                    subtitle = T.remindersDesc.text(),
                    checked = settings.reminderEnabled,
                    onCheckedChange = requestReminder,
                    accent = palette.warning,
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                item {
                    GlassCard(
                        padding = PaddingValues(14.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.warning, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(9.dp))
                            Text(
                                text = T.notificationPermission.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier
                                .clip(PillShape)
                                .background(palette.warning.copy(alpha = 0.14f))
                                .border(1.dp, palette.warning.copy(alpha = 0.35f), PillShape)
                                .clickable {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = T.allowNotifications.text(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.warning,
                            )
                        }
                    }
                }
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.Schedule,
                    title = T.reminderTime.text(),
                    subtitle = String.format(Locale.getDefault(), "%02d:%02d", settings.reminderHour, settings.reminderMinute),
                    onClick = showTimePicker,
                    accent = palette.warning,
                    trailing = {
                        Pill(
                            text = if (settings.reminderEnabled) T.unlocked.text() else T.locked.text(),
                            color = if (settings.reminderEnabled) palette.success else palette.textMuted,
                        )
                    },
                )
            }
            item { SectionHeader(title = T.dataAndPrivacy.text()) }
            item {
                GlassCard(padding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(T.localFirst.text(), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(
                                text = T.localFirstDesc.text(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                    }
                }
            }
            item { SectionHeader(title = T.account.text()) }
            item {
                MenuRow(
                    icon = Icons.Rounded.Edit,
                    title = T.editAccount.text(),
                    subtitle = T.profileAndAccount.text(),
                    onClick = onEditAccount,
                )
            }
            if (isDeveloper) {
                item {
                    MenuRow(
                        icon = Icons.Rounded.Terminal,
                        title = T.developerPanel.text(),
                        subtitle = T.developerPanelDesc.text(),
                        onClick = onDeveloper,
                        accent = palette.warning,
                    )
                }
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.Info,
                    title = T.aboutLightCode.text(),
                    subtitle = T.version.text() + " 1.0.0",
                    onClick = onAbout,
                    accent = palette.tertiary,
                )
            }
            item {
                MenuRow(
                    icon = Icons.Rounded.Logout,
                    title = T.logoutAccount.text(),
                    subtitle = T.logoutConfirmBody.text(),
                    onClick = { logoutConfirm = true },
                    accent = palette.danger,
                    trailing = { Spacer(Modifier.width(2.dp)) },
                )
            }
            item {
                Text(
                    text = T.localAccountNote.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            }
        }
    }
    if (logoutConfirm) {
        ConfirmDialog(
            title = T.logoutConfirmTitle.text(),
            message = T.logoutConfirmBody.text(),
            confirmLabel = T.logout.text(),
            onConfirm = {
                logoutConfirm = false
                onLogout()
            },
            onDismiss = { logoutConfirm = false },
            destructive = true,
        )
    }
}

@Composable
private fun ThemeOption(
    title: String,
    description: String,
    selected: Boolean,
    colors: List<Color>,
    onClick: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) palette.primary.copy(alpha = 0.12f) else palette.surfaceGlass)
            .border(
                1.dp,
                if (selected) palette.primary.copy(alpha = 0.55f) else palette.border,
                RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors))
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
        )
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            Text(description, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
        }
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (selected) palette.primary else palette.surfaceElevated)
                .border(1.dp, if (selected) palette.primary else palette.borderStrong, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            }
        }
    }
}

@Composable
private fun LanguageOption(
    label: String,
    tag: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier
            .clip(PillShape)
            .background(if (selected) palette.secondary.copy(alpha = 0.16f) else palette.surfaceGlass)
            .border(1.dp, if (selected) palette.secondary.copy(alpha = 0.5f) else palette.border, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Language, contentDescription = null, tint = if (selected) palette.secondary else palette.textMuted, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) palette.textPrimary else palette.textSecondary,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
            color = if (selected) palette.secondary else palette.textMuted,
        )
    }
}

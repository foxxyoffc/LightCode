package com.foxxy.lightcode.presentation.auth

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.presentation.common.AppBackground
import com.foxxy.lightcode.presentation.common.BrandMark
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LanguageToggle
import com.foxxy.lightcode.presentation.common.LightTextField
import com.foxxy.lightcode.presentation.common.MessageBanner
import com.foxxy.lightcode.presentation.common.PrimaryButton
import com.foxxy.lightcode.presentation.common.SecondaryButton
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.copyToClipboard
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun AuthScreen(
    container: AppContainer,
    languageTag: String,
    onLanguage: (String) -> Unit,
) {
    val viewModel = appViewModel { AuthViewModel(container.authRepository) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(size = 44.dp)
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("LightCode", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Text(
                        text = T.localFirst.text(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                        color = palette.textMuted,
                    )
                }
                LanguageToggle(languageTag, onLanguage)
            }
            Spacer(Modifier.height(34.dp))
            if (state.registration != null) {
                RecoveryCodeCard(
                    username = state.registration?.username.orEmpty(),
                    code = state.registration?.recoveryCode.orEmpty(),
                    copied = copied,
                    onCopy = {
                        copyToClipboard(context, "LightCode recovery code", state.registration?.recoveryCode.orEmpty())
                        copied = true
                    },
                    onConfirm = viewModel::confirmRegistration,
                )
            } else {
                Text(
                    text = when (state.mode) {
                        AuthMode.LOGIN -> T.welcomeBack.text()
                        AuthMode.REGISTER -> T.createAccount.text()
                        AuthMode.RECOVERY -> T.resetPassword.text()
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when (state.mode) {
                        AuthMode.LOGIN -> T.localAccountNote.text()
                        AuthMode.REGISTER -> T.securityNote.text()
                        AuthMode.RECOVERY -> T.recoveryWarning.text()
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
                Spacer(Modifier.height(22.dp))
                if (state.mode != AuthMode.RECOVERY) {
                    AuthModeTabs(state.mode, viewModel::setMode)
                    Spacer(Modifier.height(18.dp))
                }
                MessageBanner(
                    message = T.error(state.errorCode)?.text(),
                    isError = true,
                    onDismiss = viewModel::clearError,
                )
                if (state.errorCode != null) Spacer(Modifier.height(10.dp))
                when (state.mode) {
                    AuthMode.LOGIN -> LoginForm(state, viewModel)
                    AuthMode.REGISTER -> RegisterForm(state, viewModel)
                    AuthMode.RECOVERY -> RecoveryForm(state, viewModel)
                }
                Spacer(Modifier.height(16.dp))
                when (state.mode) {
                    AuthMode.LOGIN -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = T.forgotPassword.text(),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.secondary,
                                modifier = Modifier
                                    .clip(PillShape)
                                    .clickable { viewModel.setMode(AuthMode.RECOVERY) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = T.register.text(),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                                modifier = Modifier
                                    .clip(PillShape)
                                    .clickable { viewModel.setMode(AuthMode.REGISTER) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                            )
                        }
                    }
                    AuthMode.REGISTER -> {
                        Text(
                            text = T.hasAccount.text(),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setMode(AuthMode.LOGIN) }
                                .padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                    AuthMode.RECOVERY -> {
                        Text(
                            text = T.back.text(),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.secondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setMode(AuthMode.LOGIN) }
                                .padding(vertical = 10.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                if (state.demoAvailable) {
                    Spacer(Modifier.height(26.dp))
                    DemoCard(onDemo = viewModel::loginDemo, loading = state.loading)
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    text = T.securityNote.text(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun AuthModeTabs(mode: AuthMode, onMode: (AuthMode) -> Unit) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PillShape)
            .background(palette.surfaceGlass)
            .border(1.dp, palette.border, PillShape)
            .padding(4.dp),
    ) {
        listOf(AuthMode.LOGIN to T.login, AuthMode.REGISTER to T.register).forEach { (item, label) ->
            val selected = mode == item
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(PillShape)
                    .background(if (selected) palette.primary.copy(alpha = 0.18f) else Color.Transparent)
                    .border(1.dp, if (selected) palette.primary.copy(alpha = 0.35f) else Color.Transparent, PillShape)
                    .clickable { onMode(item) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label.text(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) palette.textPrimary else palette.textMuted,
                )
            }
        }
    }
}

@Composable
private fun LoginForm(state: AuthUiState, viewModel: AuthViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LightTextField(
            value = state.identifier,
            onValueChange = viewModel::updateIdentifier,
            label = T.identifier.text(),
            leadingIcon = Icons.Rounded.Person,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        )
        LightTextField(
            value = state.password,
            onValueChange = viewModel::updatePassword,
            label = T.password.text(),
            isPassword = true,
            showPassword = state.showPassword,
            onTogglePassword = viewModel::togglePasswordVisibility,
            leadingIcon = Icons.Rounded.Lock,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        )
        Spacer(Modifier.height(2.dp))
        PrimaryButton(
            text = T.login.text(),
            onClick = viewModel::login,
            loading = state.loading,
            enabled = state.identifier.isNotBlank() && state.password.isNotBlank(),
        )
    }
}

@Composable
private fun RegisterForm(state: AuthUiState, viewModel: AuthViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LightTextField(
            value = state.username,
            onValueChange = viewModel::updateUsername,
            label = T.username.text(),
            leadingIcon = Icons.Rounded.Person,
            imeAction = ImeAction.Next,
        )
        LightTextField(
            value = state.email,
            onValueChange = viewModel::updateEmail,
            label = T.email.text(),
            leadingIcon = Icons.Rounded.AlternateEmail,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        )
        LightTextField(
            value = state.password,
            onValueChange = viewModel::updatePassword,
            label = T.password.text(),
            isPassword = true,
            showPassword = state.showPassword,
            onTogglePassword = viewModel::togglePasswordVisibility,
            leadingIcon = Icons.Rounded.Lock,
            keyboardType = KeyboardType.Password,
            supportingText = T.passwordHint.text(),
            imeAction = ImeAction.Next,
        )
        PasswordStrength(state.password)
        LightTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::updateConfirmPassword,
            label = T.confirmPassword.text(),
            isPassword = true,
            showPassword = state.showPassword,
            onTogglePassword = viewModel::togglePasswordVisibility,
            leadingIcon = Icons.Rounded.Lock,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        )
        Spacer(Modifier.height(2.dp))
        PrimaryButton(
            text = T.register.text(),
            onClick = viewModel::register,
            loading = state.loading,
            enabled = state.username.isNotBlank() && state.email.isNotBlank() && state.password.isNotBlank(),
        )
    }
}

@Composable
private fun RecoveryForm(state: AuthUiState, viewModel: AuthViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LightTextField(
            value = state.username,
            onValueChange = viewModel::updateUsername,
            label = T.username.text(),
            leadingIcon = Icons.Rounded.Person,
            imeAction = ImeAction.Next,
        )
        LightTextField(
            value = state.recoveryCode,
            onValueChange = viewModel::updateRecoveryCode,
            label = T.recoveryCode.text(),
            leadingIcon = Icons.Rounded.Science,
            imeAction = ImeAction.Next,
        )
        LightTextField(
            value = state.password,
            onValueChange = viewModel::updatePassword,
            label = T.newPassword.text(),
            isPassword = true,
            showPassword = state.showPassword,
            onTogglePassword = viewModel::togglePasswordVisibility,
            leadingIcon = Icons.Rounded.Lock,
            keyboardType = KeyboardType.Password,
            supportingText = T.passwordHint.text(),
            imeAction = ImeAction.Next,
        )
        LightTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::updateConfirmPassword,
            label = T.confirmPassword.text(),
            isPassword = true,
            showPassword = state.showPassword,
            onTogglePassword = viewModel::togglePasswordVisibility,
            leadingIcon = Icons.Rounded.Lock,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        )
        PrimaryButton(
            text = T.recover.text(),
            onClick = viewModel::recover,
            loading = state.loading,
            enabled = state.username.isNotBlank() && state.recoveryCode.isNotBlank() && state.password.isNotBlank(),
        )
    }
}

@Composable
private fun PasswordStrength(password: String) {
    val palette = LightCodeTheme.palette
    val score = com.foxxy.lightcode.domain.logic.Validation.passwordStrength(password)
    val color = when {
        score <= 2 -> palette.danger
        score <= 3 -> palette.warning
        else -> palette.success
    }
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
        repeat(5) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(if (index < score) color else palette.surfaceElevated),
            )
        }
    }
}

@Composable
private fun DemoCard(onDemo: () -> Unit, loading: Boolean) {
    val palette = LightCodeTheme.palette
    GlassCard(padding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.warning.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Science, contentDescription = null, tint = palette.warning, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(T.demoLogin.text(), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Text(
                    text = "foxxy.dev · LightCode#Demo2026",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = T.demoNotice.text(),
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted,
        )
        Spacer(Modifier.height(12.dp))
        SecondaryButton(text = T.demoLogin.text(), onClick = onDemo, enabled = !loading)
    }
}

@Composable
private fun RecoveryCodeCard(
    username: String,
    code: String,
    copied: Boolean,
    onCopy: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = LightCodeTheme.palette
    Spacer(Modifier.height(20.dp))
    Text(T.accountCreated.text(), style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
    Spacer(Modifier.height(6.dp))
    Text(
        text = "$username · ${T.securityNote.text()}",
        style = MaterialTheme.typography.bodySmall,
        color = palette.textMuted,
    )
    Spacer(Modifier.height(22.dp))
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.warning.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Science, contentDescription = null, tint = palette.warning, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(T.recoveryCode.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text(T.recoveryWarning.text(), style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.backgroundDeep)
                .border(1.dp, palette.borderStrong, RoundedCornerShape(14.dp))
                .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = code,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFamily),
                color = palette.secondary,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onCopy) {
                Icon(
                    Icons.Rounded.ContentCopy,
                    contentDescription = T.copy.text(),
                    tint = if (copied) palette.success else palette.textMuted,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        PrimaryButton(text = T.recoverySaved.text(), onClick = onConfirm)
    }
}

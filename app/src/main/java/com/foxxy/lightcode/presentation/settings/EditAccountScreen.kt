package com.foxxy.lightcode.presentation.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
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
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.LightTextField
import com.foxxy.lightcode.presentation.common.LoadingPane
import com.foxxy.lightcode.presentation.common.MessageBanner
import com.foxxy.lightcode.presentation.common.PrimaryButton
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun EditAccountScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel = appViewModel { EditAccountViewModel(container.authRepository) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = LightCodeTheme.palette
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = T.editAccount.text(), onBack = onBack)
        if (state.user == null) {
            LoadingPane()
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                MessageBanner(
                    message = state.message?.let { T.error(it)?.text() },
                    isError = state.messageIsError,
                    onDismiss = viewModel::clearMessage,
                )
            }
            item {
                GlassCard {
                    Text(T.profile.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Spacer(Modifier.height(12.dp))
                    LightTextField(
                        value = state.username,
                        onValueChange = viewModel::updateUsername,
                        label = T.username.text(),
                        leadingIcon = Icons.Rounded.Person,
                        imeAction = ImeAction.Next,
                    )
                    Spacer(Modifier.height(10.dp))
                    LightTextField(
                        value = state.email,
                        onValueChange = viewModel::updateEmail,
                        label = T.email.text(),
                        leadingIcon = Icons.Rounded.AlternateEmail,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done,
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        text = T.save.text(),
                        onClick = viewModel::saveProfile,
                        loading = state.busy,
                    )
                }
            }
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(T.changePassword.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    }
                    Spacer(Modifier.height(12.dp))
                    LightTextField(
                        value = state.currentPassword,
                        onValueChange = viewModel::updateCurrentPassword,
                        label = T.currentPassword.text(),
                        isPassword = true,
                        showPassword = state.showPasswords,
                        onTogglePassword = viewModel::togglePasswordVisibility,
                        leadingIcon = Icons.Rounded.Lock,
                        imeAction = ImeAction.Next,
                    )
                    Spacer(Modifier.height(10.dp))
                    LightTextField(
                        value = state.newPassword,
                        onValueChange = viewModel::updateNewPassword,
                        label = T.newPassword.text(),
                        isPassword = true,
                        showPassword = state.showPasswords,
                        onTogglePassword = viewModel::togglePasswordVisibility,
                        leadingIcon = Icons.Rounded.Lock,
                        supportingText = T.passwordHint.text(),
                        imeAction = ImeAction.Next,
                    )
                    Spacer(Modifier.height(8.dp))
                    PasswordStrength(state.passwordStrength)
                    Spacer(Modifier.height(10.dp))
                    LightTextField(
                        value = state.confirmPassword,
                        onValueChange = viewModel::updateConfirmPassword,
                        label = T.confirmPassword.text(),
                        isPassword = true,
                        showPassword = state.showPasswords,
                        onTogglePassword = viewModel::togglePasswordVisibility,
                        leadingIcon = Icons.Rounded.Lock,
                        imeAction = ImeAction.Done,
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        text = T.changePassword.text(),
                        onClick = viewModel::changePassword,
                        loading = state.busy,
                    )
                }
            }
            item {
                GlassCard(padding = PaddingValues(14.dp), shape = RoundedCornerShape(18.dp)) {
                    Text(
                        text = T.recoveryCodeUnavailable.text(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun PasswordStrength(strength: Int) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(5) { index ->
            val active = index < strength
            val color = when {
                !active -> palette.surfaceElevated
                strength <= 2 -> palette.danger
                strength == 3 -> palette.warning
                else -> palette.success
            }
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(color),
            )
        }
    }
}

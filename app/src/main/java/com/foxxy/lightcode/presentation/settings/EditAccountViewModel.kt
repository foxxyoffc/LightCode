package com.foxxy.lightcode.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.domain.logic.Validation
import com.foxxy.lightcode.domain.model.User
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditAccountUiState(
    val user: User? = null,
    val username: String = "",
    val email: String = "",
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val busy: Boolean = false,
    val message: String? = null,
    val messageIsError: Boolean = false,
    val showPasswords: Boolean = false,
) {
    val passwordStrength: Int
        get() = Validation.passwordStrength(newPassword)
}

private data class EditForm(
    val username: String = "",
    val email: String = "",
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
)

private data class EditExtras(
    val busy: Boolean = false,
    val message: String? = null,
    val messageIsError: Boolean = false,
    val showPasswords: Boolean = false,
)

class EditAccountViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val form = MutableStateFlow(EditForm())
    private val extras = MutableStateFlow(EditExtras())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val base = authRepository.session.flatMapLatest { user ->
        if (user == null) flowOf(null)
        else {
            form.update { current ->
                if (current.username.isBlank() && current.email.isBlank()) {
                    EditForm(username = user.username, email = user.email)
                } else current
            }
            flowOf(user)
        }
    }

    val state: StateFlow<EditAccountUiState> = combine(base, form, extras) { user, values, extra ->
        EditAccountUiState(
            user = user,
            username = values.username,
            email = values.email,
            currentPassword = values.currentPassword,
            newPassword = values.newPassword,
            confirmPassword = values.confirmPassword,
            busy = extra.busy,
            message = extra.message,
            messageIsError = extra.messageIsError,
            showPasswords = extra.showPasswords,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EditAccountUiState(),
    )

    fun updateUsername(value: String) = form.update { it.copy(username = value) }
    fun updateEmail(value: String) = form.update { it.copy(email = value) }
    fun updateCurrentPassword(value: String) = form.update { it.copy(currentPassword = value) }
    fun updateNewPassword(value: String) = form.update { it.copy(newPassword = value) }
    fun updateConfirmPassword(value: String) = form.update { it.copy(confirmPassword = value) }
    fun togglePasswordVisibility() = extras.update { it.copy(showPasswords = !it.showPasswords) }
    fun clearMessage() = extras.update { it.copy(message = null) }

    fun saveProfile() {
        val current = state.value
        val user = current.user ?: return
        if (extras.value.busy) return
        viewModelScope.launch {
            extras.update { it.copy(busy = true, message = null) }
            val result = authRepository.updateProfile(user.id, current.username, current.email)
            extras.update {
                it.copy(
                    busy = false,
                    message = if (result.success) "PROFILE_UPDATED" else result.message,
                    messageIsError = !result.success,
                )
            }
        }
    }

    fun changePassword() {
        val current = state.value
        val user = current.user ?: return
        if (extras.value.busy) return
        if (current.newPassword != current.confirmPassword) {
            extras.update { it.copy(message = "PASSWORD_MISMATCH", messageIsError = true) }
            return
        }
        viewModelScope.launch {
            extras.update { it.copy(busy = true, message = null) }
            val result = authRepository.changePassword(
                userId = user.id,
                currentPassword = current.currentPassword,
                newPassword = current.newPassword,
                confirmPassword = current.confirmPassword,
            )
            extras.update {
                it.copy(
                    busy = false,
                    message = if (result.success) "PASSWORD_UPDATED" else result.message,
                    messageIsError = !result.success,
                )
            }
            if (result.success) {
                form.update {
                    it.copy(currentPassword = "", newPassword = "", confirmPassword = "")
                }
            }
        }
    }
}

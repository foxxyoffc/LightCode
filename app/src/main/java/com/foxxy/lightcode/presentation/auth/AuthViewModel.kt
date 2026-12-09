package com.foxxy.lightcode.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.BuildConfig
import com.foxxy.lightcode.core.security.DebugDemoAccount
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.domain.model.RegistrationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { LOGIN, REGISTER, RECOVERY }

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val identifier: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val recoveryCode: String = "",
    val loading: Boolean = false,
    val errorCode: String? = null,
    val registration: RegistrationResult? = null,
    val pendingUserId: String? = null,
    val recoverySuccess: Boolean = false,
    val showPassword: Boolean = false,
    val demoAvailable: Boolean = BuildConfig.DEBUG,
)

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun setMode(mode: AuthMode) {
        _state.update {
            it.copy(
                mode = mode,
                errorCode = null,
                registration = null,
                pendingUserId = null,
                recoverySuccess = false,
                password = "",
                confirmPassword = "",
                recoveryCode = "",
            )
        }
    }

    fun updateIdentifier(value: String) = _state.update { it.copy(identifier = value, errorCode = null) }
    fun updateUsername(value: String) = _state.update { it.copy(username = value, errorCode = null) }
    fun updateEmail(value: String) = _state.update { it.copy(email = value, errorCode = null) }
    fun updatePassword(value: String) = _state.update { it.copy(password = value, errorCode = null) }
    fun updateConfirmPassword(value: String) = _state.update { it.copy(confirmPassword = value, errorCode = null) }
    fun updateRecoveryCode(value: String) = _state.update { it.copy(recoveryCode = value, errorCode = null) }
    fun togglePasswordVisibility() = _state.update { it.copy(showPassword = !it.showPassword) }
    fun clearError() = _state.update { it.copy(errorCode = null) }

    fun login() {
        val current = _state.value
        if (current.loading) return
        _state.update { it.copy(loading = true, errorCode = null) }
        viewModelScope.launch {
            val result = authRepository.login(current.identifier, current.password, rememberMe = true)
            _state.update {
                it.copy(
                    loading = false,
                    errorCode = result.message.takeIf { !result.success },
                )
            }
        }
    }

    fun loginDemo() {
        if (!BuildConfig.DEBUG) return
        _state.update {
            it.copy(
                mode = AuthMode.LOGIN,
                identifier = DebugDemoAccount.USERNAME,
                password = DebugDemoAccount.PASSWORD,
                loading = true,
                errorCode = null,
            )
        }
        viewModelScope.launch {
            authRepository.ensureDebugDeveloperAccount()
            val result = authRepository.login(
                DebugDemoAccount.USERNAME,
                DebugDemoAccount.PASSWORD,
                rememberMe = true,
            )
            _state.update {
                it.copy(
                    loading = false,
                    errorCode = result.message.takeIf { !result.success },
                )
            }
        }
    }

    fun register() {
        val current = _state.value
        if (current.loading) return
        _state.update { it.copy(loading = true, errorCode = null) }
        viewModelScope.launch {
            val result = authRepository.register(
                username = current.username,
                email = current.email,
                password = current.password,
                confirmPassword = current.confirmPassword,
            )
            _state.update {
                it.copy(
                    loading = false,
                    errorCode = result.error,
                    registration = result.takeIf { it.success },
                    pendingUserId = result.userId.takeIf { result.success },
                )
            }
        }
    }

    fun confirmRegistration() {
        val userId = _state.value.pendingUserId ?: return
        viewModelScope.launch {
            authRepository.startSession(userId, rememberMe = true)
            _state.update { it.copy(pendingUserId = null, registration = null) }
        }
    }

    fun recover() {
        val current = _state.value
        if (current.loading) return
        _state.update { it.copy(loading = true, errorCode = null) }
        viewModelScope.launch {
            val result = authRepository.recover(
                username = current.username,
                recoveryCode = current.recoveryCode,
                newPassword = current.password,
                confirmPassword = current.confirmPassword,
            )
            if (result.success && result.user != null) {
                authRepository.startSession(result.user.id, rememberMe = true)
                _state.update { it.copy(loading = false, recoverySuccess = true) }
            } else {
                _state.update { it.copy(loading = false, errorCode = result.message) }
            }
        }
    }
}

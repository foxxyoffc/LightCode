package com.foxxy.lightcode.presentation.developer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.DeveloperRepository
import com.foxxy.lightcode.data.repository.DeveloperStats
import com.foxxy.lightcode.data.repository.RoleVerification
import com.foxxy.lightcode.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeveloperUiState(
    val user: User? = null,
    val users: List<User> = emptyList(),
    val stats: DeveloperStats? = null,
    val verification: RoleVerification? = null,
    val diagnostics: String = "",
    val busy: Boolean = false,
    val message: String? = null,
    val backendConfigured: Boolean = false,
    val backendStatus: String = "",
    val remoteAvailable: Boolean = false,
)

private data class DeveloperExtras(
    val stats: DeveloperStats? = null,
    val verification: RoleVerification? = null,
    val diagnostics: String = "",
    val busy: Boolean = false,
    val message: String? = null,
)

class DeveloperViewModel(
    private val authRepository: AuthRepository,
    private val developerRepository: DeveloperRepository,
) : ViewModel() {

    private val extras = MutableStateFlow(DeveloperExtras())

    val state: StateFlow<DeveloperUiState> = combine(
        authRepository.session,
        developerRepository.localUsers(),
        extras,
    ) { user, users, extra ->
        DeveloperUiState(
            user = user,
            users = users,
            stats = extra.stats,
            verification = extra.verification,
            diagnostics = extra.diagnostics,
            busy = extra.busy,
            message = extra.message,
            backendConfigured = developerRepository.backendConfigured,
            backendStatus = developerRepository.backendStatus,
            remoteAvailable = developerRepository.remoteAvailable,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DeveloperUiState(
            backendConfigured = developerRepository.backendConfigured,
            backendStatus = developerRepository.backendStatus,
            remoteAvailable = developerRepository.remoteAvailable,
        ),
    )

    init {
        loadStats()
        viewModelScope.launch {
            authRepository.session.collect { user ->
                if (user == null) {
                    extras.update { it.copy(verification = null) }
                } else {
                    val verification = developerRepository.verifyDeveloperRole(user)
                    extras.update { it.copy(verification = verification) }
                }
            }
        }
    }

    fun loadStats() {
        viewModelScope.launch {
            val stats = developerRepository.stats()
            val diagnostics = developerRepository.diagnostics()
            extras.update { it.copy(stats = stats, diagnostics = diagnostics) }
        }
    }

    fun resetProgress(userId: String) {
        if (extras.value.busy) return
        viewModelScope.launch {
            extras.update { it.copy(busy = true, message = null) }
            developerRepository.resetUserProgress(userId)
            val stats = developerRepository.stats()
            extras.update {
                it.copy(busy = false, stats = stats, message = "PROGRESS_RESET")
            }
        }
    }

    fun clearNotifications(userId: String) {
        if (extras.value.busy) return
        viewModelScope.launch {
            extras.update { it.copy(busy = true, message = null) }
            developerRepository.clearNotifications(userId)
            extras.update { it.copy(busy = false, message = "NOTIFICATIONS_CLEARED") }
        }
    }

    fun clearMessage() = extras.update { it.copy(message = null) }
}

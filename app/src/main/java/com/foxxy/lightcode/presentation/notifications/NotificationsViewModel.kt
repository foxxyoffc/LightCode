package com.foxxy.lightcode.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.NotificationRepository
import com.foxxy.lightcode.domain.model.AppNotification
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotificationsUiState(
    val loading: Boolean = true,
    val notifications: List<AppNotification> = emptyList(),
) {
    val unreadCount: Int get() = notifications.count { !it.isRead }
}

class NotificationsViewModel(
    private val authRepository: AuthRepository,
    private val notificationRepository: NotificationRepository,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<NotificationsUiState> = authRepository.session.flatMapLatest { user ->
        if (user == null) {
            flowOf(NotificationsUiState(loading = false))
        } else {
            notificationRepository.notifications(user.id).map {
                NotificationsUiState(loading = false, notifications = it)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotificationsUiState(),
    )

    fun markRead(id: Long) {
        viewModelScope.launch {
            val user = authRepository.currentUser() ?: return@launch
            notificationRepository.markRead(user.id, id)
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            val user = authRepository.currentUser() ?: return@launch
            notificationRepository.markAllRead(user.id)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            val user = authRepository.currentUser() ?: return@launch
            notificationRepository.clear(user.id)
        }
    }
}

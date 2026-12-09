package com.foxxy.lightcode.presentation.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.prefs.SettingsStore
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.domain.model.AppSettings
import com.foxxy.lightcode.domain.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RootState(
    val loading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val user: User? = null,
)

class RootViewModel(
    private val settingsStore: SettingsStore,
    private val authRepository: AuthRepository,
) : ViewModel() {

    val state: StateFlow<RootState> = combine(
        settingsStore.settings,
        authRepository.session,
    ) { settings, user ->
        RootState(loading = false, settings = settings, user = user)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RootState(),
    )

    fun completeOnboarding() {
        viewModelScope.launch { settingsStore.setOnboardingSeen(true) }
    }

    fun setLanguage(tag: String) {
        viewModelScope.launch { settingsStore.setLanguageTag(tag) }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}

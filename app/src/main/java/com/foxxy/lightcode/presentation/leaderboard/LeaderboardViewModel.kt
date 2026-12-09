package com.foxxy.lightcode.presentation.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.prefs.SettingsStore
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.LeaderboardRepository
import com.foxxy.lightcode.domain.model.LeaderboardEntry
import com.foxxy.lightcode.domain.model.LeaderboardScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LeaderboardUiState(
    val loading: Boolean = true,
    val scope: LeaderboardScope = LeaderboardScope.GLOBAL,
    val entries: List<LeaderboardEntry> = emptyList(),
    val currentUserId: String? = null,
    val localOnly: Boolean = true,
    val remoteAvailable: Boolean = false,
)

class LeaderboardViewModel(
    authRepository: AuthRepository,
    settingsStore: SettingsStore,
    private val leaderboardRepository: LeaderboardRepository,
) : ViewModel() {

    private val scope = MutableStateFlow(LeaderboardScope.GLOBAL)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val base = combine(authRepository.session, settingsStore.settings, scope) { user, settings, selected ->
        Triple(user, settings.languageTag, selected)
    }.flatMapLatest { (user, languageTag, selected) ->
        if (user == null) {
            flowOf(LeaderboardUiState(loading = false, scope = selected))
        } else {
            leaderboardRepository.leaderboard(
                currentUserId = user.id,
                scope = selected,
                languageTag = languageTag,
            ).map { entries ->
                LeaderboardUiState(
                    loading = false,
                    scope = selected,
                    entries = entries,
                    currentUserId = user.id,
                    localOnly = !leaderboardRepository.isRemoteAvailable,
                    remoteAvailable = leaderboardRepository.isRemoteAvailable,
                )
            }
        }
    }

    val state: StateFlow<LeaderboardUiState> = base.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LeaderboardUiState(),
    )

    fun setScope(value: LeaderboardScope) {
        if (value == LeaderboardScope.TRACK || value == LeaderboardScope.LANGUAGE) return
        scope.value = value
    }
}

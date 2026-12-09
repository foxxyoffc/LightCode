package com.foxxy.lightcode.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.data.prefs.SettingsStore
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.DashboardRepository
import com.foxxy.lightcode.domain.model.DashboardData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val dashboard: DashboardData? = null,
)

class HomeViewModel(
    authRepository: AuthRepository,
    settingsStore: SettingsStore,
    dashboardRepository: DashboardRepository,
    private val refreshBus: DataRefreshBus,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HomeUiState> = combine(
        authRepository.session,
        settingsStore.settings,
    ) { user, settings -> user to settings.languageTag }
        .flatMapLatest { (user, languageTag) ->
            if (user == null) {
                flowOf(HomeUiState(loading = false))
            } else {
                dashboardRepository.dashboard(user.id, languageTag)
                    .map { HomeUiState(loading = false, dashboard = it) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    fun refresh() = refreshBus.refresh()
}

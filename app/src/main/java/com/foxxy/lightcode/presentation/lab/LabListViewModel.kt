package com.foxxy.lightcode.presentation.lab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.LabRepository
import com.foxxy.lightcode.data.repository.LabStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LabListUiState(
    val loading: Boolean = true,
    val statuses: List<LabStatus> = emptyList(),
) {
    val completed: Int get() = statuses.count { it.completed }
}

class LabListViewModel(
    authRepository: AuthRepository,
    labRepository: LabRepository,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<LabListUiState> = authRepository.session.flatMapLatest { user ->
        if (user == null) flowOf(LabListUiState(loading = false))
        else labRepository.statuses(user.id).map { LabListUiState(loading = false, statuses = it) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LabListUiState(),
    )
}

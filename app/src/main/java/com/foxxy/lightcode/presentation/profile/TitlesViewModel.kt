package com.foxxy.lightcode.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.RewardsRepository
import com.foxxy.lightcode.domain.model.UserTitle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TitlesUiState(
    val loading: Boolean = true,
    val titles: List<UserTitle> = emptyList(),
    val busy: Boolean = false,
    val message: String? = null,
) {
    val equipped: UserTitle? get() = titles.firstOrNull { it.equipped }
}

class TitlesViewModel(
    private val authRepository: AuthRepository,
    private val rewardsRepository: RewardsRepository,
) : ViewModel() {

    private val extras = MutableStateFlow(TitlesUiState(loading = false))

    @OptIn(ExperimentalCoroutinesApi::class)
    private val base = authRepository.session.flatMapLatest { user ->
        if (user == null) flowOf(TitlesUiState(loading = false))
        else rewardsRepository.earnedTitles(user.id).map { TitlesUiState(loading = false, titles = it) }
    }

    val state: StateFlow<TitlesUiState> = combine(base, extras) { value, extra ->
        value.copy(busy = extra.busy, message = extra.message)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TitlesUiState(),
    )

    fun toggle(title: UserTitle) {
        if (extras.value.busy) return
        viewModelScope.launch {
            val user = authRepository.currentUser() ?: return@launch
            extras.update { it.copy(busy = true, message = null) }
            if (title.equipped) rewardsRepository.unequipTitle(user.id)
            else rewardsRepository.equipTitle(user.id, title.title.id)
            extras.update {
                it.copy(busy = false, message = if (title.equipped) "TITLE_UNEQUIPPED" else "TITLE_EQUIPPED")
            }
        }
    }

    fun clearMessage() = extras.update { it.copy(message = null) }
}

package com.foxxy.lightcode.presentation.quest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.RewardsRepository
import com.foxxy.lightcode.domain.model.QuestCategory
import com.foxxy.lightcode.domain.model.QuestProgress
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

data class QuestUiState(
    val loading: Boolean = true,
    val quests: List<QuestProgress> = emptyList(),
    val category: QuestCategory = QuestCategory.DAILY,
    val claimingId: String? = null,
    val message: String? = null,
    val messageIsError: Boolean = false,
) {
    val visible: List<QuestProgress>
        get() = quests.filter { it.quest.category == category }

    val claimableCount: Int
        get() = quests.count { it.completed && !it.claimed }

    val totalClaimed: Int
        get() = quests.count { it.claimed }
}

private data class QuestExtras(
    val category: QuestCategory = QuestCategory.DAILY,
    val claimingId: String? = null,
    val message: String? = null,
    val messageIsError: Boolean = false,
)

class QuestViewModel(
    private val authRepository: AuthRepository,
    private val rewardsRepository: RewardsRepository,
) : ViewModel() {

    private val extras = MutableStateFlow(QuestExtras())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val base = authRepository.session.flatMapLatest { user ->
        if (user == null) {
            flowOf(QuestUiState(loading = false))
        } else {
            rewardsRepository.quests(user.id).map { quests ->
                QuestUiState(loading = false, quests = quests)
            }
        }
    }

    val state: StateFlow<QuestUiState> = combine(base, extras) { value, extra ->
        value.copy(
            category = extra.category,
            claimingId = extra.claimingId,
            message = extra.message,
            messageIsError = extra.messageIsError,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuestUiState(),
    )

    fun setCategory(category: QuestCategory) = extras.update {
        it.copy(category = category, message = null)
    }

    fun claim(questId: String) {
        if (extras.value.claimingId != null) return
        viewModelScope.launch {
            val user = authRepository.currentUser() ?: return@launch
            extras.update { it.copy(claimingId = questId, message = null) }
            val result = rewardsRepository.claimQuest(user.id, questId)
            extras.update {
                it.copy(
                    claimingId = null,
                    message = if (result.success) "QUEST_CLAIMED" else result.message,
                    messageIsError = !result.success,
                )
            }
        }
    }

    fun clearMessage() = extras.update { it.copy(message = null) }
}

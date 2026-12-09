package com.foxxy.lightcode.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.content.AchievementCatalog
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.RewardsRepository
import com.foxxy.lightcode.domain.model.Achievement
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class AchievementRow(
    val achievement: Achievement,
    val earnedAt: Long?,
) {
    val earned: Boolean get() = earnedAt != null
}

data class AchievementsUiState(
    val loading: Boolean = true,
    val rows: List<AchievementRow> = emptyList(),
) {
    val earnedCount: Int get() = rows.count { it.earned }
}

class AchievementsViewModel(
    authRepository: AuthRepository,
    rewardsRepository: RewardsRepository,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<AchievementsUiState> = authRepository.session.flatMapLatest { user ->
        if (user == null) {
            flowOf(AchievementsUiState(loading = false))
        } else {
            rewardsRepository.earnedAchievements(user.id).map { earned ->
                val byId = earned.associateBy { it.achievement.id }
                AchievementsUiState(
                    loading = false,
                    rows = AchievementCatalog.all.map { achievement ->
                        AchievementRow(achievement, byId[achievement.id]?.earnedAt)
                    }.sortedWith(compareByDescending<AchievementRow> { it.earned }.thenBy { it.achievement.rarity.ordinal }),
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AchievementsUiState(),
    )
}

package com.foxxy.lightcode.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.local.LabDao
import com.foxxy.lightcode.data.local.LogicDao
import com.foxxy.lightcode.data.local.ProgressDao
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.RewardsRepository
import com.foxxy.lightcode.domain.model.User
import com.foxxy.lightcode.domain.model.UserTitle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ProfileUiState(
    val loading: Boolean = true,
    val user: User? = null,
    val activeTitle: UserTitle? = null,
    val titleCount: Int = 0,
    val achievementCount: Int = 0,
    val completedLevels: Int = 0,
    val startedTracks: Int = 0,
    val labCount: Int = 0,
    val logicBest: Int = 0,
    val perfectScores: Int = 0,
)

class ProfileViewModel(
    authRepository: AuthRepository,
    rewardsRepository: RewardsRepository,
    progressDao: ProgressDao,
    labDao: LabDao,
    logicDao: LogicDao,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ProfileUiState> = authRepository.session.flatMapLatest { user ->
        if (user == null) {
            flowOf(ProfileUiState(loading = false))
        } else {
            combine(
                rewardsRepository.earnedTitles(user.id),
                rewardsRepository.earnedAchievements(user.id),
                progressDao.observeForUser(user.id),
                labDao.observeForUser(user.id),
                logicDao.observeForUser(user.id),
            ) { titles, achievements, progress, labs, logic ->
                ProfileUiState(
                    loading = false,
                    user = user,
                    activeTitle = titles.firstOrNull { it.equipped },
                    titleCount = titles.size,
                    achievementCount = achievements.size,
                    completedLevels = progress.count { it.completed },
                    startedTracks = progress.map { it.trackId }.distinct().size,
                    labCount = labs.count { it.completed },
                    logicBest = logic.maxOfOrNull { it.score } ?: 0,
                    perfectScores = progress.count { it.bestScore == 100 },
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(),
    )
}

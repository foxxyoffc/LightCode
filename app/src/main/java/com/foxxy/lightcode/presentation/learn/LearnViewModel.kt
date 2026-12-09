package com.foxxy.lightcode.presentation.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.data.content.CurriculumFactory
import com.foxxy.lightcode.data.local.ProgressDao
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.domain.model.Difficulty
import com.foxxy.lightcode.domain.model.LearningTrack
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

data class TrackCardState(
    val track: LearningTrack,
    val completedLevels: Int,
    val totalLevels: Int,
) {
    val progress: Float
        get() = if (totalLevels == 0) 0f else completedLevels.toFloat() / totalLevels
}

data class LearnUiState(
    val loading: Boolean = true,
    val tracks: List<TrackCardState> = emptyList(),
    val query: String = "",
    val difficulty: Difficulty? = null,
) {
    val filtered: List<TrackCardState>
        get() = tracks.filter { card ->
            (difficulty == null || card.track.difficulty == difficulty) &&
                (query.isBlank() || card.track.name.id.contains(query, ignoreCase = true) ||
                    card.track.name.en.contains(query, ignoreCase = true) ||
                    card.track.description.id.contains(query, ignoreCase = true) ||
                    card.track.description.en.contains(query, ignoreCase = true))
        }
}

class LearnViewModel(
    authRepository: AuthRepository,
    progressDao: ProgressDao,
    private val refreshBus: DataRefreshBus,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val difficulty = MutableStateFlow<Difficulty?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val progressState = combine(authRepository.session, refreshBus.revision) { user, _ -> user }
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(LearnUiState(loading = false))
            } else {
                progressDao.observeForUser(user.id).map { rows ->
                    val completedByTrack = rows.filter { it.completed }
                        .groupBy { it.trackId }
                        .mapValues { (_, values) -> values.map { it.levelNumber }.distinct().size }
                    LearnUiState(
                        loading = false,
                        tracks = CurriculumFactory.allTracks().map { track ->
                            TrackCardState(
                                track = track,
                                completedLevels = completedByTrack[track.id] ?: 0,
                                totalLevels = track.totalLevels,
                            )
                        },
                    )
                }
            }
        }

    val state: StateFlow<LearnUiState> = combine(
        progressState,
        query,
        difficulty,
    ) { base, queryValue, difficultyValue ->
        base.copy(query = queryValue, difficulty = difficultyValue)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearnUiState(),
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun setDifficulty(value: Difficulty?) {
        difficulty.value = value
    }

    fun refresh() {
        viewModelScope.launch { refreshBus.refresh() }
    }
}

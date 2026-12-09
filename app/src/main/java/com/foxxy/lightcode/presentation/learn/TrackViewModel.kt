package com.foxxy.lightcode.presentation.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.data.content.CurriculumFactory
import com.foxxy.lightcode.data.prefs.SettingsStore
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.LearningRepository
import com.foxxy.lightcode.domain.model.LearningTrack
import com.foxxy.lightcode.domain.model.TrackProgress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TrackUiState(
    val loading: Boolean = true,
    val track: LearningTrack? = null,
    val languageId: String = "",
    val progress: TrackProgress? = null,
    val error: String? = null,
)

class TrackViewModel(
    private val trackId: String,
    private val settingsStore: SettingsStore,
    authRepository: AuthRepository,
    learningRepository: LearningRepository,
    private val refreshBus: DataRefreshBus,
) : ViewModel() {

    private val selectedLanguage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            settingsStore.trackLanguage(trackId).collect { stored ->
                if (stored != null) selectedLanguage.value = stored
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<TrackUiState> = combine(
        authRepository.session,
        selectedLanguage,
    ) { user, language -> user to language }
        .flatMapLatest { (user, language) ->
            val languageId = language ?: CurriculumFactory.defaultLanguageId(trackId)
            val track = CurriculumFactory.track(trackId, languageId)
            if (track == null) {
                flowOf(TrackUiState(loading = false, error = "TRACK_NOT_FOUND"))
            } else if (user == null) {
                flowOf(TrackUiState(loading = false, track = track, languageId = languageId))
            } else {
                learningRepository.trackProgress(
                    userId = user.id,
                    trackId = trackId,
                    languageId = languageId,
                    totalLevels = track.totalLevels,
                ).map { progress ->
                    TrackUiState(
                        loading = false,
                        track = track,
                        languageId = languageId,
                        progress = progress,
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrackUiState(),
        )

    fun selectLanguage(languageId: String) {
        val languages = CurriculumFactory.languages(trackId)
        if (languages.none { it.id == languageId }) return
        selectedLanguage.value = languageId
        viewModelScope.launch { settingsStore.setTrackLanguage(trackId, languageId) }
    }

    fun refresh() = refreshBus.refresh()
}

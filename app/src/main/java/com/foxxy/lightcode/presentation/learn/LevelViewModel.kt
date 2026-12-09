package com.foxxy.lightcode.presentation.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.content.CurriculumFactory
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.LearningRepository
import com.foxxy.lightcode.domain.logic.RubricScore
import com.foxxy.lightcode.domain.logic.RubricScorer
import com.foxxy.lightcode.domain.model.CourseLanguage
import com.foxxy.lightcode.domain.model.Exercise
import com.foxxy.lightcode.domain.model.LevelCompletion
import com.foxxy.lightcode.domain.model.LearningLevel
import com.foxxy.lightcode.domain.model.LearningTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LevelUiState(
    val loading: Boolean = true,
    val track: LearningTrack? = null,
    val language: CourseLanguage? = null,
    val level: LearningLevel? = null,
    val exerciseIndex: Int = 0,
    val selectedOption: Int? = null,
    val revealed: Map<Int, Int> = emptyMap(),
    val showHint: Boolean = false,
    val submitting: Boolean = false,
    val completion: LevelCompletion? = null,
    val projectResponse: String = "",
    val projectScore: RubricScore? = null,
    val error: String? = null,
) {
    val currentExercise: Exercise?
        get() = level?.exercises?.getOrNull(exerciseIndex)

    val correctCount: Int
        get() = revealed.count { (index, selected) ->
            level?.exercises?.getOrNull(index)?.correctIndex == selected
        }

    val totalExercises: Int get() = level?.exercises?.size ?: 0

    val currentAnswered: Boolean
        get() = revealed.containsKey(exerciseIndex)

    val allAnswered: Boolean
        get() = totalExercises > 0 && revealed.size == totalExercises

    val isLastExercise: Boolean
        get() = exerciseIndex >= totalExercises - 1

    val computedScore: Int
        get() = if (totalExercises == 0) 100
        else (correctCount.toFloat() / totalExercises * 100f).toInt().coerceIn(0, 100)
}

class LevelViewModel(
    trackId: String,
    languageId: String,
    levelNumber: Int,
    private val authRepository: AuthRepository,
    private val learningRepository: LearningRepository,
) : ViewModel() {

    private val track = CurriculumFactory.track(trackId, languageId)
    private val language = track?.languages?.firstOrNull { it.id == languageId } ?: track?.defaultLanguage
    private val level = track?.levels?.firstOrNull { it.number == levelNumber }

    private val _state = MutableStateFlow(
        LevelUiState(
            loading = false,
            track = track,
            language = language,
            level = level,
            error = when {
                track == null -> "TRACK_NOT_FOUND"
                level == null -> "LEVEL_NOT_FOUND"
                else -> null
            },
        ),
    )
    val state: StateFlow<LevelUiState> = _state.asStateFlow()

    fun selectOption(index: Int) {
        _state.update { current ->
            if (current.currentAnswered) current
            else current.copy(selectedOption = index, showHint = false)
        }
    }

    fun checkAnswer() {
        _state.update { current ->
            val selected = current.selectedOption ?: return@update current
            if (current.currentAnswered) return@update current
            current.copy(revealed = current.revealed + (current.exerciseIndex to selected))
        }
    }

    fun nextExercise() {
        _state.update { current ->
            if (!current.currentAnswered) return@update current
            if (current.isLastExercise) current
            else current.copy(
                exerciseIndex = current.exerciseIndex + 1,
                selectedOption = null,
                showHint = false,
            )
        }
        val current = _state.value
        if (current.isLastExercise && current.currentAnswered && current.allAnswered) {
            finishLesson()
        }
    }

    fun finishLesson() {
        val current = _state.value
        val level = current.level ?: return
        val track = current.track ?: return
        val language = current.language ?: return
        if (current.submitting || current.completion != null) return
        if (level.exercises.isNotEmpty() && !current.allAnswered) {
            _state.update { it.copy(error = "ANSWER_ALL") }
            return
        }
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                _state.update { it.copy(submitting = false, error = "SESSION_EXPIRED") }
                return@launch
            }
            val result = learningRepository.completeLevel(
                userId = user.id,
                track = track,
                languageId = language.id,
                level = level,
                score = current.computedScore,
            )
            _state.update {
                it.copy(
                    submitting = false,
                    completion = result,
                )
            }
        }
    }

    fun toggleHint() = _state.update { it.copy(showHint = !it.showHint) }

    fun updateProjectResponse(value: String) = _state.update {
        it.copy(projectResponse = value, error = null)
    }

    fun submitProject() {
        val current = _state.value
        val level = current.level ?: return
        val track = current.track ?: return
        val language = current.language ?: return
        val project = level.project ?: return
        if (current.submitting || current.completion != null) return
        if (current.projectResponse.trim().length < project.minimumResponseLength) {
            _state.update { it.copy(error = "PROJECT_TOO_SHORT") }
            return
        }
        val score = RubricScorer.score(
            response = current.projectResponse,
            rubric = project.rubric,
            passScore = 70,
            minimumLength = project.minimumResponseLength,
        )
        _state.update { it.copy(submitting = true, projectScore = score, error = null) }
        viewModelScope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                _state.update { it.copy(submitting = false, error = "SESSION_EXPIRED") }
                return@launch
            }
            val result = learningRepository.submitProject(
                userId = user.id,
                track = track,
                languageId = language.id,
                level = level,
                score = score.score,
                passed = score.passed,
            )
            _state.update {
                it.copy(
                    submitting = false,
                    completion = result,
                )
            }
        }
    }

    fun retry() {
        _state.update {
            it.copy(
                exerciseIndex = 0,
                selectedOption = null,
                revealed = emptyMap(),
                showHint = false,
                submitting = false,
                completion = null,
                projectScore = null,
                error = null,
            )
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }
}

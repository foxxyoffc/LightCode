package com.foxxy.lightcode.presentation.exam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.content.CurriculumFactory
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.ExamOutcome
import com.foxxy.lightcode.data.repository.LearningRepository
import com.foxxy.lightcode.domain.logic.RubricScore
import com.foxxy.lightcode.domain.logic.RubricScorer
import com.foxxy.lightcode.domain.model.CourseLanguage
import com.foxxy.lightcode.domain.model.ExamType
import com.foxxy.lightcode.domain.model.Exercise
import com.foxxy.lightcode.domain.model.LearningTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExamUiState(
    val loading: Boolean = true,
    val track: LearningTrack? = null,
    val language: CourseLanguage? = null,
    val type: ExamType = ExamType.ACADEMIC,
    val questions: List<Exercise> = emptyList(),
    val index: Int = 0,
    val selectedOption: Int? = null,
    val revealed: Map<Int, Int> = emptyMap(),
    val submitting: Boolean = false,
    val outcome: ExamOutcome? = null,
    val practicalResponse: String = "",
    val practicalScore: RubricScore? = null,
    val error: String? = null,
) {
    val currentQuestion: Exercise?
        get() = questions.getOrNull(index)

    val currentAnswered: Boolean
        get() = revealed.containsKey(index)

    val allAnswered: Boolean
        get() = questions.isNotEmpty() && revealed.size == questions.size

    val correctCount: Int
        get() = revealed.count { (questionIndex, answer) ->
            questions.getOrNull(questionIndex)?.correctIndex == answer
        }

    val computedScore: Int
        get() = if (questions.isEmpty()) 0
        else (correctCount.toFloat() / questions.size * 100f).toInt().coerceIn(0, 100)

    val isLastQuestion: Boolean
        get() = index >= questions.lastIndex
}

class ExamViewModel(
    trackId: String,
    languageId: String,
    type: ExamType,
    private val authRepository: AuthRepository,
    private val learningRepository: LearningRepository,
) : ViewModel() {

    private val track = CurriculumFactory.track(trackId, languageId)
    private val language = track?.languages?.firstOrNull { it.id == languageId } ?: track?.defaultLanguage
    private val questions = if (type == ExamType.ACADEMIC) {
        track?.academicExam?.questions.orEmpty()
    } else emptyList()

    private val _state = MutableStateFlow(
        ExamUiState(
            loading = false,
            track = track,
            language = language,
            type = type,
            questions = questions,
            error = if (track == null) "TRACK_NOT_FOUND" else null,
        ),
    )
    val state: StateFlow<ExamUiState> = _state.asStateFlow()

    fun selectOption(index: Int) = _state.update { current ->
        if (current.currentAnswered) current else current.copy(selectedOption = index)
    }

    fun checkAnswer() = _state.update { current ->
        val selected = current.selectedOption ?: return@update current
        if (current.currentAnswered) return@update current
        current.copy(revealed = current.revealed + (current.index to selected))
    }

    fun nextQuestion() {
        _state.update { current ->
            if (!current.currentAnswered || current.isLastQuestion) current
            else current.copy(index = current.index + 1, selectedOption = null)
        }
    }

    fun submitAcademic() {
        val current = _state.value
        val track = current.track ?: return
        val language = current.language ?: return
        if (current.submitting || current.outcome != null) return
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                _state.update { it.copy(submitting = false, error = "SESSION_EXPIRED") }
                return@launch
            }
            val outcome = learningRepository.completeExam(
                userId = user.id,
                track = track,
                languageId = language.id,
                type = ExamType.ACADEMIC,
                score = current.computedScore,
            )
            _state.update { it.copy(submitting = false, outcome = outcome) }
        }
    }

    fun updatePracticalResponse(value: String) = _state.update {
        it.copy(practicalResponse = value, error = null)
    }

    fun submitPractical() {
        val current = _state.value
        val track = current.track ?: return
        val language = current.language ?: return
        if (current.submitting || current.outcome != null) return
        if (current.practicalResponse.trim().length < 80) {
            _state.update { it.copy(error = "PRACTICAL_TOO_SHORT") }
            return
        }
        val score = RubricScorer.score(
            response = current.practicalResponse,
            rubric = track.practicalExam.rubric,
            passScore = track.practicalExam.passScore,
        )
        _state.update { it.copy(submitting = true, practicalScore = score, error = null) }
        viewModelScope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                _state.update { it.copy(submitting = false, error = "SESSION_EXPIRED") }
                return@launch
            }
            val outcome = learningRepository.completeExam(
                userId = user.id,
                track = track,
                languageId = language.id,
                type = ExamType.PRACTICAL,
                score = score.score,
            )
            _state.update { it.copy(submitting = false, outcome = outcome) }
        }
    }

    fun retry() = _state.update {
        it.copy(
            index = 0,
            selectedOption = null,
            revealed = emptyMap(),
            submitting = false,
            outcome = null,
            practicalScore = null,
            error = null,
        )
    }

    fun clearError() = _state.update { it.copy(error = null) }
}

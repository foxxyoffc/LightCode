package com.foxxy.lightcode.presentation.logic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.LogicOutcome
import com.foxxy.lightcode.data.repository.LogicRepository
import com.foxxy.lightcode.domain.model.LogicQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LogicUiState(
    val questions: List<LogicQuestion> = emptyList(),
    val index: Int = 0,
    val answers: Map<Int, Int> = emptyMap(),
    val selected: Int? = null,
    val started: Boolean = false,
    val startedAt: Long = 0L,
    val submitting: Boolean = false,
    val outcome: LogicOutcome? = null,
    val error: String? = null,
) {
    val current: LogicQuestion? get() = questions.getOrNull(index)
    val allAnswered: Boolean get() = questions.isNotEmpty() && answers.size == questions.size
    val answeredCount: Int get() = answers.size
    val progress: Float get() = if (questions.isEmpty()) 0f else (index + 1f) / questions.size
}

class LogicViewModel(
    private val authRepository: AuthRepository,
    private val logicRepository: LogicRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LogicUiState())
    val state: StateFlow<LogicUiState> = _state.asStateFlow()

    fun start() {
        val questions = logicRepository.draw((System.currentTimeMillis() / 1000L).toInt())
        _state.value = LogicUiState(
            questions = questions,
            started = true,
            startedAt = System.currentTimeMillis(),
        )
    }

    fun select(index: Int) = _state.update {
        if (it.outcome != null) it else it.copy(selected = index, error = null)
    }

    fun next() {
        _state.update { current ->
            val selected = current.selected
            if (selected == null) return@update current.copy(error = "ANSWER_REQUIRED")
            val answers = current.answers + (current.index to selected)
            if (current.index >= current.questions.lastIndex) {
                current.copy(answers = answers, selected = null)
            } else {
                current.copy(answers = answers, index = current.index + 1, selected = null, error = null)
            }
        }
    }

    fun previous() = _state.update { current ->
        if (current.index == 0 || current.outcome != null) current
        else current.copy(index = current.index - 1, selected = current.answers[current.index - 1], error = null)
    }

    fun submit() {
        val current = _state.value
        if (!current.started || current.submitting || current.outcome != null) return
        val answers = if (current.selected != null && current.answers.size < current.questions.size) {
            current.answers + (current.index to current.selected)
        } else current.answers
        if (answers.size < current.questions.size) {
            _state.update { it.copy(error = "ANSWER_ALL") }
            return
        }
        _state.update { it.copy(submitting = true, answers = answers, error = null) }
        viewModelScope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                _state.update { it.copy(submitting = false, error = "SESSION_EXPIRED") }
                return@launch
            }
            val duration = ((System.currentTimeMillis() - current.startedAt) / 1000L).toInt()
            val ordered = current.questions.indices.map { answers[it] }
            val outcome = logicRepository.submit(user.id, current.questions, ordered, duration)
            _state.update { it.copy(submitting = false, outcome = outcome) }
        }
    }

    fun restart() {
        _state.value = LogicUiState()
        start()
    }

    fun clearError() = _state.update { it.copy(error = null) }
}

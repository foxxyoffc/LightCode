package com.foxxy.lightcode.domain.model

import androidx.compose.runtime.Immutable
import com.foxxy.lightcode.core.localization.LText

@Immutable
data class LogicQuestion(
    val id: Int,
    val prompt: LText,
    val options: List<LText>,
    val correctIndex: Int,
    val explanation: LText,
)

@Immutable
data class LogicAttempt(
    val id: Long,
    val score: Int,
    val correctCount: Int,
    val total: Int,
    val durationSeconds: Int,
    val createdAt: Long,
)

@Immutable
data class LogicAnswerReview(
    val question: LogicQuestion,
    val selectedIndex: Int?,
    val correct: Boolean,
)

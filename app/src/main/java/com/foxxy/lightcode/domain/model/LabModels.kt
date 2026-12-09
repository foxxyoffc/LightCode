package com.foxxy.lightcode.domain.model

import androidx.compose.runtime.Immutable
import com.foxxy.lightcode.core.localization.LText

@Immutable
data class CyberLab(
    val id: String,
    val title: LText,
    val story: LText,
    val objective: LText,
    val difficulty: Difficulty,
    val minutes: Int,
    val flag: String,
    val explanation: LText,
    val hints: List<LText>,
    val files: Map<String, String>,
    val endpoints: Map<String, String>,
    val terminalWelcome: String,
    val score: Int = 100,
)

@Immutable
data class LabAttempt(
    val labId: String,
    val completed: Boolean,
    val score: Int,
    val hintsUsed: Int,
    val completedAt: Long?,
)

@Immutable
data class LabResult(
    val success: Boolean,
    val message: String,
    val completed: Boolean,
    val score: Int,
    val xpAwarded: Int = 0,
)

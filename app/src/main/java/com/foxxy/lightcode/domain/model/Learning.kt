package com.foxxy.lightcode.domain.model

import androidx.compose.runtime.Immutable
import com.foxxy.lightcode.core.localization.LText

enum class LearningTier(val order: Int, val levelRange: IntRange) {
    FOUNDATION(1, 1..5),
    BASIC(2, 6..10),
    MEDIUM(3, 11..15),
    PRO(4, 16..20),
    MASTER(5, 21..30);

    companion object {
        fun of(level: Int): LearningTier = entries.first { level in it.levelRange }
    }
}

enum class Difficulty { BEGINNER, INTERMEDIATE, ADVANCED }

enum class TrackIcon {
    CODE, WEB, SHIELD, GAME, ANDROID, GEAR, CHART, AI, DATABASE, NETWORK
}

enum class LanguageKind { PROGRAMMING, MARKUP, STYLESHEET, QUERY, SHELL }

@Immutable
data class CourseLanguage(
    val id: String,
    val name: String,
    val kind: LanguageKind,
    val isDefault: Boolean = false,
) {
    val displayName: String
        get() = if (kind == LanguageKind.MARKUP) "$name (markup)"
        else if (kind == LanguageKind.STYLESHEET) "$name (stylesheet)"
        else name
}

@Immutable
data class TrackTitle(
    val id: String,
    val trackId: String,
    val name: LText,
    val description: LText,
    val levelRequired: Int,
    val tierOrder: Int,
    val emblemStyle: Int,
)

@Immutable
data class LessonSection(
    val title: LText,
    val body: LText,
    val code: String? = null,
)

@Immutable
data class Exercise(
    val prompt: LText,
    val options: List<LText>,
    val correctIndex: Int,
    val explanation: LText,
    val hint: LText,
)

@Immutable
data class ProjectDeliverable(
    val id: String,
    val label: LText,
)

@Immutable
data class RubricCriterion(
    val id: String,
    val label: LText,
    val keywords: List<String>,
    val weight: Int,
)

@Immutable
data class ProjectTask(
    val brief: LText,
    val deliverables: List<ProjectDeliverable>,
    val rubric: List<RubricCriterion>,
    val minimumResponseLength: Int = 120,
)

@Immutable
data class LearningLevel(
    val id: String,
    val number: Int,
    val tier: LearningTier,
    val title: LText,
    val summary: LText,
    val objective: LText,
    val sections: List<LessonSection>,
    val exercises: List<Exercise>,
    val project: ProjectTask? = null,
    val xpReward: Int,
    val estimatedMinutes: Int,
    val isEvaluation: Boolean = false,
)

@Immutable
data class AcademicExam(
    val questions: List<Exercise>,
    val passScore: Int = 80,
)

@Immutable
data class PracticalExam(
    val prompt: LText,
    val starterCode: String,
    val isCode: Boolean,
    val rubric: List<RubricCriterion>,
    val passScore: Int = 80,
)

@Immutable
data class LearningTrack(
    val id: String,
    val name: LText,
    val description: LText,
    val tagline: LText,
    val icon: TrackIcon,
    val difficulty: Difficulty,
    val estimatedHours: Int,
    val languages: List<CourseLanguage>,
    val titles: List<TrackTitle>,
    val levels: List<LearningLevel>,
    val academicExam: AcademicExam,
    val practicalExam: PracticalExam,
    val colorStart: Long,
    val colorEnd: Long,
    val masterTitleId: String,
) {
    val totalLevels: Int get() = levels.size
    val defaultLanguage: CourseLanguage get() = languages.firstOrNull { it.isDefault } ?: languages.first()
}

@Immutable
data class LevelProgress(
    val levelNumber: Int,
    val completed: Boolean,
    val bestScore: Int,
    val attempts: Int,
    val completedAt: Long?,
)

@Immutable
data class TrackProgress(
    val trackId: String,
    val languageId: String,
    val completedLevels: Int,
    val totalLevels: Int,
    val averageEvaluationScore: Float,
    val academicUnlocked: Boolean,
    val academicPassed: Boolean,
    val practicalUnlocked: Boolean,
    val practicalPassed: Boolean,
    val masterUnlocked: Boolean,
    val levelStates: Map<Int, LevelState>,
) {
    val progressFraction: Float
        get() = if (totalLevels == 0) 0f else completedLevels.toFloat() / totalLevels

    fun isUnlocked(levelNumber: Int): Boolean =
        levelStates[levelNumber]?.unlocked == true
}

@Immutable
data class LevelState(
    val levelNumber: Int,
    val completed: Boolean,
    val unlocked: Boolean,
    val bestScore: Int,
    val isEvaluation: Boolean,
    val isProject: Boolean,
)

@Immutable
data class ExamStatus(
    val academicPassed: Boolean = false,
    val practicalPassed: Boolean = false,
    val academicBest: Int = 0,
    val practicalBest: Int = 0,
)

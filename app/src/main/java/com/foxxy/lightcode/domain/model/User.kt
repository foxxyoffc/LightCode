package com.foxxy.lightcode.domain.model

import androidx.compose.runtime.Immutable

enum class AccountRole { LEARNER, DEVELOPER }
enum class AccountStatus { ACTIVE, SUSPENDED }

@Immutable
data class User(
    val id: String,
    val publicId: String,
    val username: String,
    val email: String,
    val role: AccountRole,
    val status: AccountStatus,
    val profileImage: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val currentLevel: Int,
    val totalXp: Int,
    val totalScore: Int,
    val highestScore: Int,
    val completedLessons: Int,
    val completedQuests: Int,
    val streakCount: Int,
    val longestStreak: Int,
    val lastActiveEpochDay: Long,
    val equippedTitleId: String?,
    val themePreference: AppTheme?,
    val languagePreference: String?,
    val localDemo: Boolean = false,
) {
    val initials: String
        get() = username.take(2).uppercase()

    val isDeveloper: Boolean
        get() = role == AccountRole.DEVELOPER
}

@Immutable
data class AppSettings(
    val theme: AppTheme = AppTheme.DEFAULT,
    val animationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val inAppNotificationsEnabled: Boolean = true,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val onboardingSeen: Boolean = false,
    val languageTag: String = "id",
    val sessionUserId: String? = null,
    val sessionExpiresAt: Long = 0L,
    val rememberMe: Boolean = false,
)

@Immutable
data class LevelCompletion(
    val trackId: String,
    val languageId: String,
    val levelNumber: Int,
    val score: Int,
    val passed: Boolean,
    val xpAwarded: Int,
    val newAchievementIds: List<String> = emptyList(),
    val newTitleIds: List<String> = emptyList(),
    val completedQuestIds: List<String> = emptyList(),
    val masterUnlocked: Boolean = false,
)

@Immutable
data class AuthResult(
    val success: Boolean,
    val message: String? = null,
    val username: String? = null,
    val recoveryCode: String? = null,
    val user: User? = null,
)

@Immutable
data class RegistrationResult(
    val success: Boolean,
    val userId: String? = null,
    val username: String? = null,
    val recoveryCode: String? = null,
    val error: String? = null,
)

@Immutable
data class ExamResult(
    val trackId: String,
    val languageId: String,
    val type: ExamType,
    val score: Int,
    val passed: Boolean,
    val createdAt: Long,
)

enum class ExamType { ACADEMIC, PRACTICAL }

@Immutable
data class DashboardData(
    val user: User,
    val level: Int,
    val levelProgress: Float,
    val xpInLevel: Int,
    val xpForNextLevel: Int,
    val overallProgress: Float,
    val activeTitle: TrackTitle?,
    val latestAchievement: Achievement?,
    val dailyQuests: List<QuestProgress>,
    val weeklyQuests: List<QuestProgress>,
    val continueLearning: ContinueLearning?,
    val recommendedTracks: List<LearningTrack>,
    val leaderboardPreview: List<LeaderboardEntry>,
    val notificationCount: Int,
    val streak: Int,
    val backendConfigured: Boolean,
)

@Immutable
data class ContinueLearning(
    val track: LearningTrack,
    val language: CourseLanguage,
    val level: LearningLevel,
    val progress: Float,
)

@Immutable
data class LeaderboardEntry(
    val rank: Int,
    val userId: String,
    val username: String,
    val publicId: String,
    val avatarSeed: String,
    val xp: Int,
    val score: Int,
    val activeTitle: String?,
    val isCurrentUser: Boolean = false,
    val isDeveloper: Boolean = false,
)

enum class LeaderboardScope(val storageKey: String) {
    GLOBAL("global"),
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    TRACK("track"),
    LANGUAGE("language"),
}

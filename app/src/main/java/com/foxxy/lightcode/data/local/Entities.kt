package com.foxxy.lightcode.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["usernameLower"], unique = true),
        Index(value = ["emailLower"], unique = true),
    ],
)
data class UserEntity(
    @PrimaryKey val id: String,
    val publicId: String,
    val username: String,
    val usernameLower: String,
    val email: String,
    val emailLower: String,
    val role: String,
    val status: String,
    val profileImage: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val totalXp: Int,
    val totalScore: Int,
    val highestScore: Int,
    val completedLessons: Int,
    val completedQuests: Int,
    val streakCount: Int,
    val longestStreak: Int,
    val lastActiveEpochDay: Long,
    val equippedTitleId: String?,
    val themePreference: String?,
    val languagePreference: String?,
    val localDemo: Boolean,
    val passwordHash: String,
    val recoveryHash: String,
)

@Entity(
    tableName = "progress",
    primaryKeys = ["userId", "trackId", "languageId", "levelNumber"],
    indices = [Index(value = ["userId"]), Index(value = ["userId", "trackId", "languageId"])],
)
data class ProgressEntity(
    val userId: String,
    val trackId: String,
    val languageId: String,
    val levelNumber: Int,
    val completed: Boolean,
    val bestScore: Int,
    val attempts: Int,
    val completedAt: Long?,
)

@Entity(
    tableName = "exams",
    primaryKeys = ["userId", "trackId", "languageId", "type"],
    indices = [Index(value = ["userId"])],
)
data class ExamEntity(
    val userId: String,
    val trackId: String,
    val languageId: String,
    val type: String,
    val bestScore: Int,
    val passed: Boolean,
    val attempts: Int,
    val updatedAt: Long,
)

@Entity(
    tableName = "quest_progress",
    primaryKeys = ["userId", "questId", "periodKey"],
    indices = [Index(value = ["userId"])],
)
data class QuestProgressEntity(
    val userId: String,
    val questId: String,
    val periodKey: String,
    val current: Int,
    val completed: Boolean,
    val claimed: Boolean,
    val updatedAt: Long,
)

@Entity(
    tableName = "achievements",
    primaryKeys = ["userId", "achievementId"],
    indices = [Index(value = ["userId"])],
)
data class AchievementEntity(
    val userId: String,
    val achievementId: String,
    val earnedAt: Long,
    val equipped: Boolean,
)

@Entity(
    tableName = "user_titles",
    primaryKeys = ["userId", "titleId"],
    indices = [Index(value = ["userId"])],
)
data class UserTitleEntity(
    val userId: String,
    val titleId: String,
    val trackId: String,
    val earnedAt: Long,
    val equipped: Boolean,
)

@Entity(
    tableName = "lab_attempts",
    primaryKeys = ["userId", "labId"],
    indices = [Index(value = ["userId"])],
)
data class LabAttemptEntity(
    val userId: String,
    val labId: String,
    val completed: Boolean,
    val score: Int,
    val hintsUsed: Int,
    val completedAt: Long?,
)

@Entity(
    tableName = "logic_attempts",
    indices = [Index(value = ["userId"])],
)
data class LogicAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val score: Int,
    val correctCount: Int,
    val total: Int,
    val durationSeconds: Int,
    val createdAt: Long,
)

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["userId"]), Index(value = ["userId", "isRead"])],
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val type: String,
    val referenceId: String,
    val meta: String?,
    val createdAt: Long,
    val isRead: Boolean,
    val isShown: Boolean,
)

@Entity(
    tableName = "activity_events",
    indices = [Index(value = ["userId"]), Index(value = ["userId", "createdAt"]), Index(value = ["type", "createdAt"])],
)
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val type: String,
    val value: Int,
    val createdAt: Long,
    val epochDay: Long,
    val weekKey: String,
)

data class UserXpAggregate(
    val userId: String,
    val total: Int,
)

package com.foxxy.lightcode.domain.model

import androidx.compose.runtime.Immutable
import com.foxxy.lightcode.core.localization.LText

enum class QuestCategory { DAILY, WEEKLY, LEARNING, CHALLENGE, ACHIEVEMENT, MASTER }

enum class QuestAction { LEARN, LABS, LOGIC, ACHIEVEMENTS, TITLES, TRACK_DETAIL }

@Immutable
data class Quest(
    val id: String,
    val category: QuestCategory,
    val title: LText,
    val description: LText,
    val rewardXp: Int,
    val target: Int,
    val metric: QuestMetric,
    val action: QuestAction,
    val repeatable: Boolean,
)

enum class QuestMetric {
    LESSONS_TODAY,
    XP_TODAY,
    HIGH_SCORE_TODAY,
    LESSONS_WEEK,
    XP_WEEK,
    LABS_WEEK,
    ANY_TIER_COMPLETE,
    BASIC_TIER_COMPLETE,
    MEDIUM_TIER_COMPLETE,
    LAB_COMPLETED,
    LOGIC_COMPLETED,
    LOGIC_SCORE_80,
    PERFECT_SCORES,
    ACHIEVEMENTS_EARNED,
    TITLES_EARNED,
    ACADEMIC_PASSED,
    PRACTICAL_PASSED,
    TRACK_MASTERED,
}

@Immutable
data class QuestProgress(
    val quest: Quest,
    val current: Int,
    val completed: Boolean,
    val claimed: Boolean,
    val periodKey: String,
    val progressFraction: Float,
)

enum class Rarity {
    COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, MYTHIC
}

enum class AchievementIcon {
    SPARK, CODE, TARGET, FLAME, SHIELD, BOLT, CROWN, COMPASS, TROPHY, DIAMOND, LAB, BRAIN
}

@Immutable
data class Achievement(
    val id: String,
    val name: LText,
    val description: LText,
    val requirement: LText,
    val category: LText,
    val rarity: Rarity,
    val icon: AchievementIcon,
    val metric: AchievementMetric,
    val target: Int,
)

enum class AchievementMetric {
    LESSONS_COMPLETED,
    PERFECT_SCORES,
    XP_TOTAL,
    QUEST_CLAIMS,
    LABS_COMPLETED,
    LOGIC_SCORE,
    STREAK,
    TRACKS_STARTED,
    TITLES_EARNED,
    ACHIEVEMENTS_EARNED,
    ACADEMIC_PASSED,
    PRACTICAL_PASSED,
    MASTERED_TRACKS,
    EXAM_PASSED,
}

@Immutable
data class UserAchievement(
    val achievement: Achievement,
    val earnedAt: Long,
    val equipped: Boolean,
)

@Immutable
data class UserTitle(
    val title: TrackTitle,
    val trackName: LText,
    val earnedAt: Long,
    val equipped: Boolean,
)

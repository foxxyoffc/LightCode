package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.data.content.CurriculumFactory
import com.foxxy.lightcode.data.local.NotificationDao
import com.foxxy.lightcode.data.local.ProgressDao
import com.foxxy.lightcode.data.local.ProgressEntity
import com.foxxy.lightcode.data.local.UserDao
import com.foxxy.lightcode.data.local.toDomain
import com.foxxy.lightcode.data.remote.BackendConfig
import com.foxxy.lightcode.domain.logic.LevelProgression
import com.foxxy.lightcode.domain.model.ContinueLearning
import com.foxxy.lightcode.domain.model.DashboardData
import com.foxxy.lightcode.domain.model.LearningTrack
import com.foxxy.lightcode.domain.model.LeaderboardScope
import com.foxxy.lightcode.domain.model.QuestCategory
import com.foxxy.lightcode.domain.model.TrackTitle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class DashboardRepository(
    private val userDao: UserDao,
    private val progressDao: ProgressDao,
    private val notificationDao: NotificationDao,
    private val rewardsRepository: RewardsRepository,
    private val leaderboardRepository: LeaderboardRepository,
) {

    fun dashboard(userId: String, languageTag: String = "id"): Flow<DashboardData?> = combine(
        userDao.observeById(userId),
        progressDao.observeForUser(userId),
        rewardsRepository.quests(userId),
        rewardsRepository.earnedAchievements(userId),
        notificationDao.observeUnreadCount(userId),
    ) { entity, progress, quests, achievements, unread ->
        if (entity == null) return@combine null
        val user = entity.toDomain()
        val continueLearning = findContinueLearning(progress)
        val startedTracks = progress.map { it.trackId }.toSet()
        val recommended = CurriculumFactory.allTracks()
            .filter { it.id !in startedTracks }
            .ifEmpty { CurriculumFactory.allTracks() }
            .take(3)
        val preview = leaderboardRepository.buildLeaderboard(
            currentUserId = userId,
            scope = LeaderboardScope.GLOBAL,
            languageTag = languageTag,
        ).take(5)
        DashboardData(
            user = user,
            level = user.currentLevel,
            levelProgress = LevelProgression.progressWithinLevel(user.totalXp),
            xpInLevel = LevelProgression.xpWithinLevel(user.totalXp),
            xpForNextLevel = LevelProgression.xpNeededForLevel(user.currentLevel),
            overallProgress = (progress.count { it.completed }.toFloat() / 300f).coerceIn(0f, 1f),
            activeTitle = resolveTitle(user.equippedTitleId),
            latestAchievement = achievements.firstOrNull()?.achievement,
            dailyQuests = quests.filter { it.quest.category == QuestCategory.DAILY },
            weeklyQuests = quests.filter { it.quest.category == QuestCategory.WEEKLY },
            continueLearning = continueLearning,
            recommendedTracks = recommended,
            leaderboardPreview = preview,
            notificationCount = unread,
            streak = user.streakCount,
            backendConfigured = BackendConfig.isConfigured,
        )
    }

    private suspend fun findContinueLearning(progress: List<ProgressEntity>): ContinueLearning? {
        val groups = progress.groupBy { it.trackId to it.languageId }
        val ordered = progress.filter { it.completedAt != null }
            .sortedByDescending { it.completedAt }
        for (row in ordered) {
            val key = row.trackId to row.languageId
            val completed = groups[key].orEmpty().filter { it.completed }.map { it.levelNumber }.toSet()
            val next = (1..30).firstOrNull { it !in completed } ?: continue
            val track = CurriculumFactory.track(row.trackId, row.languageId) ?: continue
            val language = track.languages.firstOrNull { it.id == row.languageId } ?: track.defaultLanguage
            val level = track.levels.firstOrNull { it.number == next } ?: continue
            return ContinueLearning(
                track = track,
                language = language,
                level = level,
                progress = completed.size.toFloat() / track.totalLevels.coerceAtLeast(1),
            )
        }
        val fallbackTrack = CurriculumFactory.allTracks().firstOrNull() ?: return null
        return ContinueLearning(
            track = fallbackTrack,
            language = fallbackTrack.defaultLanguage,
            level = fallbackTrack.levels.first(),
            progress = 0f,
        )
    }

    private fun resolveTitle(titleId: String?): TrackTitle? {
        if (titleId == null) return null
        for (trackId in CurriculumFactory.trackIds()) {
            val track = CurriculumFactory.track(trackId, CurriculumFactory.defaultLanguageId(trackId)) ?: continue
            track.titles.firstOrNull { it.id == titleId }?.let { return it }
        }
        return null
    }
}

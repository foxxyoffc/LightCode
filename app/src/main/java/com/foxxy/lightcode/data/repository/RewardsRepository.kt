package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.core.util.TimeKeys
import com.foxxy.lightcode.data.content.AchievementCatalog
import com.foxxy.lightcode.data.content.CurriculumFactory
import com.foxxy.lightcode.data.content.QuestCatalog
import com.foxxy.lightcode.data.local.AchievementDao
import com.foxxy.lightcode.data.local.ActivityDao
import com.foxxy.lightcode.data.local.ActivityEntity
import com.foxxy.lightcode.data.local.ExamDao
import com.foxxy.lightcode.data.local.LabDao
import com.foxxy.lightcode.data.local.LogicDao
import com.foxxy.lightcode.data.local.NotificationDao
import com.foxxy.lightcode.data.local.NotificationEntity
import com.foxxy.lightcode.data.local.ProgressDao
import com.foxxy.lightcode.data.local.QuestDao
import com.foxxy.lightcode.data.local.QuestProgressEntity
import com.foxxy.lightcode.data.local.TitleDao
import com.foxxy.lightcode.data.local.UserDao
import com.foxxy.lightcode.data.local.UserTitleEntity
import com.foxxy.lightcode.domain.model.Achievement
import com.foxxy.lightcode.domain.model.AchievementMetric
import com.foxxy.lightcode.domain.model.NotificationType
import com.foxxy.lightcode.domain.model.Quest
import com.foxxy.lightcode.domain.model.QuestCategory
import com.foxxy.lightcode.domain.model.QuestMetric
import com.foxxy.lightcode.domain.model.QuestProgress
import com.foxxy.lightcode.domain.model.UserAchievement
import com.foxxy.lightcode.domain.model.UserTitle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class QuestClaimResult(
    val success: Boolean,
    val xp: Int = 0,
    val message: String? = null,
    val newAchievementIds: List<String> = emptyList(),
)

class RewardsRepository(
    private val userDao: UserDao,
    private val progressDao: ProgressDao,
    private val examDao: ExamDao,
    private val questDao: QuestDao,
    private val achievementDao: AchievementDao,
    private val titleDao: TitleDao,
    private val labDao: LabDao,
    private val logicDao: LogicDao,
    private val notificationDao: NotificationDao,
    private val activityDao: ActivityDao,
    private val refreshBus: DataRefreshBus,
) {

    fun earnedAchievements(userId: String): Flow<List<UserAchievement>> =
        achievementDao.observeForUser(userId).map { rows ->
            rows.mapNotNull { row ->
                AchievementCatalog.byId(row.achievementId)?.let { achievement ->
                    UserAchievement(achievement, row.earnedAt, row.equipped)
                }
            }.sortedByDescending { it.earnedAt }
        }

    fun earnedTitles(userId: String): Flow<List<UserTitle>> =
        titleDao.observeForUser(userId).map { rows ->
            rows.mapNotNull { row ->
                val language = CurriculumFactory.defaultLanguageId(row.trackId)
                val track = CurriculumFactory.track(row.trackId, language) ?: return@mapNotNull null
                val title = track.titles.firstOrNull { it.id == row.titleId } ?: return@mapNotNull null
                UserTitle(title, track.name, row.earnedAt, row.equipped)
            }.sortedBy { it.title.tierOrder }
        }

    fun quests(userId: String): Flow<List<QuestProgress>> =
        refreshBus.revision.map { computeQuests(userId) }

    suspend fun computeQuests(userId: String): List<QuestProgress> {
        val now = System.currentTimeMillis()
        val todayStart = TimeKeys.startOfDay(now)
        val weekStart = TimeKeys.startOfWeek(now)
        val todayEvents = activityDao.since(userId, todayStart)
        val weekEvents = activityDao.since(userId, weekStart)
        val progress = progressDao.getForUser(userId)
        val groups = progress.groupBy { it.trackId to it.languageId }
        val completedByGroup = groups.mapValues { (_, rows) -> rows.filter { it.completed }.map { it.levelNumber }.toSet() }
        val logicAttempts = logicDao.getForUser(userId)
        val labsWeek = labDao.completedSince(userId, weekStart)
        val labsTotal = labDao.completedCount(userId)
        val titles = titleDao.count(userId)
        val achievements = achievementDao.count(userId)
        val academicPassed = examDao.passedCountByType(userId, "ACADEMIC")
        val practicalPassed = examDao.passedCountByType(userId, "PRACTICAL")
        val masteredTracks = masteredTracks(userId, progress)
        val perfectAll = progressDao.perfectScores(userId)
        val perfectWeek = progressDao.perfectScoresSince(userId, weekStart)
        val logicToday = logicAttempts.count { it.createdAt >= todayStart }
        val logicBest = logicAttempts.maxOfOrNull { it.score } ?: 0

        return QuestCatalog.all.map { quest ->
            val periodKey = periodKey(quest, now)
            val row = questDao.get(userId, quest.id, periodKey)
            val current = when (quest.metric) {
                QuestMetric.LESSONS_TODAY -> todayEvents.count { it.type == ActivityType.LESSON }
                QuestMetric.XP_TODAY -> todayEvents.filter { it.type == ActivityType.XP }.sumOf { it.value }
                QuestMetric.HIGH_SCORE_TODAY -> todayEvents.filter { it.type == ActivityType.LESSON }.maxOfOrNull { it.value } ?: 0
                QuestMetric.LESSONS_WEEK -> weekEvents.count { it.type == ActivityType.LESSON }
                QuestMetric.XP_WEEK -> weekEvents.filter { it.type == ActivityType.XP }.sumOf { it.value }
                QuestMetric.LABS_WEEK -> labsWeek
                QuestMetric.ANY_TIER_COMPLETE -> if (completedByGroup.values.any { it.containsAll((1..5).toList()) }) 1 else 0
                QuestMetric.BASIC_TIER_COMPLETE -> if (completedByGroup.values.any { it.containsAll((6..10).toList()) }) 1 else 0
                QuestMetric.MEDIUM_TIER_COMPLETE -> if (completedByGroup.values.any { it.containsAll((11..15).toList()) }) 1 else 0
                QuestMetric.LAB_COMPLETED -> if (labsTotal > 0) 1 else 0
                QuestMetric.LOGIC_COMPLETED -> if (logicToday > 0) 1 else 0
                QuestMetric.LOGIC_SCORE_80 -> logicBest
                QuestMetric.PERFECT_SCORES -> if (quest.category == QuestCategory.WEEKLY) perfectWeek else perfectAll
                QuestMetric.ACHIEVEMENTS_EARNED -> achievements
                QuestMetric.TITLES_EARNED -> titles
                QuestMetric.ACADEMIC_PASSED -> academicPassed
                QuestMetric.PRACTICAL_PASSED -> practicalPassed
                QuestMetric.TRACK_MASTERED -> masteredTracks
            }
            val completed = current >= quest.target
            QuestProgress(
                quest = quest,
                current = current,
                completed = completed,
                claimed = row?.claimed == true,
                periodKey = periodKey,
                progressFraction = (current.toFloat() / quest.target.coerceAtLeast(1)).coerceIn(0f, 1f),
            )
        }
    }

    suspend fun claimQuest(userId: String, questId: String): QuestClaimResult {
        val quests = computeQuests(userId)
        val progress = quests.firstOrNull { it.quest.id == questId }
            ?: return QuestClaimResult(false, message = "QUEST_NOT_FOUND")
        if (!progress.completed) return QuestClaimResult(false, message = "QUEST_NOT_COMPLETE")
        if (progress.claimed) return QuestClaimResult(false, message = "QUEST_ALREADY_CLAIMED")
        val now = System.currentTimeMillis()
        questDao.upsert(
            QuestProgressEntity(
                userId = userId,
                questId = questId,
                periodKey = progress.periodKey,
                current = progress.current,
                completed = true,
                claimed = true,
                updatedAt = now,
            ),
        )
        val user = userDao.getById(userId) ?: return QuestClaimResult(false, message = "ACCOUNT_NOT_FOUND")
        userDao.upsert(
            user.copy(
                totalXp = user.totalXp + progress.quest.rewardXp,
                completedQuests = user.completedQuests + 1,
                updatedAt = now,
            ),
        )
        activityDao.insert(
            ActivityEntity(
                userId = userId,
                type = ActivityType.QUEST,
                value = progress.quest.rewardXp,
                createdAt = now,
                epochDay = TimeKeys.epochDay(now),
                weekKey = TimeKeys.weekKey(now),
            ),
        )
        activityDao.insert(
            ActivityEntity(
                userId = userId,
                type = ActivityType.XP,
                value = progress.quest.rewardXp,
                createdAt = now,
                epochDay = TimeKeys.epochDay(now),
                weekKey = TimeKeys.weekKey(now),
            ),
        )
        notificationDao.insert(
            NotificationEntity(
                userId = userId,
                type = NotificationType.QUEST_COMPLETED.name,
                referenceId = questId,
                meta = progress.quest.rewardXp.toString(),
                createdAt = now,
                isRead = false,
                isShown = false,
            ),
        )
        val newAchievements = evaluateAchievements(userId)
        refreshBus.refresh()
        return QuestClaimResult(true, progress.quest.rewardXp, newAchievementIds = newAchievements)
    }

    suspend fun evaluateTitles(userId: String): List<String> {
        val progress = progressDao.getForUser(userId)
        val earned = titleDao.getForUser(userId).map { it.titleId }.toSet()
        val newIds = mutableListOf<String>()
        val now = System.currentTimeMillis()
        val user = userDao.getById(userId)
        var firstEarned: String? = null
        for (row in progress.filter { it.completed }) {
            if (row.levelNumber < 1) continue
            val defaultLanguage = CurriculumFactory.defaultLanguageId(row.trackId)
            val track = CurriculumFactory.track(row.trackId, defaultLanguage) ?: continue
            for (title in track.titles) {
                if (row.levelNumber >= title.levelRequired && title.id !in earned && title.id !in newIds) {
                    titleDao.insert(
                        UserTitleEntity(
                            userId = userId,
                            titleId = title.id,
                            trackId = row.trackId,
                            earnedAt = now,
                            equipped = false,
                        ),
                    )
                    newIds += title.id
                    if (firstEarned == null) firstEarned = title.id
                    notificationDao.insert(
                        NotificationEntity(
                            userId = userId,
                            type = NotificationType.TITLE_OBTAINED.name,
                            referenceId = title.id,
                            meta = title.name.id,
                            createdAt = now,
                            isRead = false,
                            isShown = false,
                        ),
                    )
                }
            }
        }
        if (user != null && user.equippedTitleId == null && firstEarned != null) {
            userDao.upsert(user.copy(equippedTitleId = firstEarned, updatedAt = now))
        }
        if (newIds.isNotEmpty()) refreshBus.refresh()
        return newIds
    }

    suspend fun evaluateAchievements(userId: String): List<String> {
        val user = userDao.getById(userId) ?: return emptyList()
        val existing = achievementDao.getForUser(userId).map { it.achievementId }.toSet()
        val progress = progressDao.getForUser(userId)
        val exams = examDao.getForUser(userId)
        val perfectScores = progress.count { it.bestScore == 100 }
        val tracksStarted = progress.map { it.trackId }.distinct().size
        val titles = titleDao.count(userId)
        val labs = labDao.completedCount(userId)
        val logicBest = logicDao.bestScore(userId)
        val questClaims = questDao.claimedCount(userId)
        val achievementsEarned = existing.size
        val academicPassed = exams.count { it.passed && it.type == "ACADEMIC" }
        val practicalPassed = exams.count { it.passed && it.type == "PRACTICAL" }
        val examPassed = exams.count { it.passed }
        val mastered = masteredTracks(userId, progress)
        val newIds = mutableListOf<String>()
        val now = System.currentTimeMillis()

        fun metricValue(metric: AchievementMetric): Int = when (metric) {
            AchievementMetric.LESSONS_COMPLETED -> user.completedLessons
            AchievementMetric.PERFECT_SCORES -> perfectScores
            AchievementMetric.XP_TOTAL -> user.totalXp
            AchievementMetric.QUEST_CLAIMS -> questClaims
            AchievementMetric.LABS_COMPLETED -> labs
            AchievementMetric.LOGIC_SCORE -> logicBest
            AchievementMetric.STREAK -> user.streakCount
            AchievementMetric.TRACKS_STARTED -> tracksStarted
            AchievementMetric.TITLES_EARNED -> titles
            AchievementMetric.ACHIEVEMENTS_EARNED -> achievementsEarned + newIds.size + 1
            AchievementMetric.ACADEMIC_PASSED -> academicPassed
            AchievementMetric.PRACTICAL_PASSED -> practicalPassed
            AchievementMetric.MASTERED_TRACKS -> mastered
            AchievementMetric.EXAM_PASSED -> examPassed
        }

        for (achievement in AchievementCatalog.all) {
            if (achievement.id in existing) continue
            if (metricValue(achievement.metric) >= achievement.target) {
                achievementDao.insert(
                    com.foxxy.lightcode.data.local.AchievementEntity(
                        userId = userId,
                        achievementId = achievement.id,
                        earnedAt = now,
                        equipped = false,
                    ),
                )
                newIds += achievement.id
                notificationDao.insert(
                    NotificationEntity(
                        userId = userId,
                        type = NotificationType.ACHIEVEMENT_UNLOCKED.name,
                        referenceId = achievement.id,
                        meta = achievement.name.id,
                        createdAt = now,
                        isRead = false,
                        isShown = false,
                    ),
                )
            }
        }
        if (newIds.isNotEmpty()) {
            val xp = newIds.size * ACHIEVEMENT_XP
            val current = userDao.getById(userId)
            if (current != null) {
                userDao.upsert(current.copy(totalXp = current.totalXp + xp, updatedAt = now))
                activityDao.insert(
                    ActivityEntity(
                        userId = userId,
                        type = ActivityType.XP,
                        value = xp,
                        createdAt = now,
                        epochDay = TimeKeys.epochDay(now),
                        weekKey = TimeKeys.weekKey(now),
                    ),
                )
            }
            refreshBus.refresh()
        }
        return newIds
    }

    suspend fun equipTitle(userId: String, titleId: String) {
        val user = userDao.getById(userId) ?: return
        val titles = titleDao.getForUser(userId)
        if (titles.none { it.titleId == titleId }) return
        titleDao.unequipAll(userId)
        titleDao.equip(userId, titleId)
        userDao.upsert(user.copy(equippedTitleId = titleId, updatedAt = System.currentTimeMillis()))
        refreshBus.refresh()
    }

    suspend fun unequipTitle(userId: String) {
        val user = userDao.getById(userId) ?: return
        titleDao.unequipAll(userId)
        userDao.upsert(user.copy(equippedTitleId = null, updatedAt = System.currentTimeMillis()))
        refreshBus.refresh()
    }

    suspend fun masteredTracks(userId: String, progress: List<com.foxxy.lightcode.data.local.ProgressEntity>? = null): Int {
        val rows = progress ?: progressDao.getForUser(userId)
        val exams = examDao.getForUser(userId).filter { it.passed && it.type == "PRACTICAL" }
        return rows.groupBy { it.trackId to it.languageId }.count { (key, group) ->
            val completed = group.filter { it.completed }.map { it.levelNumber }.toSet()
            (1..30).all { it in completed } && exams.any { it.trackId == key.first && it.languageId == key.second }
        }
    }

    private fun periodKey(quest: Quest, now: Long): String = when {
        !quest.repeatable -> "static"
        quest.category == QuestCategory.DAILY -> TimeKeys.dayKey(now)
        quest.category == QuestCategory.WEEKLY -> TimeKeys.weekKey(now)
        else -> "static"
    }

    object ActivityType {
        const val LESSON = "LESSON"
        const val XP = "XP"
        const val LAB = "LAB"
        const val LOGIC = "LOGIC"
        const val EXAM = "EXAM"
        const val QUEST = "QUEST"
    }

    companion object {
        const val ACHIEVEMENT_XP = 25
    }
}

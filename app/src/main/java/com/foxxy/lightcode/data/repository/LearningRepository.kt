package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.core.util.TimeKeys
import com.foxxy.lightcode.data.local.ActivityDao
import com.foxxy.lightcode.data.local.ActivityEntity
import com.foxxy.lightcode.data.local.ExamDao
import com.foxxy.lightcode.data.local.ExamEntity
import com.foxxy.lightcode.data.local.NotificationDao
import com.foxxy.lightcode.data.local.NotificationEntity
import com.foxxy.lightcode.data.local.ProgressDao
import com.foxxy.lightcode.data.local.ProgressEntity
import com.foxxy.lightcode.data.local.UserDao
import com.foxxy.lightcode.domain.logic.XpRules
import com.foxxy.lightcode.domain.model.ExamType
import com.foxxy.lightcode.domain.model.LevelCompletion
import com.foxxy.lightcode.domain.model.LevelState
import com.foxxy.lightcode.domain.model.LearningLevel
import com.foxxy.lightcode.domain.model.LearningTrack
import com.foxxy.lightcode.domain.model.NotificationType
import com.foxxy.lightcode.domain.model.TrackProgress
import kotlin.math.max
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class ExamOutcome(
    val passed: Boolean,
    val score: Int,
    val xpAwarded: Int,
    val newAchievementIds: List<String> = emptyList(),
    val newTitleIds: List<String> = emptyList(),
)

class LearningRepository(
    private val userDao: UserDao,
    private val progressDao: ProgressDao,
    private val examDao: ExamDao,
    private val notificationDao: NotificationDao,
    private val activityDao: ActivityDao,
    private val rewardsRepository: RewardsRepository,
    private val refreshBus: DataRefreshBus,
) {

    fun trackProgress(
        userId: String,
        trackId: String,
        languageId: String,
        totalLevels: Int,
    ): Flow<TrackProgress> = combine(
        progressDao.observeTrack(userId, trackId, languageId),
        examDao.observeTrack(userId, trackId, languageId),
        refreshBus.revision,
    ) { progress, exams, _ ->
        buildTrackProgress(trackId, languageId, totalLevels, progress, exams)
    }

    suspend fun completeLevel(
        userId: String,
        track: LearningTrack,
        languageId: String,
        level: LearningLevel,
        score: Int,
    ): LevelCompletion {
        val now = System.currentTimeMillis()
        val old = progressDao.getLevel(userId, track.id, languageId, level.number)
        val firstCompletion = old?.completed != true
        val passScore = if (level.isEvaluation) 70 else 60
        val passed = score >= passScore
        val best = max(old?.bestScore ?: 0, score.coerceIn(0, 100))
        val xp = if (firstCompletion && passed) XpRules.levelCompletionXp(level, score) else 0
        val completedAt = old?.completedAt ?: if (passed) now else null
        progressDao.upsert(
            ProgressEntity(
                userId = userId,
                trackId = track.id,
                languageId = languageId,
                levelNumber = level.number,
                completed = old?.completed == true || passed,
                bestScore = best,
                attempts = (old?.attempts ?: 0) + 1,
                completedAt = completedAt,
            ),
        )
        val user = userDao.getById(userId)
        if (user != null) {
            val scoreDelta = max(0, best - (old?.bestScore ?: 0))
            val today = TimeKeys.epochDay(now)
            val streak = if (firstCompletion && passed) nextStreak(user.lastActiveEpochDay, user.streakCount, today) else user.streakCount
            val lastActive = if (firstCompletion && passed) today else user.lastActiveEpochDay
            userDao.upsert(
                user.copy(
                    totalXp = user.totalXp + xp,
                    totalScore = user.totalScore + scoreDelta,
                    highestScore = max(user.highestScore, score.coerceIn(0, 100)),
                    completedLessons = user.completedLessons + if (firstCompletion && passed) 1 else 0,
                    streakCount = streak,
                    longestStreak = max(user.longestStreak, streak),
                    lastActiveEpochDay = lastActive,
                    updatedAt = now,
                ),
            )
        }
        if (firstCompletion && passed) {
            activityDao.insert(
                ActivityEntity(
                    userId = userId,
                    type = RewardsRepository.ActivityType.LESSON,
                    value = score.coerceIn(0, 100),
                    createdAt = now,
                    epochDay = TimeKeys.epochDay(now),
                    weekKey = TimeKeys.weekKey(now),
                ),
            )
            if (xp > 0) {
                activityDao.insert(
                    ActivityEntity(
                        userId = userId,
                        type = RewardsRepository.ActivityType.XP,
                        value = xp,
                        createdAt = now,
                        epochDay = TimeKeys.epochDay(now),
                        weekKey = TimeKeys.weekKey(now),
                    ),
                )
            }
            notificationDao.insert(
                NotificationEntity(
                    userId = userId,
                    type = NotificationType.LEVEL_COMPLETED.name,
                    referenceId = level.id,
                    meta = track.name.id,
                    createdAt = now,
                    isRead = false,
                    isShown = false,
                ),
            )
        }
        val newTitles = if (firstCompletion && passed) rewardsRepository.evaluateTitles(userId) else emptyList()
        val newAchievements = if (firstCompletion && passed) rewardsRepository.evaluateAchievements(userId) else emptyList()
        refreshBus.refresh()
        return LevelCompletion(
            trackId = track.id,
            languageId = languageId,
            levelNumber = level.number,
            score = score,
            passed = passed,
            xpAwarded = xp,
            newAchievementIds = newAchievements,
            newTitleIds = newTitles,
        )
    }

    suspend fun submitProject(
        userId: String,
        track: LearningTrack,
        languageId: String,
        level: LearningLevel,
        score: Int,
        passed: Boolean,
    ): LevelCompletion {
        val now = System.currentTimeMillis()
        val old = progressDao.getLevel(userId, track.id, languageId, level.number)
        val firstCompletion = old?.completed != true
        val best = max(old?.bestScore ?: 0, score.coerceIn(0, 100))
        val didPass = passed && score >= 70
        val xp = if (firstCompletion && didPass) level.xpReward + (score / 5) else 0
        progressDao.upsert(
            ProgressEntity(
                userId = userId,
                trackId = track.id,
                languageId = languageId,
                levelNumber = level.number,
                completed = old?.completed == true || didPass,
                bestScore = best,
                attempts = (old?.attempts ?: 0) + 1,
                completedAt = old?.completedAt ?: if (didPass) now else null,
            ),
        )
        val user = userDao.getById(userId)
        if (user != null) {
            val scoreDelta = max(0, best - (old?.bestScore ?: 0))
            val today = TimeKeys.epochDay(now)
            val streak = if (firstCompletion && didPass) nextStreak(user.lastActiveEpochDay, user.streakCount, today) else user.streakCount
            userDao.upsert(
                user.copy(
                    totalXp = user.totalXp + xp,
                    totalScore = user.totalScore + scoreDelta,
                    highestScore = max(user.highestScore, score.coerceIn(0, 100)),
                    completedLessons = user.completedLessons + if (firstCompletion && didPass) 1 else 0,
                    streakCount = streak,
                    longestStreak = max(user.longestStreak, streak),
                    lastActiveEpochDay = if (firstCompletion && didPass) today else user.lastActiveEpochDay,
                    updatedAt = now,
                ),
            )
        }
        if (firstCompletion && didPass) {
            activityDao.insert(
                ActivityEntity(
                    userId = userId,
                    type = RewardsRepository.ActivityType.LESSON,
                    value = score.coerceIn(0, 100),
                    createdAt = now,
                    epochDay = TimeKeys.epochDay(now),
                    weekKey = TimeKeys.weekKey(now),
                ),
            )
            if (xp > 0) {
                activityDao.insert(
                    ActivityEntity(
                        userId = userId,
                        type = RewardsRepository.ActivityType.XP,
                        value = xp,
                        createdAt = now,
                        epochDay = TimeKeys.epochDay(now),
                        weekKey = TimeKeys.weekKey(now),
                    ),
                )
            }
            notificationDao.insert(
                NotificationEntity(
                    userId = userId,
                    type = NotificationType.LEVEL_COMPLETED.name,
                    referenceId = level.id,
                    meta = track.name.id,
                    createdAt = now,
                    isRead = false,
                    isShown = false,
                ),
            )
        }
        val newTitles = if (firstCompletion && didPass) rewardsRepository.evaluateTitles(userId) else emptyList()
        val newAchievements = if (firstCompletion && didPass) rewardsRepository.evaluateAchievements(userId) else emptyList()
        refreshBus.refresh()
        return LevelCompletion(
            trackId = track.id,
            languageId = languageId,
            levelNumber = level.number,
            score = score,
            passed = didPass,
            xpAwarded = xp,
            newAchievementIds = newAchievements,
            newTitleIds = newTitles,
        )
    }

    suspend fun completeExam(
        userId: String,
        track: LearningTrack,
        languageId: String,
        type: ExamType,
        score: Int,
    ): ExamOutcome {
        val now = System.currentTimeMillis()
        val typeKey = type.name
        val passScore = when (type) {
            ExamType.ACADEMIC -> track.academicExam.passScore
            ExamType.PRACTICAL -> track.practicalExam.passScore
        }
        val old = examDao.get(userId, track.id, languageId, typeKey)
        val passed = score >= passScore
        val firstPass = passed && old?.passed != true
        val xp = if (firstPass) {
            when (type) {
                ExamType.ACADEMIC -> XpRules.ACADEMIC_EXAM_XP
                ExamType.PRACTICAL -> XpRules.PRACTICAL_EXAM_XP
            }
        } else 0
        examDao.upsert(
            ExamEntity(
                userId = userId,
                trackId = track.id,
                languageId = languageId,
                type = typeKey,
                bestScore = max(old?.bestScore ?: 0, score.coerceIn(0, 100)),
                passed = old?.passed == true || passed,
                attempts = (old?.attempts ?: 0) + 1,
                updatedAt = now,
            ),
        )
        val user = userDao.getById(userId)
        if (user != null) {
            userDao.upsert(
                user.copy(
                    totalXp = user.totalXp + xp,
                    totalScore = user.totalScore + score.coerceIn(0, 100),
                    highestScore = max(user.highestScore, score.coerceIn(0, 100)),
                    updatedAt = now,
                ),
            )
        }
        if (firstPass) {
            activityDao.insert(
                ActivityEntity(
                    userId = userId,
                    type = RewardsRepository.ActivityType.EXAM,
                    value = score.coerceIn(0, 100),
                    createdAt = now,
                    epochDay = TimeKeys.epochDay(now),
                    weekKey = TimeKeys.weekKey(now),
                ),
            )
            activityDao.insert(
                ActivityEntity(
                    userId = userId,
                    type = RewardsRepository.ActivityType.XP,
                    value = xp,
                    createdAt = now,
                    epochDay = TimeKeys.epochDay(now),
                    weekKey = TimeKeys.weekKey(now),
                ),
            )
            notificationDao.insert(
                NotificationEntity(
                    userId = userId,
                    type = NotificationType.EXAM_PASSED.name,
                    referenceId = "${track.id}.${type.name}",
                    meta = type.name,
                    createdAt = now,
                    isRead = false,
                    isShown = false,
                ),
            )
        }
        val newTitles = if (firstPass) rewardsRepository.evaluateTitles(userId) else emptyList()
        val newAchievements = if (firstPass) rewardsRepository.evaluateAchievements(userId) else emptyList()
        refreshBus.refresh()
        return ExamOutcome(
            passed = passed,
            score = score,
            xpAwarded = xp,
            newAchievementIds = newAchievements,
            newTitleIds = newTitles,
        )
    }

    private fun buildTrackProgress(
        trackId: String,
        languageId: String,
        totalLevels: Int,
        progress: List<ProgressEntity>,
        exams: List<ExamEntity>,
    ): TrackProgress {
        val completed = progress.filter { it.completed }.map { it.levelNumber }.toSet()
        val best = progress.associate { it.levelNumber to it.bestScore }
        val academic = exams.firstOrNull { it.type == ExamType.ACADEMIC.name }
        val practical = exams.firstOrNull { it.type == ExamType.PRACTICAL.name }
        val academicPassed = academic?.passed == true
        val practicalPassed = practical?.passed == true
        val levelStates = (1..totalLevels).associateWith { number ->
            LevelState(
                levelNumber = number,
                completed = number in completed,
                unlocked = number == 1 || number in completed || (number - 1) in completed,
                bestScore = best[number] ?: 0,
                isEvaluation = number in 16..20,
                isProject = number >= 21,
            )
        }
        val evaluationScores = progress.filter { it.levelNumber in 16..20 && it.completed }
            .map { it.bestScore }
        return TrackProgress(
            trackId = trackId,
            languageId = languageId,
            completedLevels = completed.size,
            totalLevels = totalLevels,
            averageEvaluationScore = if (evaluationScores.isEmpty()) 0f else evaluationScores.average().toFloat(),
            academicUnlocked = totalLevels >= 15 && (1..15).all { it in completed },
            academicPassed = academicPassed,
            practicalUnlocked = academicPassed && (16..20).all { it in completed },
            practicalPassed = practicalPassed,
            masterUnlocked = practicalPassed && completed.size >= totalLevels,
            levelStates = levelStates,
        )
    }

    private fun nextStreak(lastActive: Long, current: Int, today: Long): Int = when {
        lastActive == today -> current.coerceAtLeast(1)
        lastActive == today - 1 -> current + 1
        else -> 1
    }
}

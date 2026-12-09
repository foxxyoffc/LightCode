package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.core.util.TimeKeys
import com.foxxy.lightcode.data.content.LogicBank
import com.foxxy.lightcode.data.local.ActivityDao
import com.foxxy.lightcode.data.local.ActivityEntity
import com.foxxy.lightcode.data.local.LogicAttemptEntity
import com.foxxy.lightcode.data.local.LogicDao
import com.foxxy.lightcode.data.local.NotificationDao
import com.foxxy.lightcode.data.local.NotificationEntity
import com.foxxy.lightcode.data.local.UserDao
import com.foxxy.lightcode.domain.logic.XpRules
import com.foxxy.lightcode.domain.model.LogicAttempt
import com.foxxy.lightcode.domain.model.LogicQuestion
import com.foxxy.lightcode.domain.model.NotificationType
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class LogicOutcome(
    val attempt: LogicAttempt,
    val xpAwarded: Int,
    val newAchievementIds: List<String> = emptyList(),
)

class LogicRepository(
    private val userDao: UserDao,
    private val logicDao: LogicDao,
    private val notificationDao: NotificationDao,
    private val activityDao: ActivityDao,
    private val rewardsRepository: RewardsRepository,
    private val refreshBus: DataRefreshBus,
) {

    fun draw(seed: Int = 0): List<LogicQuestion> = LogicBank.draw(seed, 15)

    fun attempts(userId: String): Flow<List<LogicAttempt>> =
        logicDao.observeForUser(userId).map { rows ->
            rows.map {
                LogicAttempt(
                    id = it.id,
                    score = it.score,
                    correctCount = it.correctCount,
                    total = it.total,
                    durationSeconds = it.durationSeconds,
                    createdAt = it.createdAt,
                )
            }
        }

    suspend fun submit(
        userId: String,
        questions: List<LogicQuestion>,
        answers: List<Int?>,
        durationSeconds: Int,
    ): LogicOutcome {
        val correct = questions.indices.count { index ->
            answers.getOrNull(index) == questions[index].correctIndex
        }
        val total = questions.size.coerceAtLeast(1)
        val score = (correct.toFloat() / total * 100f).roundToInt().coerceIn(0, 100)
        val now = System.currentTimeMillis()
        val oldBest = logicDao.bestScore(userId)
        val todayStart = TimeKeys.startOfDay(now)
        val attemptsToday = logicDao.getForUser(userId).count { it.createdAt >= todayStart }
        val improved = score > oldBest || attemptsToday == 0
        val xp = if (!improved) 0 else if (score >= 80) XpRules.LOGIC_CHALLENGE_XP else 40
        val id = logicDao.insert(
            LogicAttemptEntity(
                userId = userId,
                score = score,
                correctCount = correct,
                total = total,
                durationSeconds = durationSeconds.coerceAtLeast(0),
                createdAt = now,
            ),
        )
        val user = userDao.getById(userId)
        if (user != null && (xp > 0 || score > 0)) {
            userDao.upsert(
                user.copy(
                    totalXp = user.totalXp + xp,
                    totalScore = user.totalScore + if (improved) score else 0,
                    highestScore = max(user.highestScore, score),
                    updatedAt = now,
                ),
            )
        }
        if (xp > 0) {
            activityDao.insert(
                ActivityEntity(
                    userId = userId,
                    type = RewardsRepository.ActivityType.LOGIC,
                    value = score,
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
                    type = NotificationType.LOGIC_COMPLETED.name,
                    referenceId = "logic.$score",
                    meta = score.toString(),
                    createdAt = now,
                    isRead = false,
                    isShown = false,
                ),
            )
        }
        val newAchievements = rewardsRepository.evaluateAchievements(userId)
        refreshBus.refresh()
        return LogicOutcome(
            attempt = LogicAttempt(
                id = id,
                score = score,
                correctCount = correct,
                total = total,
                durationSeconds = durationSeconds,
                createdAt = now,
            ),
            xpAwarded = xp,
            newAchievementIds = newAchievements,
        )
    }
}

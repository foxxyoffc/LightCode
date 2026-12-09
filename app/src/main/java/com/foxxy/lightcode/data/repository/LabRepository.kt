package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.core.util.TimeKeys
import com.foxxy.lightcode.data.content.LabCatalog
import com.foxxy.lightcode.data.local.ActivityDao
import com.foxxy.lightcode.data.local.ActivityEntity
import com.foxxy.lightcode.data.local.LabAttemptEntity
import com.foxxy.lightcode.data.local.LabDao
import com.foxxy.lightcode.data.local.NotificationDao
import com.foxxy.lightcode.data.local.NotificationEntity
import com.foxxy.lightcode.data.local.UserDao
import com.foxxy.lightcode.domain.logic.XpRules
import com.foxxy.lightcode.domain.model.CyberLab
import com.foxxy.lightcode.domain.model.LabResult
import com.foxxy.lightcode.domain.model.NotificationType
import kotlin.math.max
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class LabStatus(
    val lab: CyberLab,
    val completed: Boolean,
    val score: Int,
    val hintsUsed: Int,
)

class LabRepository(
    private val userDao: UserDao,
    private val labDao: LabDao,
    private val notificationDao: NotificationDao,
    private val activityDao: ActivityDao,
    private val rewardsRepository: RewardsRepository,
    private val refreshBus: DataRefreshBus,
) {

    val labs: List<CyberLab> get() = LabCatalog.all

    fun lab(id: String): CyberLab? = LabCatalog.byId(id)

    fun statuses(userId: String): Flow<List<LabStatus>> =
        labDao.observeForUser(userId).map { attempts ->
            val byId = attempts.associateBy { it.labId }
            LabCatalog.all.map { lab ->
                val attempt = byId[lab.id]
                LabStatus(
                    lab = lab,
                    completed = attempt?.completed == true,
                    score = attempt?.score ?: 0,
                    hintsUsed = attempt?.hintsUsed ?: 0,
                )
            }
        }

    suspend fun submitFlag(userId: String, labId: String, submitted: String, hintsUsed: Int): LabResult {
        val lab = LabCatalog.byId(labId) ?: return LabResult(false, "LAB_NOT_FOUND", false, 0)
        val normalized = submitted.trim().uppercase()
        if (normalized != lab.flag.uppercase()) {
            return LabResult(false, "FLAG_INVALID", false, 0)
        }
        val existing = labDao.get(userId, labId)
        val firstCompletion = existing?.completed != true
        val score = (lab.score - hintsUsed.coerceAtLeast(0) * 10).coerceAtLeast(40)
        val finalScore = max(existing?.score ?: 0, score)
        val now = System.currentTimeMillis()
        labDao.upsert(
            LabAttemptEntity(
                userId = userId,
                labId = labId,
                completed = true,
                score = finalScore,
                hintsUsed = max(existing?.hintsUsed ?: 0, hintsUsed),
                completedAt = existing?.completedAt ?: now,
            ),
        )
        var xp = 0
        if (firstCompletion) {
            xp = XpRules.LAB_XP + finalScore / 10
            val user = userDao.getById(userId)
            if (user != null) {
                userDao.upsert(
                    user.copy(
                        totalXp = user.totalXp + xp,
                        totalScore = user.totalScore + finalScore,
                        highestScore = max(user.highestScore, finalScore),
                        updatedAt = now,
                    ),
                )
            }
            activityDao.insert(
                ActivityEntity(
                    userId = userId,
                    type = RewardsRepository.ActivityType.LAB,
                    value = finalScore,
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
                    type = NotificationType.LAB_COMPLETED.name,
                    referenceId = labId,
                    meta = finalScore.toString(),
                    createdAt = now,
                    isRead = false,
                    isShown = false,
                ),
            )
            rewardsRepository.evaluateAchievements(userId)
            refreshBus.refresh()
        }
        return LabResult(
            success = true,
            message = "FLAG_ACCEPTED",
            completed = true,
            score = finalScore,
            xpAwarded = xp,
        )
    }
}

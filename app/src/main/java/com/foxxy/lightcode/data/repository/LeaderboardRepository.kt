package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.core.util.TimeKeys
import com.foxxy.lightcode.data.content.CurriculumFactory
import com.foxxy.lightcode.data.local.ActivityDao
import com.foxxy.lightcode.data.local.ProgressDao
import com.foxxy.lightcode.data.local.UserDao
import com.foxxy.lightcode.data.local.toDomain
import com.foxxy.lightcode.data.remote.BackendConfig
import com.foxxy.lightcode.domain.model.LeaderboardEntry
import com.foxxy.lightcode.domain.model.LeaderboardScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LeaderboardRepository(
    private val userDao: UserDao,
    private val progressDao: ProgressDao,
    private val activityDao: ActivityDao,
    private val refreshBus: DataRefreshBus,
) {

    val isRemoteAvailable: Boolean = false
    val label: String = "Papan peringkat lokal perangkat ini"

    fun leaderboard(
        currentUserId: String,
        scope: LeaderboardScope,
        trackId: String? = null,
        languageId: String? = null,
        languageTag: String = "id",
    ): Flow<List<LeaderboardEntry>> = refreshBus.revision.map {
        buildLeaderboard(currentUserId, scope, trackId, languageId, languageTag)
    }

    suspend fun buildLeaderboard(
        currentUserId: String,
        scope: LeaderboardScope,
        trackId: String? = null,
        languageId: String? = null,
        languageTag: String = "id",
    ): List<LeaderboardEntry> {
        val users = userDao.getAll()
        val now = System.currentTimeMillis()
        val since = when (scope) {
            LeaderboardScope.WEEKLY -> TimeKeys.startOfWeek(now)
            LeaderboardScope.MONTHLY -> TimeKeys.startOfMonth(now)
            else -> 0L
        }
        val xpEvents = if (scope == LeaderboardScope.WEEKLY || scope == LeaderboardScope.MONTHLY) {
            activityDao.byTypeSince(RewardsRepository.ActivityType.XP, since).groupBy { it.userId }
                .mapValues { (_, events) -> events.sumOf { it.value } }
        } else emptyMap()
        val lessonEvents = if (scope == LeaderboardScope.WEEKLY || scope == LeaderboardScope.MONTHLY) {
            activityDao.byTypeSince(RewardsRepository.ActivityType.LESSON, since).groupBy { it.userId }
                .mapValues { (_, events) -> events.sumOf { it.value } }
        } else emptyMap()

        val rows = users.map { entity ->
            val user = entity.toDomain()
            val trackPoints = if (scope == LeaderboardScope.TRACK || scope == LeaderboardScope.LANGUAGE) {
                val progress = progressDao.getForUser(user.id)
                progress.filter {
                    (trackId == null || it.trackId == trackId) &&
                        (languageId == null || it.languageId == languageId)
                }.sumOf { it.bestScore }
            } else 0
            val xp = when (scope) {
                LeaderboardScope.GLOBAL -> user.totalXp
                LeaderboardScope.WEEKLY, LeaderboardScope.MONTHLY -> xpEvents[user.id] ?: 0
                LeaderboardScope.TRACK, LeaderboardScope.LANGUAGE -> trackPoints
            }
            val score = when (scope) {
                LeaderboardScope.GLOBAL -> user.totalScore
                LeaderboardScope.WEEKLY, LeaderboardScope.MONTHLY -> lessonEvents[user.id] ?: 0
                LeaderboardScope.TRACK, LeaderboardScope.LANGUAGE -> trackPoints
            }
            Triple(entity, xp, score)
        }.sortedWith(compareByDescending<Triple<com.foxxy.lightcode.data.local.UserEntity, Int, Int>> { it.second }
            .thenByDescending { it.third }
            .thenBy { it.first.username.lowercase() })

        return rows.mapIndexed { index, (entity, xp, score) ->
            LeaderboardEntry(
                rank = index + 1,
                userId = entity.id,
                username = entity.username,
                publicId = entity.publicId,
                avatarSeed = entity.publicId,
                xp = xp,
                score = score,
                activeTitle = entity.equippedTitleId?.let { titleName(it, languageTag) },
                isCurrentUser = entity.id == currentUserId,
                isDeveloper = entity.role == "DEVELOPER",
            )
        }
    }

    private fun titleName(titleId: String, languageTag: String): String? {
        for (trackId in CurriculumFactory.trackIds()) {
            val track = CurriculumFactory.track(trackId, CurriculumFactory.defaultLanguageId(trackId)) ?: continue
            track.titles.firstOrNull { it.id == titleId }?.let { return it.name.resolve(languageTag) }
        }
        return null
    }
}

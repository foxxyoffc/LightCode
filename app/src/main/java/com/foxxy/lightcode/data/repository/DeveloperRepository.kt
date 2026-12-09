package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.BuildConfig
import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.data.local.AchievementDao
import com.foxxy.lightcode.data.local.ActivityDao
import com.foxxy.lightcode.data.local.ExamDao
import com.foxxy.lightcode.data.local.LabDao
import com.foxxy.lightcode.data.local.LogicDao
import com.foxxy.lightcode.data.local.NotificationDao
import com.foxxy.lightcode.data.local.ProgressDao
import com.foxxy.lightcode.data.local.QuestDao
import com.foxxy.lightcode.data.local.TitleDao
import com.foxxy.lightcode.data.local.UserDao
import com.foxxy.lightcode.data.local.toDomain
import com.foxxy.lightcode.data.remote.BackendConfig
import com.foxxy.lightcode.data.remote.BackendGateway
import com.foxxy.lightcode.data.remote.BackendResult
import com.foxxy.lightcode.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class DeveloperStats(
    val users: Int,
    val progressRows: Int,
    val exams: Int,
    val quests: Int,
    val achievements: Int,
    val titles: Int,
    val labs: Int,
    val logicAttempts: Int,
    val notifications: Int,
    val activities: Int,
)

data class RoleVerification(
    val verified: Boolean,
    val source: String,
    val message: String,
)

class DeveloperRepository(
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
    private val backendGateway: BackendGateway,
    private val refreshBus: DataRefreshBus,
) {

    val backendConfigured: Boolean get() = BackendConfig.isConfigured
    val backendStatus: String get() = BackendConfig.statusLabel
    val remoteAvailable: Boolean get() = backendGateway.isAvailable

    fun localUsers(): Flow<List<User>> = userDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    suspend fun stats(): DeveloperStats = DeveloperStats(
        users = userDao.count(),
        progressRows = progressDao.countAll(),
        exams = examDao.countAll(),
        quests = questDao.countAll(),
        achievements = achievementDao.countAll(),
        titles = titleDao.countAll(),
        labs = labDao.countAll(),
        logicAttempts = logicDao.countAll(),
        notifications = notificationDao.countAll(),
        activities = activityDao.countAll(),
    )

    suspend fun verifyDeveloperRole(user: User): RoleVerification {
        if (!user.isDeveloper) {
            return RoleVerification(false, "NONE", "Akun ini tidak memiliki peran developer.")
        }
        if (BuildConfig.DEBUG && user.localDemo) {
            return RoleVerification(
                verified = true,
                source = "LOCAL_DEBUG_DEMO",
                message = "Peran developer diverifikasi secara lokal untuk demo debug. Build produksi wajib memverifikasi peran melalui backend.",
            )
        }
        return when (val result = backendGateway.verifyDeveloperRole(user.id)) {
            is BackendResult.Success -> if (result.value) {
                RoleVerification(true, "BACKEND", "Peran developer diverifikasi backend.")
            } else {
                RoleVerification(false, "BACKEND", "Backend menolak peran developer.")
            }
            is BackendResult.Unavailable -> RoleVerification(
                false,
                "BACKEND_REQUIRED",
                "Verifikasi backend tidak tersedia. Build ini tidak boleh menganggap peran developer valid tanpa bukti backend.",
            )
            is BackendResult.Error -> RoleVerification(false, "BACKEND", "Verifikasi gagal: ${result.message}")
        }
    }

    suspend fun resetUserProgress(userId: String) {
        progressDao.clear(userId)
        examDao.clear(userId)
        questDao.clear(userId)
        achievementDao.clear(userId)
        titleDao.clear(userId)
        labDao.clear(userId)
        logicDao.clear(userId)
        activityDao.clear(userId)
        notificationDao.clear(userId)
        val user = userDao.getById(userId)
        if (user != null) {
            userDao.upsert(
                user.copy(
                    totalXp = 0,
                    totalScore = 0,
                    highestScore = 0,
                    completedLessons = 0,
                    completedQuests = 0,
                    streakCount = 0,
                    longestStreak = 0,
                    equippedTitleId = null,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
        refreshBus.refresh()
    }

    suspend fun clearNotifications(userId: String) {
        notificationDao.clear(userId)
        refreshBus.refresh()
    }

    suspend fun diagnostics(): String = buildString {
        val stats = stats()
        appendLine("LightCode diagnostics")
        appendLine("build=${BuildConfig.BUILD_TYPE} debug=${BuildConfig.DEBUG}")
        appendLine("backendConfigured=$backendConfigured")
        appendLine("remoteAvailable=$remoteAvailable")
        appendLine("users=${stats.users} progress=${stats.progressRows} exams=${stats.exams}")
        appendLine("quests=${stats.quests} achievements=${stats.achievements} titles=${stats.titles}")
        appendLine("labs=${stats.labs} logic=${stats.logicAttempts} notifications=${stats.notifications}")
        appendLine("activities=${stats.activities}")
        appendLine("note=local-first build; no remote sync is claimed")
    }
}

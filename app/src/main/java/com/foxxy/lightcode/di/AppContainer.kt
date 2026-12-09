package com.foxxy.lightcode.di

import android.content.Context
import com.foxxy.lightcode.core.util.DataRefreshBus
import com.foxxy.lightcode.data.local.LightCodeDatabase
import com.foxxy.lightcode.data.prefs.SettingsStore
import com.foxxy.lightcode.data.remote.BackendGateway
import com.foxxy.lightcode.data.remote.SupabaseBackendGateway
import com.foxxy.lightcode.data.remote.UnavailableBackendGateway
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.DashboardRepository
import com.foxxy.lightcode.data.repository.DeveloperRepository
import com.foxxy.lightcode.data.repository.LabRepository
import com.foxxy.lightcode.data.repository.LeaderboardRepository
import com.foxxy.lightcode.data.repository.LearningRepository
import com.foxxy.lightcode.data.repository.LogicRepository
import com.foxxy.lightcode.data.repository.NotificationRepository
import com.foxxy.lightcode.data.repository.RewardsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {

    val database: LightCodeDatabase = LightCodeDatabase.build(context.applicationContext)
    val settingsStore = SettingsStore(context.applicationContext)
    val refreshBus = DataRefreshBus()
    val backendGateway: BackendGateway =
        if (com.foxxy.lightcode.data.remote.BackendConfig.isConfigured) {
            SupabaseBackendGateway()
        } else {
            UnavailableBackendGateway()
        }
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val authRepository = AuthRepository(
        userDao = database.userDao(),
        settingsStore = settingsStore,
    )

    val rewardsRepository = RewardsRepository(
        userDao = database.userDao(),
        progressDao = database.progressDao(),
        examDao = database.examDao(),
        questDao = database.questDao(),
        achievementDao = database.achievementDao(),
        titleDao = database.titleDao(),
        labDao = database.labDao(),
        logicDao = database.logicDao(),
        notificationDao = database.notificationDao(),
        activityDao = database.activityDao(),
        refreshBus = refreshBus,
    )

    val learningRepository = LearningRepository(
        userDao = database.userDao(),
        progressDao = database.progressDao(),
        examDao = database.examDao(),
        notificationDao = database.notificationDao(),
        activityDao = database.activityDao(),
        rewardsRepository = rewardsRepository,
        refreshBus = refreshBus,
    )

    val leaderboardRepository = LeaderboardRepository(
        userDao = database.userDao(),
        progressDao = database.progressDao(),
        activityDao = database.activityDao(),
        refreshBus = refreshBus,
    )

    val dashboardRepository = DashboardRepository(
        userDao = database.userDao(),
        progressDao = database.progressDao(),
        notificationDao = database.notificationDao(),
        rewardsRepository = rewardsRepository,
        leaderboardRepository = leaderboardRepository,
    )

    val notificationRepository = NotificationRepository(
        notificationDao = database.notificationDao(),
        settingsStore = settingsStore,
    )

    val labRepository = LabRepository(
        userDao = database.userDao(),
        labDao = database.labDao(),
        notificationDao = database.notificationDao(),
        activityDao = database.activityDao(),
        rewardsRepository = rewardsRepository,
        refreshBus = refreshBus,
    )

    val logicRepository = LogicRepository(
        userDao = database.userDao(),
        logicDao = database.logicDao(),
        notificationDao = database.notificationDao(),
        activityDao = database.activityDao(),
        rewardsRepository = rewardsRepository,
        refreshBus = refreshBus,
    )

    val developerRepository = DeveloperRepository(
        userDao = database.userDao(),
        progressDao = database.progressDao(),
        examDao = database.examDao(),
        questDao = database.questDao(),
        achievementDao = database.achievementDao(),
        titleDao = database.titleDao(),
        labDao = database.labDao(),
        logicDao = database.logicDao(),
        notificationDao = database.notificationDao(),
        activityDao = database.activityDao(),
        backendGateway = backendGateway,
        refreshBus = refreshBus,
    )

    fun initialize() {
        appScope.launch {
            authRepository.ensureDebugDeveloperAccount()
        }
    }
}

package com.foxxy.lightcode.presentation.navigation

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.PillShape
import com.foxxy.lightcode.di.AppContainer
import com.foxxy.lightcode.domain.model.ExamType
import com.foxxy.lightcode.domain.model.QuestAction
import com.foxxy.lightcode.domain.model.User
import com.foxxy.lightcode.presentation.about.AboutScreen
import com.foxxy.lightcode.presentation.auth.AuthScreen
import com.foxxy.lightcode.presentation.common.AppBackground
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.appViewModel
import com.foxxy.lightcode.presentation.common.txt
import com.foxxy.lightcode.presentation.developer.DeveloperScreen
import com.foxxy.lightcode.presentation.exam.ExamScreen
import com.foxxy.lightcode.presentation.home.HomeScreen
import com.foxxy.lightcode.presentation.lab.LabListScreen
import com.foxxy.lightcode.presentation.lab.LabScreen
import com.foxxy.lightcode.presentation.leaderboard.LeaderboardScreen
import com.foxxy.lightcode.presentation.learn.LearnScreen
import com.foxxy.lightcode.presentation.learn.LevelScreen
import com.foxxy.lightcode.presentation.learn.TrackScreen
import com.foxxy.lightcode.presentation.logic.LogicScreen
import com.foxxy.lightcode.presentation.notifications.NotificationsScreen
import com.foxxy.lightcode.presentation.onboarding.OnboardingScreen
import com.foxxy.lightcode.presentation.playground.PlaygroundScreen
import com.foxxy.lightcode.presentation.profile.AchievementsScreen
import com.foxxy.lightcode.presentation.profile.ProfileScreen
import com.foxxy.lightcode.presentation.profile.TitlesScreen
import com.foxxy.lightcode.presentation.quest.QuestScreen
import com.foxxy.lightcode.presentation.root.RootViewModel
import com.foxxy.lightcode.presentation.settings.EditAccountScreen
import com.foxxy.lightcode.presentation.settings.SettingsScreen
import com.foxxy.lightcode.presentation.splash.SplashScreen
import kotlinx.coroutines.delay

private const val ROUTE_HOME = "home"
private const val ROUTE_LEARN = "learn"
private const val ROUTE_QUESTS = "quests"
private const val ROUTE_PROFILE = "profile"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_EDIT_ACCOUNT = "editAccount"
private const val ROUTE_ACHIEVEMENTS = "achievements"
private const val ROUTE_TITLES = "titles"
private const val ROUTE_LEADERBOARD = "leaderboard"
private const val ROUTE_NOTIFICATIONS = "notifications"
private const val ROUTE_DEVELOPER = "developer"
private const val ROUTE_LABS = "labs"
private const val ROUTE_LOGIC = "logic"
private const val ROUTE_PLAYGROUND = "playground"
private const val ROUTE_ABOUT = "about"

private data class TabItem(
    val route: String,
    val label: com.foxxy.lightcode.core.localization.LText,
    val icon: ImageVector,
)

private val tabs = listOf(
    TabItem(ROUTE_HOME, T.home, Icons.Rounded.Home),
    TabItem(ROUTE_LEARN, T.learn, Icons.Rounded.School),
    TabItem(ROUTE_QUESTS, T.quest, Icons.Rounded.Stars),
    TabItem(ROUTE_PROFILE, T.profile, Icons.Rounded.Person),
)

@Composable
fun LightCodeRoot() {
    val container = com.foxxy.lightcode.di.LocalAppContainer.current
    val viewModel = appViewModel {
        RootViewModel(container.settingsStore, container.authRepository)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    var splashFinished by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(900)
        splashFinished = true
    }
    LaunchedEffect(state.settings.languageTag) {
        val desired = state.settings.languageTag
        val current = AppCompatDelegate.getApplicationLocales()
        if (current.isEmpty || current.toLanguageTags() != desired) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(desired))
        }
    }
    val applyLanguage: (String) -> Unit = { tag ->
        viewModel.setLanguage(tag)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }

    LightCodeTheme(
        theme = state.settings.theme,
        animationsEnabled = state.settings.animationsEnabled,
        soundEnabled = state.settings.soundEnabled,
    ) {
        when {
            !splashFinished || state.loading -> SplashScreen()
            !state.settings.onboardingSeen -> OnboardingScreen(
                languageTag = state.settings.languageTag,
                onLanguage = applyLanguage,
                onDone = viewModel::completeOnboarding,
            )
            state.user == null -> AuthScreen(
                container = container,
                languageTag = state.settings.languageTag,
                onLanguage = applyLanguage,
            )
            else -> MainApp(
                container = container,
                user = state.user!!,
                onLogout = viewModel::logout,
            )
        }
    }
}

@Composable
private fun MainApp(
    container: AppContainer,
    user: User,
    onLogout: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == null || tabs.any { it.route == currentRoute }
    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val openTrack: (String) -> Unit = { trackId -> navController.navigate("track/$trackId") }
    val openLevel: (String, String, Int) -> Unit = { trackId, languageId, level ->
        navController.navigate("level/$trackId/$languageId/$level")
    }
    val openExam: (String, String, String) -> Unit = { trackId, languageId, type ->
        navController.navigate("exam/$trackId/$languageId/$type")
    }

    AppBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
        Scaffold(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                if (showBottomBar) {
                    GlassBottomBar(
                        selectedRoute = currentRoute ?: ROUTE_HOME,
                        onSelect = navigateTab,
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) },
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        container = container,
                        onNotifications = { navController.navigate(ROUTE_NOTIFICATIONS) },
                        onQuests = { navigateTab(ROUTE_QUESTS) },
                        onTrack = openTrack,
                        onLevel = openLevel,
                        onLabs = { navController.navigate(ROUTE_LABS) },
                        onLogic = { navController.navigate(ROUTE_LOGIC) },
                        onPlayground = { navController.navigate(ROUTE_PLAYGROUND) },
                        onLeaderboard = { navController.navigate(ROUTE_LEADERBOARD) },
                        onAchievements = { navController.navigate(ROUTE_ACHIEVEMENTS) },
                    )
                }
                composable(ROUTE_LEARN) {
                    LearnScreen(container = container, onTrack = openTrack)
                }
                composable(ROUTE_QUESTS) {
                    QuestScreen(
                        container = container,
                        onAction = { action ->
                            when (action) {
                                QuestAction.LEARN, QuestAction.TRACK_DETAIL -> navigateTab(ROUTE_LEARN)
                                QuestAction.LABS -> navController.navigate(ROUTE_LABS)
                                QuestAction.LOGIC -> navController.navigate(ROUTE_LOGIC)
                                QuestAction.ACHIEVEMENTS -> navController.navigate(ROUTE_ACHIEVEMENTS)
                                QuestAction.TITLES -> navController.navigate(ROUTE_TITLES)
                            }
                        },
                    )
                }
                composable(ROUTE_PROFILE) {
                    ProfileScreen(
                        container = container,
                        onSettings = { navController.navigate(ROUTE_SETTINGS) },
                        onEditAccount = { navController.navigate(ROUTE_EDIT_ACCOUNT) },
                        onAchievements = { navController.navigate(ROUTE_ACHIEVEMENTS) },
                        onTitles = { navController.navigate(ROUTE_TITLES) },
                        onLeaderboard = { navController.navigate(ROUTE_LEADERBOARD) },
                        onNotifications = { navController.navigate(ROUTE_NOTIFICATIONS) },
                        onDeveloper = { navController.navigate(ROUTE_DEVELOPER) },
                        onPlayground = { navController.navigate(ROUTE_PLAYGROUND) },
                        onAbout = { navController.navigate(ROUTE_ABOUT) },
                        onLogout = onLogout,
                    )
                }
                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        container = container,
                        isDeveloper = user.isDeveloper,
                        onBack = { navController.popBackStack() },
                        onEditAccount = { navController.navigate(ROUTE_EDIT_ACCOUNT) },
                        onAbout = { navController.navigate(ROUTE_ABOUT) },
                        onDeveloper = { navController.navigate(ROUTE_DEVELOPER) },
                        onLogout = onLogout,
                    )
                }
                composable(ROUTE_EDIT_ACCOUNT) {
                    EditAccountScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(ROUTE_ACHIEVEMENTS) {
                    AchievementsScreen(container = container, onBack = { navController.popBackStack() })
                }
                composable(ROUTE_TITLES) {
                    TitlesScreen(container = container, onBack = { navController.popBackStack() })
                }
                composable(ROUTE_LEADERBOARD) {
                    LeaderboardScreen(container = container, onBack = { navController.popBackStack() })
                }
                composable(ROUTE_NOTIFICATIONS) {
                    NotificationsScreen(container = container, onBack = { navController.popBackStack() })
                }
                composable(ROUTE_DEVELOPER) {
                    DeveloperScreen(container = container, onBack = { navController.popBackStack() })
                }
                composable(ROUTE_LABS) {
                    LabListScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                        onLab = { labId -> navController.navigate("lab/$labId") },
                    )
                }
                composable(
                    route = "lab/{labId}",
                    arguments = listOf(navArgument("labId") { type = NavType.StringType }),
                ) { entry ->
                    LabScreen(
                        labId = entry.arguments?.getString("labId").orEmpty(),
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(ROUTE_LOGIC) {
                    LogicScreen(container = container, onBack = { navController.popBackStack() })
                }
                composable(ROUTE_PLAYGROUND) {
                    PlaygroundScreen(onBack = { navController.popBackStack() })
                }
                composable(ROUTE_ABOUT) {
                    AboutScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = "track/{trackId}",
                    arguments = listOf(navArgument("trackId") { type = NavType.StringType }),
                ) { entry ->
                    TrackScreen(
                        trackId = entry.arguments?.getString("trackId").orEmpty(),
                        container = container,
                        onBack = { navController.popBackStack() },
                        onLevel = openLevel,
                        onExam = openExam,
                    )
                }
                composable(
                    route = "level/{trackId}/{languageId}/{level}",
                    arguments = listOf(
                        navArgument("trackId") { type = NavType.StringType },
                        navArgument("languageId") { type = NavType.StringType },
                        navArgument("level") { type = NavType.IntType },
                    ),
                ) { entry ->
                    LevelScreen(
                        trackId = entry.arguments?.getString("trackId").orEmpty(),
                        languageId = entry.arguments?.getString("languageId").orEmpty(),
                        levelNumber = entry.arguments?.getInt("level") ?: 1,
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = "exam/{trackId}/{languageId}/{type}",
                    arguments = listOf(
                        navArgument("trackId") { type = NavType.StringType },
                        navArgument("languageId") { type = NavType.StringType },
                        navArgument("type") { type = NavType.StringType },
                    ),
                ) { entry ->
                    val type = runCatching {
                        ExamType.valueOf(entry.arguments?.getString("type").orEmpty().uppercase())
                    }.getOrDefault(ExamType.ACADEMIC)
                    ExamScreen(
                        trackId = entry.arguments?.getString("trackId").orEmpty(),
                        languageId = entry.arguments?.getString("languageId").orEmpty(),
                        type = type,
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun GlassBottomBar(
    selectedRoute: String,
    onSelect: (String) -> Unit,
) {
    val palette = LightCodeTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(palette.surfaceGlassStrong, palette.surfaceGlass),
                ),
            )
            .border(1.dp, palette.borderStrong, RoundedCornerShape(26.dp))
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEach { tab ->
            val selected = tab.route == selectedRoute
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(PillShape)
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(listOf(palette.primary.copy(alpha = 0.22f), palette.secondary.copy(alpha = 0.14f)))
                        } else {
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        },
                    )
                    .clickable { onSelect(tab.route) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (selected) palette.primary.copy(alpha = 0.20f) else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label.text(),
                        tint = if (selected) palette.secondary else palette.textMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(0.dp))
                Text(
                    text = tab.label.text(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) palette.textPrimary else palette.textMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

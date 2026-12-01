package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ads.AdRewardPurpose
import com.example.domain.model.GameMode
import com.example.ui.components.BlockShahrTopBar
import com.example.ui.components.DailyLoginDialog
import com.example.ui.components.LuckyWheelDialog
import com.example.ui.components.RewardedAdDialog
import com.example.ui.components.TutorialOverlayDialog
import com.example.ui.theme.BlockShahrTheme
import com.example.ui.viewmodel.BlockShahrViewModel

object BlockShahrRoutes {
    const val HOME = "home"
    const val MISSIONS = "missions"
    const val SHOP = "shop"
    const val SETTINGS = "settings"
    const val ADVENTURE_MAP = "adventure_map"
    const val RECORDS = "records"
}

private data class BottomNavTab(
    val route: String,
    val labelFa: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val BottomTabs = listOf(
    BottomNavTab(BlockShahrRoutes.HOME, "خانه", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavTab(BlockShahrRoutes.MISSIONS, "مأموریت‌ها", Icons.Rounded.Assignment, Icons.Outlined.Assignment, "nav_missions"),
    BottomNavTab(BlockShahrRoutes.SHOP, "فروشگاه", Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_shop"),
    BottomNavTab(BlockShahrRoutes.SETTINGS, "تنظیمات", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
)

@Composable
fun BlockShahrRoot(viewModel: BlockShahrViewModel) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val stages by viewModel.stages.collectAsStateWithLifecycle()
    val topRecords by viewModel.topRecords.collectAsStateWithLifecycle()
    val todayMissions by viewModel.todayMissions.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val activeGame by viewModel.activeGame.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val showDailyLogin by viewModel.showDailyLoginDialog.collectAsStateWithLifecycle()
    val showLuckyWheel by viewModel.showLuckyWheelDialog.collectAsStateWithLifecycle()
    val pendingAd by viewModel.pendingAdRequest.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    BlockShahrTheme(darkTheme = profile.darkThemeEnabled) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: BlockShahrRoutes.HOME
        val showBottomChrome = activeGame == null && currentRoute in BottomTabs.map { it.route }

        fun navigateTopTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            val currentActiveGame = activeGame
            if (currentActiveGame != null) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                ) { _ ->
                    GameScreen(
                        gameState = currentActiveGame,
                        profile = profile,
                        onBack = { viewModel.exitActiveGame() },
                        onSelectTrayPiece = { viewModel.selectTrayPiece(it) },
                        onPlacePiece = { idx, r, c -> viewModel.placeTrayPiece(idx, r, c) },
                        onBoardCellTapped = { r, c -> viewModel.onBoardCellTapped(r, c) },
                        onToggleHammer = { viewModel.toggleHammerMode() },
                        onShufflePieces = { viewModel.useShuffleBooster() },
                        onRevealLetter = { viewModel.useRevealLetterBooster() },
                        onKeyboardLetterTapped = { viewModel.onKeyboardLetterTapped(it) },
                        onGuessSlotTapped = { viewModel.onGuessSlotTapped(it) },
                        onRestartGame = {
                            when (currentActiveGame.mode) {
                                GameMode.CLASSIC -> viewModel.startClassicGame(forceNew = true)
                                GameMode.ADVENTURE -> currentActiveGame.stageNumber?.let { viewModel.startAdventureStage(it) }
                                GameMode.DAILY_CHALLENGE -> viewModel.startDailyChallenge()
                                GameMode.WEEKLY_CHALLENGE -> viewModel.startWeeklyChallenge()
                                GameMode.SPECIAL_EVENT -> currentActiveGame.specialEvent?.let { viewModel.startSpecialEvent(it) }
                            }
                        },
                        onNextStage = { nextNum -> viewModel.startAdventureStage(nextNum) },
                        onReviveWithCoins = { viewModel.reviveWithCoins() },
                        onReviveWithAd = { viewModel.requestRewardedAd(AdRewardPurpose.SECOND_CHANCE) },
                    )
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 700.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail && showBottomChrome) {
                            NavigationRail(modifier = Modifier.fillMaxHeight().statusBarsPadding()) {
                                BottomTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelFa,
                                            )
                                        },
                                        label = { Text(tab.labelFa) },
                                        modifier = Modifier.testTag(tab.testTag),
                                    )
                                }
                            }
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                if (currentRoute in BottomTabs.map { it.route }) {
                                    BlockShahrTopBar(
                                        coins = profile.coins,
                                        hearts = profile.hearts,
                                        playerName = profile.playerName,
                                        avatarIndex = profile.avatarIndex,
                                        onCoinsClick = { navigateTopTab(BlockShahrRoutes.SHOP) },
                                        onProfileClick = { navigateTopTab(BlockShahrRoutes.SETTINGS) },
                                        modifier = Modifier.statusBarsPadding(),
                                    )
                                }
                            },
                            bottomBar = {
                                if (!useRail && showBottomChrome) {
                                    NavigationBar {
                                        BottomTabs.forEach { tab ->
                                            val selected = currentRoute == tab.route
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { navigateTopTab(tab.route) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.labelFa,
                                                    )
                                                },
                                                label = { Text(tab.labelFa) },
                                                modifier = Modifier.testTag(tab.testTag),
                                            )
                                        }
                                    }
                                }
                            },
                        ) { innerPadding ->
                            NavHost(
                                navController = navController,
                                startDestination = BlockShahrRoutes.HOME,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            ) {
                                composable(BlockShahrRoutes.HOME) {
                                    HomeScreen(
                                        profile = profile,
                                        stages = stages,
                                        achievements = achievements,
                                        currentDayKey = viewModel.repository.currentDayKey(),
                                        currentWeekKey = viewModel.repository.currentWeekKey(),
                                        onStartClassic = { viewModel.startClassicGame() },
                                        onOpenAdventureMap = { navController.navigate(BlockShahrRoutes.ADVENTURE_MAP) },
                                        onStartDailyChallenge = { viewModel.startDailyChallenge() },
                                        onStartWeeklyChallenge = { viewModel.startWeeklyChallenge() },
                                        onClaimWeeklyReward = { viewModel.claimWeeklyReward() },
                                        onOpenRecords = { navController.navigate(BlockShahrRoutes.RECORDS) },
                                        onOpenDailyLogin = { viewModel.openDailyLoginDialog() },
                                        onOpenLuckyWheel = { viewModel.openLuckyWheelDialog() },
                                        onStartSpecialEvent = { viewModel.startSpecialEvent(it) },
                                    )
                                }

                                composable(BlockShahrRoutes.ADVENTURE_MAP) {
                                    AdventureMapScreen(
                                        stagesProgress = stages,
                                        onStartStage = { stageNum -> viewModel.startAdventureStage(stageNum) },
                                        onBack = { navController.popBackStack() },
                                    )
                                }

                                composable(BlockShahrRoutes.RECORDS) {
                                    RecordsAchievementsScreen(
                                        profile = profile,
                                        topRecords = topRecords,
                                        achievementsState = achievements,
                                        onClaimAchievement = { viewModel.claimAchievement(it) },
                                        onBack = { navController.popBackStack() },
                                    )
                                }

                                composable(BlockShahrRoutes.MISSIONS) {
                                    MissionsScreen(
                                        currentDayKey = viewModel.repository.currentDayKey(),
                                        missionsProgress = todayMissions,
                                        onClaimMission = { viewModel.claimMission(it) },
                                        onOpenDailyLogin = { viewModel.openDailyLoginDialog() },
                                        onOpenLuckyWheel = { viewModel.openLuckyWheelDialog() },
                                    )
                                }

                                composable(BlockShahrRoutes.SHOP) {
                                    ShopScreen(
                                        profile = profile,
                                        onBuyBooster = { viewModel.buyBooster(it) },
                                        onBuyFullHearts = { viewModel.buyFullHearts() },
                                        onRequestRewardedAd = { purpose, booster ->
                                            viewModel.requestRewardedAd(purpose, booster)
                                        },
                                    )
                                }

                                composable(BlockShahrRoutes.SETTINGS) {
                                    SettingsScreen(
                                        profile = profile,
                                        adAdapterInfoFa = viewModel.adAdapter.providerNameFa,
                                        onSaveProfile = { name, avatar -> viewModel.updatePlayerProfile(name, avatar) },
                                        onToggleSfx = { viewModel.setSfxEnabled(it) },
                                        onToggleMusic = { viewModel.setMusicEnabled(it) },
                                        onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                                        onSfxVolumeChange = { viewModel.setSfxVolume(it) },
                                        onMusicVolumeChange = { viewModel.setMusicVolume(it) },
                                        onToggleDarkTheme = { viewModel.setDarkTheme(it) },
                                        onOpenTutorial = { viewModel.reopenTutorial() },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Global Overlays & Dialogs
            if (!profile.tutorialSeen) {
                TutorialOverlayDialog(onFinish = { viewModel.markTutorialSeen() })
            } else if (showDailyLogin) {
                val today = viewModel.repository.currentDayKey()
                val alreadyClaimed = profile.lastLoginClaimDay >= today
                val previewIndex = if (alreadyClaimed) {
                    profile.loginStreakDay
                } else if (profile.lastLoginClaimDay == today - 1L) {
                    (profile.loginStreakDay + 1) % 7
                } else {
                    0
                }
                DailyLoginDialog(
                    currentStreakDay = previewIndex,
                    alreadyClaimedToday = alreadyClaimed,
                    onClaim = { viewModel.claimDailyLoginReward() },
                    onDismiss = { viewModel.closeDailyLoginDialog() },
                )
            }

            if (showLuckyWheel) {
                LuckyWheelDialog(
                    hasFreeSpin = profile.lastFreeWheelDay < viewModel.repository.currentDayKey(),
                    coins = profile.coins,
                    onSpin = { useCoins -> viewModel.spinLuckyWheel(useCoins) },
                    onWatchAdSpin = { viewModel.requestRewardedAd(AdRewardPurpose.WHEEL_SPIN) },
                    onDismiss = { viewModel.closeLuckyWheelDialog() },
                )
            }

            pendingAd?.let { req ->
                RewardedAdDialog(
                    purpose = req.purpose,
                    providerInfoFa = viewModel.adAdapter.providerNameFa,
                    onComplete = { viewModel.completeRewardedAd() },
                    onCancel = { viewModel.cancelRewardedAd() },
                )
            }
        }
    }
}

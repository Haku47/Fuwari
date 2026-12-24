package io.github.haku47.fuwari.ui.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.core.di.AppContainer
import io.github.haku47.fuwari.core.reminder.StudyReminderScheduler
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.ui.screens.about.AboutScreen
import io.github.haku47.fuwari.ui.screens.about.OpenSourceLicensesScreen
import io.github.haku47.fuwari.ui.screens.aksara.AksaraScreen
import io.github.haku47.fuwari.ui.screens.aksara.AksaraViewModel
import io.github.haku47.fuwari.ui.screens.auth.AuthScreen
import io.github.haku47.fuwari.ui.screens.auth.AuthViewModel
import io.github.haku47.fuwari.ui.screens.bunpou.BunpouScreen
import io.github.haku47.fuwari.ui.screens.bunpou.BunpouViewModel
import io.github.haku47.fuwari.ui.screens.deck.CustomDeckScreen
import io.github.haku47.fuwari.ui.screens.deck.CustomDeckViewModel
import io.github.haku47.fuwari.ui.screens.dictionary.DictionaryScreen
import io.github.haku47.fuwari.ui.screens.dictionary.DictionaryViewModel
import io.github.haku47.fuwari.ui.screens.jft.JftSswScreen
import io.github.haku47.fuwari.ui.screens.jft.JftSswViewModel
import io.github.haku47.fuwari.ui.screens.jft.KeigoLabScreen
import io.github.haku47.fuwari.ui.screens.leaderboard.LeaderboardScreen
import io.github.haku47.fuwari.ui.screens.leaderboard.LeaderboardViewModel
import io.github.haku47.fuwari.ui.screens.lesson.LessonScreen
import io.github.haku47.fuwari.ui.screens.lesson.LessonViewModel
import io.github.haku47.fuwari.ui.screens.path.CourseCatalogFullScreenDialog
import io.github.haku47.fuwari.ui.screens.path.DojoShopDialog
import io.github.haku47.fuwari.ui.screens.path.LearningPathScreen
import io.github.haku47.fuwari.ui.screens.path.LearningPathViewModel
import io.github.haku47.fuwari.ui.screens.practice.ConjugationDrillScreen
import io.github.haku47.fuwari.ui.screens.practice.MiniMoshiScreen
import io.github.haku47.fuwari.ui.screens.practice.MiniMoshiViewModel
import io.github.haku47.fuwari.ui.screens.practice.PracticeScreen
import io.github.haku47.fuwari.ui.screens.practice.PracticeViewModel
import io.github.haku47.fuwari.ui.screens.profile.ProfileScreen
import io.github.haku47.fuwari.ui.screens.profile.ProfileViewModel
import io.github.haku47.fuwari.ui.screens.splash.WelcomeCourseScreen
import io.github.haku47.fuwari.ui.screens.story.StoryScreen
import io.github.haku47.fuwari.ui.screens.story.StoryViewModel
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private data class BottomTab(
    val route: String,
    val contentDesc: String,
    @DrawableRes val iconRes: Int,
    val accentHex: Long
)

private val BOTTOM_TABS = listOf(
    BottomTab(FuwariRoutes.PATH, "Learn", R.drawable.ic_nav_learn, 0xFFFF5E7E),
    BottomTab(FuwariRoutes.AKSARA, "Kana", R.drawable.ic_nav_kana, 0xFF6C7BFF),
    BottomTab(FuwariRoutes.LEADERBOARD, "Rank", R.drawable.ic_nav_rank, 0xFF2EC4B6),
    BottomTab(FuwariRoutes.PRACTICE, "Practice", R.drawable.ic_nav_practice, 0xFFFF6B8B),
    BottomTab(FuwariRoutes.PROFILE, "Profile", R.drawable.ic_nav_profile, 0xFFB388FF)
)

@Composable
fun FuwariNavGraph(
    container: AppContainer,
    startDestination: String = FuwariRoutes.PATH
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val pathViewModel = remember {
        LearningPathViewModel(
            curriculumRepository = container.curriculumRepository,
            progressRepository = container.progressRepository,
            preferencesRepository = container.preferencesRepository,
            placementTestEngine = container.placementTestEngine
        )
    }
    val aksaraViewModel = remember {
        AksaraViewModel(
            kanjiRepository = container.kanjiRepository,
            preferencesRepository = container.preferencesRepository,
            ttsManager = container.ttsManager,
            customDeckRepository = container.customDeckRepository
        )
    }
    val practiceViewModel = remember {
        PracticeViewModel(
            progressRepository = container.progressRepository,
            kanjiRepository = container.kanjiRepository,
            preferencesRepository = container.preferencesRepository,
            ttsManager = container.ttsManager
        )
    }
    val profileViewModel = remember {
        ProfileViewModel(
            authRepository = container.authRepository,
            progressRepository = container.progressRepository,
            preferencesRepository = container.preferencesRepository,
            ttsManager = container.ttsManager
        )
    }
    val customDeckViewModel = remember {
        CustomDeckViewModel(
            customDeckRepository = container.customDeckRepository,
            preferencesRepository = container.preferencesRepository,
            ttsManager = container.ttsManager
        )
    }
    val jftSswViewModel = remember {
        JftSswViewModel(
            jftSswRepository = container.jftSswRepository,
            customDeckRepository = container.customDeckRepository,
            preferencesRepository = container.preferencesRepository,
            ttsManager = container.ttsManager
        )
    }
    val storyViewModel = remember {
        StoryViewModel(
            storyRepository = container.storyRepository,
            customDeckRepository = container.customDeckRepository,
            preferencesRepository = container.preferencesRepository,
            ttsManager = container.ttsManager
        )
    }
    val leaderboardViewModel = remember {
        LeaderboardViewModel(
            progressRepository = container.progressRepository,
            preferencesRepository = container.preferencesRepository
        )
    }
    val bunpouViewModel = remember {
        BunpouViewModel(
            bunpouRepository = container.bunpouRepository,
            customDeckRepository = container.customDeckRepository,
            preferencesRepository = container.preferencesRepository,
            offlineAudioPlayer = container.offlineAudioPlayer
        )
    }
    val dictionaryViewModel = remember {
        DictionaryViewModel(
            dictionaryRepository = container.dictionaryRepository,
            customDeckRepository = container.customDeckRepository,
            preferencesRepository = container.preferencesRepository,
            offlineAudioPlayer = container.offlineAudioPlayer
        )
    }

    val showBottomBar = currentRoute in setOf(
        FuwariRoutes.PATH,
        FuwariRoutes.AKSARA,
        FuwariRoutes.PRACTICE,
        FuwariRoutes.LEADERBOARD,
        FuwariRoutes.PROFILE
    )
    val colors = FuwariTheme.colors
    val pathState by pathViewModel.uiState.collectAsStateWithLifecycle()
    val isId = pathState.isIndonesian
    var showProfileMenu by remember { mutableStateOf(false) }
    var profileStartOnSettings by remember { mutableStateOf(false) }
    var profileTabNonce by remember { mutableIntStateOf(0) }

    val navigateToProfileTab: (Boolean) -> Unit = { openSettings ->
        profileStartOnSettings = openSettings
        profileTabNonce++
        showProfileMenu = false
        navController.navigate(FuwariRoutes.PROFILE) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    color = colors.background,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BOTTOM_TABS.forEach { tab ->
                                val isProfileMenuTab = tab.route == FuwariRoutes.PROFILE
                                val isScriptLabTab = tab.route == FuwariRoutes.AKSARA
                                val selected = currentRoute == tab.route || (isProfileMenuTab && showProfileMenu)
                                val resolvedIconRes = if (isScriptLabTab) {
                                    when (pathState.activeCourse) {
                                        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> R.drawable.ic_nav_kana
                                        LearningCourse.ENGLISH -> R.drawable.ic_nav_en_lab
                                        LearningCourse.JAVANESE -> R.drawable.ic_nav_jv_lab
                                        LearningCourse.KOREAN -> R.drawable.ic_nav_kr_lab
                                    }
                                } else tab.iconRes
                                val resolvedAccentHex = if (isScriptLabTab) {
                                    when (pathState.activeCourse) {
                                        LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> 0xFF6C7BFF
                                        LearningCourse.ENGLISH -> 0xFF3B82F6
                                        LearningCourse.JAVANESE -> 0xFFF4C430
                                        LearningCourse.KOREAN -> 0xFFE11D48
                                    }
                                } else tab.accentHex
                                val accent = Color(resolvedAccentHex)
                                Box {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) accent.copy(alpha = 0.16f) else Color.Transparent,
                                        border = if (selected) BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)) else null,
                                        modifier = Modifier
                                            .size(width = 56.dp, height = 46.dp)
                                            .clickable {
                                                if (isProfileMenuTab) {
                                                    showProfileMenu = !showProfileMenu
                                                } else {
                                                    showProfileMenu = false
                                                    navController.navigate(tab.route) {
                                                        popUpTo(navController.graph.findStartDestination().id) {
                                                            saveState = true
                                                        }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Image(
                                                painter = painterResource(id = resolvedIconRes),
                                                contentDescription = tab.contentDesc,
                                                modifier = Modifier
                                                    .size(if (selected) 32.dp else 28.dp)
                                                    .alpha(if (selected) 1f else 0.78f)
                                            )
                                        }
                                    }

                                    if (isProfileMenuTab) {
                                        DropdownMenu(
                                            expanded = showProfileMenu,
                                            onDismissRequest = { showProfileMenu = false },
                                            containerColor = colors.surfaceCard,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, colors.cardBorder)
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isId) "Profil" else "Profile",
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.textPrimary
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.skyPrimary)
                                                },
                                                onClick = { navigateToProfileTab(false) }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isId) "Pengaturan" else "Settings",
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.textPrimary
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.matchaPrimary)
                                                },
                                                onClick = { navigateToProfileTab(true) }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isId) "Tentang Fuwari" else "About Fuwari",
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = colors.textPrimary
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.goldPrimary)
                                                },
                                                onClick = {
                                                    showProfileMenu = false
                                                    navController.navigate(FuwariRoutes.ABOUT)
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isId) "Lisensi Open Source" else "Open Source Licenses",
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = colors.textPrimary
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = colors.textSecondary)
                                                },
                                                onClick = {
                                                    showProfileMenu = false
                                                    navController.navigate(FuwariRoutes.LICENSES)
                                                }
                                            )
                                            HorizontalDivider(color = colors.cardBorder)
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isId) "Keluar" else "Log Out",
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.coralPrimary
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = colors.coralPrimary)
                                                },
                                                onClick = {
                                                    showProfileMenu = false
                                                    profileViewModel.logout {
                                                        navController.navigate(FuwariRoutes.WELCOME) {
                                                            popUpTo(0) { inclusive = true }
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else innerPadding.calculateTopPadding() * 0f)
        ) {
            composable(FuwariRoutes.WELCOME) {
                WelcomeCourseScreen(
                    initialCourse = pathState.activeCourse,
                    isIndonesian = pathState.isIndonesian,
                    onContinueToAuth = { chosenCourse ->
                        pathViewModel.switchCourse(chosenCourse)
                        navController.navigate(FuwariRoutes.AUTH)
                    }
                )
            }

            composable(FuwariRoutes.AUTH) {
                val authViewModel = remember {
                    AuthViewModel(
                        authRepository = container.authRepository,
                        progressRepository = container.progressRepository,
                        preferencesRepository = container.preferencesRepository
                    )
                }
                val state by authViewModel.uiState.collectAsStateWithLifecycle()
                val onAuthDone = {
                    navController.navigate(FuwariRoutes.PATH) {
                        popUpTo(FuwariRoutes.AUTH) { inclusive = true }
                    }
                }
                AuthScreen(
                    uiState = state,
                    onSwitchMode = authViewModel::switchMode,
                    onLogin = { id, pw -> authViewModel.login(id, pw, onAuthDone) },
                    onRegister = { u, e, p, cp, q, a ->
                        authViewModel.register(u, e, p, cp, q, a, onAuthDone)
                    },
                    onLookupQuestion = authViewModel::lookupSecurityQuestion,
                    onResetPassword = authViewModel::resetPassword,
                    onContinueAsGuest = { authViewModel.continueAsGuest(onAuthDone) }
                )
            }

            composable(FuwariRoutes.PATH) {
                val state by pathViewModel.uiState.collectAsStateWithLifecycle()
                LearningPathScreen(
                    uiState = state,
                    onSwitchCourse = pathViewModel::switchCourse,
                    onToggleCourseSwitcher = pathViewModel::setShowCourseSwitcher,
                    onSwitchJlpt = pathViewModel::switchJlptLevel,
                    onToggleJlptSwitcher = pathViewModel::setShowJlptSwitcher,
                    onOpenGuidebook = pathViewModel::openGuidebook,
                    onTogglePlacementTest = pathViewModel::setShowPlacementTest,
                    onSubmitPlacementTest = pathViewModel::submitPlacementTest,
                    onStartLesson = { lessonId ->
                        navController.navigate(FuwariRoutes.lesson(lessonId, isRefill = false))
                    },
                    onOpenCourseCatalog = { navController.navigate(FuwariRoutes.COURSE_CATALOG) },
                    onOpenDojoShop = { navController.navigate(FuwariRoutes.DOJO_SHOP) }
                )
            }

            composable(FuwariRoutes.COURSE_CATALOG) {
                CourseCatalogFullScreenDialog(
                    activeCourse = pathState.activeCourse,
                    isIndonesian = pathState.isIndonesian,
                    onConfirmCourse = { course ->
                        pathViewModel.switchCourse(course)
                        navController.popBackStack()
                    },
                    onDismiss = { navController.popBackStack() }
                )
            }

            composable(FuwariRoutes.DOJO_SHOP) {
                DojoShopDialog(
                    totalXp = pathState.totalXp,
                    streakDays = pathState.streakDays,
                    zenMode = pathState.zenMode,
                    isIndonesian = pathState.isIndonesian,
                    onOpenFreezeInfo = {
                        navController.popBackStack()
                        pathViewModel.setShowJlptSwitcher(true)
                    },
                    onDismiss = { navController.popBackStack() }
                )
            }

            composable(FuwariRoutes.AKSARA) {
                val state by aksaraViewModel.uiState.collectAsStateWithLifecycle()
                AksaraScreen(
                    uiState = state.copy(
                        activeCourse = pathState.activeCourse,
                        isIndonesian = pathState.isIndonesian
                    ),
                    onSelectTab = aksaraViewModel::selectTab,
                    onSelectJlptFilter = aksaraViewModel::selectJlptFilter,
                    onToggleRadicalFilter = aksaraViewModel::toggleRadicalFilter,
                    onSearchChange = aksaraViewModel::updateSearchQuery,
                    onToggleBookmarkedOnly = aksaraViewModel::toggleBookmarkedOnly,
                    onOpenDetail = aksaraViewModel::openDetail,
                    onSpeak = aksaraViewModel::speak,
                    onToggleBookmark = aksaraViewModel::toggleBookmark,
                    onSaveToDeck = aksaraViewModel::saveToCustomDeck,
                    onSaveQuickCard = aksaraViewModel::saveQuickCard,
                    onSrsRate = aksaraViewModel::recordSrs
                )
            }

            composable(FuwariRoutes.PRACTICE) {
                val state by practiceViewModel.uiState.collectAsStateWithLifecycle()
                val aksaraState by aksaraViewModel.uiState.collectAsStateWithLifecycle()
                PracticeScreen(
                    uiState = state.copy(
                        activeCourse = pathState.activeCourse,
                        isIndonesian = pathState.isIndonesian
                    ),
                    availableKanji = aksaraState.items,
                    onStartFreeHeartRefill = {
                        navController.navigate(FuwariRoutes.lesson("refill", isRefill = true))
                    },
                    onStartCalligraphyDrill = practiceViewModel::startCalligraphyDrill,
                    onCloseCalligraphyDrill = practiceViewModel::closeCalligraphyDrill,
                    onDismissMistake = practiceViewModel::dismissMistake,
                    onSelectSessionFilter = practiceViewModel::setSessionFilter,
                    onSelectTtsSpeed = practiceViewModel::setTtsSpeed,
                    onStartListeningDrill = practiceViewModel::startListeningDrill,
                    onSpeakListeningPrompt = practiceViewModel::speakListeningPrompt,
                    onSubmitListeningAnswer = practiceViewModel::submitListeningAnswer,
                    onNextListeningQuestion = practiceViewModel::nextListeningQuestion,
                    onCloseListeningDrill = practiceViewModel::closeListeningDrill,
                    onOpenCustomDecks = { navController.navigate(FuwariRoutes.CUSTOM_DECKS) },
                    onOpenJftSsw = { navController.navigate(FuwariRoutes.JFT_SSW) },
                    onOpenStories = { navController.navigate(FuwariRoutes.STORIES) },
                    onOpenBunpou = { navController.navigate(FuwariRoutes.BUNPOU) },
                    onOpenMiniMoshi = { navController.navigate(FuwariRoutes.MINI_MOSHI) },
                    onOpenDictionary = { navController.navigate(FuwariRoutes.DICTIONARY) },
                    onOpenConjugation = { navController.navigate(FuwariRoutes.CONJUGATION) },
                    onOpenKeigoLab = { navController.navigate(FuwariRoutes.KEIGO_LAB) }
                )
            }

            composable(FuwariRoutes.LEADERBOARD) {
                val lbState by leaderboardViewModel.uiState.collectAsStateWithLifecycle()
                LeaderboardScreen(
                    uiState = lbState.copy(
                        activeCourse = pathState.activeCourse,
                        isIndonesian = pathState.isIndonesian
                    ),
                    onToggleCheer = leaderboardViewModel::toggleCheer
                )
            }

            composable(FuwariRoutes.PROFILE) {
                val state by profileViewModel.uiState.collectAsStateWithLifecycle()
                val context = LocalContext.current
                ProfileScreen(
                    uiState = state.copy(activeCourse = pathState.activeCourse),
                    onUpdateProfile = profileViewModel::updateProfile,
                    onSetThemeMode = profileViewModel::setThemeMode,
                    onSetLanguage = profileViewModel::setLanguage,
                    onSetShowFurigana = profileViewModel::setShowFurigana,
                    onSetShowRomaji = profileViewModel::setShowRomaji,
                    onSetShowStrokeGuide = profileViewModel::setShowStrokeGuide,
                    onSetStrokeSensitivity = profileViewModel::setStrokeSensitivity,
                    onSetZenMode = profileViewModel::setZenMode,
                    onSetDeafFriendlyMode = profileViewModel::setDeafFriendlyMode,
                    onSetTtsSpeed = profileViewModel::setTtsSpeed,
                    onSetReminder = { enabled, hour, minute ->
                        profileViewModel.setReminder(enabled, hour, minute)
                        if (enabled) {
                            StudyReminderScheduler.scheduleDaily(
                                context = context,
                                hour = hour ?: state.reminderHour,
                                minute = minute ?: state.reminderMinute
                            )
                        } else {
                            StudyReminderScheduler.cancel(context)
                        }
                    },
                    onSetFontScale = profileViewModel::setFontScale,
                    onSetHighContrast = profileViewModel::setHighContrast,
                    onGenerateBackupJson = profileViewModel::generateBackupJson,
                    onImportBackupJson = profileViewModel::importBackupJson,
                    onExportSuccess = profileViewModel::notifyExportSuccess,
                    onClearMessage = profileViewModel::clearBackupMessage,
                    onOpenAbout = { navController.navigate(FuwariRoutes.ABOUT) },
                    onLogout = {
                        profileViewModel.logout {
                            navController.navigate(FuwariRoutes.WELCOME) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    openSettingsDirectly = profileStartOnSettings,
                    tabRequestNonce = profileTabNonce
                )
            }

            composable(FuwariRoutes.ABOUT) {
                AboutScreen(
                    isIndonesian = pathState.isIndonesian,
                    onBack = { navController.popBackStack() },
                    onOpenLicenses = { navController.navigate(FuwariRoutes.LICENSES) }
                )
            }

            composable(FuwariRoutes.LICENSES) {
                OpenSourceLicensesScreen(
                    isIndonesian = pathState.isIndonesian,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(FuwariRoutes.CUSTOM_DECKS) {
                val deckState by customDeckViewModel.uiState.collectAsStateWithLifecycle()
                CustomDeckScreen(
                    uiState = deckState,
                    onBack = { navController.popBackStack() },
                    onSelectDeck = customDeckViewModel::selectDeck,
                    onCreateDeck = customDeckViewModel::createDeck,
                    onDeleteDeck = customDeckViewModel::deleteDeck,
                    onAddCard = customDeckViewModel::addCard,
                    onDeleteCard = customDeckViewModel::deleteCard,
                    onExportAllJson = customDeckViewModel::exportAllDecksJson,
                    onImportText = customDeckViewModel::importDecksFromText,
                    onExportSuccess = customDeckViewModel::notifyExportSuccess,
                    onClearMessage = customDeckViewModel::clearStatusMessage,
                    onSpeak = customDeckViewModel::speak
                )
            }

            composable(FuwariRoutes.JFT_SSW) {
                val jftState by jftSswViewModel.uiState.collectAsStateWithLifecycle()
                JftSswScreen(
                    uiState = jftState,
                    onBack = { navController.popBackStack() },
                    onSelectSswField = jftSswViewModel::selectSswField,
                    onSaveMensetsuNote = jftSswViewModel::saveMensetsuNote,
                    onSaveTermToDeck = jftSswViewModel::saveSswTermToDeck,
                    onSpeak = jftSswViewModel::speak,
                    onClearMessage = jftSswViewModel::clearMessage
                )
            }

            composable(FuwariRoutes.STORIES) {
                val storyState by storyViewModel.uiState.collectAsStateWithLifecycle()
                StoryScreen(
                    uiState = storyState,
                    onBack = { navController.popBackStack() },
                    onSelectStory = storyViewModel::selectStory,
                    onOpenLookup = storyViewModel::openVocabLookup,
                    onToggleFurigana = storyViewModel::toggleFurigana,
                    onSaveVocabToDeck = storyViewModel::saveVocabToDeck,
                    onSpeak = storyViewModel::speak,
                    onClearMessage = storyViewModel::clearMessage
                )
            }

            composable(FuwariRoutes.BUNPOU) {
                val bpState by bunpouViewModel.uiState.collectAsStateWithLifecycle()
                BunpouScreen(
                    uiState = bpState,
                    onSelectFilter = bunpouViewModel::selectFilter,
                    onQueryChange = bunpouViewModel::updateQuery,
                    onSpeak = bunpouViewModel::speak,
                    onSaveToDeck = bunpouViewModel::saveToDeck,
                    onClearMessage = bunpouViewModel::clearMessage,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(FuwariRoutes.MINI_MOSHI) {
                val moshiVm = remember {
                    MiniMoshiViewModel(
                        curriculumRepository = container.curriculumRepository,
                        progressRepository = container.progressRepository,
                        preferencesRepository = container.preferencesRepository,
                        offlineAudioPlayer = container.offlineAudioPlayer
                    )
                }
                val moshiState by moshiVm.uiState.collectAsStateWithLifecycle()
                MiniMoshiScreen(
                    uiState = moshiState,
                    onSelectTrack = moshiVm::selectTrack,
                    onSetReadingVocabOnly = moshiVm::setReadingVocabOnly,
                    onStartExam = moshiVm::startExam,
                    onSubmitAnswer = moshiVm::submitAnswer,
                    onResetExam = moshiVm::resetExam,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(FuwariRoutes.DICTIONARY) {
                val dictState by dictionaryViewModel.uiState.collectAsStateWithLifecycle()
                DictionaryScreen(
                    uiState = dictState,
                    onQueryChange = dictionaryViewModel::updateQuery,
                    onSelectPosFilter = dictionaryViewModel::selectPosFilter,
                    onSelectJlptFilter = dictionaryViewModel::selectJlptFilter,
                    onSpeak = dictionaryViewModel::speak,
                    onSaveToDeck = dictionaryViewModel::saveToDeck,
                    onClearMessage = dictionaryViewModel::clearMessage,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(FuwariRoutes.CONJUGATION) {
                ConjugationDrillScreen(
                    isIndonesian = pathState.isIndonesian,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(FuwariRoutes.KEIGO_LAB) {
                var keigoEntries by remember { mutableStateOf<List<io.github.haku47.fuwari.data.model.KeigoLabEntryDto>>(emptyList()) }
                val scope = rememberCoroutineScope()
                val practiceState by practiceViewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    keigoEntries = runCatching { container.keigoLabRepository.loadEntries() }.getOrDefault(emptyList())
                }
                KeigoLabScreen(
                    entries = keigoEntries,
                    isIndonesian = pathState.isIndonesian,
                    deafFriendlyMode = practiceState.deafFriendlyMode,
                    onSpeak = { text -> container.offlineAudioPlayer.playOrSpeak(null, text) },
                    onSaveToDeck = { entry ->
                        scope.launch {
                            container.customDeckRepository.quickSaveKanjiCard(
                                front = "${entry.baseVerb} (${entry.sonkeigo})",
                                reading = entry.kenjougo,
                                back = if (pathState.isIndonesian) entry.meaningId else entry.meaningEn
                            )
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = FuwariRoutes.LESSON,
                arguments = listOf(
                    navArgument("lessonId") { type = NavType.StringType },
                    navArgument("refill") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { entry ->
                val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                val isRefill = entry.arguments?.getBoolean("refill") ?: false
                val lessonViewModel = remember(lessonId, isRefill) {
                    LessonViewModel(
                        lessonId = lessonId,
                        isRefillDrill = isRefill,
                        curriculumRepository = container.curriculumRepository,
                        progressRepository = container.progressRepository,
                        preferencesRepository = container.preferencesRepository,
                        ttsManager = container.ttsManager
                    )
                }
                val state by lessonViewModel.uiState.collectAsStateWithLifecycle()
                LessonScreen(
                    uiState = state,
                    onSpeak = lessonViewModel::speak,
                    onSubmitAnswer = lessonViewModel::submitAnswer,
                    onContinue = lessonViewModel::continueToNext,
                    onStartFreeRefill = lessonViewModel::startFreeHeartRefill,
                    onToggleFurigana = lessonViewModel::toggleFurigana,
                    onToggleRomaji = lessonViewModel::toggleRomaji,
                    onExit = { navController.popBackStack() }
                )
            }
        }
    }
}

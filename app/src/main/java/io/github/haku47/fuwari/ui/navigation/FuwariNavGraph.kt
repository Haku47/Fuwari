package io.github.haku47.fuwari.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.haku47.fuwari.core.di.AppContainer
import io.github.haku47.fuwari.core.reminder.StudyReminderScheduler
import io.github.haku47.fuwari.ui.screens.about.AboutScreen
import io.github.haku47.fuwari.ui.screens.about.OpenSourceLicensesScreen
import io.github.haku47.fuwari.ui.screens.aksara.AksaraScreen
import io.github.haku47.fuwari.ui.screens.aksara.AksaraViewModel
import io.github.haku47.fuwari.ui.screens.auth.AuthScreen
import io.github.haku47.fuwari.ui.screens.auth.AuthViewModel
import io.github.haku47.fuwari.ui.screens.deck.CustomDeckScreen
import io.github.haku47.fuwari.ui.screens.deck.CustomDeckViewModel
import io.github.haku47.fuwari.ui.screens.jft.JftSswScreen
import io.github.haku47.fuwari.ui.screens.jft.JftSswViewModel
import io.github.haku47.fuwari.ui.screens.lesson.LessonScreen
import io.github.haku47.fuwari.ui.screens.lesson.LessonViewModel
import io.github.haku47.fuwari.ui.screens.path.LearningPathScreen
import io.github.haku47.fuwari.ui.screens.path.LearningPathViewModel
import io.github.haku47.fuwari.ui.screens.practice.PracticeScreen
import io.github.haku47.fuwari.ui.screens.practice.PracticeViewModel
import io.github.haku47.fuwari.ui.screens.profile.ProfileScreen
import io.github.haku47.fuwari.ui.screens.profile.ProfileViewModel
import io.github.haku47.fuwari.ui.screens.story.StoryScreen
import io.github.haku47.fuwari.ui.screens.story.StoryViewModel
import io.github.haku47.fuwari.ui.theme.FuwariTheme

private data class BottomTab(
    val route: String,
    val labelEn: String,
    val labelId: String,
    val icon: ImageVector
)

private val BOTTOM_TABS = listOf(
    BottomTab(FuwariRoutes.PATH, "Learn", "Belajar", Icons.Rounded.AutoStories),
    BottomTab(FuwariRoutes.AKSARA, "Kana", "Aksara", Icons.Rounded.Translate),
    BottomTab(FuwariRoutes.PRACTICE, "Practice", "Latihan", Icons.Rounded.FitnessCenter),
    BottomTab(FuwariRoutes.PROFILE, "Profile", "Profil", Icons.Rounded.Person)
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

    val showBottomBar = currentRoute in setOf(
        FuwariRoutes.PATH,
        FuwariRoutes.AKSARA,
        FuwariRoutes.PRACTICE,
        FuwariRoutes.PROFILE
    )
    val colors = FuwariTheme.colors
    val pathState by pathViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = colors.surfaceCard
                ) {
                    BOTTOM_TABS.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                            label = { Text(if (pathState.isIndonesian) tab.labelId else tab.labelEn) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.skyPrimary,
                                selectedTextColor = colors.skyPrimary,
                                indicatorColor = colors.skyContainer,
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary
                            )
                        )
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
                    onSwitchJlpt = pathViewModel::switchJlptLevel,
                    onToggleJlptSwitcher = pathViewModel::setShowJlptSwitcher,
                    onOpenGuidebook = pathViewModel::openGuidebook,
                    onTogglePlacementTest = pathViewModel::setShowPlacementTest,
                    onSubmitPlacementTest = pathViewModel::submitPlacementTest,
                    onStartLesson = { lessonId ->
                        navController.navigate(FuwariRoutes.lesson(lessonId, isRefill = false))
                    }
                )
            }

            composable(FuwariRoutes.AKSARA) {
                val state by aksaraViewModel.uiState.collectAsStateWithLifecycle()
                AksaraScreen(
                    uiState = state,
                    onSelectTab = aksaraViewModel::selectTab,
                    onSelectJlptFilter = aksaraViewModel::selectJlptFilter,
                    onToggleRadicalFilter = aksaraViewModel::toggleRadicalFilter,
                    onSearchChange = aksaraViewModel::updateSearchQuery,
                    onToggleBookmarkedOnly = aksaraViewModel::toggleBookmarkedOnly,
                    onOpenDetail = aksaraViewModel::openDetail,
                    onSpeak = aksaraViewModel::speak,
                    onToggleBookmark = aksaraViewModel::toggleBookmark,
                    onSaveToDeck = aksaraViewModel::saveToCustomDeck,
                    onSrsRate = aksaraViewModel::recordSrs
                )
            }

            composable(FuwariRoutes.PRACTICE) {
                val state by practiceViewModel.uiState.collectAsStateWithLifecycle()
                val aksaraState by aksaraViewModel.uiState.collectAsStateWithLifecycle()
                PracticeScreen(
                    uiState = state,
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
                    onOpenStories = { navController.navigate(FuwariRoutes.STORIES) }
                )
            }

            composable(FuwariRoutes.PROFILE) {
                val state by profileViewModel.uiState.collectAsStateWithLifecycle()
                val context = LocalContext.current
                ProfileScreen(
                    uiState = state,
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
                            navController.navigate(FuwariRoutes.AUTH) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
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

package io.github.haku47.fuwari.core.di

import android.content.Context
import io.github.haku47.fuwari.core.perf.JapaneseTtsManager
import io.github.haku47.fuwari.core.perf.OfflineAudioPlayer
import io.github.haku47.fuwari.data.local.FuwariDatabase
import io.github.haku47.fuwari.data.repository.AuthRepository
import io.github.haku47.fuwari.data.repository.BunpouRepository
import io.github.haku47.fuwari.data.repository.CurriculumRepository
import io.github.haku47.fuwari.data.repository.CustomDeckRepository
import io.github.haku47.fuwari.data.repository.DictionaryRepository
import io.github.haku47.fuwari.data.repository.JftSswRepository
import io.github.haku47.fuwari.data.repository.KanjiRepository
import io.github.haku47.fuwari.data.repository.KeigoLabRepository
import io.github.haku47.fuwari.data.repository.LocalAuthRepository
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.StoryRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import io.github.haku47.fuwari.domain.usecase.PlacementTestEngine
import io.github.haku47.fuwari.domain.usecase.Sm2SrsCalculator
import io.github.haku47.fuwari.domain.usecase.StreakAndXpEngine
import kotlinx.serialization.json.Json

/**
 * Lightweight manual DI container avoiding reflection overhead at startup.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    val database: FuwariDatabase by lazy {
        FuwariDatabase.getInstance(appContext)
    }

    val ttsManager: JapaneseTtsManager by lazy {
        JapaneseTtsManager(appContext)
    }

    val offlineAudioPlayer: OfflineAudioPlayer by lazy {
        OfflineAudioPlayer(appContext, ttsManager)
    }

    val bunpouRepository: BunpouRepository by lazy {
        BunpouRepository(appContext, json)
    }

    val dictionaryRepository: DictionaryRepository by lazy {
        DictionaryRepository(
            context = appContext,
            dictionaryDao = database.dictionaryDao(),
            preferencesRepository = preferencesRepository,
            json = json
        )
    }

    val keigoLabRepository: KeigoLabRepository by lazy {
        KeigoLabRepository(appContext, json)
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val authRepository: AuthRepository by lazy {
        LocalAuthRepository(
            context = appContext,
            json = json
        )
    }

    val streakAndXpEngine: StreakAndXpEngine by lazy {
        StreakAndXpEngine()
    }

    val sm2SrsCalculator: Sm2SrsCalculator by lazy {
        Sm2SrsCalculator()
    }

    val placementTestEngine: PlacementTestEngine by lazy {
        PlacementTestEngine()
    }

    val curriculumRepository: CurriculumRepository by lazy {
        CurriculumRepository(
            context = appContext,
            curriculumDao = database.curriculumDao(),
            preferencesRepository = preferencesRepository,
            json = json
        )
    }

    val kanjiRepository: KanjiRepository by lazy {
        KanjiRepository(
            context = appContext,
            kanjiDao = database.kanjiDao(),
            progressDao = database.progressDao(),
            preferencesRepository = preferencesRepository,
            sm2SrsCalculator = sm2SrsCalculator,
            json = json
        )
    }

    val progressRepository: ProgressRepository by lazy {
        ProgressRepository(
            progressDao = database.progressDao(),
            streakAndXpEngine = streakAndXpEngine,
            json = json
        )
    }

    val customDeckRepository: CustomDeckRepository by lazy {
        CustomDeckRepository(
            context = appContext,
            json = json
        )
    }

    val jftSswRepository: JftSswRepository by lazy {
        JftSswRepository(
            context = appContext,
            json = json
        )
    }

    val storyRepository: StoryRepository by lazy {
        StoryRepository(
            context = appContext,
            json = json
        )
    }
}

package io.github.haku47.fuwari.ui.screens.leaderboard

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.data.repository.AppLanguage
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.data.repository.ProgressRepository
import io.github.haku47.fuwari.data.repository.UserPreferencesRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate

@Immutable
data class DojoTierInfo(
    val id: String,
    val titleEn: String,
    val titleId: String,
    val kanji: String,
    val minTotalXp: Int,
    val accentHex: Long,
    @DrawableRes val crestResId: Int
)

val FUWARI_DOJO_TIERS: List<DojoTierInfo> = listOf(
    DojoTierInfo("shiro", "Shiro Dojo", "Dojo Shiro", "白", 0, 0xFFCBD5E1, R.drawable.ic_dojo_crest_shiro),
    DojoTierInfo("sakura", "Sakura Dojo", "Dojo Sakura", "桜", 150, 0xFFF472B6, R.drawable.ic_dojo_crest_sakura),
    DojoTierInfo("seiji", "Seiji Jade Dojo", "Dojo Giok Seiji", "翡翠", 400, 0xFF34D399, R.drawable.ic_dojo_crest_seiji),
    DojoTierInfo("fuji", "Fuji Indigo Dojo", "Dojo Indigo Fuji", "藍", 800, 0xFF60A5FA, R.drawable.ic_dojo_crest_fuji),
    DojoTierInfo("akane", "Akane Torii Dojo", "Dojo Torii Akane", "茜", 1400, 0xFFF87171, R.drawable.ic_dojo_crest_akane),
    DojoTierInfo("kitsune", "Kitsune Gold Dojo", "Dojo Emas Kitsune", "金", 2200, 0xFFFBBF24, R.drawable.ic_dojo_crest_kitsune),
    DojoTierInfo("murasaki", "Murasaki Royal Dojo", "Dojo Wisteria Murasaki", "紫", 3200, 0xFFA78BFA, R.drawable.ic_dojo_crest_murasaki),
    DojoTierInfo("sumi", "Sumi Master Dojo", "Dojo Master Sumi", "墨", 4500, 0xFF38BDF8, R.drawable.ic_dojo_crest_sumi)
)

@Immutable
data class DojoMemberEntry(
    val id: String,
    val displayName: String,
    val course: LearningCourse,
    val trackBadge: String,
    val avatarColorHex: Long,
    val weeklyActiveDays: Int, // 0..7 (Honor Roll >= 5)
    val cappedWeeklyXp: Int,   // Daily cap 150 XP -> max 1,050 XP/week (anti-farming)
    val streakDays: Int,
    val isCurrentUser: Boolean = false,
    val cheered: Boolean = false
)

@Immutable
data class LeaderboardUiState(
    val isIndonesian: Boolean = false,
    val zenMode: Boolean = false,
    val activeCourse: LearningCourse = LearningCourse.JAPANESE,
    val totalXp: Int = 0,
    val currentTierIndex: Int = 0,
    val daysLeftInCycle: Int = 1,
    val tiers: ImmutableList<DojoTierInfo> = FUWARI_DOJO_TIERS.toImmutableList(),
    val members: ImmutableList<DojoMemberEntry> = persistentListOf(),
    val honorRollCount: Int = 0,
    val currentUserRank: Int = 1,
    val weeklyCardShareText: String = ""
)

class LeaderboardViewModel(
    progressRepository: ProgressRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val cheeredIdsFlow = MutableStateFlow<Set<String>>(emptySet())

    // Friendly local multi-language Study Circle peers (100% offline, zero demotion)
    private val defaultPeers = listOf(
        DojoMemberEntry("peer_hana", "Hana", LearningCourse.JAPANESE, "N4", 0xFFF472B6, weeklyActiveDays = 6, cappedWeeklyXp = 620, streakDays = 14),
        DojoMemberEntry("peer_ren", "Ren", LearningCourse.JAPANESE, "N3", 0xFF38BDF8, weeklyActiveDays = 6, cappedWeeklyXp = 590, streakDays = 9),
        DojoMemberEntry("peer_bima", "Bima", LearningCourse.ENGLISH, "A2", 0xFF34D399, weeklyActiveDays = 5, cappedWeeklyXp = 540, streakDays = 11),
        DojoMemberEntry("peer_sari", "Sari", LearningCourse.JAVANESE, "Krama", 0xFFF59E0B, weeklyActiveDays = 5, cappedWeeklyXp = 465, streakDays = 8),
        DojoMemberEntry("peer_jihoon", "Jihoon", LearningCourse.KOREAN, "TOPIK I", 0xFFE11D48, weeklyActiveDays = 5, cappedWeeklyXp = 430, streakDays = 7),
        DojoMemberEntry("peer_sora", "Sora", LearningCourse.JAPANESE, "N5", 0xFFA78BFA, weeklyActiveDays = 4, cappedWeeklyXp = 340, streakDays = 5),
        DojoMemberEntry("peer_dimas", "Dimas", LearningCourse.ENGLISH, "A1", 0xFFFB7185, weeklyActiveDays = 3, cappedWeeklyXp = 245, streakDays = 4),
        DojoMemberEntry("peer_ayu", "Ayu", LearningCourse.JAVANESE, "Ngoko", 0xFF2DD4BF, weeklyActiveDays = 2, cappedWeeklyXp = 175, streakDays = 3)
    )

    val uiState: StateFlow<LeaderboardUiState> = combine(
        progressRepository.observeProgress(),
        progressRepository.observeDailyActivityMap(days = 7),
        preferencesRepository.preferencesFlow,
        cheeredIdsFlow
    ) { progress, weekActivity, prefs, cheeredIds ->
        val todayDate = LocalDate.now()
        val today = todayDate.toEpochDay()
        val weekStart = today - 6L
        val activeDays = (weekStart..today).count { day ->
            (weekActivity[day] ?: 0) > 0 || day in progress.streakHistoryEpochDays
        }
        // Healthy anti-farming daily cap: max 150 XP/day counted toward weekly community score
        val cappedXp = (weekStart..today).sumOf { day ->
            (weekActivity[day] ?: 0).coerceAtMost(150)
        }.coerceAtLeast(progress.totalXp.coerceAtMost(150))

        val userTrackBadge = when (prefs.activeCourse) {
            LearningCourse.JAPANESE, LearningCourse.JAPANESE_ID -> progress.currentJlpt.takeIf { it in setOf("N5", "N4", "N3", "N2", "N1") } ?: "N5"
            LearningCourse.ENGLISH -> when (progress.currentJlpt) {
                "EN_A2" -> "A2"
                "EN_B1" -> "B1"
                else -> "A1"
            }
            LearningCourse.JAVANESE -> when (progress.currentJlpt) {
                "JV_KRAMA" -> "Krama"
                "JV_AKSARA" -> "Aksara"
                else -> "Ngoko"
            }
            LearningCourse.KOREAN -> when (progress.currentJlpt) {
                "KO_TOPIK1" -> "TOPIK I"
                "KO_TOPIK2" -> "TOPIK II"
                else -> "Hangul"
            }
        }

        val me = DojoMemberEntry(
            id = "current_user",
            displayName = progress.displayName.ifBlank { "Fuwari Learner" },
            course = prefs.activeCourse,
            trackBadge = userTrackBadge,
            avatarColorHex = 0xFF0EA5E9,
            weeklyActiveDays = activeDays,
            cappedWeeklyXp = cappedXp,
            streakDays = progress.streakDays,
            isCurrentUser = true
        )

        val sorted = (listOf(me) + defaultPeers)
            .map { it.copy(cheered = it.id in cheeredIds) }
            .sortedWith(
                compareByDescending<DojoMemberEntry> { it.cappedWeeklyXp }
                    .thenByDescending { it.weeklyActiveDays }
                    .thenByDescending { it.streakDays }
            )

        val myRank = sorted.indexOfFirst { it.isCurrentUser }.let { if (it >= 0) it + 1 else 1 }
        val honorCount = sorted.count { it.weeklyActiveDays >= 5 }
        val currentTierIndex = FUWARI_DOJO_TIERS.indexOfLast { progress.totalXp >= it.minTotalXp }
            .coerceAtLeast(0)
        val daysLeft = (DayOfWeek.SUNDAY.value - todayDate.dayOfWeek.value + 1).coerceIn(1, 7)

        val tierName = FUWARI_DOJO_TIERS[currentTierIndex].titleEn
        val shareText = "Fuwari $tierName | ${me.displayName} (${prefs.activeCourse.code} ${me.trackBadge}) • ${me.cappedWeeklyXp} capped XP • ${me.weeklyActiveDays}/7 active days • ${me.streakDays}d streak"

        LeaderboardUiState(
            isIndonesian = prefs.activeCourse.isIndonesianUi,
            zenMode = prefs.zenMode,
            activeCourse = prefs.activeCourse,
            totalXp = progress.totalXp,
            currentTierIndex = currentTierIndex,
            daysLeftInCycle = daysLeft,
            tiers = FUWARI_DOJO_TIERS.toImmutableList(),
            members = sorted.toImmutableList(),
            honorRollCount = honorCount,
            currentUserRank = myRank,
            weeklyCardShareText = shareText
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LeaderboardUiState()
    )

    fun toggleCheer(memberId: String) {
        val current = cheeredIdsFlow.value
        cheeredIdsFlow.value = if (memberId in current) current - memberId else current + memberId
    }
}

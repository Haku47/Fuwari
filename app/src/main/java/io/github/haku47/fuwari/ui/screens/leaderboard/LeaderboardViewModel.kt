package io.github.haku47.fuwari.ui.screens.leaderboard

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.haku47.fuwari.data.repository.AppLanguage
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
import java.time.LocalDate

@Immutable
data class DojoMemberEntry(
    val id: String,
    val displayName: String,
    val jlptLevel: String,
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

    // Friendly local Study Circle peers so the user can immediately preview the healthy Dojo Honor Roll
    private val defaultPeers = listOf(
        DojoMemberEntry("peer_hana", "Hana • Sakura Circle", "N4", weeklyActiveDays = 6, cappedWeeklyXp = 620, streakDays = 12),
        DojoMemberEntry("peer_ren", "Ren • Kyoto Study", "N3", weeklyActiveDays = 5, cappedWeeklyXp = 540, streakDays = 7),
        DojoMemberEntry("peer_sora", "Sora • N5 Beginners", "N5", weeklyActiveDays = 5, cappedWeeklyXp = 410, streakDays = 5),
        DojoMemberEntry("peer_yui", "Yui • Kaigo SSW", "N4", weeklyActiveDays = 4, cappedWeeklyXp = 320, streakDays = 4),
        DojoMemberEntry("peer_ken", "Ken • Kanji Dojo", "N2", weeklyActiveDays = 3, cappedWeeklyXp = 260, streakDays = 3)
    )

    val uiState: StateFlow<LeaderboardUiState> = combine(
        progressRepository.observeProgress(),
        progressRepository.observeDailyActivityMap(days = 7),
        preferencesRepository.preferencesFlow,
        cheeredIdsFlow
    ) { progress, weekActivity, prefs, cheeredIds ->
        val today = LocalDate.now().toEpochDay()
        val weekStart = today - 6L
        val activeDays = (weekStart..today).count { day ->
            (weekActivity[day] ?: 0) > 0 || day in progress.streakHistoryEpochDays
        }
        // Healthy anti-farming daily cap: max 150 XP/day counted toward weekly community score
        val cappedXp = (weekStart..today).sumOf { day ->
            (weekActivity[day] ?: 0).coerceAtMost(150)
        }.coerceAtLeast(progress.totalXp.coerceAtMost(150))

        val me = DojoMemberEntry(
            id = "current_user",
            displayName = progress.displayName.ifBlank { "Fuwari Learner" },
            jlptLevel = progress.currentJlpt,
            weeklyActiveDays = activeDays,
            cappedWeeklyXp = cappedXp,
            streakDays = progress.streakDays,
            isCurrentUser = true
        )

        val sorted = (listOf(me) + defaultPeers)
            .map { it.copy(cheered = it.id in cheeredIds) }
            .sortedWith(
                compareByDescending<DojoMemberEntry> { it.weeklyActiveDays }
                    .thenByDescending { it.cappedWeeklyXp }
                    .thenByDescending { it.streakDays }
            )

        val myRank = sorted.indexOfFirst { it.isCurrentUser }.let { if (it >= 0) it + 1 else 1 }
        val honorCount = sorted.count { it.weeklyActiveDays >= 5 }
        val shareText = "Fuwari Weekly Dojo Card | ${me.displayName} (JLPT ${me.jlptLevel}) • ${me.weeklyActiveDays}/7 active days • ${me.cappedWeeklyXp} capped XP • ${me.streakDays}d streak"

        LeaderboardUiState(
            isIndonesian = prefs.language == AppLanguage.ID,
            zenMode = prefs.zenMode,
            members = sorted.toImmutableList(),
            honorRollCount = honorCount,
            currentUserRank = myRank,
            weeklyCardShareText = shareText
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LeaderboardUiState()
    )

    fun toggleCheer(memberId: String) {
        val current = cheeredIdsFlow.value
        cheeredIdsFlow.value = if (memberId in current) current - memberId else current + memberId
    }
}

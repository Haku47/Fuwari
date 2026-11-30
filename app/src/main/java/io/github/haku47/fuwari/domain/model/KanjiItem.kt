package io.github.haku47.fuwari.domain.model

import androidx.compose.runtime.Immutable
import io.github.haku47.fuwari.data.model.KanjiCompoundDto
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class KanjiItem(
    val id: String,
    val character: String,
    val category: String,
    val jlptLevel: String,
    val strokeCount: Int,
    val onyomi: ImmutableList<String>,
    val kunyomi: ImmutableList<String>,
    val romaji: String,
    val meaningEn: String,
    val meaningId: String,
    val radicals: ImmutableList<String>,
    val strokePathsSvg: ImmutableList<String>,
    val compounds: ImmutableList<KanjiCompoundDto>,
    val isBookmarked: Boolean,
    val masteryRepetitions: Int = 0,
    val nextReviewEpochDay: Long = 0L
)

package io.github.haku47.fuwari.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap

@Immutable
sealed interface Exercise {
    val id: String
    val promptEn: String
    val promptId: String
    val japaneseText: String
    val furiganaText: String
    val romajiText: String
    val audioText: String
    val correctAnswer: String

    @Immutable
    data class MultipleChoiceMeaning(
        override val id: String,
        override val promptEn: String,
        override val promptId: String,
        override val japaneseText: String,
        override val furiganaText: String,
        override val romajiText: String,
        override val audioText: String,
        override val correctAnswer: String,
        val options: ImmutableList<String>
    ) : Exercise

    @Immutable
    data class SentenceBuilder(
        override val id: String,
        override val promptEn: String,
        override val promptId: String,
        override val japaneseText: String,
        override val furiganaText: String,
        override val romajiText: String,
        override val audioText: String,
        override val correctAnswer: String,
        val wordBank: ImmutableList<String>
    ) : Exercise

    @Immutable
    data class PairMatching(
        override val id: String,
        override val promptEn: String,
        override val promptId: String,
        override val japaneseText: String,
        override val furiganaText: String,
        override val romajiText: String,
        override val audioText: String,
        override val correctAnswer: String,
        val pairs: ImmutableMap<String, String>
    ) : Exercise

    @Immutable
    data class KanaOrKanjiListen(
        override val id: String,
        override val promptEn: String,
        override val promptId: String,
        override val japaneseText: String,
        override val furiganaText: String,
        override val romajiText: String,
        override val audioText: String,
        override val correctAnswer: String,
        val options: ImmutableList<String>
    ) : Exercise

    @Immutable
    data class FillInTheBlank(
        override val id: String,
        override val promptEn: String,
        override val promptId: String,
        override val japaneseText: String,
        override val furiganaText: String,
        override val romajiText: String,
        override val audioText: String,
        override val correctAnswer: String,
        val options: ImmutableList<String>,
        val hintEn: String,
        val hintId: String
    ) : Exercise

    @Immutable
    data class KanjiReadingAndCompound(
        override val id: String,
        override val promptEn: String,
        override val promptId: String,
        override val japaneseText: String,
        override val furiganaText: String,
        override val romajiText: String,
        override val audioText: String,
        override val correctAnswer: String,
        val targetKanji: String,
        val options: ImmutableList<String>
    ) : Exercise

    @Immutable
    data class KanjiOrKanaWriting(
        override val id: String,
        override val promptEn: String,
        override val promptId: String,
        override val japaneseText: String,
        override val furiganaText: String,
        override val romajiText: String,
        override val audioText: String,
        override val correctAnswer: String,
        val targetKanji: String,
        val strokePathsSvg: ImmutableList<String>
    ) : Exercise
}

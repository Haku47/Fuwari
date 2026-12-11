package io.github.haku47.fuwari.domain.usecase

import androidx.compose.runtime.Immutable

enum class PitchAccentType(
    val labelEn: String,
    val labelId: String,
    val jpName: String
) {
    HEIBAN("Heiban (Flat)", "Heiban (Datar)", "平板"),
    ATAMADAKA("Atamadaka (Head-High)", "Atamadaka (Tinggi Awal)", "頭高"),
    NAKADAKA("Nakadaka (Mid-High)", "Nakadaka (Tinggi Tengah)", "中高"),
    ODAKA("Odaka (Tail-High)", "Odaka (Tinggi Akhir)", "尾高")
}

@Immutable
data class PitchAccentInfo(
    val morae: List<String>,
    val downstep: Int, // 0 = Heiban, 1 = Atamadaka, 2..n-1 = Nakadaka, n = Odaka
    val type: PitchAccentType,
    val highFlags: List<Boolean> // true = High pitch, false = Low pitch per mora
)

/**
 * Splits Japanese Kana into morae and computes Standard Tokyo pitch accent contour
 * (Heiban, Atamadaka, Nakadaka, Odaka) for visual & deaf-friendly pronunciation cues.
 */
object PitchAccentAnalyzer {

    private val SMALL_YOOON = setOf('ゃ', 'ゅ', 'ょ', 'ぁ', 'ぃ', 'ぅ', 'ぇ', 'ぉ', 'ャ', 'ュ', 'ョ', 'ァ', 'ィ', 'ゥ', 'ェ', 'ォ')

    fun splitMorae(kana: String): List<String> {
        val clean = kana.replace(".", "").replace("-", "").trim()
        if (clean.isEmpty()) return emptyList()
        val result = mutableListOf<String>()
        for (ch in clean) {
            if (ch in SMALL_YOOON && result.isNotEmpty()) {
                result[result.lastIndex] = result.last() + ch
            } else if (!ch.isWhitespace()) {
                result.add(ch.toString())
            }
        }
        return result
    }

    /**
     * Builds PitchAccentInfo for a given downstep number (0..morae.size).
     * When downstep is omitted, provides a deterministic educational pitch estimate
     * for compound words & readings.
     */
    fun analyze(kana: String, explicitDownstep: Int? = null): PitchAccentInfo {
        val morae = splitMorae(kana)
        val n = morae.size
        if (n == 0) {
            return PitchAccentInfo(emptyList(), 0, PitchAccentType.HEIBAN, emptyList())
        }

        val downstep = (explicitDownstep ?: estimateDownstep(morae)).coerceIn(0, n)
        val type = when {
            downstep == 0 -> PitchAccentType.HEIBAN
            downstep == 1 -> PitchAccentType.ATAMADAKA
            downstep == n -> PitchAccentType.ODAKA
            else -> PitchAccentType.NAKADAKA
        }

        val highFlags = List(n) { idx ->
            when (downstep) {
                0 -> idx >= 1 // L H H H ...
                1 -> idx == 0 // H L L L ...
                else -> idx in 1 until downstep // L H ... H L ...
            }
        }

        return PitchAccentInfo(
            morae = morae,
            downstep = downstep,
            type = type,
            highFlags = highFlags
        )
    }

    private fun estimateDownstep(morae: List<String>): Int {
        val n = morae.size
        return when {
            n <= 1 -> 1
            n == 2 -> if (morae.last() in setOf("ん", "ン", "う", "ウ", "い", "イ", "ー")) 1 else 0
            n == 3 -> 0
            n == 4 -> 0
            else -> n - 2 // Common 5+ mora compound Nakadaka pattern
        }
    }
}

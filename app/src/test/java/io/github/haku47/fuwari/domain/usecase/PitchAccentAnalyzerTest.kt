package io.github.haku47.fuwari.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals

class PitchAccentAnalyzerTest {

    @Test
    fun splitsMoraeCorrectlyWithSmallYoonAndSokuon() {
        assertEquals(listOf("き", "っ", "て"), PitchAccentAnalyzer.splitMorae("きって"))
        assertEquals(listOf("きょ", "う", "と"), PitchAccentAnalyzer.splitMorae("きょうと"))
    }

    @Test
    fun classifiesAllFourPitchAccentTypes() {
        val heiban = PitchAccentAnalyzer.analyze("さくら", explicitDownstep = 0)
        assertEquals(PitchAccentType.HEIBAN, heiban.type)
        assertEquals(listOf(false, true, true), heiban.highFlags)

        val atamadaka = PitchAccentAnalyzer.analyze("いのち", explicitDownstep = 1)
        assertEquals(PitchAccentType.ATAMADAKA, atamadaka.type)
        assertEquals(listOf(true, false, false), atamadaka.highFlags)

        val nakadaka = PitchAccentAnalyzer.analyze("こころ", explicitDownstep = 2)
        assertEquals(PitchAccentType.NAKADAKA, nakadaka.type)
        assertEquals(listOf(false, true, false), nakadaka.highFlags)

        val odaka = PitchAccentAnalyzer.analyze("おとこ", explicitDownstep = 3)
        assertEquals(PitchAccentType.ODAKA, odaka.type)
        assertEquals(listOf(false, true, true), odaka.highFlags)
    }
}

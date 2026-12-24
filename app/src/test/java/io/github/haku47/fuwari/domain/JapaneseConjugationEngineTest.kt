package io.github.haku47.fuwari.domain

import io.github.haku47.fuwari.domain.usecase.ConjugationForm
import io.github.haku47.fuwari.domain.usecase.ConjugationLexeme
import io.github.haku47.fuwari.domain.usecase.JapaneseConjugationEngine
import io.github.haku47.fuwari.domain.usecase.WordClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JapaneseConjugationEngineTest {

    @Test
    fun ichidanConjugationsAreCorrect() {
        val taberu = ConjugationLexeme("t", "食べる", "たべる", "to eat", "makan", WordClass.ICHIDAN)
        assertEquals("食べます", JapaneseConjugationEngine.conjugate(taberu, ConjugationForm.MASU).answer)
        assertEquals("食べて", JapaneseConjugationEngine.conjugate(taberu, ConjugationForm.TE).answer)
        assertEquals("食べた", JapaneseConjugationEngine.conjugate(taberu, ConjugationForm.TA).answer)
        assertEquals("食べない", JapaneseConjugationEngine.conjugate(taberu, ConjugationForm.NAI).answer)
        assertEquals("食べさせる", JapaneseConjugationEngine.conjugate(taberu, ConjugationForm.CAUSATIVE).answer)
        assertEquals("食べよう", JapaneseConjugationEngine.conjugate(taberu, ConjugationForm.VOLITIONAL).answer)
        assertEquals("食べれば", JapaneseConjugationEngine.conjugate(taberu, ConjugationForm.CONDITIONAL).answer)
    }

    @Test
    fun godanConjugationsCoverAllEndings() {
        val nomu = ConjugationLexeme("n", "飲む", "のむ", "to drink", "minum", WordClass.GODAN)
        assertEquals("飲みます", JapaneseConjugationEngine.conjugate(nomu, ConjugationForm.MASU).answer)
        assertEquals("飲んで", JapaneseConjugationEngine.conjugate(nomu, ConjugationForm.TE).answer)
        assertEquals("飲んだ", JapaneseConjugationEngine.conjugate(nomu, ConjugationForm.TA).answer)
        assertEquals("飲まない", JapaneseConjugationEngine.conjugate(nomu, ConjugationForm.NAI).answer)
        assertEquals("飲める", JapaneseConjugationEngine.conjugate(nomu, ConjugationForm.POTENTIAL).answer)

        val kaku = ConjugationLexeme("k", "書く", "かく", "to write", "menulis", WordClass.GODAN)
        assertEquals("書いて", JapaneseConjugationEngine.conjugate(kaku, ConjugationForm.TE).answer)
        assertEquals("書いた", JapaneseConjugationEngine.conjugate(kaku, ConjugationForm.TA).answer)

        val hanasu = ConjugationLexeme("h", "話す", "はなす", "to speak", "berbicara", WordClass.GODAN)
        assertEquals("話して", JapaneseConjugationEngine.conjugate(hanasu, ConjugationForm.TE).answer)
        assertEquals("話そう", JapaneseConjugationEngine.conjugate(hanasu, ConjugationForm.VOLITIONAL).answer)
    }

    @Test
    fun irregularAndAdjectiveConjugationsAreCorrect() {
        val suru = ConjugationLexeme("s", "する", "する", "to do", "melakukan", WordClass.IRREGULAR)
        assertEquals("できる", JapaneseConjugationEngine.conjugate(suru, ConjugationForm.POTENTIAL).answer)
        assertEquals("して", JapaneseConjugationEngine.conjugate(suru, ConjugationForm.TE).answer)
        assertEquals("すれば", JapaneseConjugationEngine.conjugate(suru, ConjugationForm.CONDITIONAL).answer)

        val kuru = ConjugationLexeme("kr", "来る", "くる", "to come", "datang", WordClass.IRREGULAR)
        assertEquals("来ます", JapaneseConjugationEngine.conjugate(kuru, ConjugationForm.MASU).answer)
        assertEquals("来ない", JapaneseConjugationEngine.conjugate(kuru, ConjugationForm.NAI).answer)
        assertEquals("こない", JapaneseConjugationEngine.conjugate(kuru, ConjugationForm.NAI).readingAnswer)

        val takai = ConjugationLexeme("tk", "高い", "たかい", "expensive", "mahal", WordClass.I_ADJ)
        assertEquals("高くて", JapaneseConjugationEngine.conjugate(takai, ConjugationForm.TE).answer)
        assertEquals("高かった", JapaneseConjugationEngine.conjugate(takai, ConjugationForm.TA).answer)
        assertEquals("高くない", JapaneseConjugationEngine.conjugate(takai, ConjugationForm.NAI).answer)

        val shizuka = ConjugationLexeme("sz", "静か", "しずか", "quiet", "tenang", WordClass.NA_ADJ)
        assertEquals("静かで", JapaneseConjugationEngine.conjugate(shizuka, ConjugationForm.TE).answer)
        assertEquals("静かだった", JapaneseConjugationEngine.conjugate(shizuka, ConjugationForm.TA).answer)
        assertEquals("静かじゃない", JapaneseConjugationEngine.conjugate(shizuka, ConjugationForm.NAI).answer)

        val opts = JapaneseConjugationEngine.generateDistractors(takai, ConjugationForm.TA)
        assertEquals(4, opts.size)
        assertTrue(opts.contains("高かった"))
    }
}

package io.github.haku47.fuwari.data.repository

import kotlin.test.Test
import kotlin.test.assertEquals

class CustomDeckParserTest {

    @Test
    fun parsesAnkiTsvWithHeaderAndThreeColumns() {
        val tsv = """
            # Anki export
            Front	Reading	Back
            食べる	たべる	to eat
            飲む	のむ	to drink
        """.trimIndent()

        val cards = CustomDeckParser.parseCsvOrTsv(tsv)
        assertEquals(2, cards.size)
        assertEquals("食べる", cards[0].front)
        assertEquals("たべる", cards[0].reading)
        assertEquals("to eat", cards[0].back)
    }

    @Test
    fun parsesCsvWithQuotedCommas() {
        val csv = """
            "桜","さくら","cherry blossom, sakura"
            "水","water"
        """.trimIndent()

        val cards = CustomDeckParser.parseCsvOrTsv(csv)
        assertEquals(2, cards.size)
        assertEquals("cherry blossom, sakura", cards[0].back)
        assertEquals("", cards[1].reading)
        assertEquals("water", cards[1].back)
    }
}

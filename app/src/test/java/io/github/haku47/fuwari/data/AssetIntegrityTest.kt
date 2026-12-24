package io.github.haku47.fuwari.data

import io.github.haku47.fuwari.data.model.BunpouPackDto
import io.github.haku47.fuwari.data.model.CurriculumPackDto
import io.github.haku47.fuwari.data.model.DictionaryPackDto
import io.github.haku47.fuwari.data.model.KeigoLabPackDto
import io.github.haku47.fuwari.data.model.JftSswPackDto
import io.github.haku47.fuwari.data.model.KanjiDto
import io.github.haku47.fuwari.data.model.StoryPackDto
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AssetIntegrityTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun assetsDir(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("app/src/main/assets")
        )
        return candidates.firstOrNull { it.exists() && it.isDirectory }
            ?: error("Could not locate assets directory from ${File(".").absolutePath}")
    }

    @Test
    fun allCurriculumJsonFilesParseWithUniqueIds() {
        val dir = File(assetsDir(), "curriculum")
        val levels = listOf("n5", "n4", "n3", "n2", "n1")
        val allUnitIds = mutableSetOf<String>()
        val allLessonIds = mutableSetOf<String>()
        val allExerciseIds = mutableSetOf<String>()

        for (level in levels) {
            val file = File(dir, "${level}_curriculum.json")
            assertTrue(file.exists(), "Missing ${file.name}")
            val pack = json.decodeFromString<CurriculumPackDto>(file.readText())
            assertEquals(level.uppercase(), pack.jlptLevel)
            assertTrue(pack.units.size >= 9, "${file.name} should have at least 9 units")

            pack.units.forEachIndexed { unitIdx, unit ->
                assertTrue(allUnitIds.add(unit.id), "Duplicate unit id: ${unit.id}")
                if (unitIdx < 9) {
                    assertTrue(unit.lessons.size >= 3, "Unit ${unit.id} should have at least 3 lessons")
                }
                for (lesson in unit.lessons) {
                    assertTrue(allLessonIds.add(lesson.id), "Duplicate lesson id: ${lesson.id}")
                    assertTrue(lesson.exercises.size >= 6, "Lesson ${lesson.id} should have at least 6 exercises")
                    for (ex in lesson.exercises) {
                        assertTrue(allExerciseIds.add(ex.id), "Duplicate exercise id: ${ex.id}")
                        assertTrue(ex.type.isNotBlank(), "Exercise ${ex.id} has blank type")
                        if (ex.type == "KanjiOrKanaWriting") {
                            assertTrue(
                                ex.strokePathsSvg.isNotEmpty(),
                                "KanjiOrKanaWriting ${ex.id} must have non-empty strokePathsSvg"
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun kanaAndKanjiDatasetsParseWithExpectedCountsAndUniqueIds() {
        val dir = File(assetsDir(), "kanji")
        val kanaFile = File(dir, "kana_strokes.json")
        assertTrue(kanaFile.exists(), "Missing kana_strokes.json")

        val kanaList = json.decodeFromString<List<KanjiDto>>(kanaFile.readText())
        assertEquals(92, kanaList.size, "Expected 92 Kana entries")

        val seenIds = mutableSetOf<String>()
        kanaList.forEach { kana ->
            assertTrue(seenIds.add(kana.id), "Duplicate kana id: ${kana.id}")
            assertTrue(kana.character.isNotBlank(), "Blank kana character for ${kana.id}")
            assertTrue(kana.strokePathsSvg.isNotEmpty(), "Missing strokePathsSvg for kana ${kana.character}")
            assertEquals(kana.strokePathsSvg.size, kana.strokeCount, "strokeCount mismatch for kana ${kana.character}")
        }

        val kanjiFiles = listOf("kanji_n5.json", "kanji_n4.json", "kanji_n3.json", "kanji_n2.json", "kanji_n1.json", "kanji_extra.json", "kanji_hyogai.json", "kanji_jis.json")
        var totalKanji = 0
        val kanjiChars = mutableSetOf<String>()

        for (name in kanjiFiles) {
            val file = File(dir, name)
            assertTrue(file.exists(), "Missing $name")
            val entries = json.decodeFromString<List<KanjiDto>>(file.readText())
            assertTrue(entries.isNotEmpty(), "$name is empty")
            totalKanji += entries.size
            entries.forEach { k ->
                assertTrue(seenIds.add(k.id), "Duplicate kanji id: ${k.id}")
                assertTrue(k.character.isNotBlank(), "Blank kanji character for ${k.id}")
                assertTrue(k.strokePathsSvg.isNotEmpty(), "Missing strokePathsSvg for kanji ${k.character} ($name)")
                assertEquals(k.strokePathsSvg.size, k.strokeCount, "strokeCount mismatch for kanji ${k.character}")
                kanjiChars.add(k.character)
            }
        }

        assertTrue(totalKanji >= 6600, "Expected full Joyo + Jinmeiyo + Heisig + JIS X 0208 kanji dataset (>=6600), got $totalKanji")

        // Verify targetKanji referenced in curriculum exercises exist in Kana/Kanji datasets
        val allChars = kanjiChars + kanaList.map { it.character }
        val curriculumDir = File(assetsDir(), "curriculum")
        val missingTargets = mutableSetOf<String>()
        listOf("n5", "n4", "n3", "n2", "n1").forEach { level ->
            val pack = json.decodeFromString<CurriculumPackDto>(
                File(curriculumDir, "${level}_curriculum.json").readText()
            )
            pack.units.flatMap { it.lessons }.flatMap { it.exercises }
                .map { it.targetKanji.trim() }
                .filter { it.isNotEmpty() && it.length == 1 }
                .forEach { ch ->
                    if (ch !in allChars) missingTargets.add(ch)
                }
        }
        assertTrue(
            missingTargets.isEmpty(),
            "Curriculum targetKanji missing from Kanji/Kana dataset: $missingTargets"
        )
    }

    @Test
    fun jftSswAndStoryAssetsParseCleanly() {
        val jftFile = File(assetsDir(), "jft_ssw/jft_ssw_pack.json")
        assertTrue(jftFile.exists(), "Missing jft_ssw_pack.json")
        val jftPack = json.decodeFromString<JftSswPackDto>(jftFile.readText())
        assertTrue(jftPack.jftTopics.size >= 2)
        assertEquals(6, jftPack.sswFields.size, "Expected 6 SSW vocational fields")
        assertTrue(jftPack.mensetsuQuestions.size >= 4)

        val storyFile = File(assetsDir(), "stories/folktales_pack.json")
        assertTrue(storyFile.exists(), "Missing folktales_pack.json")
        val storyPack = json.decodeFromString<StoryPackDto>(storyFile.readText())
        assertEquals(4, storyPack.stories.size, "Expected 4 graded folktales")
        storyPack.stories.forEach { s ->
            assertTrue(s.paragraphs.isNotEmpty(), "Story ${s.id} has no paragraphs")
            assertTrue(s.dokkaiQuiz.isNotEmpty(), "Story ${s.id} has no Dokkai quiz")
        }
    }

    @Test
    fun englishJavaneseAndKoreanCourseDatasetsParseCleanly() {
        val dir = File(assetsDir(), "curriculum")
        val tracks = listOf(
            "en_a1", "en_a2", "en_b1",
            "jv_ngoko", "jv_krama", "jv_aksara",
            "ko_hangul", "ko_topik1", "ko_topik2"
        )
        val seenIds = mutableSetOf<String>()
        for (track in tracks) {
            val file = File(dir, "${track}_curriculum.json")
            assertTrue(file.exists(), "Missing ${file.name}")
            val pack = json.decodeFromString<CurriculumPackDto>(file.readText())
            assertEquals(track.uppercase(), pack.jlptLevel)
            assertTrue(pack.units.size >= 9, "${file.name} should have at least 9 units")
            pack.units.forEach { u ->
                assertTrue(seenIds.add(u.id), "Duplicate unit id: ${u.id}")
                assertTrue(u.lessons.size >= 3, "Unit ${u.id} should have at least 3 lessons")
                u.lessons.forEach { l ->
                    assertTrue(seenIds.add(l.id), "Duplicate lesson id: ${l.id}")
                    assertTrue(l.exercises.size >= 6, "Lesson ${l.id} should have at least 6 exercises")
                }
            }
        }
    }

    @Test
    fun bunpouReferencePackParsesCleanly() {
        val file = File(assetsDir(), "bunpou/bunpou_pack.json")
        assertTrue(file.exists(), "Missing bunpou_pack.json")
        val pack = json.decodeFromString<BunpouPackDto>(file.readText())
        assertTrue(pack.entries.size >= 55, "Expected at least 55 Bunpou entries, got ${pack.entries.size}")
        val seenIds = mutableSetOf<String>()
        pack.entries.forEach { e ->
            assertTrue(seenIds.add(e.id), "Duplicate bunpou id: ${e.id}")
            assertTrue(e.meaningEn.isNotBlank() && e.meaningId.isNotBlank(), "Missing EN/ID meaning for ${e.id}")
            assertTrue(e.examples.isNotEmpty(), "Missing examples for ${e.id}")
        }
        listOf("N5", "N4", "N3", "N2", "N1").forEach { lvl ->
            val count = pack.entries.count { it.jlptLevel == lvl }
            assertTrue(count >= 8, "Expected at least 8 Bunpou entries for $lvl, got $count")
        }
    }

    @Test
    fun offlineDictionaryPackParsesCleanly() {
        val file = File(assetsDir(), "dictionary/core_dictionary.json")
        assertTrue(file.exists(), "Missing core_dictionary.json")
        val pack = json.decodeFromString<DictionaryPackDto>(file.readText())
        assertTrue(pack.entries.size >= 2000, "Expected at least 2000 dictionary entries, got ${pack.entries.size}")
        val seenIds = mutableSetOf<String>()
        pack.entries.forEach { e ->
            assertTrue(seenIds.add(e.id), "Duplicate dictionary id: ${e.id}")
            assertTrue(e.word.isNotBlank(), "Blank dictionary word for ${e.id}")
            assertTrue(e.meaningEn.isNotBlank() || e.meaningId.isNotBlank(), "Missing meaning for ${e.id}")
        }
    }

    @Test
    fun keigoLabPackParsesCleanly() {
        val file = File(assetsDir(), "jft_ssw/keigo_lab_pack.json")
        assertTrue(file.exists(), "Missing keigo_lab_pack.json")
        val pack = json.decodeFromString<KeigoLabPackDto>(file.readText())
        assertTrue(pack.entries.size >= 10, "Expected at least 10 Keigo entries, got ${pack.entries.size}")
        pack.entries.forEach { e ->
            assertTrue(e.teineigo.isNotBlank() && e.sonkeigo.isNotBlank() && e.kenjougo.isNotBlank())
        }
    }
}

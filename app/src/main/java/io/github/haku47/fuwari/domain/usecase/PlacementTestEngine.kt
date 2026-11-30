package io.github.haku47.fuwari.domain.usecase

import androidx.compose.runtime.Immutable

@Immutable
data class PlacementQuestion(
    val id: String,
    val levelWeight: String, // N5..N1
    val promptEn: String,
    val promptId: String,
    val japaneseText: String,
    val options: List<String>,
    val correctAnswer: String
)

/**
 * 10-question adaptive JLPT N5-N1 placement evaluator.
 */
class PlacementTestEngine {

    fun getQuestions(): List<PlacementQuestion> = listOf(
        PlacementQuestion("pt_1", "N5", "What does '水' mean?", "Apa arti dari '水'?", "水 (みず)", listOf("Water / Air", "Fire / Api", "Tree / Pohon", "Mountain / Gunung"), "Water / Air"),
        PlacementQuestion("pt_2", "N5", "Choose the correct particle: 私＿＿学生です。", "Pilih partikel yang tepat: 私＿＿学生です。", "私＿＿学生です。", listOf("は", "を", "に", "で"), "は"),
        PlacementQuestion("pt_3", "N4", "What is the reading of '図書館'?", "Bagaimana cara membaca '図書館'?", "図書館", listOf("としょかん", "としょうかん", "ずしょかん", "とうしょかん"), "としょかん"),
        PlacementQuestion("pt_4", "N4", "Choose the meaning of '〜てみる':", "Pilih arti dari '〜てみる':", "食べてみる", listOf("Try doing", "Must do", "Stop doing", "Forget to do"), "Try doing"),
        PlacementQuestion("pt_5", "N3", "What does '約束' mean?", "Apa arti '約束'?", "約束 (やくそく)", listOf("Promise / Janji", "Appointment / Rapat", "Memory / Kenangan", "Reason / Alasan"), "Promise / Janji"),
        PlacementQuestion("pt_6", "N3", "Choose the best fit: 雨が降り＿＿です。", "Pilih yang tepat: 雨が降り＿＿です。", "雨が降り＿＿です。", listOf("そう", "よう", "らしい", "ため"), "そう"),
        PlacementQuestion("pt_7", "N2", "What is the meaning of '解決'?", "Apa arti dari '解決'?", "解決 (かいけつ)", listOf("Solution / Penyelesaian", "Explanation / Penjelasan", "Preparation / Persiapan", "Decision / Keputusan"), "Solution / Penyelesaian"),
        PlacementQuestion("pt_8", "N2", "Choose the grammar: 努力した＿＿、合格した。", "Pilih tata bahasa: 努力した＿＿、合格した。", "努力した＿＿、合格した。", listOf("甲斐あって", "どころか", "ものなら", "わけには"), "甲斐あって"),
        PlacementQuestion("pt_9", "N1", "What does '曖昧' mean?", "Apa arti '曖昧'?", "曖昧 (あいまい)", listOf("Ambiguous / Samar", "Clear / Jelas", "Strict / Ketat", "Urgent / Mendesak"), "Ambiguous / Samar"),
        PlacementQuestion("pt_10", "N1", "Choose the meaning of '〜余り':", "Pilih arti '〜余り':", "嬉しさの余り", listOf("Out of extreme...", "Despite...", "In addition to...", "On behalf of..."), "Out of extreme...")
    )

    fun evaluateLevel(answers: Map<String, String>): String {
        val questions = getQuestions()
        var score = 0
        questions.forEach { q ->
            if (answers[q.id] == q.correctAnswer) {
                score += when (q.levelWeight) {
                    "N5" -> 1
                    "N4" -> 2
                    "N3" -> 3
                    "N2" -> 4
                    "N1" -> 5
                    else -> 1
                }
            }
        }
        return when {
            score >= 25 -> "N1"
            score >= 18 -> "N2"
            score >= 12 -> "N3"
            score >= 6 -> "N4"
            else -> "N5"
        }
    }
}

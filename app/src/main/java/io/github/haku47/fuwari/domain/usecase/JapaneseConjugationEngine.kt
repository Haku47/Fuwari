package io.github.haku47.fuwari.domain.usecase

import androidx.compose.runtime.Immutable

enum class WordClass {
    ICHIDAN,
    GODAN,
    IRREGULAR,
    I_ADJ,
    NA_ADJ
}

enum class ConjugationForm(
    val labelEn: String,
    val labelId: String,
    val badge: String
) {
    MASU("Polite (Masu)", "Sopan (Masu)", "〜ます"),
    TE("Te-form", "Bentuk Te", "〜て"),
    TA("Past (Ta)", "Lampau (Ta)", "〜た"),
    NAI("Negative (Nai)", "Negatif (Nai)", "〜ない"),
    POTENTIAL("Potential (Can)", "Potensial (Bisa)", "〜られる"),
    PASSIVE("Passive", "Pasif", "〜られる"),
    CAUSATIVE("Causative", "Kausatif (Menyuruh)", "〜させる"),
    VOLITIONAL("Volitional (Let's)", "Ajakan (Volitional)", "〜よう"),
    CONDITIONAL("Conditional (Ba)", "Pengandaian (Ba)", "〜ば")
}

@Immutable
data class ConjugationLexeme(
    val id: String,
    val dictionary: String,
    val reading: String,
    val meaningEn: String,
    val meaningId: String,
    val wordClass: WordClass
)

@Immutable
data class ConjugationResult(
    val answer: String,
    val readingAnswer: String,
    val ruleEn: String,
    val ruleId: String
)

object JapaneseConjugationEngine {

    val CORE_LEXEMES: List<ConjugationLexeme> = listOf(
        ConjugationLexeme("v_taberu", "食べる", "たべる", "to eat", "makan", WordClass.ICHIDAN),
        ConjugationLexeme("v_miru", "見る", "みる", "to see / watch", "melihat / menonton", WordClass.ICHIDAN),
        ConjugationLexeme("v_neru", "寝る", "ねる", "to sleep", "tidur", WordClass.ICHIDAN),
        ConjugationLexeme("v_okiru", "起きる", "おきる", "to wake up", "bangun tidur", WordClass.ICHIDAN),
        ConjugationLexeme("v_oshieru", "教える", "おしえる", "to teach", "mengajar", WordClass.ICHIDAN),
        ConjugationLexeme("v_oboeru", "覚える", "おぼえる", "to memorize", "menghafal", WordClass.ICHIDAN),
        ConjugationLexeme("v_nomu", "飲む", "のむ", "to drink", "minum", WordClass.GODAN),
        ConjugationLexeme("v_yomu", "読む", "よむ", "to read", "membaca", WordClass.GODAN),
        ConjugationLexeme("v_kaku", "書く", "かく", "to write", "menulis", WordClass.GODAN),
        ConjugationLexeme("v_kiku", "聞く", "きく", "to listen / ask", "mendengar / bertanya", WordClass.GODAN),
        ConjugationLexeme("v_hanasu", "話す", "はなす", "to speak", "berbicara", WordClass.GODAN),
        ConjugationLexeme("v_matsu", "待つ", "まつ", "to wait", "menunggu", WordClass.GODAN),
        ConjugationLexeme("v_kau", "買う", "かう", "to buy", "membeli", WordClass.GODAN),
        ConjugationLexeme("v_tsukuru", "作る", "つくる", "to make", "membuat", WordClass.GODAN),
        ConjugationLexeme("v_oyogu", "泳ぐ", "およぐ", "to swim", "berenang", WordClass.GODAN),
        ConjugationLexeme("v_asobu", "遊ぶ", "あそぶ", "to play", "bermain", WordClass.GODAN),
        ConjugationLexeme("v_suru", "する", "する", "to do", "melakukan", WordClass.IRREGULAR),
        ConjugationLexeme("v_kuru", "来る", "くる", "to come", "datang", WordClass.IRREGULAR),
        ConjugationLexeme("a_takai", "高い", "たかい", "expensive / tall", "mahal / tinggi", WordClass.I_ADJ),
        ConjugationLexeme("a_yasui", "安い", "やすい", "cheap", "murah", WordClass.I_ADJ),
        ConjugationLexeme("a_samui", "寒い", "さむい", "cold", "dingin", WordClass.I_ADJ),
        ConjugationLexeme("a_shizuka", "静か", "しずか", "quiet", "tenang", WordClass.NA_ADJ),
        ConjugationLexeme("a_benri", "便利", "べんり", "convenient", "praktis", WordClass.NA_ADJ)
    )

    private val GODAN_I = mapOf('う' to 'い', 'く' to 'き', 'ぐ' to 'ぎ', 'す' to 'し', 'つ' to 'ち', 'ぬ' to 'に', 'ぶ' to 'び', 'む' to 'み', 'る' to 'り')
    private val GODAN_A = mapOf('う' to 'わ', 'く' to 'か', 'ぐ' to 'が', 'す' to 'さ', 'つ' to 'た', 'ぬ' to 'な', 'ぶ' to 'ば', 'む' to 'ま', 'る' to 'ら')
    private val GODAN_E = mapOf('う' to 'え', 'く' to 'け', 'ぐ' to 'げ', 'す' to 'せ', 'つ' to 'て', 'ぬ' to 'ね', 'ぶ' to 'べ', 'む' to 'め', 'る' to 'れ')
    private val GODAN_O = mapOf('う' to 'お', 'く' to 'こ', 'ぐ' to 'ご', 'す' to 'そ', 'つ' to 'と', 'ぬ' to 'の', 'ぶ' to 'ぼ', 'む' to 'も', 'る' to 'ろ')

    fun conjugate(lexeme: ConjugationLexeme, form: ConjugationForm): ConjugationResult {
        return when (lexeme.wordClass) {
            WordClass.ICHIDAN -> conjugateIchidan(lexeme.dictionary, lexeme.reading, form)
            WordClass.GODAN -> conjugateGodan(lexeme.dictionary, lexeme.reading, form)
            WordClass.IRREGULAR -> conjugateIrregular(lexeme.dictionary, lexeme.reading, form)
            WordClass.I_ADJ -> conjugateIAdj(lexeme.dictionary, lexeme.reading, form)
            WordClass.NA_ADJ -> conjugateNaAdj(lexeme.dictionary, lexeme.reading, form)
        }
    }

    fun availableFormsFor(wordClass: WordClass): List<ConjugationForm> = when (wordClass) {
        WordClass.ICHIDAN, WordClass.GODAN, WordClass.IRREGULAR -> ConjugationForm.entries
        WordClass.I_ADJ, WordClass.NA_ADJ -> listOf(
            ConjugationForm.MASU,
            ConjugationForm.TE,
            ConjugationForm.TA,
            ConjugationForm.NAI,
            ConjugationForm.CONDITIONAL
        )
    }

    private fun conjugateIchidan(word: String, reading: String, form: ConjugationForm): ConjugationResult {
        val stem = word.dropLast(1)
        val rStem = reading.dropLast(1)
        val (suf, ruleEn, ruleId) = when (form) {
            ConjugationForm.MASU -> Triple("ます", "Ichidan: drop る + ます", "Ichidan: buang る + ます")
            ConjugationForm.TE -> Triple("て", "Ichidan: drop る + て", "Ichidan: buang る + て")
            ConjugationForm.TA -> Triple("た", "Ichidan: drop る + た", "Ichidan: buang る + た")
            ConjugationForm.NAI -> Triple("ない", "Ichidan: drop る + ない", "Ichidan: buang る + ない")
            ConjugationForm.POTENTIAL -> Triple("られる", "Ichidan: drop る + られる", "Ichidan: buang る + られる")
            ConjugationForm.PASSIVE -> Triple("られる", "Ichidan: drop る + られる", "Ichidan: buang る + られる")
            ConjugationForm.CAUSATIVE -> Triple("させる", "Ichidan: drop る + させる", "Ichidan: buang る + させる")
            ConjugationForm.VOLITIONAL -> Triple("よう", "Ichidan: drop る + よう", "Ichidan: buang る + よう")
            ConjugationForm.CONDITIONAL -> Triple("れば", "Ichidan: drop る + れば", "Ichidan: buang る + れば")
        }
        return ConjugationResult(stem + suf, rStem + suf, ruleEn, ruleId)
    }

    private fun conjugateGodan(word: String, reading: String, form: ConjugationForm): ConjugationResult {
        val last = word.last()
        val stem = word.dropLast(1)
        val rStem = reading.dropLast(1)
        return when (form) {
            ConjugationForm.MASU -> {
                val c = GODAN_I[last] ?: last
                ConjugationResult("${stem}${c}ます", "${rStem}${c}ます", "Godan: shift $last → $c + ます", "Godan: ubah $last → $c + ます")
            }
            ConjugationForm.TE -> {
                val suf = godanTeSuffix(word, last)
                ConjugationResult("$stem$suf", "$rStem$suf", "Godan te-form rule for $last", "Aturan bentuk て Godan untuk $last")
            }
            ConjugationForm.TA -> {
                val suf = godanTeSuffix(word, last).replace('て', 'た').replace('で', 'だ')
                ConjugationResult("$stem$suf", "$rStem$suf", "Godan ta-form rule for $last", "Aturan bentuk た Godan untuk $last")
            }
            ConjugationForm.NAI -> {
                val c = GODAN_A[last] ?: last
                ConjugationResult("${stem}${c}ない", "${rStem}${c}ない", "Godan: shift $last → $c + ない", "Godan: ubah $last → $c + ない")
            }
            ConjugationForm.POTENTIAL -> {
                val c = GODAN_E[last] ?: last
                ConjugationResult("${stem}${c}る", "${rStem}${c}る", "Godan: shift $last → $c + る", "Godan: ubah $last → $c + る")
            }
            ConjugationForm.PASSIVE -> {
                val c = GODAN_A[last] ?: last
                ConjugationResult("${stem}${c}れる", "${rStem}${c}れる", "Godan: shift $last → $c + れる", "Godan: ubah $last → $c + れる")
            }
            ConjugationForm.CAUSATIVE -> {
                val c = GODAN_A[last] ?: last
                ConjugationResult("${stem}${c}せる", "${rStem}${c}せる", "Godan: shift $last → $c + せる", "Godan: ubah $last → $c + せる")
            }
            ConjugationForm.VOLITIONAL -> {
                val c = GODAN_O[last] ?: last
                ConjugationResult("${stem}${c}う", "${rStem}${c}う", "Godan: shift $last → $c + う", "Godan: ubah $last → $c + う")
            }
            ConjugationForm.CONDITIONAL -> {
                val c = GODAN_E[last] ?: last
                ConjugationResult("${stem}${c}ば", "${rStem}${c}ば", "Godan: shift $last → $c + ば", "Godan: ubah $last → $c + ば")
            }
        }
    }

    private fun godanTeSuffix(word: String, last: Char): String {
        if (word == "行く") return "って"
        return when (last) {
            'う', 'つ', 'る' -> "って"
            'む', 'ぶ', 'ぬ' -> "んで"
            'く' -> "いて"
            'ぐ' -> "いで"
            'す' -> "して"
            else -> "て"
        }
    }

    private fun conjugateIrregular(word: String, reading: String, form: ConjugationForm): ConjugationResult {
        val isSuru = reading.endsWith("する")
        val prefix = word.dropLast(2)
        val rPrefix = reading.dropLast(2)
        val (ans, rAns) = if (isSuru) {
            when (form) {
                ConjugationForm.MASU -> "します" to "します"
                ConjugationForm.TE -> "して" to "して"
                ConjugationForm.TA -> "した" to "した"
                ConjugationForm.NAI -> "しない" to "しない"
                ConjugationForm.POTENTIAL -> "できる" to "できる"
                ConjugationForm.PASSIVE -> "される" to "される"
                ConjugationForm.CAUSATIVE -> "させる" to "させる"
                ConjugationForm.VOLITIONAL -> "しよう" to "しよう"
                ConjugationForm.CONDITIONAL -> "すれば" to "すれば"
            }
        } else {
            // 来る (くる)
            when (form) {
                ConjugationForm.MASU -> "来ます" to "きます"
                ConjugationForm.TE -> "来て" to "きて"
                ConjugationForm.TA -> "来た" to "きた"
                ConjugationForm.NAI -> "来ない" to "こない"
                ConjugationForm.POTENTIAL -> "来られる" to "こられる"
                ConjugationForm.PASSIVE -> "来られる" to "こられる"
                ConjugationForm.CAUSATIVE -> "来させる" to "こさせる"
                ConjugationForm.VOLITIONAL -> "来よう" to "こよう"
                ConjugationForm.CONDITIONAL -> "来れば" to "くれば"
            }
        }
        return ConjugationResult(
            answer = prefix + ans,
            readingAnswer = rPrefix + rAns,
            ruleEn = "Irregular verb rule (${if (isSuru) "する" else "来る"})",
            ruleId = "Kata kerja tak beraturan (${if (isSuru) "する" else "来る"})"
        )
    }

    private fun conjugateIAdj(word: String, reading: String, form: ConjugationForm): ConjugationResult {
        val stem = word.dropLast(1)
        val rStem = reading.dropLast(1)
        return when (form) {
            ConjugationForm.MASU -> ConjugationResult("${word}です", "${reading}です", "i-Adj polite: + です", "KS-i sopan: + です")
            ConjugationForm.TE -> ConjugationResult("${stem}くて", "${rStem}くて", "i-Adj te-form: い → くて", "KS-i bentuk て: い → くて")
            ConjugationForm.TA -> ConjugationResult("${stem}かった", "${rStem}かった", "i-Adj past: い → かった", "KS-i lampau: い → かった")
            ConjugationForm.NAI -> ConjugationResult("${stem}くない", "${rStem}くない", "i-Adj negative: い → くない", "KS-i negatif: い → くない")
            else -> ConjugationResult("${stem}ければ", "${rStem}ければ", "i-Adj conditional: い → ければ", "KS-i pengandaian: い → ければ")
        }
    }

    private fun conjugateNaAdj(word: String, reading: String, form: ConjugationForm): ConjugationResult {
        return when (form) {
            ConjugationForm.MASU -> ConjugationResult("${word}です", "${reading}です", "na-Adj polite: + です", "KS-na sopan: + です")
            ConjugationForm.TE -> ConjugationResult("${word}で", "${reading}で", "na-Adj te-form: + で", "KS-na bentuk て: + で")
            ConjugationForm.TA -> ConjugationResult("${word}だった", "${reading}だった", "na-Adj past: + だった", "KS-na lampau: + だった")
            ConjugationForm.NAI -> ConjugationResult("${word}じゃない", "${reading}じゃない", "na-Adj negative: + じゃない", "KS-na negatif: + じゃない")
            else -> ConjugationResult("${word}なら", "${reading}なら", "na-Adj conditional: + なら", "KS-na pengandaian: + なら")
        }
    }

    fun generateDistractors(lexeme: ConjugationLexeme, targetForm: ConjugationForm): List<String> {
        val correct = conjugate(lexeme, targetForm).answer
        val others = availableFormsFor(lexeme.wordClass)
            .filter { it != targetForm }
            .map { conjugate(lexeme, it).answer }
            .filter { it != correct }
            .distinct()
            .shuffled()
            .take(3)
        return (listOf(correct) + others).shuffled()
    }
}

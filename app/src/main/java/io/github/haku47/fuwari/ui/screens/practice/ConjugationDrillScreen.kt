package io.github.haku47.fuwari.ui.screens.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.domain.usecase.ConjugationForm
import io.github.haku47.fuwari.domain.usecase.JapaneseConjugationEngine
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.coroutines.delay

@Composable
fun ConjugationDrillScreen(
    isIndonesian: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FuwariTheme.colors
    var timeAttackEnabled by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableIntStateOf(0) }
    var questionSeed by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }

    val (lexeme, form, result, options) = remember(questionSeed) {
        val lx = JapaneseConjugationEngine.CORE_LEXEMES.random()
        val fm = JapaneseConjugationEngine.availableFormsFor(lx.wordClass).random()
        val res = JapaneseConjugationEngine.conjugate(lx, fm)
        val opts = JapaneseConjugationEngine.generateDistractors(lx, fm)
        listOf(lx, fm, res, opts)
    }
    @Suppress("UNCHECKED_CAST")
    val currentLexeme = lexeme as io.github.haku47.fuwari.domain.usecase.ConjugationLexeme
    val currentForm = form as ConjugationForm
    val currentResult = result as io.github.haku47.fuwari.domain.usecase.ConjugationResult
    @Suppress("UNCHECKED_CAST")
    val currentOptions = options as List<String>

    LaunchedEffect(isRunning, timeAttackEnabled) {
        if (isRunning && timeAttackEnabled) {
            while (remainingSeconds > 0 && isRunning) {
                delay(1000L)
                remainingSeconds--
            }
            if (remainingSeconds <= 0) {
                isRunning = false
                isFinished = true
            }
        }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Surface(color = colors.background, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isIndonesian) "Drill Konjugasi Jepang" else "Conjugation Drill",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isIndonesian) "Ichidan, Godan, Irreguler & Kata Sifat" else "Ichidan, Godan, Irregular & Adjectives",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        if (isRunning && timeAttackEnabled) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.coralContainer,
                                modifier = Modifier.padding(end = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = colors.coralPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${remainingSeconds}s", fontWeight = FontWeight.ExtraBold, color = colors.coralPrimary)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = colors.cardBorder)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            when {
                !isRunning && !isFinished -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isIndonesian) "Latih Refleks Bentuk Kata" else "Build Conjugation Reflexes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (isIndonesian) {
                                    "Mencakup 9 bentuk inti: Masu, Te, Ta, Nai, Potensial, Pasif, Kausatif, Volitional, dan Kondisional (-ba) lengkap dengan penjelasan aturan instan."
                                } else {
                                    "Covers 9 core forms: Masu, Te, Ta, Nai, Potential, Passive, Causative, Volitional, and Conditional (-ba) with instant rule feedback."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = colors.coralPrimary, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isIndonesian) "Mode Time Attack (60 Detik)" else "Time Attack Mode (60s)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isIndonesian) "Matikan untuk belajar santai tanpa timer." else "Turn off for calm untimed practice.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Switch(checked = timeAttackEnabled, onCheckedChange = { timeAttackEnabled = it })
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Button(
                        onClick = {
                            score = 0
                            answered = 0
                            remainingSeconds = 60
                            selectedAnswer = null
                            questionSeed++
                            isFinished = false
                            isRunning = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.matchaPrimary, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = if (isIndonesian) "MULAI DRILL KONJUGASI" else "START CONJUGATION DRILL",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                isRunning -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${if (isIndonesian) "Skor" else "Score"}: $score / $answered",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.matchaPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.skyContainer
                        ) {
                            Text(
                                text = currentLexeme.wordClass.name.replace('_', ' '),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.skyPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.5.dp, colors.skyPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currentLexeme.dictionary,
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${currentLexeme.reading} • ${if (isIndonesian) currentLexeme.meaningId else currentLexeme.meaningEn}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.goldPrimary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "${if (isIndonesian) currentForm.labelId else currentForm.labelEn} (${currentForm.badge})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.goldPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    currentOptions.forEach { opt ->
                        val isChosen = selectedAnswer == opt
                        val isCorrect = opt == currentResult.answer
                        val container = when {
                            selectedAnswer == null -> colors.surfaceCard
                            isCorrect -> colors.matchaContainer
                            isChosen -> colors.coralContainer
                            else -> colors.surfaceCard
                        }
                        val border = when {
                            selectedAnswer == null -> colors.cardBorder
                            isCorrect -> colors.matchaPrimary
                            isChosen -> colors.coralPrimary
                            else -> colors.cardBorder
                        }
                        Fuwari3DButton(
                            onClick = {
                                if (selectedAnswer == null) {
                                    selectedAnswer = opt
                                    answered++
                                    if (opt == currentResult.answer) score++
                                }
                            },
                            containerColor = container,
                            shadowColor = border,
                            borderColor = border,
                            contentColor = colors.textPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .heightIn(min = 56.dp)
                        ) {
                            Text(opt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }

                    if (selectedAnswer != null) {
                        Spacer(Modifier.height(12.dp))
                        val wasRight = selectedAnswer == currentResult.answer
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (wasRight) colors.matchaContainer else colors.coralContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = if (wasRight) (if (isIndonesian) "Benar! (${currentResult.readingAnswer})" else "Correct! (${currentResult.readingAnswer})")
                                    else (if (isIndonesian) "Jawaban benar: ${currentResult.answer} (${currentResult.readingAnswer})" else "Correct answer: ${currentResult.answer} (${currentResult.readingAnswer})"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (wasRight) colors.matchaPrimary else colors.coralPrimary
                                )
                                Text(
                                    text = if (isIndonesian) currentResult.ruleId else currentResult.ruleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                selectedAnswer = null
                                questionSeed++
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.skyPrimary, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(if (isIndonesian) "LANJUT" else "NEXT", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                else -> {
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.5.dp, colors.matchaPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = colors.goldPrimary, modifier = Modifier.size(52.dp))
                            Text(
                                text = if (isIndonesian) "Time Attack Selesai!" else "Time Attack Complete!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "$score / $answered ${if (isIndonesian) "benar dalam 60 detik" else "correct in 60 seconds"}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.matchaPrimary
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = {
                            isFinished = false
                            isRunning = false
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.skyPrimary, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(if (isIndonesian) "MAIN LAGI" else "PLAY AGAIN", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

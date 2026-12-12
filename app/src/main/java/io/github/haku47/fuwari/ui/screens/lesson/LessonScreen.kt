package io.github.haku47.fuwari.ui.screens.lesson

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.data.repository.LearningCourse
import io.github.haku47.fuwari.domain.model.Exercise
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.FuwariStrokeCanvas
import io.github.haku47.fuwari.ui.components.MascotMood
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.haku47.fuwari.ui.screens.splash.FuwariProgressBar
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@Composable
fun LessonScreen(
    uiState: LessonUiState,
    onSpeak: (String, Boolean) -> Unit,
    onSubmitAnswer: (Boolean, String) -> Unit,
    onContinue: () -> Unit,
    onStartFreeRefill: () -> Unit,
    onToggleFurigana: () -> Unit = {},
    onToggleRomaji: () -> Unit = {},
    onExit: () -> Unit
) {
    val colors = FuwariTheme.colors
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(uiState.feedback) {
        if (uiState.deafFriendlyMode && uiState.feedback != null) {
            haptic.performHapticFeedback(
                if (uiState.feedback.isCorrect) HapticFeedbackType.TextHandleMove
                else HapticFeedbackType.LongPress
            )
        }
    }

    if (uiState.isCompleted) {
        val total = uiState.exercises.size.coerceAtLeast(1)
        val accuracy = ((uiState.correctCount.toFloat() / total.toFloat()) * 100).toInt()
        LessonCelebrationScreen(
            earnedXp = uiState.earnedXp,
            accuracyPercent = accuracy,
            maxCombo = uiState.maxCombo,
            isRefillMode = uiState.isRefillMode,
            isIndonesian = uiState.isIndonesian,
            onDone = onExit
        )
        return
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textSecondary)
                }

                val progress = if (uiState.exercises.isEmpty()) 0f
                else (uiState.currentIndex.toFloat() / uiState.exercises.size.toFloat())

                FuwariProgressBar(
                    progress = progress,
                    trackColor = colors.cardBorder,
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                )

                Spacer(Modifier.width(12.dp))

                if (uiState.comboCount >= 2) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = colors.flameOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${uiState.comboCount}x",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.flameOrange
                    )
                    Spacer(Modifier.width(10.dp))
                }

                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Hearts",
                    tint = colors.coralPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(4.dp))
                if (uiState.zenMode || uiState.isRefillMode) {
                    Icon(
                        imageVector = Icons.Rounded.AllInclusive,
                        contentDescription = "Unlimited",
                        tint = colors.coralPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = uiState.hearts.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.coralPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        },
        bottomBar = {
            LessonFeedbackSheet(
                feedback = uiState.feedback,
                isIndonesian = uiState.isIndonesian,
                onContinue = onContinue
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        color = colors.skyPrimary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.exercises.isEmpty() -> {
                    Text(
                        text = "No exercises found.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    val exercise = uiState.exercises[uiState.currentIndex]
                    val isJapaneseLesson = uiState.activeCourse.isJapaneseTrack &&
                        !uiState.lessonId.startsWith("en_") &&
                        !uiState.lessonId.startsWith("jv_") &&
                        !uiState.lessonId.startsWith("ko_")
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Quick Furigana & Romaji Toggle Strip (Japanese lessons only)
                        if (isJapaneseLesson) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                                    color = if (uiState.showFurigana) colors.skyContainer else colors.surfaceCard,
                                    border = BorderStroke(1.dp, if (uiState.showFurigana) colors.skyPrimary else colors.cardBorder),
                                    modifier = Modifier.clickable(onClick = onToggleFurigana)
                                ) {
                                    Text(
                                        text = if (uiState.showFurigana) "ふりがな ON" else "ふりがな OFF",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.showFurigana) colors.skyPrimary else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                                    color = if (uiState.showRomaji) colors.matchaContainer else colors.surfaceCard,
                                    border = BorderStroke(1.dp, if (uiState.showRomaji) colors.matchaPrimary else colors.cardBorder),
                                    modifier = Modifier.clickable(onClick = onToggleRomaji)
                                ) {
                                    Text(
                                        text = if (uiState.showRomaji) "Romaji ON" else "Romaji OFF",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.showRomaji) colors.matchaPrimary else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        ExerciseBody(
                            exercise = exercise,
                            isIndonesian = uiState.isIndonesian,
                            showFurigana = uiState.showFurigana,
                            showRomaji = uiState.showRomaji,
                            showStrokeGuide = uiState.showStrokeGuide,
                            deafFriendlyMode = uiState.deafFriendlyMode,
                            isLocked = uiState.feedback != null,
                            onSpeak = onSpeak,
                            onSubmit = onSubmitAnswer
                        )
                    }
                }
            }
        }
    }

    if (uiState.showOutOfHeartsModal) {
        Dialog(onDismissRequest = {}) {
            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                color = colors.background
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FuwaMascot(mood = MascotMood.SAD, size = 100.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (uiState.isIndonesian) "Nyawa Habis!" else "Out of Hearts!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.coralPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (uiState.isIndonesian) {
                            "Isi ulang 5 nyawa secara 100% gratis dengan 5 soal latihan singkat!"
                        } else {
                            "Refill all 5 hearts 100% free with a quick 5-question practice drill!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(20.dp))
                    Fuwari3DButton(
                        onClick = onStartFreeRefill,
                        containerColor = colors.matchaPrimary,
                        shadowColor = colors.matchaShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (uiState.isIndonesian) "LATIHAN ISI NYAWA (GRATIS)" else "FREE HEART REFILL DRILL",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Fuwari3DButton(
                        onClick = onExit,
                        containerColor = colors.surfaceCard,
                        shadowColor = colors.cardBorder,
                        borderColor = colors.cardBorder,
                        contentColor = colors.textSecondary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (uiState.isIndonesian) "Kembali ke Peta" else "Back to Path",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseBody(
    exercise: Exercise,
    isIndonesian: Boolean,
    showFurigana: Boolean,
    showRomaji: Boolean,
    showStrokeGuide: Boolean,
    deafFriendlyMode: Boolean,
    isLocked: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onSubmit: (Boolean, String) -> Unit
) {
    val colors = FuwariTheme.colors
    val isVisualConvertedListen = deafFriendlyMode && exercise is Exercise.KanaOrKanjiListen
    val prompt = if (isVisualConvertedListen) {
        if (isIndonesian) "Pilih aksara/kata yang sesuai dengan Romaji:" else "Select the Japanese text matching the Romaji:"
    } else {
        if (isIndonesian) exercise.promptId else exercise.promptEn
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = prompt,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary
        )

        Spacer(Modifier.height(14.dp))

        if (exercise.japaneseText.isNotBlank() && exercise !is Exercise.PairMatching) {
            Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (isVisualConvertedListen) {
                            Text(
                                text = exercise.romajiText.ifBlank { exercise.furiganaText },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.skyPrimary
                            )
                        } else {
                            if (showFurigana && exercise.furiganaText.isNotBlank() && exercise.furiganaText != exercise.japaneseText) {
                                Text(
                                    text = exercise.furiganaText,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.skyPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                text = exercise.japaneseText,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary
                            )
                            if (showRomaji && exercise.romajiText.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = exercise.romajiText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    if (!deafFriendlyMode && exercise.audioText.isNotBlank()) {
                        Row {
                            IconButton(onClick = { onSpeak(exercise.audioText, false) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Speak",
                                    tint = colors.skyPrimary
                                )
                            }
                            IconButton(onClick = { onSpeak(exercise.audioText, true) }) {
                                Icon(
                                    imageVector = Icons.Rounded.SlowMotionVideo,
                                    contentDescription = "Slow Speak",
                                    tint = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        when (exercise) {
            is Exercise.MultipleChoiceMeaning,
            is Exercise.KanaOrKanjiListen,
            is Exercise.FillInTheBlank,
            is Exercise.KanjiReadingAndCompound -> {
                val options = when (exercise) {
                    is Exercise.MultipleChoiceMeaning -> exercise.options
                    is Exercise.KanaOrKanjiListen -> exercise.options
                    is Exercise.FillInTheBlank -> exercise.options
                    is Exercise.KanjiReadingAndCompound -> exercise.options
                    else -> emptyList()
                }
                var selected by remember(exercise.id) { mutableStateOf<String?>(null) }

                options.forEach { option ->
                    val isSelected = selected == option
                    Fuwari3DButton(
                        onClick = { if (!isLocked) selected = option },
                        containerColor = if (isSelected) colors.skyContainer else colors.surfaceCard,
                        shadowColor = if (isSelected) colors.skyPrimary else colors.cardBorder,
                        borderColor = if (isSelected) colors.skyPrimary else colors.cardBorder,
                        contentColor = if (isSelected) colors.skyPrimary else colors.textPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .heightIn(min = 56.dp)
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Fuwari3DButton(
                    onClick = {
                        val ans = selected ?: return@Fuwari3DButton
                        onSubmit(ans == exercise.correctAnswer, exercise.correctAnswer)
                    },
                    enabled = selected != null && !isLocked,
                    containerColor = colors.matchaPrimary,
                    shadowColor = colors.matchaShadow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isIndonesian) "PERIKSA" else "CHECK", style = MaterialTheme.typography.labelLarge)
                }
            }

            is Exercise.SentenceBuilder -> {
                val chosenWords = remember(exercise.id) { mutableStateListOf<String>() }
                val remaining = remember(exercise.id, chosenWords.size) {
                    exercise.wordBank.filterNot { it in chosenWords }
                }

                Fuwari3DCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (chosenWords.isEmpty()) {
                            Text(
                                text = if (isIndonesian) "Ketuk kata di bawah..." else "Tap words below...",
                                color = colors.textSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            chosenWords.forEach { word ->
                                Fuwari3DButton(
                                    onClick = { if (!isLocked) chosenWords.remove(word) },
                                    containerColor = colors.skyContainer,
                                    shadowColor = colors.skyPrimary,
                                    borderColor = colors.skyPrimary,
                                    contentColor = colors.skyPrimary,
                                    modifier = Modifier
                                        .widthIn(min = 96.dp)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = word,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    remaining.forEach { word ->
                        Fuwari3DButton(
                            onClick = { if (!isLocked) chosenWords.add(word) },
                            containerColor = colors.surfaceCard,
                            shadowColor = colors.cardBorder,
                            borderColor = colors.cardBorder,
                            contentColor = colors.textPrimary,
                            modifier = Modifier
                                .widthIn(min = 96.dp)
                                .height(48.dp)
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Fuwari3DButton(
                    onClick = {
                        val built = chosenWords.joinToString(" ")
                        onSubmit(built == exercise.correctAnswer, exercise.correctAnswer)
                    },
                    enabled = chosenWords.isNotEmpty() && !isLocked,
                    containerColor = colors.matchaPrimary,
                    shadowColor = colors.matchaShadow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isIndonesian) "PERIKSA" else "CHECK", style = MaterialTheme.typography.labelLarge)
                }
            }

            is Exercise.PairMatching -> {
                val leftKeys = remember(exercise.id) { exercise.pairs.keys.toList() }
                val rightValues = remember(exercise.id) { exercise.pairs.values.shuffled() }
                var selectedLeft by remember(exercise.id) { mutableStateOf<String?>(null) }
                val matchedKeys = remember(exercise.id) { mutableStateListOf<String>() }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val rowCount = maxOf(leftKeys.size, rightValues.size)
                    for (idx in 0 until rowCount) {
                        val key = leftKeys.getOrNull(idx)
                        val value = rightValues.getOrNull(idx)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (key != null) {
                                val isMatched = key in matchedKeys
                                val isSelected = selectedLeft == key
                                Fuwari3DButton(
                                    onClick = { if (!isMatched && !isLocked) selectedLeft = key },
                                    enabled = !isMatched,
                                    containerColor = if (isSelected) colors.skyContainer else colors.surfaceCard,
                                    shadowColor = if (isSelected) colors.skyPrimary else colors.cardBorder,
                                    borderColor = if (isSelected) colors.skyPrimary else colors.cardBorder,
                                    contentColor = if (isSelected) colors.skyPrimary else colors.textPrimary,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                ) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }

                            if (value != null) {
                                val isMatched = matchedKeys.any { exercise.pairs[it] == value }
                                Fuwari3DButton(
                                    onClick = {
                                        val left = selectedLeft
                                        if (left != null && !isMatched && !isLocked) {
                                            if (exercise.pairs[left] == value) {
                                                matchedKeys.add(left)
                                                selectedLeft = null
                                                if (matchedKeys.size == leftKeys.size) {
                                                    onSubmit(true, "Matched all pairs!")
                                                }
                                            } else {
                                                selectedLeft = null
                                                onSubmit(false, "$left → ${exercise.pairs[left]}")
                                            }
                                        }
                                    },
                                    enabled = !isMatched,
                                    containerColor = colors.surfaceCard,
                                    shadowColor = colors.cardBorder,
                                    borderColor = colors.cardBorder,
                                    contentColor = colors.textPrimary,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                ) {
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            is Exercise.KanjiOrKanaWriting -> {
                var strokeCompleted by remember(exercise.id) { mutableStateOf(false) }
                FuwariStrokeCanvas(
                    strokePathsSvg = exercise.strokePathsSvg,
                    showGuide = showStrokeGuide,
                    onCompleted = { strokeCompleted = true }
                )
                Spacer(Modifier.height(14.dp))
                Fuwari3DButton(
                    onClick = { onSubmit(true, exercise.targetKanji) },
                    enabled = strokeCompleted && !isLocked,
                    containerColor = colors.matchaPrimary,
                    shadowColor = colors.matchaShadow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isIndonesian) "SELESAI MENULIS" else "COMPLETE WRITING",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

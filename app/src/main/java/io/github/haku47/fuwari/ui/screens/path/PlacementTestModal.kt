package io.github.haku47.fuwari.ui.screens.path

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.haku47.fuwari.domain.usecase.PlacementQuestion
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.screens.splash.FuwariProgressBar
import io.github.haku47.fuwari.ui.theme.FuwariTheme
import kotlinx.collections.immutable.ImmutableList

@Composable
fun PlacementTestModal(
    questions: ImmutableList<PlacementQuestion>,
    isIndonesian: Boolean,
    onDismiss: () -> Unit,
    onComplete: (Map<String, String>) -> Unit
) {
    if (questions.isEmpty()) return
    val colors = FuwariTheme.colors
    var index by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<String, String>() }
    val current = questions[index]

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.background,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isIndonesian) "Tes Penempatan JLPT" else "JLPT Placement Test",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${index + 1}/${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.skyPrimary
                    )
                }

                Spacer(Modifier.height(10.dp))

                FuwariProgressBar(
                    progress = (index + 1f) / questions.size.toFloat(),
                    trackColor = colors.cardBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = if (isIndonesian) current.promptId else current.promptEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = current.japaneseText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.skyPrimary
                )

                Spacer(Modifier.height(16.dp))

                current.options.forEach { option ->
                    Fuwari3DButton(
                        onClick = {
                            answers[current.id] = option
                            if (index < questions.lastIndex) {
                                index++
                            } else {
                                onComplete(answers.toMap())
                            }
                        },
                        containerColor = colors.surfaceCard,
                        shadowColor = colors.cardBorder,
                        borderColor = colors.cardBorder,
                        contentColor = colors.textPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(if (isIndonesian) "Batal" else "Cancel", color = colors.textSecondary)
                }
            }
        }
    }
}

package bd.spyfall.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bd.spyfall.game.Language
import bd.spyfall.game.Round
import bd.spyfall.game.SpyInfo
import bd.spyfall.game.Word
import bd.spyfall.game.Winner

@Composable
fun RevealScreen(
    playerName: String,
    playerIndex: Int,
    totalPlayers: Int,
    isSpy: Boolean,
    wordText: String?,
    categoryText: String,
    difficultyText: String,
    spyInfo: SpyInfo,
    otherSpies: List<String>,
    revealed: Boolean,
    isLastPlayer: Boolean,
    onReveal: () -> Unit,
    onHideAndPass: () -> Unit,
    onAbort: () -> Unit,
) {
    Screen(
        title = if (revealed) "Your card" else "Pass the phone",
        subtitle = if (revealed) null else "Give it to $playerName. Nobody else should look.",
        footer = {
            if (revealed) {
                PrimaryButton(if (isLastPlayer) "Hide and start clues" else "Hide and pass phone", onClick = onHideAndPass)
            } else {
                PrimaryButton("Reveal my card", onClick = onReveal)
            }
            GhostButton("Cancel round", onClick = onAbort)
        },
    ) {
        Spacer(Modifier.height(26.dp))
        Text(
            "$playerName · card ${playerIndex + 1} of $totalPlayers",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))

        if (!revealed) {
            Panel {
                Text("Keep the screen to yourself.", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Tap reveal only when the phone is in your hand and others cannot see it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (isSpy) {
            Panel(color = SpyRed) {
                Text(
                    "YOU ARE THE SPY",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                )
                Text(
                    "Do not let them see. Blend in, listen, and work out the word.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFFFE9E6),
                )
            }
            Spacer(Modifier.height(14.dp))
            Panel {
                when (spyInfo) {
                    SpyInfo.CLASSIC -> Text(
                        "No category, no word. That is the challenge.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SpyInfo.CATEGORY_HINT -> {
                        Label("Category hint")
                        Text(categoryText, style = MaterialTheme.typography.headlineSmall)
                    }
                    SpyInfo.DECOY -> {
                        Label("Your decoy word")
                        Text(
                            wordText ?: "—",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            "This is not the real word. If you stay calm, others will follow you.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (otherSpies.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Label("Other spies")
                    Text(otherSpies.joinToString(", "), style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Only you and the other spies know these names.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            Panel {
                Label("The secret word")
                Text(
                    wordText ?: "—",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                RoundSummaryRow("Category", categoryText)
                RoundSummaryRow("Difficulty", difficultyText)
            }
            Spacer(Modifier.height(14.dp))
            Panel {
                Text(
                    "Give a clue when your turn comes. Do not say the word. Do not make it too easy.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ClueOrderScreen(
    order: List<String>,
    hintRound: Int,
    onStart: () -> Unit,
    onAbort: () -> Unit,
) {
    Screen(
        title = if (hintRound > 0) "Hint round order" else "Speaking order",
        subtitle = "Every player gives one clue, in this order.",
        footer = {
            PrimaryButton("Start clues", onClick = onStart)
            GhostButton("Cancel round", onClick = onAbort)
        },
    ) {
        Spacer(Modifier.height(20.dp))
        order.forEachIndexed { index, name ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .padding(end = 14.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text("${index + 1}", style = MaterialTheme.typography.titleMedium)
                }
                Text(name, style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}

@Composable
fun CluesScreen(
    currentName: String,
    turn: Int,
    total: Int,
    hintRound: Int,
    onNext: () -> Unit,
    onAbort: () -> Unit,
) {
    Screen(
        title = if (hintRound > 0) "Hint round $hintRound" else "Clue ${turn + 1} of $total",
        subtitle = if (hintRound > 0) "One new clue each. Use it to clear a doubt." else null,
        footer = {
            PrimaryButton(if (turn + 1 >= total) "All clues given" else "Next player", onClick = onNext)
            GhostButton("Cancel round", onClick = onAbort)
        },
    ) {
        Spacer(Modifier.height(28.dp))
        Panel(color = MaterialTheme.colorScheme.surfaceVariant) {
            Label(if (hintRound > 0) "Hint clue" else "Clue")
            Text(currentName, style = MaterialTheme.typography.displaySmall)
            Text(
                "Say one short clue about the word. Do not say the word.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(total) { step ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (step <= turn) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
            }
        }
    }
}

@Composable
fun DiscussionScreen(
    hintRound: Int,
    maxHintRounds: Int,
    onHintRound: () -> Unit,
    onAccuse: () -> Unit,
    onAbort: () -> Unit,
) {
    val canHint = hintRound < maxHintRounds
    Screen(
        title = "Discussion",
        subtitle = "Talk. Challenge the clues. Agree on who is lying.",
        footer = {
            PrimaryButton("Go to accusation", onClick = onAccuse)
            if (canHint) {
                GhostButton(
                    if (hintRound == 0) "Undecided? Start a hint round" else "Undecided? One more hint round",
                    onClick = onHintRound,
                )
            } else {
                Text(
                    "No hint rounds left. Decide now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            GhostButton("Cancel round", onClick = onAbort)
        },
    ) {
        Spacer(Modifier.height(30.dp))
        Panel {
            Text("Hints used: $hintRound of $maxHintRounds", style = MaterialTheme.typography.titleMedium)
            Text(
                "A hint round gives every player one more clue, in a new order. " +
                    "Use it when the group is split and needs more to go on.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AccusationScreen(
    names: List<String>,
    spyCount: Int,
    onConfirm: (List<Int>) -> Unit,
    onAbort: () -> Unit,
) {
    val selected = remember { mutableStateListOf<Int>() }
    var askConfirm by remember { mutableStateOf(false) }

    Screen(
        title = "Accusation",
        subtitle = if (spyCount == 1) "Choose one suspect." else "Choose $spyCount suspects.",
        footer = {
            PrimaryButton(
                "The group accuses",
                enabled = selected.size == spyCount,
                onClick = { askConfirm = true },
            )
            GhostButton("Back to discussion", onClick = onAbort)
        },
    ) {
        Spacer(Modifier.height(18.dp))
        names.forEachIndexed { index, name ->
            val isSelected = index in selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface,
                    )
                    .border(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(16.dp),
                    )
                    .clickable {
                        if (isSelected) selected.remove(index)
                        else if (selected.size < spyCount) selected.add(index)
                    }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                )
                if (isSelected) {
                    Text(
                        "ACCUSED",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }

    if (askConfirm) {
        val accusedNames = selected.map { names[it] }.joinToString(", ")
        AlertDialog(
            onDismissRequest = { askConfirm = false },
            title = { Text("Confirm accusation") },
            text = { Text("The group accuses $accusedNames. This cannot be changed.") },
            confirmButton = {
                TextButton(onClick = {
                    askConfirm = false
                    onConfirm(selected.toList())
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { askConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
fun GuessScreen(
    spyNames: List<String>,
    options: List<Word>,
    language: Language,
    onGuess: (Word) -> Unit,
    onSkip: () -> Unit,
) {
    Screen(
        title = "Final guess",
        subtitle = "${spyNames.joinToString(", ")}: what is the secret word?",
        footer = {
            GhostButton("No idea, give up", onClick = onSkip)
        },
    ) {
        Spacer(Modifier.height(20.dp))
        Panel(color = SpyRed) {
            Text(
                "The group caught the spy. One chance to guess the word and win.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
            )
        }
        Spacer(Modifier.height(16.dp))
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .clickable { onGuess(option) }
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(option.label(language), style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
fun ResultScreen(
    round: Round,
    names: List<String>,
    language: Language,
    onReplay: () -> Unit,
    onNewSetup: () -> Unit,
) {
    val spiesWin = round.winner == Winner.SPIES
    Screen(
        title = if (spiesWin) "Spies win" else "Group wins",
        subtitle = if (spiesWin) "The spies did their job." else "The spy was caught and could not guess the word.",
        footer = {
            PrimaryButton("Play again", onClick = onReplay)
            GhostButton("New setup", onClick = onNewSetup)
        },
    ) {
        Spacer(Modifier.height(20.dp))
        Panel(color = if (spiesWin) SpyRed else MaterialTheme.colorScheme.surface) {
            Label(
                "The secret word",
                color = if (spiesWin) Color(0xFFFFE9E6) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                round.word.label(language),
                style = MaterialTheme.typography.displaySmall,
                color = if (spiesWin) Color.White else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                round.category.label(language) + " · " + round.word.difficulty.label.lowercase(),
                style = MaterialTheme.typography.bodyLarge,
                color = if (spiesWin) Color(0xFFFFE9E6) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(14.dp))
        Panel {
            Label("Roles")
            RoundSummaryRow("Spies", round.spyIndices.joinToString(", ") { names[it] })
            RoundSummaryRow("Accused", round.accused.joinToString(", ") { names[it] }.ifEmpty { "No one" })
            if (round.accusationCorrect) {
                RoundSummaryRow("Spy guess", round.guess?.label(language) ?: "Declined")
            }
            RoundSummaryRow("Hint rounds", round.hintRound.toString())
        }
        Spacer(Modifier.height(14.dp))
        Text(
            if (spiesWin) "Next round: watch the players who gave safe, empty clues."
            else "Next round: the spy should sound more certain, not less.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun LoadingScreen(message: String) {
    Screen { 
        Spacer(Modifier.height(80.dp))
        Text("Spyfall", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(10.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bd.spyfall.game.Language
import bd.spyfall.game.Round
import bd.spyfall.game.SpyInfo
import bd.spyfall.game.Winner
import bd.spyfall.game.Word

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
        kicker = "Pass the phone",
        title = if (revealed) playerName else "Over to $playerName",
        subtitle = if (revealed) "Only $playerName should see this." else "Card ${playerIndex + 1} of $totalPlayers",
        stage = 0,
        scroll = false,
        centered = true,
        footer = {
            if (revealed) {
                PrimaryButton(
                    if (isLastPlayer) "Hide and start clues" else "Hide and pass",
                    onClick = onHideAndPass,
                )
            } else {
                PrimaryButton("Show my card", onClick = onReveal)
            }
            GhostButton("Quit round", onClick = onAbort)
        },
    ) {
        if (!revealed) {
            Panel {
                Text("Hold the phone so others cannot see.", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Tap when it is in your hand.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (isSpy) {
            Panel(color = SpyRedDeep) {
                Label("Spy card", color = Color(0xFFFFD9D5))
                Text("You are the spy", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text(
                    "You do not know the word. Listen, blend in, do not get caught.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFFFE6E3),
                )
            }
            Spacer(Modifier.height(12.dp))
            Panel {
                when (spyInfo) {
                    SpyInfo.CLASSIC -> Text(
                        "No hints for you. Work it out from the clues.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SpyInfo.CATEGORY_HINT -> {
                        Label("Category")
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
                            "Not the real word. Use it to sound sure.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (otherSpies.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Label("Your team")
                    Text(otherSpies.joinToString(", "), style = MaterialTheme.typography.titleLarge)
                }
            }
        } else {
            Panel {
                Label("Your word")
                Text(
                    wordText ?: "—",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(categoryText)
                    Pill(difficultyText)
                }
            }
            Spacer(Modifier.height(12.dp))
            Panel {
                Text(
                    "Do not say the word. Give one clue when your turn comes.",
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
        kicker = if (hintRound > 0) "Hint round $hintRound" else "New round",
        title = "Speaking order",
        subtitle = "One clue each, in this order. Not the reveal order.",
        stage = 1,
        footer = {
            PrimaryButton("Give first clue", onClick = onStart)
            GhostButton("Quit round", onClick = onAbort)
        },
    ) {
        Spacer(Modifier.height(6.dp))
        order.forEachIndexed { index, name ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Text(name, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
fun CluesScreen(
    order: List<String>,
    turn: Int,
    hintRound: Int,
    onNext: () -> Unit,
    onAbort: () -> Unit,
) {
    val total = order.size
    val name = order.getOrElse(turn) { "" }
    Screen(
        kicker = if (hintRound > 0) "Hint round $hintRound" else "Clue ${turn + 1} of $total",
        title = "$name, your clue",
        subtitle = if (hintRound > 0) "One new clue to settle the doubt." else "Say one clue. Do not say the word.",
        stage = 1,
        scroll = false,
        centered = true,
        footer = {
            PrimaryButton(
                if (turn + 1 >= total) "All clues in" else "Next player",
                onClick = onNext,
            )
            GhostButton("Quit round", onClick = onAbort)
        },
    ) {
        Roster(order, activeIndex = turn, doneBefore = turn)
        Spacer(Modifier.height(16.dp))
        Panel(color = MaterialTheme.colorScheme.surfaceVariant) {
            Label(if (hintRound > 0) "Extra clue" else "Your turn")
            Text(name, style = MaterialTheme.typography.headlineLarge)
            Text(
                if (hintRound > 0) "Add one detail. Do not repeat your first clue."
                else "Short and clear. Too easy and the spy wins.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Keep it to one short sentence.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun DiscussionScreen(
    names: List<String>,
    hintRound: Int,
    maxHintRounds: Int,
    onHintRound: () -> Unit,
    onAccuse: () -> Unit,
    onAbort: () -> Unit,
) {
    val canHint = hintRound < maxHintRounds
    Screen(
        kicker = "Discussion",
        title = "Who is lying?",
        subtitle = "Ask why. Watch who hesitates.",
        stage = 2,
        scroll = false,
        centered = true,
        footer = {
            PrimaryButton("Accuse someone", onClick = onAccuse)
            if (canHint) {
                GhostButton("Start a hint round", onClick = onHintRound)
            }
            GhostButton("Quit round", onClick = onAbort)
        },
    ) {
        Roster(names)
        Spacer(Modifier.height(16.dp))
        Panel {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Hint rounds", style = MaterialTheme.typography.titleMedium)
                Text(
                    "$hintRound of $maxHintRounds used",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                if (canHint) "Still split? A hint round gives everyone one more clue, in a new order."
                else "No hint rounds left. Pick a name.",
                style = MaterialTheme.typography.bodyMedium,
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
        kicker = "Accusation",
        title = if (spyCount == 1) "Who is the spy?" else "Who are the spies?",
        subtitle = if (spyCount == 1) "Pick one name." else "Pick $spyCount names.",
        stage = 3,
        footer = {
            PrimaryButton(
                if (selected.size == spyCount) "Confirm accusation" else "Pick ${spyCount - selected.size} more",
                enabled = selected.size == spyCount,
                onClick = { askConfirm = true },
            )
            GhostButton("Back to talk", onClick = onAbort)
        },
    ) {
        Spacer(Modifier.height(4.dp))
        names.forEachIndexed { index, name ->
            val isSelected = index in selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                    .border(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else Outline,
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
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Text(
                            "✓",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }

    if (askConfirm) {
        AlertDialog(
            onDismissRequest = { askConfirm = false },
            title = { Text("Lock this in?") },
            text = {
                Text(
                    names.filterIndexed { index, _ -> index in selected }.joinToString(", ") +
                        if (spyCount == 1) " is your suspect." else " are your suspects.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    askConfirm = false
                    onConfirm(selected.toList())
                }) { Text("Lock it in") }
            },
            dismissButton = {
                TextButton(onClick = { askConfirm = false }) { Text("Not yet") }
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
        kicker = "Final guess",
        title = "What was the word?",
        subtitle = "${spyNames.joinToString(", ")} get one try from this list.",
        footer = {
            GhostButton("Give up", onClick = onSkip)
        },
    ) {
        Spacer(Modifier.height(4.dp))
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, Outline, RoundedCornerShape(16.dp))
                    .clickable { onGuess(option) }
                    .padding(horizontal = 18.dp, vertical = 17.dp),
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
        kicker = "Round over",
        title = if (spiesWin) "The spy got away" else "The group wins",
        subtitle = if (spiesWin) "Spies took the round." else "Caught, and could not guess the word.",
        footer = {
            PrimaryButton("Play again", onClick = onReplay)
            GhostButton("New setup", onClick = onNewSetup)
        },
    ) {
        Panel(color = if (spiesWin) SpyRedDeep else MaterialTheme.colorScheme.surface) {
            Label("The word", color = if (spiesWin) Color(0xFFFFD9D5) else MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                round.word.label(language),
                style = MaterialTheme.typography.displaySmall,
                color = if (spiesWin) Color.White else MaterialTheme.colorScheme.primary,
            )
            Text(
                round.category.label(language) + " · " + round.word.difficulty.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (spiesWin) Color(0xFFFFE6E3) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))
        Panel {
            Label("Who was who")
            SummaryRow("Spies", round.spyIndices.joinToString(", ") { names[it] })
            SummaryRow("Accused", round.accused.joinToString(", ") { names[it] }.ifEmpty { "No one" })
            if (round.accusationCorrect) {
                SummaryRow("Spy guess", round.guess?.label(language) ?: "Gave up")
            }
            SummaryRow("Hint rounds", round.hintRound.toString())
        }
        Spacer(Modifier.height(12.dp))
        Text(
            if (spiesWin) "Tip: the spy gives safe clues. Push on those."
            else "Tip: the spy sounds sure about the wrong thing.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun LoadingScreen(message: String) {
    Screen(title = "Spyfall BD", subtitle = null, scroll = false, centered = true) {
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

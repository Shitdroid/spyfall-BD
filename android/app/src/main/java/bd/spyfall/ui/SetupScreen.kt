package bd.spyfall.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bd.spyfall.game.Category
import bd.spyfall.game.Difficulty
import bd.spyfall.game.Engine
import bd.spyfall.game.Language
import bd.spyfall.game.Settings
import bd.spyfall.game.SpyInfo
import bd.spyfall.game.Word

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(
    names: List<String>,
    settings: Settings,
    categories: List<Category>,
    customWords: List<Word>,
    poolSize: Int,
    error: String?,
    canResume: Boolean,
    wordListMessage: String?,
    onNameChange: (Int, String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onSettings: (Settings) -> Unit,
    onAddCustomWord: (String, String, Difficulty, String) -> Unit,
    onDeleteCustomWord: (String) -> Unit,
    onImportWords: () -> Unit,
    onExportWords: () -> Unit,
    onResume: () -> Unit,
    onStart: () -> Unit,
) {
    var showCategories by remember { mutableStateOf(false) }
    var showCustom by remember { mutableStateOf(false) }
    var newEn by remember { mutableStateOf("") }
    var newBn by remember { mutableStateOf("") }
    var newDifficulty by remember { mutableStateOf(Difficulty.MEDIUM) }
    var newCategoryId by remember { mutableStateOf(categories.firstOrNull()?.id ?: "") }
    val canAddWord = newEn.isNotBlank() || newBn.isNotBlank()

    Screen(
        kicker = "Offline party game",
        title = "Spyfall BD",
        subtitle = "One spy. One word. Ask better questions.",
        footer = {
            if (error != null) {
                Text(
                    error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                "${names.size} players · $poolSize words in play",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            PrimaryButton(
                "Start game",
                enabled = names.size >= 3 && poolSize >= 7,
                onClick = onStart,
            )
        },
    ) {
        if (canResume) {
            Panel(
                color = PanelHigh,
                contentPadding = 16,
            ) {
                SettingTitle("Round in progress", "You left a round before it finished.")
                Spacer(Modifier.height(10.dp))
                PrimaryButton("Resume round", onClick = onResume)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Or start a new game below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        Panel(contentPadding = 16) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Players", style = MaterialTheme.typography.titleMedium)
                if (names.size < 20) {
                    SmallButton("+ Add player", onClick = onAddPlayer)
                } else {
                    Text(
                        "20 max",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            names.forEachIndexed { index, name ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(28.dp)
                            .clip(CircleShape)
                            .background(PanelHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Muted,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(InkDeep)
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                    ) {
                        if (name.isEmpty()) {
                            Text(
                                "Player ${index + 1}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Muted.copy(alpha = 0.7f),
                            )
                        }
                        BasicTextField(
                            value = name,
                            onValueChange = { onNameChange(index, it.take(18)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Paper),
                            cursorBrush = SolidColor(Mint),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    val canRemove = names.size > 3
                    Text(
                        "✕",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (canRemove) Muted else Muted.copy(alpha = 0.25f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = canRemove) { onRemovePlayer(index) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }

            if (names.size < 4) {
                Text(
                    "3 players is the minimum. 4 to 8 is best.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Panel {
            SettingTitle("Difficulty", settings.difficulty.summary())
            Segmented(
                options = Difficulty.entries.map { it.label },
                selectedIndex = settings.difficulty.ordinal,
                onSelect = { onSettings(settings.copy(difficulty = Difficulty.entries[it])) },
            )

            Divider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingTitle(
                    "Spies",
                    if (settings.spyCount > 1) "Spies know each other" else "One spy, classic game",
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                Stepper(
                    value = "${settings.spyCount}",
                    canDecrease = settings.spyCount > 1,
                    canIncrease = settings.spyCount < Engine.maxSpies(names.size),
                    onDecrease = { onSettings(settings.copy(spyCount = settings.spyCount - 1)) },
                    onIncrease = { onSettings(settings.copy(spyCount = settings.spyCount + 1)) },
                )
            }

            Divider()

            SettingTitle("Spy help", spyHelpText(settings.spyInfo))
            Segmented(
                options = listOf("None", "Category", "Decoy"),
                selectedIndex = settings.spyInfo.ordinal,
                onSelect = { onSettings(settings.copy(spyInfo = SpyInfo.entries[it])) },
            )

            Divider()

            SettingTitle("House rules", "Optional twists for this group")
            HouseRuleToggle(
                "No spy guess",
                "Caught spies lose at once; no final guess.",
                settings.noSpyGuess,
            ) { onSettings(settings.copy(noSpyGuess = it)) }
            HouseRuleToggle(
                "Lone wolves",
                "Spies never see their teammates.",
                settings.loneWolves,
            ) { onSettings(settings.copy(loneWolves = it)) }
            HouseRuleToggle(
                "No word repeats",
                "A word is not used again this session.",
                settings.noRepeatWords,
            ) { onSettings(settings.copy(noRepeatWords = it)) }
            HouseRuleToggle(
                "Unlimited hints",
                "No cap on hint rounds.",
                settings.unlimitedHints,
            ) { onSettings(settings.copy(unlimitedHints = it)) }

            Divider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingTitle(
                    "Words",
                    "${settings.categoryIds.size} of ${categories.size} categories · " +
                        if (settings.language == Language.EN) "English" else "বাংলা",
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                SmallButton(
                    if (showCategories) "Done" else "Change",
                    onClick = { showCategories = !showCategories },
                )
            }

            if (showCategories) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SmallButton(
                        "All categories",
                        onClick = { onSettings(settings.copy(categoryIds = categories.map { it.id }.toSet())) },
                    )
                    SmallButton(
                        "Clear",
                        onClick = { onSettings(settings.copy(categoryIds = emptySet())) },
                    )
                    SmallButton(
                        if (settings.language == Language.EN) "বাংলা words" else "English words",
                        onClick = {
                            onSettings(
                                settings.copy(
                                    language = if (settings.language == Language.EN) Language.BN else Language.EN,
                                ),
                            )
                        },
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { category ->
                        SmallButton(
                            text = category.label(settings.language),
                            selected = category.id in settings.categoryIds,
                            onClick = {
                                val next = if (category.id in settings.categoryIds) {
                                    settings.categoryIds - category.id
                                } else {
                                    settings.categoryIds + category.id
                                }
                                onSettings(settings.copy(categoryIds = next))
                            },
                        )
                    }
                }
            }

            Divider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingTitle(
                    "My words",
                    if (customWords.isEmpty()) "Add your own words for this group."
                    else "${customWords.size} saved · used in every game",
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                SmallButton(
                    if (showCustom) "Done" else if (customWords.isEmpty()) "Add" else "Edit",
                    onClick = { showCustom = !showCustom },
                )
            }

            if (showCustom) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SmallButton("Import list", onClick = onImportWords)
                    if (customWords.isNotEmpty()) {
                        SmallButton("Export list", onClick = onExportWords)
                    }
                }
                Text(
                    "Import a text file with one word per line: English, Bangla, difficulty, category. " +
                        "Tab or comma separated. A header row is fine.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (wordListMessage != null) {
                    Text(
                        wordListMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Mint,
                    )
                }

                Divider()

                Text(
                    "Add one word. Type one or both languages. A missing side is filled from the other.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("English", style = MaterialTheme.typography.labelMedium, color = Muted)
                WordInput(newEn, "Hilsha curry") { newEn = it.take(24) }
                Text("বাংলা / Bangla", style = MaterialTheme.typography.labelMedium, color = Muted)
                WordInput(newBn, "ইলিশের ঝোল") { newBn = it.take(24) }

                Spacer(Modifier.height(4.dp))
                SettingTitle("Difficulty", newDifficulty.summary())
                Segmented(
                    options = Difficulty.entries.map { it.label },
                    selectedIndex = newDifficulty.ordinal,
                    onSelect = { newDifficulty = Difficulty.entries[it] },
                )

                Spacer(Modifier.height(4.dp))
                SettingTitle("Category", "Where the word fits")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { category ->
                        SmallButton(
                            text = category.label(settings.language),
                            selected = category.id == newCategoryId,
                            onClick = { newCategoryId = category.id },
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                if (canAddWord) {
                    SmallButton(
                        "Add this word",
                        selected = true,
                        onClick = {
                            onAddCustomWord(newEn, newBn, newDifficulty, newCategoryId)
                            newEn = ""
                            newBn = ""
                        },
                    )
                } else {
                    Text(
                        "Type a word first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (customWords.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    SettingTitle("Your words", "Tap ✕ to remove one")
                    customWords.sortedBy { it.en.lowercase() }.forEach { word ->
                        val categoryName = categories
                            .firstOrNull { it.id == word.categories.firstOrNull() }
                            ?.label(settings.language)
                            ?: "—"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    word.label(settings.language),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    "${word.en} · $categoryName · ${word.difficulty.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                "✕",
                                style = MaterialTheme.typography.titleMedium,
                                color = Muted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onDeleteCustomWord(word.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text(
            "Pass the phone. One clue each, in order. Then talk and accuse.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun HouseRuleToggle(
    title: String,
    blurb: String,
    value: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                blurb,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        SmallButton(
            if (value) "On" else "Off",
            onClick = { onChange(!value) },
        )
    }
}

@Composable
private fun WordInput(value: String, hint: String, onChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(InkDeep)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        if (value.isEmpty()) {
            Text(
                hint,
                style = MaterialTheme.typography.bodyLarge,
                color = Muted.copy(alpha = 0.7f),
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Paper),
            cursorBrush = SolidColor(Mint),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun spyHelpText(mode: SpyInfo): String = when (mode) {
    SpyInfo.CLASSIC -> "The spy knows, and sees nothing else."
    SpyInfo.CATEGORY_HINT -> "The spy knows, and sees the category."
    SpyInfo.DECOY -> "The spy gets a fake word and never learns the truth."
}

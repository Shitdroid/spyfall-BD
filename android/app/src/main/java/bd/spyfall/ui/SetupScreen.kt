package bd.spyfall.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bd.spyfall.game.Category
import bd.spyfall.game.Difficulty
import bd.spyfall.game.Engine
import bd.spyfall.game.Language
import bd.spyfall.game.Settings
import bd.spyfall.game.SpyInfo

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(
    names: List<String>,
    settings: Settings,
    categories: List<Category>,
    poolSize: Int,
    error: String?,
    onNameChange: (Int, String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onSettings: (Settings) -> Unit,
    onStart: () -> Unit,
) {
    Screen(
        title = "Spyfall",
        subtitle = "One phone. Everyone talks. Find the spy.",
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
            PrimaryButton("Start round", enabled = names.size >= 3 && poolSize >= 7, onClick = onStart)
        },
    ) {
        Spacer(Modifier.height(20.dp))
        Label("Players (${names.size})")
        Spacer(Modifier.height(8.dp))

        names.forEachIndexed { index, name ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${index + 1}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(24.dp),
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { onNameChange(index, it.take(18)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Player name") },
                )
                TextButton(
                    onClick = { onRemovePlayer(index) },
                    enabled = names.size > 3,
                ) {
                    Text("✕")
                }
            }
        }

        if (names.size < 20) {
            GhostButton("Add player", onClick = onAddPlayer)
        }
        if (names.size < 4) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Add at least 3 players. 4 to 8 is best.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(26.dp))
        Label("Difficulty")
        Spacer(Modifier.height(8.dp))
        ChipRow(
            options = Difficulty.entries.map { it.label },
            selected = settings.difficulty.ordinal,
            onSelect = { onSettings(settings.copy(difficulty = Difficulty.entries[it])) },
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "${settings.difficulty.summary()} · $poolSize words in play",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(26.dp))
        Label("Spies")
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = { onSettings(settings.copy(spyCount = (settings.spyCount - 1).coerceAtLeast(1))) },
                enabled = settings.spyCount > 1,
            ) { Text("−", style = MaterialTheme.typography.headlineSmall) }
            Text(
                "${settings.spyCount}",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
            TextButton(
                onClick = {
                    onSettings(settings.copy(spyCount = (settings.spyCount + 1).coerceAtMost(Engine.maxSpies(names.size))))
                },
                enabled = settings.spyCount < Engine.maxSpies(names.size),
            ) { Text("+", style = MaterialTheme.typography.headlineSmall) }
            Spacer(Modifier.width(10.dp))
            Text(
                if (settings.spyCount > 1) "Spies know each other. Name all of them." else "Classic one spy.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(22.dp))
        Label("What the spy sees")
        Spacer(Modifier.height(8.dp))
        ChipRow(
            options = SpyInfo.entries.map { it.title },
            selected = settings.spyInfo.ordinal,
            onSelect = { onSettings(settings.copy(spyInfo = SpyInfo.entries[it])) },
        )
        Spacer(Modifier.height(6.dp))
        Text(
            settings.spyInfo.blurb,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(26.dp))
        Label("Word language")
        Spacer(Modifier.height(8.dp))
        ChipRow(
            options = listOf("English", "বাংলা"),
            selected = if (settings.language == Language.EN) 0 else 1,
            onSelect = { onSettings(settings.copy(language = if (it == 0) Language.EN else Language.BN)) },
        )

        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Label("Categories (${settings.categoryIds.size}/${categories.size})")
            Row {
                TextButton(onClick = { onSettings(settings.copy(categoryIds = categories.map { it.id }.toSet())) }) {
                    Text("All")
                }
                TextButton(onClick = { onSettings(settings.copy(categoryIds = emptySet())) }) {
                    Text("None")
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { category ->
                val selected = category.id in settings.categoryIds
                FilterChip(
                    selected = selected,
                    onClick = {
                        val next = if (selected) settings.categoryIds - category.id else settings.categoryIds + category.id
                        onSettings(settings.copy(categoryIds = next))
                    },
                    label = {
                        Text(
                            category.label(settings.language),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "How to play: pass the phone. Each player looks at their card only. " +
                "Then everyone gives one clue, in the shown order. Discuss, then accuse. " +
                "If the group is undecided, start a hint round.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChipRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { index, option ->
            FilterChip(
                selected = index == selected,
                onClick = { onSelect(index) },
                label = { Text(option, modifier = Modifier.padding(vertical = 6.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
    Spacer(Modifier.size(0.dp))
}

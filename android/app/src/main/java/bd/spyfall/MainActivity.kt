package bd.spyfall

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import bd.spyfall.game.Engine
import bd.spyfall.game.Phase
import bd.spyfall.game.Round
import bd.spyfall.game.Settings
import bd.spyfall.game.SpyInfo
import bd.spyfall.game.Winner
import bd.spyfall.game.WordBank
import bd.spyfall.ui.AccusationScreen
import bd.spyfall.ui.ClueOrderScreen
import bd.spyfall.ui.CluesScreen
import bd.spyfall.ui.DiscussionScreen
import bd.spyfall.ui.GuessScreen
import bd.spyfall.ui.LoadingScreen
import bd.spyfall.ui.RevealScreen
import bd.spyfall.ui.ResultScreen
import bd.spyfall.ui.SetupScreen
import bd.spyfall.ui.SpyfallTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import kotlin.random.Random
import kotlin.random.asKotlinRandom

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpyfallTheme { Root() }
        }
    }
}

@Composable
private fun Root() {
    val context = LocalContext.current
    var bank by remember { mutableStateOf<WordBank?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            bank = withContext(Dispatchers.IO) { WordBank.load(context) }
        } catch (e: Exception) {
            loadError = e.message ?: "Could not load the word list."
        }
    }

    val loaded = bank
    if (loaded == null) {
        LoadingScreen(loadError ?: "Loading words…")
    } else {
        Game(loaded)
    }
}

@Composable
private fun Game(bank: WordBank) {
    var names by remember { mutableStateOf(listOf("Player 1", "Player 2", "Player 3", "Player 4")) }
    var settings by remember {
        mutableStateOf(Settings(categoryIds = bank.categories.map { it.id }.toSet()))
    }
    var phase by remember { mutableStateOf(Phase.SETUP) }
    var round by remember { mutableStateOf<Round?>(null) }
    var revealIndex by remember { mutableStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    var lastWordId by remember { mutableStateOf<String?>(null) }
    var usedWordIds by remember { mutableStateOf(setOf<String>()) }
    var error by remember { mutableStateOf<String?>(null) }

    val random: Random = remember { SecureRandom().asKotlinRandom() }
    val poolSize = remember(settings, bank) { bank.pool(settings.difficulty, settings.categoryIds).size }

    // Hide the private card when the app leaves the foreground.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP || event == Lifecycle.Event.ON_PAUSE) revealed = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun startRound() {
        val avoided = if (settings.noRepeatWords) usedWordIds else emptySet()
        val built = Engine.buildRound(bank, names.size, settings, avoided, random)
        if (built == null) {
            error = "Not enough words for these settings. Enable more categories or a higher difficulty."
            return
        }
        error = null
        round = built
        lastWordId = built.word.id
        usedWordIds = usedWordIds + built.word.id
        revealIndex = 0
        revealed = false
        phase = Phase.REVEAL
    }

    val current = round

    when {
        current == null || phase == Phase.SETUP -> SetupScreen(
            names = names,
            settings = settings,
            categories = bank.categories,
            poolSize = poolSize,
            error = error,
            onNameChange = { index, value ->
                names = names.toMutableList().also { it[index] = value }
            },
            onAddPlayer = {
                if (names.size < 20) names = names + "Player ${names.size + 1}"
            },
            onRemovePlayer = { index ->
                if (names.size > 3) {
                    names = names.toMutableList().also { it.removeAt(index) }
                    val maxSpies = Engine.maxSpies(names.size)
                    if (settings.spyCount > maxSpies) settings = settings.copy(spyCount = maxSpies)
                }
            },
            onSettings = { settings = it },
            onStart = { startRound() },
        )

        phase == Phase.REVEAL -> {
            val playerIndex = revealIndex.coerceIn(0, names.lastIndex)
            val isSpy = playerIndex in current.spyIndices
            val language = settings.language
            val decoyMode = settings.spyInfo == SpyInfo.DECOY
            // In decoy mode the spy sees a normal card with a fake word, so the role stays hidden.
            val wordText = when {
                !isSpy -> current.word.label(language)
                decoyMode -> current.decoys[playerIndex]?.label(language)
                else -> null
            }
            RevealScreen(
                playerName = Engine.playerLabel(names, playerIndex),
                playerIndex = playerIndex,
                totalPlayers = names.size,
                isSpy = isSpy && !decoyMode,
                wordText = wordText,
                categoryText = current.category.label(language),
                difficultyText = current.word.difficulty.label,
                spyInfo = settings.spyInfo,
                otherSpies = if (decoyMode || settings.loneWolves) {
                    emptyList()
                } else {
                    current.spyIndices
                        .filter { it != playerIndex }
                        .map { Engine.playerLabel(names, it) }
                },
                revealed = revealed,
                isLastPlayer = playerIndex == names.lastIndex,
                onReveal = { revealed = true },
                onHideAndPass = {
                    revealed = false
                    if (playerIndex == names.lastIndex) {
                        phase = Phase.CLUE_ORDER
                    } else {
                        revealIndex = playerIndex + 1
                    }
                },
                onAbort = {
                    round = null
                    phase = Phase.SETUP
                },
            )
        }

        phase == Phase.CLUE_ORDER -> ClueOrderScreen(
            order = current.clueOrder.map { Engine.playerLabel(names, it) },
            hintRound = current.hintRound,
            onStart = { phase = Phase.CLUES },
            onAbort = {
                round = null
                phase = Phase.SETUP
            },
        )

        phase == Phase.CLUES -> {
            val turn = current.clueTurn.coerceIn(0, current.clueOrder.lastIndex)
            CluesScreen(
                order = current.clueOrder.map { Engine.playerLabel(names, it) },
                turn = turn,
                hintRound = current.hintRound,
                onNext = {
                    val next = turn + 1
                    round = if (next >= current.clueOrder.size) {
                        current.copy(clueTurn = current.clueOrder.size)
                    } else {
                        current.copy(clueTurn = next)
                    }
                    phase = if (next >= current.clueOrder.size) Phase.DISCUSSION else Phase.CLUES
                },
                onAbort = {
                    round = null
                    phase = Phase.SETUP
                },
            )
        }

        phase == Phase.DISCUSSION -> DiscussionScreen(
            names = names.mapIndexed { index, _ -> Engine.playerLabel(names, index) },
            hintRound = current.hintRound,
            maxHintRounds = if (settings.unlimitedHints) Int.MAX_VALUE else settings.maxHintRounds,
            unlimitedHints = settings.unlimitedHints,
            onHintRound = {
                round = current.copy(
                    hintRound = current.hintRound + 1,
                    clueOrder = Engine.hintOrder(names.size, random),
                    clueTurn = 0,
                )
                phase = Phase.CLUE_ORDER
            },
            onAccuse = { phase = Phase.ACCUSATION },
            onAbort = {
                round = null
                phase = Phase.SETUP
            },
        )

        phase == Phase.ACCUSATION -> AccusationScreen(
            names = names.mapIndexed { index, _ -> Engine.playerLabel(names, index) },
            spyCount = current.spyIndices.size,
            onConfirm = { accused ->
                val resolved = Engine.resolveAccusation(current, accused)
                if (resolved.accusationCorrect && settings.noSpyGuess) {
                    round = resolved.copy(winner = Winner.GROUP)
                    phase = Phase.RESULT
                } else if (resolved.accusationCorrect) {
                    round = resolved.copy(guessOptions = Engine.guessOptions(bank, resolved, random))
                    phase = Phase.SPY_GUESS
                } else {
                    round = resolved
                    phase = Phase.RESULT
                }
            },
            onAbort = { phase = Phase.DISCUSSION },
        )

        phase == Phase.SPY_GUESS -> GuessScreen(
            spyNames = current.spyIndices.map { Engine.playerLabel(names, it) },
            correctEn = current.word.en,
            correctBn = current.word.bn,
            language = settings.language,
            onGuess = { text, correct ->
                round = Engine.resolveGuess(current, text, correct)
                phase = Phase.RESULT
            },
            onSkip = {
                round = Engine.resolveGuess(current, null, false)
                phase = Phase.RESULT
            },
        )

        else -> ResultScreen(
            round = current,
            names = names.mapIndexed { index, _ -> Engine.playerLabel(names, index) },
            language = settings.language,
            onReplay = { startRound() },
            onNewSetup = {
                round = null
                usedWordIds = emptySet()
                revealIndex = 0
                revealed = false
                phase = Phase.SETUP
            },
        )
    }
}

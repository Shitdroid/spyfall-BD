package bd.spyfall

import android.net.Uri
import android.os.Bundle
import android.view.Window
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import bd.spyfall.data.Store
import bd.spyfall.game.Difficulty
import bd.spyfall.game.Engine
import bd.spyfall.game.Persist
import bd.spyfall.game.Phase
import bd.spyfall.game.RestoredGame
import bd.spyfall.game.Round
import bd.spyfall.game.RoundSave
import bd.spyfall.game.Settings
import bd.spyfall.game.SpyInfo
import bd.spyfall.game.Winner
import bd.spyfall.game.Word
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import kotlin.random.Random
import kotlin.random.asKotlinRandom

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep the screen on while the phone goes around the table, so nobody loses a card
        // to the screen timeout. Screenshots are blocked only on the private reveal screen.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            SpyfallTheme { Root(window) }
        }
    }
}

@Composable
private fun Root(window: Window) {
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
        Game(loaded, window)
    }
}

@Composable
private fun Game(base: WordBank, window: Window) {
    val context = LocalContext.current
    val store = remember { Store(context) }
    val scope = rememberCoroutineScope()

    var customWords by remember { mutableStateOf(store.customWords(base)) }
    val bank = remember(base, customWords) { WordBank(base.categories, base.words + customWords) }

    // The app always opens on setup. A round left behind waits for a tap on "Resume round".
    var resumable by remember {
        mutableStateOf(store.savedRound()?.let { RoundSave.decode(it)?.restore(bank) })
    }
    var names by remember { mutableStateOf(store.names()) }
    var settings by remember { mutableStateOf(store.settings(bank)) }
    var phase by remember { mutableStateOf(Phase.SETUP) }
    var round by remember { mutableStateOf<Round?>(null) }
    var revealIndex by remember { mutableStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    var usedWordIds by remember { mutableStateOf(emptySet<String>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var wordListMessage by remember { mutableStateOf<String?>(null) }

    val random: Random = remember { SecureRandom().asKotlinRandom() }
    val poolSize = remember(settings, bank) { bank.pool(settings.difficulty, settings.categoryIds).size }

    // Keep the phone up to date: names, settings and the round in progress.
    LaunchedEffect(names) { store.saveNames(names) }
    LaunchedEffect(settings) { store.saveSettings(settings) }
    LaunchedEffect(phase, round, revealIndex, usedWordIds) {
        val current = round
        if (current != null && phase != Phase.SETUP) {
            store.saveRound(RoundSave.from(current, phase, revealIndex, usedWordIds, names).encode())
        }
    }

    // Block screenshots only while a private card is on screen.
    DisposableEffect(window, phase) {
        if (phase == Phase.REVEAL) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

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
        resumable = null
        round = built
        usedWordIds = usedWordIds + built.word.id
        revealIndex = 0
        revealed = false
        phase = Phase.REVEAL
    }

    /** Back to setup and drop the saved round, so the resume button goes away too. */
    fun leaveRound() {
        round = null
        resumable = null
        revealIndex = 0
        revealed = false
        phase = Phase.SETUP
        store.clearRound()
    }

    fun resumeRound() {
        val saved: RestoredGame = resumable ?: return
        // The saved round carries its own player list, so its seats always line up.
        names = saved.names
        round = saved.round
        phase = saved.phase
        revealIndex = saved.revealIndex
        usedWordIds = saved.usedWordIds
        revealed = false
        resumable = null
        error = null
    }

    fun saveWords(words: List<Word>) {
        customWords = words
        store.saveCustomWords(words)
    }

    fun addCustomWord(en: String, bn: String, difficulty: Difficulty, categoryId: String) {
        if (categoryId !in bank.categoryById) return
        val cleanEn = Persist.sanitize(en)
        val cleanBn = Persist.sanitize(bn)
        if (cleanEn.isEmpty() && cleanBn.isEmpty()) return
        val word = Word(
            id = "custom_${System.currentTimeMillis()}",
            en = cleanEn.ifEmpty { cleanBn },
            bn = cleanBn.ifEmpty { cleanEn },
            difficulty = difficulty,
            categories = listOf(categoryId),
            custom = true,
        )
        saveWords(customWords + word)
        // A new word should be playable at once, so turn its category on.
        if (categoryId !in settings.categoryIds) {
            settings = settings.copy(categoryIds = settings.categoryIds + categoryId)
        }
    }

    fun deleteCustomWord(id: String) {
        saveWords(customWords.filter { it.id != id })
    }

    fun importWordList(text: String) {
        val parsed = Persist.decodeWordList(text, bank.categories)
        if (parsed.isEmpty()) {
            wordListMessage = "No words found in that file. Check the four columns."
            return
        }
        val stamp = System.currentTimeMillis()
        val seen = customWords.map { it.listKey() }.toMutableSet()
        val added = mutableListOf<Word>()
        var duplicates = 0
        parsed.forEachIndexed { index, item ->
            val word = Word(
                id = "custom_${stamp}_$index",
                en = item.en,
                bn = item.bn,
                difficulty = item.difficulty,
                categories = listOf(item.categoryId),
                custom = true,
            )
            if (!seen.add(word.listKey())) {
                duplicates++
            } else {
                added += word
            }
        }
        if (added.isEmpty()) {
            wordListMessage = "All $duplicates words are already in your list."
            return
        }
        saveWords(customWords + added)
        val usedCategories = added.flatMap { it.categories }.toSet()
        if (!settings.categoryIds.containsAll(usedCategories)) {
            settings = settings.copy(categoryIds = settings.categoryIds + usedCategories)
        }
        wordListMessage = buildString {
            append("Added ${added.size} words.")
            if (duplicates > 0) append(" Skipped $duplicates already in the list.")
        }
    }

    fun readAndImport(uri: Uri) {
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
            }
            if (text == null) {
                wordListMessage = "Could not read that file."
            } else {
                importWordList(text)
            }
        }
    }

    fun exportWordList(uri: Uri) {
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(Persist.encodeWordList(customWords).toByteArray())
                    } != null
                }.getOrDefault(false)
            }
            wordListMessage = if (ok) "Exported ${customWords.size} words." else "Could not write that file."
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) readAndImport(uri)
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) exportWordList(uri)
    }

    val current = round

    when {
        current == null || phase == Phase.SETUP -> SetupScreen(
            names = names,
            settings = settings,
            categories = bank.categories,
            customWords = customWords,
            poolSize = poolSize,
            error = error,
            canResume = resumable != null,
            wordListMessage = wordListMessage,
            onNameChange = { index, value ->
                names = names.toMutableList().also { it[index] = value }
            },
            onAddPlayer = {
                if (names.size < Store.MAX_PLAYERS) names = names + "Player ${names.size + 1}"
            },
            onRemovePlayer = { index ->
                if (names.size > Store.MIN_PLAYERS) {
                    names = names.toMutableList().also { it.removeAt(index) }
                    val maxSpies = Engine.maxSpies(names.size)
                    if (settings.spyCount > maxSpies) settings = settings.copy(spyCount = maxSpies)
                }
            },
            onSettings = { settings = it },
            onAddCustomWord = { en, bn, difficulty, categoryId ->
                addCustomWord(en, bn, difficulty, categoryId)
            },
            onDeleteCustomWord = { id -> deleteCustomWord(id) },
            onImportWords = { importLauncher.launch(arrayOf("*/*")) },
            onExportWords = { exportLauncher.launch("spyfall-words.txt") },
            onResume = { resumeRound() },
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
                onAbort = { leaveRound() },
            )
        }

        phase == Phase.CLUE_ORDER -> ClueOrderScreen(
            order = current.clueOrder.map { Engine.playerLabel(names, it) },
            hintRound = current.hintRound,
            onStart = { phase = Phase.CLUES },
            onAbort = { leaveRound() },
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
                onAbort = { leaveRound() },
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
            onAbort = { leaveRound() },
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
                usedWordIds = emptySet()
                leaveRound()
            },
        )
    }
}

private fun Word.listKey(): String =
    "${en.lowercase().trim()}|${bn.trim()}|${categories.firstOrNull() ?: ""}"

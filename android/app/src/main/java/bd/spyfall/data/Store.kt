package bd.spyfall.data

import android.content.Context
import bd.spyfall.game.Difficulty
import bd.spyfall.game.Engine
import bd.spyfall.game.Language
import bd.spyfall.game.Persist
import bd.spyfall.game.Settings
import bd.spyfall.game.SpyInfo
import bd.spyfall.game.Word
import bd.spyfall.game.WordBank

/**
 * Small local store for names, settings, the host's own words and the round in progress.
 * Uses SharedPreferences on purpose: no network, no new dependency, a few kilobytes at most.
 */
class Store(context: Context) {

    private val prefs = context.getSharedPreferences("spyfall", Context.MODE_PRIVATE)

    fun names(): List<String> {
        val raw = prefs.getString(KEY_NAMES, null)
        val parsed = if (raw.isNullOrBlank()) {
            emptyList()
        } else {
            raw.split(NAME_SEP).map { it.trim() }.filter { it.isNotEmpty() }
        }
        return if (parsed.size in MIN_PLAYERS..MAX_PLAYERS) parsed else defaultNames()
    }

    fun saveNames(names: List<String>) {
        val text = names.joinToString(NAME_SEP.toString()) { Persist.sanitize(it) }
        prefs.edit().putString(KEY_NAMES, text).apply()
    }

    fun settings(bank: WordBank): Settings {
        val valid = bank.categories.map { it.id }.toSet()
        val stored = prefs.getStringSet(KEY_CATEGORIES, null)?.filter { it in valid }?.toSet()
        val categories = if (stored.isNullOrEmpty()) valid else stored
        return Settings(
            categoryIds = categories,
            difficulty = enumOf(prefs.getString(KEY_DIFFICULTY, null), Difficulty.MEDIUM),
            spyInfo = enumOf(prefs.getString(KEY_SPY_INFO, null), SpyInfo.CLASSIC),
            spyCount = prefs.getInt(KEY_SPY_COUNT, 1).coerceIn(1, Engine.maxSpies(names().size)),
            language = enumOf(prefs.getString(KEY_LANGUAGE, null), Language.EN),
            maxHintRounds = prefs.getInt(KEY_MAX_HINTS, 2).coerceIn(1, MAX_HINT_ROUNDS),
            noSpyGuess = prefs.getBoolean(KEY_NO_GUESS, false),
            loneWolves = prefs.getBoolean(KEY_LONE_WOLVES, false),
            noRepeatWords = prefs.getBoolean(KEY_NO_REPEAT, true),
            unlimitedHints = prefs.getBoolean(KEY_UNLIMITED_HINTS, false),
        )
    }

    fun saveSettings(settings: Settings) {
        prefs.edit()
            .putStringSet(KEY_CATEGORIES, settings.categoryIds)
            .putString(KEY_DIFFICULTY, settings.difficulty.name)
            .putString(KEY_SPY_INFO, settings.spyInfo.name)
            .putInt(KEY_SPY_COUNT, settings.spyCount)
            .putString(KEY_LANGUAGE, settings.language.name)
            .putInt(KEY_MAX_HINTS, settings.maxHintRounds)
            .putBoolean(KEY_NO_GUESS, settings.noSpyGuess)
            .putBoolean(KEY_LONE_WOLVES, settings.loneWolves)
            .putBoolean(KEY_NO_REPEAT, settings.noRepeatWords)
            .putBoolean(KEY_UNLIMITED_HINTS, settings.unlimitedHints)
            .apply()
    }

    fun savedRound(): String? = prefs.getString(KEY_ROUND, null)

    fun saveRound(text: String) {
        prefs.edit().putString(KEY_ROUND, text).apply()
    }

    fun clearRound() {
        prefs.edit().remove(KEY_ROUND).apply()
    }

    fun customWords(bank: WordBank): List<Word> =
        Persist.decodeCustomWords(prefs.getString(KEY_CUSTOM_WORDS, null), bank.categoryById.keys)

    fun saveCustomWords(words: List<Word>) {
        prefs.edit().putString(KEY_CUSTOM_WORDS, Persist.encodeCustomWords(words)).apply()
    }

    private inline fun <reified T : Enum<T>> enumOf(name: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback

    companion object {
        const val MIN_PLAYERS = 3
        const val MAX_PLAYERS = 20
        const val MAX_HINT_ROUNDS = 10
        private const val NAME_SEP = '\u001F'

        private const val KEY_NAMES = "names"
        private const val KEY_CATEGORIES = "categories"
        private const val KEY_DIFFICULTY = "difficulty"
        private const val KEY_SPY_INFO = "spy_info"
        private const val KEY_SPY_COUNT = "spy_count"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_MAX_HINTS = "max_hints"
        private const val KEY_NO_GUESS = "no_spy_guess"
        private const val KEY_LONE_WOLVES = "lone_wolves"
        private const val KEY_NO_REPEAT = "no_repeat_words"
        private const val KEY_UNLIMITED_HINTS = "unlimited_hints"
        private const val KEY_ROUND = "round"
        private const val KEY_CUSTOM_WORDS = "custom_words"

        fun defaultNames(): List<String> =
            (1..4).map { "Player $it" }
    }
}

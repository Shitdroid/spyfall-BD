package bd.spyfall.game

enum class Difficulty(val label: String, val index: Int) {
    EASY("Easy", 0),
    MEDIUM("Medium", 1),
    HARD("Hard", 2);

    /** Easy includes easy words, Medium adds medium words, Hard adds everything. */
    fun includes(other: Difficulty): Boolean = other.index <= index

    fun summary(): String = when (this) {
        EASY -> "easy words only"
        MEDIUM -> "easy + medium words"
        HARD -> "easy + medium + hard words"
    }
}

enum class Language { EN, BN }

enum class SpyInfo {
    CLASSIC,
    CATEGORY_HINT,
    DECOY;

    val title: String
        get() = when (this) {
            CLASSIC -> "Classic"
            CATEGORY_HINT -> "Category hint"
            DECOY -> "Decoy word"
        }

    val blurb: String
        get() = when (this) {
            CLASSIC -> "The spy knows the role."
            CATEGORY_HINT -> "The spy knows the role and the category."
            DECOY -> "The spy gets a fake word and never knows the role."
        }
}

data class Word(
    val id: String,
    val en: String,
    val bn: String,
    val difficulty: Difficulty,
    val categories: List<String>,
    /** True for words the host added on this phone. */
    val custom: Boolean = false,
) {
    fun label(language: Language): String = if (language == Language.BN) bn else en
}

data class Category(
    val id: String,
    val en: String,
    val bn: String,
) {
    fun label(language: Language): String = if (language == Language.BN) bn else en
}

data class Settings(
    val categoryIds: Set<String>,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val spyInfo: SpyInfo = SpyInfo.CLASSIC,
    val spyCount: Int = 1,
    val language: Language = Language.EN,
    val maxHintRounds: Int = 2,
    // House rules (all default to standard Spyfall behaviour).
    val noSpyGuess: Boolean = false,
    val loneWolves: Boolean = false,
    val noRepeatWords: Boolean = true,
    val unlimitedHints: Boolean = false,
) {
    fun copyWithSpyCount(count: Int): Settings = copy(spyCount = count)
}

enum class Phase { SETUP, REVEAL, CLUE_ORDER, CLUES, DISCUSSION, ACCUSATION, SPY_GUESS, RESULT }

enum class Winner { SPIES, GROUP }

/** One played round. Sensitive fields are only shown on private or result screens. */
data class Round(
    val word: Word,
    val category: Category,
    val spyIndices: List<Int>,
    val decoys: Map<Int, Word>,
    val clueOrder: List<Int>,
    val clueTurn: Int = 0,
    val hintRound: Int = 0,
    val accused: List<Int> = emptyList(),
    val accusationCorrect: Boolean = false,
    val guessOptions: List<Word> = emptyList(),
    val guess: String? = null,
    val winner: Winner? = null,
) {
    val isHint: Boolean get() = hintRound > 0
    val cluesGiven: Int get() = clueTurn.coerceAtMost(clueOrder.size)
}

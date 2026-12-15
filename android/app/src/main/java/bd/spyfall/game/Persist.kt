package bd.spyfall.game

/**
 * Text form for things saved on the phone: a half-played round and the host's own words.
 * This file has no Android imports, so unit tests read and write it directly.
 */
object Persist {

    private const val ID_SEP = ","
    private const val FIELD_SEP = "\t"
    private const val UNIT_SEP = "\u001F"

    fun encodeIds(ids: List<String>): String =
        ids.filter { it.isNotBlank() }.joinToString(ID_SEP)

    fun decodeIds(text: String?): List<String> =
        (text ?: "").split(ID_SEP).map { it.trim() }.filter { it.isNotEmpty() }

    fun encodeInts(items: List<Int>): String = items.joinToString(ID_SEP)

    fun decodeInts(text: String?): List<Int> =
        (text ?: "").split(ID_SEP).mapNotNull { it.trim().toIntOrNull() }

    /** Names and guesses must not break the line based format. */
    fun sanitize(text: String): String =
        text.replace('\n', ' ').replace('\r', ' ').replace(FIELD_SEP, " ").replace(UNIT_SEP, " ").trim()

    // ---- Player names ----

    fun encodeNames(names: List<String>): String =
        names.joinToString(UNIT_SEP.toString()) { sanitize(it) }

    fun decodeNames(text: String?): List<String> =
        if (text.isNullOrEmpty()) emptyList()
        else text.split(UNIT_SEP).map { it.trim() }

    // ---- Custom words ----

    fun encodeCustomWords(words: List<Word>): String = words.joinToString("\n") { word ->
        listOf(
            word.id,
            sanitize(word.en),
            sanitize(word.bn),
            word.difficulty.name,
            word.categories.firstOrNull() ?: "",
        ).joinToString(FIELD_SEP)
    }

    fun decodeCustomWords(text: String?, validCategories: Set<String>): List<Word> =
        (text ?: "").split("\n").mapNotNull { line ->
            val parts = line.split(FIELD_SEP)
            if (parts.size < 5) return@mapNotNull null
            val id = parts[0].trim()
            val en = parts[1].trim()
            val bn = parts[2].trim()
            val category = parts[4].trim()
            if (id.isEmpty() || category !in validCategories) return@mapNotNull null
            if (en.isEmpty() && bn.isEmpty()) return@mapNotNull null
            Word(
                id = id,
                en = en.ifEmpty { bn },
                bn = bn.ifEmpty { en },
                difficulty = Difficulty.entries.firstOrNull { it.name == parts[3] }
                    ?: Difficulty.MEDIUM,
                categories = listOf(category),
                custom = true,
            )
        }

    // ---- Word list files for import and export ----

    /** One row of an imported list, before the app gives it an id. */
    data class ImportedWord(
        val en: String,
        val bn: String,
        val difficulty: Difficulty,
        val categoryId: String,
    )

    const val WORD_LIST_HEADER = "en\tbn\tdifficulty\tcategory"

    /** Tab separated so a spreadsheet can open it: en, bn, difficulty, category. */
    fun encodeWordList(words: List<Word>): String {
        val rows = words.map { word ->
            listOf(
                sanitize(word.en),
                sanitize(word.bn),
                word.difficulty.name.lowercase(),
                word.categories.firstOrNull() ?: "",
            ).joinToString(FIELD_SEP)
        }
        return (listOf(WORD_LIST_HEADER) + rows).joinToString("\n") + "\n"
    }

    /**
     * Reads a list of words from a text file. Tab or comma separated, header optional.
     * A line is dropped when it has no word, or when its category is not in [categories].
     * The category may be the id, the English name or the Bangla name.
     */
    fun decodeWordList(text: String?, categories: List<Category>): List<ImportedWord> {
        val byId = categories.associateBy { it.id }
        return (text ?: "").split("\n").mapNotNull { raw ->
            val line = raw.trim().removePrefix("\uFEFF").trim()
            if (line.isEmpty() || line.startsWith("#")) return@mapNotNull null
            val cells = (if (FIELD_SEP in line) line.split(FIELD_SEP) else line.split(","))
                .map { it.trim() }
            if (cells.size < 2) return@mapNotNull null
            if (cells[0].equals("en", true) && cells[1].equals("bn", true)) return@mapNotNull null
            val en = sanitize(cells[0])
            val bn = sanitize(cells[1])
            if (en.isEmpty() && bn.isEmpty()) return@mapNotNull null
            val categoryText = cells.getOrNull(3)?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val category = byId[categoryText]
                ?: categories.firstOrNull { it.id.equals(categoryText, true) }
                ?: categories.firstOrNull { it.en.equals(categoryText, true) || it.bn == categoryText }
                ?: return@mapNotNull null
            val level = cells.getOrNull(2)?.let { name ->
                Difficulty.entries.firstOrNull { it.name.equals(name, true) }
            } ?: Difficulty.MEDIUM
            ImportedWord(
                en = en.ifEmpty { bn },
                bn = bn.ifEmpty { en },
                difficulty = level,
                categoryId = category.id,
            )
        }
    }
}

/** A round that was on screen when the app closed. */
data class RestoredGame(
    val round: Round,
    val phase: Phase,
    val revealIndex: Int,
    val usedWordIds: Set<String>,
    /** The seats the round was dealt to. A resume is refused when these changed. */
    val names: List<String>,
)

/** Flat copy of [Round] that can survive the app process dying. */
data class RoundSave(
    val phase: Phase,
    val revealIndex: Int,
    val names: List<String>,
    val usedWordIds: List<String>,
    val wordId: String,
    val categoryId: String,
    val spyIndices: List<Int>,
    val decoyWordIds: Map<Int, String>,
    val clueOrder: List<Int>,
    val clueTurn: Int,
    val hintRound: Int,
    val accused: List<Int>,
    val accusationCorrect: Boolean,
    val guessWordIds: List<String>,
    val guess: String?,
    val winner: Winner?,
) {
    fun encode(): String = listOf(
        "v=$VERSION",
        "phase=${phase.name}",
        "reveal=$revealIndex",
        "names=${Persist.encodeNames(names)}",
        "used=${Persist.encodeIds(usedWordIds)}",
        "word=$wordId",
        "category=$categoryId",
        "spies=${Persist.encodeInts(spyIndices)}",
        "decoys=${decoyWordIds.entries.joinToString(",") { "${it.key}:${it.value}" }}",
        "order=${Persist.encodeInts(clueOrder)}",
        "turn=$clueTurn",
        "hints=$hintRound",
        "accused=${Persist.encodeInts(accused)}",
        "correct=$accusationCorrect",
        "options=${Persist.encodeIds(guessWordIds)}",
        "guess=${guess?.let { Persist.sanitize(it) } ?: ""}",
        "winner=${winner?.name ?: ""}",
    ).joinToString("\n")

    /** Rebuilds the game. Null when the save is stale, or a saved word left the bank. */
    fun restore(bank: WordBank): RestoredGame? {
        if (!seatsAreSane()) return null
        val word = bank.words.firstOrNull { it.id == wordId } ?: return null
        val category = bank.categoryById[categoryId] ?: return null
        val byId = bank.words.associateBy { it.id }
        val round = Round(
            word = word,
            category = category,
            spyIndices = spyIndices,
            decoys = decoyWordIds.mapNotNull { (index, id) -> byId[id]?.let { index to it } }.toMap(),
            clueOrder = clueOrder,
            clueTurn = clueTurn,
            hintRound = hintRound,
            accused = accused,
            accusationCorrect = accusationCorrect,
            guessOptions = guessWordIds.mapNotNull { byId[it] },
            guess = guess,
            winner = winner,
        )
        return RestoredGame(round, phase, revealIndex, usedWordIds.toSet(), names)
    }

    /**
     * Checks every player number against the saved name list, so a resume can never
     * point at a seat that does not exist.
     */
    private fun seatsAreSane(): Boolean {
        val count = names.size
        if (count < 3) return false
        if (revealIndex !in 0 until count) return false
        if (spyIndices.isEmpty() || spyIndices.distinct().size != spyIndices.size) return false
        if (spyIndices.any { it !in 0 until count }) return false
        if (clueOrder.size != count || clueOrder.toSet() != (0 until count).toSet()) return false
        if (clueTurn !in 0..count) return false
        if (accused.any { it !in 0 until count }) return false
        if (decoyWordIds.keys.any { it !in 0 until count }) return false
        return hintRound >= 0
    }

    companion object {
        /** Bumped when the saved fields change. A save from another version is dropped. */
        const val VERSION = 2

        fun from(
            round: Round,
            phase: Phase,
            revealIndex: Int,
            usedWordIds: Set<String>,
            names: List<String>,
        ): RoundSave =
            RoundSave(
                phase = phase,
                revealIndex = revealIndex,
                names = names,
                usedWordIds = usedWordIds.toList(),
                wordId = round.word.id,
                categoryId = round.category.id,
                spyIndices = round.spyIndices,
                decoyWordIds = round.decoys.mapValues { it.value.id },
                clueOrder = round.clueOrder,
                clueTurn = round.clueTurn,
                hintRound = round.hintRound,
                accused = round.accused,
                accusationCorrect = round.accusationCorrect,
                guessWordIds = round.guessOptions.map { it.id },
                guess = round.guess,
                winner = round.winner,
            )

        fun decode(text: String?): RoundSave? {
            if (text.isNullOrBlank()) return null
            val fields = text.split("\n").mapNotNull { line ->
                val at = line.indexOf('=')
                if (at <= 0) null else line.substring(0, at) to line.substring(at + 1)
            }.toMap()

            // An old save is dropped, not guessed at: the fields may have moved.
            if (fields["v"]?.toIntOrNull() != VERSION) return null
            val phase = Phase.entries.firstOrNull { it.name == fields["phase"] } ?: return null
            val wordId = fields["word"]?.takeIf { it.isNotBlank() } ?: return null
            val categoryId = fields["category"]?.takeIf { it.isNotBlank() } ?: return null

            val decoys = (fields["decoys"] ?: "").split(",").mapNotNull { part ->
                val at = part.indexOf(':')
                if (at <= 0) null
                else part.substring(0, at).toIntOrNull()?.let { it to part.substring(at + 1) }
            }.toMap()

            return RoundSave(
                phase = phase,
                revealIndex = fields["reveal"]?.toIntOrNull() ?: 0,
                names = Persist.decodeNames(fields["names"]),
                usedWordIds = Persist.decodeIds(fields["used"]),
                wordId = wordId,
                categoryId = categoryId,
                spyIndices = Persist.decodeInts(fields["spies"]),
                decoyWordIds = decoys,
                clueOrder = Persist.decodeInts(fields["order"]),
                clueTurn = fields["turn"]?.toIntOrNull() ?: 0,
                hintRound = fields["hints"]?.toIntOrNull() ?: 0,
                accused = Persist.decodeInts(fields["accused"]),
                accusationCorrect = fields["correct"] == "true",
                guessWordIds = Persist.decodeIds(fields["options"]),
                guess = fields["guess"]?.takeIf { it.isNotBlank() },
                winner = Winner.entries.firstOrNull { it.name == fields["winner"] },
            )
        }
    }
}

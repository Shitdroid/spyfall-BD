package bd.spyfall.game

import kotlin.random.Random

/** Pure game rules. No Android, no UI. */
object Engine {

    fun maxSpies(playerCount: Int): Int = (playerCount / 3).coerceIn(1, 3)

    fun buildRound(
        bank: WordBank,
        playerCount: Int,
        settings: Settings,
        avoidWordIds: Set<String>,
        random: Random,
    ): Round? {
        val pool = bank.pool(settings.difficulty, settings.categoryIds)
        if (pool.size < 7 || playerCount < 3) return null

        // House rule: avoid words already used this session; reset if the pool runs out.
        val available = if (avoidWordIds.isEmpty()) pool else pool.filter { it.id !in avoidWordIds }
        val candidates = if (available.isNotEmpty()) available else pool
        val word = candidates[random.nextInt(candidates.size)]
        // Use a category the group kept on, not just the word's first category.
        val categoryId = word.categories.firstOrNull { it in settings.categoryIds }
            ?: word.categories.firstOrNull()
            ?: return null
        val category = bank.categoryById[categoryId] ?: return null

        val spyCount = settings.spyCount.coerceIn(1, maxSpies(playerCount))
        val spyIndices = (0 until playerCount).shuffled(random).take(spyCount).sorted()

        val decoys = if (settings.spyInfo == SpyInfo.DECOY) {
            // A fake word must look like a real one: same tier, and never a host word.
            val others = bank.wordsIn(category.id).filter { it.id != word.id }
            val options = others
                .filter { it.difficulty == word.difficulty && !it.custom }
                .ifEmpty { others.filterNot { it.custom } }
                .ifEmpty { others }
            if (options.isEmpty()) emptyMap()
            else spyIndices.associateWith { options[random.nextInt(options.size)] }
        } else {
            emptyMap()
        }

        return Round(
            word = word,
            category = category,
            spyIndices = spyIndices,
            decoys = decoys,
            clueOrder = (0 until playerCount).shuffled(random),
        )
    }

    /** New speaking order for a hint round. */
    fun hintOrder(playerCount: Int, random: Random): List<Int> = (0 until playerCount).shuffled(random)

    fun resolveAccusation(round: Round, accused: List<Int>): Round {
        val correct = accused.size == round.spyIndices.size && accused.toSet() == round.spyIndices.toSet()
        return round.copy(
            accused = accused,
            accusationCorrect = correct,
            winner = if (correct) null else Winner.SPIES,
        )
    }

    /** Six candidates for the spy's final guess, including the real word. */
    fun guessOptions(bank: WordBank, round: Round, random: Random): List<Word> {
        val others = bank.wordsIn(round.category.id).filter { it.id != round.word.id }
        val picks = others.shuffled(random).take(5)
        return (picks + round.word).shuffled(random)
    }

    fun resolveGuess(round: Round, guessText: String?, correct: Boolean): Round = round.copy(
        guess = guessText,
        winner = if (correct) Winner.SPIES else Winner.GROUP,
    )

    fun playerLabel(names: List<String>, index: Int): String {
        val name = names.getOrElse(index) { "Player ${index + 1}" }.trim().ifEmpty { "Player ${index + 1}" }
        val same = names.count { it.trim().equals(name, ignoreCase = true) }
        if (same <= 1) return name
        val occurrence = names.take(index + 1).count { it.trim().equals(name, ignoreCase = true) }
        val letter = ('A' + (occurrence - 1)).toString()
        return "$name ($letter)"
    }
}

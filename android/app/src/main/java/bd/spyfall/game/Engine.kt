package bd.spyfall.game

import kotlin.random.Random

/** Pure game rules. No Android, no UI. */
object Engine {

    fun maxSpies(playerCount: Int): Int = (playerCount / 3).coerceIn(1, 3)

    fun buildRound(
        bank: WordBank,
        playerCount: Int,
        settings: Settings,
        avoidWordId: String?,
        random: Random,
    ): Round? {
        val pool = bank.pool(settings.difficulty, settings.categoryIds)
        if (pool.size < 7 || playerCount < 3) return null

        val repeated = pool.size > 1 && avoidWordId != null
        var word = pool[random.nextInt(pool.size)]
        if (repeated && word.id == avoidWordId) {
            val alternatives = pool.filter { it.id != avoidWordId }
            word = alternatives[random.nextInt(alternatives.size)]
        }
        val category = bank.categoryById[word.categories.first()]
            ?: bank.categoryById.getValue(word.categories.first())

        val spyCount = settings.spyCount.coerceIn(1, maxSpies(playerCount))
        val spyIndices = (0 until playerCount).shuffled(random).take(spyCount).sorted()

        val decoys = if (settings.spyInfo == SpyInfo.DECOY) {
            val options = bank.wordsIn(category.id).filter { it.id != word.id }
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

    fun resolveGuess(round: Round, guess: Word?): Round = round.copy(
        guess = guess,
        winner = if (guess != null && guess.id == round.word.id) Winner.SPIES else Winner.GROUP,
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

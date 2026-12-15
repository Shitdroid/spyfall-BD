package bd.spyfall

import bd.spyfall.game.Category
import bd.spyfall.game.Difficulty
import bd.spyfall.game.Engine
import bd.spyfall.game.Round
import bd.spyfall.game.Settings
import bd.spyfall.game.SpyInfo
import bd.spyfall.game.Winner
import bd.spyfall.game.Word
import bd.spyfall.game.WordBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EngineTest {

    private fun bank(): WordBank {
        val category = Category("food", "Food", "খাবার")
        val words = (1..30).map { i ->
            Word(
                id = "w$i",
                en = "Word $i",
                bn = "শব্দ $i",
                difficulty = when {
                    i <= 10 -> Difficulty.EASY
                    i <= 20 -> Difficulty.MEDIUM
                    else -> Difficulty.HARD
                },
                categories = listOf("food"),
            )
        }
        return WordBank(listOf(category), words)
    }

    private val settings = Settings(categoryIds = setOf("food"))

    @Test
    fun mediumDifficultyUsesEasyAndMediumWordsOnly() {
        val pool = bank().pool(Difficulty.MEDIUM, setOf("food"))
        assertEquals(20, pool.size)
        assertTrue(pool.none { it.difficulty == Difficulty.HARD })
        assertTrue(pool.any { it.difficulty == Difficulty.EASY })
        assertTrue(pool.any { it.difficulty == Difficulty.MEDIUM })
    }

    @Test
    fun hardDifficultyIncludesEveryTier() {
        val pool = bank().pool(Difficulty.HARD, setOf("food"))
        assertEquals(30, pool.size)
    }

    @Test
    fun nonSpiesShareOneWordAndSpiesKnowEachOther() {
        val round = Engine.buildRound(bank(), 6, settings.copy(spyCount = 2), emptySet(), Random(7))!!
        assertEquals(2, round.spyIndices.size)
        assertEquals(2, round.spyIndices.distinct().size)
        assertTrue(round.spyIndices.all { it in 0..5 })
        assertEquals(6, round.clueOrder.toSet().size)
    }

    @Test
    fun accusationMustNameEverySpy() {
        val round = Engine.buildRound(bank(), 6, settings.copy(spyCount = 2), emptySet(), Random(3))!!
        val spies = round.spyIndices

        val oneSpy = Engine.resolveAccusation(round, listOf(spies.first()))
        assertFalse(oneSpy.accusationCorrect)
        assertEquals(Winner.SPIES, oneSpy.winner)

        val mixed = Engine.resolveAccusation(round, spies.take(1) + (0..5).first { it !in spies })
        assertFalse(mixed.accusationCorrect)
        assertEquals(Winner.SPIES, mixed.winner)

        val both = Engine.resolveAccusation(round, spies)
        assertTrue(both.accusationCorrect)
        assertEquals(null, both.winner)
    }

    @Test
    fun spyGuessDecidesTheWinner() {
        val round = Engine.buildRound(bank(), 4, settings, emptySet(), Random(11))!!
        val accused = Engine.resolveAccusation(round, round.spyIndices)
        val options = Engine.guessOptions(bank(), accused, Random(5))
        assertNotNull(accused)
        assertEquals(6, options.size)
        assertTrue(options.any { it.id == round.word.id })

        assertEquals(Winner.SPIES, Engine.resolveGuess(accused, round.word.en, true).winner)
        val wrong = options.first { it.id != round.word.id }
        assertEquals(Winner.GROUP, Engine.resolveGuess(accused, wrong.en, false).winner)
        assertEquals(Winner.GROUP, Engine.resolveGuess(accused, null, false).winner)
    }

    @Test
    fun avoidsThePreviousWord() {
        var previous: String? = null
        repeat(30) {
            val round: Round = Engine.buildRound(bank(), 4, settings, if (previous == null) emptySet() else setOf(previous), Random(it))!!
            if (previous != null) assertFalse(round.word.id == previous)
            previous = round.word.id
        }
    }

    @Test
    fun decoyModeGivesEverySpyAFakeWord() {
        val round = Engine.buildRound(
            bank(),
            6,
            settings.copy(spyInfo = SpyInfo.DECOY, spyCount = 2),
            emptySet(),
            Random(9),
        )!!
        assertEquals(round.spyIndices.toSet(), round.decoys.keys.toSet())
        assertTrue(round.decoys.values.all { it.id != round.word.id })
        assertTrue(round.decoys.values.all { it.categories == round.word.categories })
    }

    @Test
    fun classicModeHasNoDecoyWords() {
        val round = Engine.buildRound(bank(), 6, settings.copy(spyInfo = SpyInfo.CLASSIC), emptySet(), Random(4))!!
        assertTrue(round.decoys.isEmpty())
    }

    @Test
    fun wordIsShownUnderACategoryTheGroupKeptOn() {
        val categories = listOf(
            Category("food", "Food", "খাবার"),
            Category("places", "Places", "জায়গা"),
        )
        val words = (1..12).map { i ->
            Word("w$i", "Word $i", "শব্দ $i", Difficulty.EASY, listOf("food", "places"))
        }
        val twoCategories = WordBank(categories, words)
        repeat(20) { seed ->
            val round = Engine.buildRound(
                twoCategories,
                4,
                Settings(categoryIds = setOf("places")),
                emptySet(),
                Random(seed),
            )!!
            assertEquals("places", round.category.id)
        }
    }

    @Test
    fun decoyWordKeepsTheSameDifficulty() {
        repeat(20) { seed ->
            val round = Engine.buildRound(
                bank(),
                6,
                settings.copy(spyInfo = SpyInfo.DECOY),
                emptySet(),
                Random(seed),
            )!!
            assertTrue(round.decoys.values.all { it.difficulty == round.word.difficulty })
        }
    }

    @Test
    fun decoyIsNeverAWordTheHostAdded() {
        val own = (1..10).map { i ->
            Word("custom_$i", "Own $i", "নিজের $i", Difficulty.EASY, listOf("food"), custom = true)
        }
        val mixed = WordBank(bank().categories, bank().words + own)
        repeat(20) { seed ->
            val round = Engine.buildRound(
                mixed,
                6,
                settings.copy(spyInfo = SpyInfo.DECOY),
                emptySet(),
                Random(seed),
            )!!
            assertTrue(round.decoys.values.none { it.custom })
        }
    }

    @Test
    fun hintOrderKeepsEveryPlayerOnce() {
        repeat(25) {
            val order = Engine.hintOrder(7, Random(it))
            assertEquals(7, order.size)
            assertEquals((0..6).toSet(), order.toSet())
        }
    }

    @Test
    fun tooFewPlayersOrWordsGivesNoRound() {
        assertEquals(null, Engine.buildRound(bank(), 2, settings, emptySet(), Random(1)))
        assertEquals(null, Engine.buildRound(bank(), 4, settings.copy(categoryIds = emptySet()), emptySet(), Random(1)))
    }
}

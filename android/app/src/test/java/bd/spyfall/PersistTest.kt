package bd.spyfall

import bd.spyfall.game.Category
import bd.spyfall.game.Difficulty
import bd.spyfall.game.Engine
import bd.spyfall.game.Persist
import bd.spyfall.game.Phase
import bd.spyfall.game.Round
import bd.spyfall.game.RoundSave
import bd.spyfall.game.Settings
import bd.spyfall.game.SpyInfo
import bd.spyfall.game.Word
import bd.spyfall.game.WordBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PersistTest {

    private fun bank(): WordBank {
        val categories = listOf(
            Category("food", "Food", "খাবার"),
            Category("places", "Places", "জায়গা"),
        )
        val words = (1..20).map { i ->
            Word(
                id = "w$i",
                en = "Word $i",
                bn = "শব্দ $i",
                difficulty = Difficulty.EASY,
                categories = listOf(if (i % 2 == 0) "food" else "places"),
            )
        }
        return WordBank(categories, words)
    }

    private fun round(): Round = Engine.buildRound(
        bank(),
        5,
        Settings(categoryIds = setOf("food", "places"), spyInfo = SpyInfo.DECOY, spyCount = 2),
        emptySet(),
        Random(21),
    )!!

    @Test
    fun savedRoundComesBackWithTheSameState() {
        val original = round()
        val played = original.copy(clueTurn = 3, hintRound = 1)
        val text = RoundSave.from(played, Phase.CLUES, 2, setOf("w1", "w2")).encode()

        val restored = RoundSave.decode(text)?.restore(bank())
        assertNotNull(restored)
        val got = restored!!.round
        assertEquals(Phase.CLUES, restored.phase)
        assertEquals(2, restored.revealIndex)
        assertEquals(setOf("w1", "w2"), restored.usedWordIds)
        assertEquals(played.word.id, got.word.id)
        assertEquals(played.category.id, got.category.id)
        assertEquals(played.spyIndices, got.spyIndices)
        assertEquals(played.decoys.mapValues { it.value.id }, got.decoys.mapValues { it.value.id })
        assertEquals(played.clueOrder, got.clueOrder)
        assertEquals(3, got.clueTurn)
        assertEquals(1, got.hintRound)
    }

    @Test
    fun finishedRoundKeepsGuessAndWinner() {
        val played = round()
        val text = RoundSave.from(
            played.copy(guess = null, accused = played.spyIndices, accusationCorrect = true),
            Phase.RESULT,
            0,
            emptySet(),
        ).encode()
        val got = RoundSave.decode(text)!!.restore(bank())!!.round
        assertEquals(played.spyIndices, got.accused)
        assertTrue(got.accusationCorrect)
    }

    @Test
    fun brokenOrMissingSaveIsIgnored() {
        assertNull(RoundSave.decode(null))
        assertNull(RoundSave.decode(""))
        assertNull(RoundSave.decode("phase=CLUES"))
        // Word was removed from the bank since the save.
        val text = RoundSave.from(round(), Phase.CLUES, 0, emptySet()).encode()
        val empty = WordBank(bank().categories, emptyList())
        assertNull(RoundSave.decode(text)?.restore(empty))
    }

    @Test
    fun customWordsSurviveARoundTrip() {
        val words = listOf(
            Word("custom_1", "Hilsha curry", "ইলিশের ঝোল", Difficulty.MEDIUM, listOf("food"), custom = true),
            Word("custom_2", "Beach town", "বিচ টাউন", Difficulty.EASY, listOf("places"), custom = true),
        )
        val got = Persist.decodeCustomWords(
            Persist.encodeCustomWords(words),
            setOf("food", "places"),
        )
        assertEquals(2, got.size)
        assertEquals(words.map { it.id }, got.map { it.id })
        assertEquals(words.map { it.en }, got.map { it.en })
        assertEquals(words.map { it.bn }, got.map { it.bn })
        assertEquals(Difficulty.MEDIUM, got[0].difficulty)
        assertTrue(got.all { it.custom })
    }

    @Test
    fun customWordsWithUnknownCategoryAreDropped() {
        val words = listOf(
            Word("custom_1", "Ok", "ঠিক", Difficulty.MEDIUM, listOf("food"), custom = true),
            Word("custom_2", "Gone", "নেই", Difficulty.EASY, listOf("old"), custom = true),
        )
        val got = Persist.decodeCustomWords(Persist.encodeCustomWords(words), setOf("food"))
        assertEquals(1, got.size)
        assertEquals("custom_1", got[0].id)
        assertTrue(Persist.decodeCustomWords("", setOf("food")).isEmpty())
        assertTrue(Persist.decodeCustomWords("bad line", setOf("food")).isEmpty())
    }
}

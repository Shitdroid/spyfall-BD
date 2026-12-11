package bd.spyfall.game

import android.content.Context
import org.json.JSONObject

/**
 * Read-only word list, loaded once from assets/wordbank.json.
 * JSON is the right fit here: the list is small (471 words, ~85 KB) and never changes
 * during a round. If the bank grows past ~10,000 words, split it per category or
 * move it into SQLite behind this same class.
 */
class WordBank(
    val categories: List<Category>,
    val words: List<Word>,
) {
    val categoryById: Map<String, Category> = categories.associateBy { it.id }

    fun pool(difficulty: Difficulty, categoryIds: Set<String>): List<Word> =
        words.filter { word ->
            difficulty.includes(word.difficulty) && word.categories.any { it in categoryIds }
        }

    fun wordsIn(categoryId: String): List<Word> = words.filter { categoryId in it.categories }

    companion object {
        fun load(context: Context): WordBank {
            val json = context.assets.open("wordbank.json").bufferedReader().use { it.readText() }
            val root = JSONObject(json)

            val categoriesJson = root.getJSONArray("categories")
            val categories = (0 until categoriesJson.length()).map { i ->
                val c = categoriesJson.getJSONObject(i)
                Category(c.getString("id"), c.getString("en"), c.getString("bn"))
            }

            val wordsJson = root.getJSONArray("words")
            val words = (0 until wordsJson.length()).map { i ->
                val w = wordsJson.getJSONObject(i)
                val cats = w.getJSONArray("categories")
                Word(
                    id = w.getString("id"),
                    en = w.getString("en"),
                    bn = w.getString("bn"),
                    difficulty = when (w.getString("difficulty")) {
                        "easy" -> Difficulty.EASY
                        "medium" -> Difficulty.MEDIUM
                        else -> Difficulty.HARD
                    },
                    categories = (0 until cats.length()).map { cats.getString(it) },
                )
            }
            return WordBank(categories, words)
        }
    }
}

package com.flashcards.util

import com.flashcards.data.model.Flashcard
import kotlin.random.Random

/**
 * The part-of-speech strings of the dictionaries (German, English, Penn Treebank, Russian: 322 texts) -> coarse
 * categories, from assets/pos_categories.csv ("text,categories,uses"; several categories are separated by ';').
 */
class PosCategories(private val byText: Map<String, Set<String>>) {

    /** The only category of [text]; null if the text is unknown, names several categories, or is "other". */
    fun single(text: String): String? = byText[text]?.singleOrNull()?.takeIf { it != OTHER }

    /**
     * The category of a card for the game, or null if the card must not be asked: a word with several cards ('*') or a
     * word with several categories would make the answer unfair. Both sides must name the same single category.
     */
    fun of(card: Flashcard): String? {
        if (card.word.endsWith("*")) return null
        val word = single(card.wordPart) ?: return null
        return word.takeIf { it == single(card.defPart) }
    }

    companion object {
        const val OTHER = "other"

        /** Wrong answers come from the common categories, so that they are plausible. */
        val FALSE_LABELS = listOf("noun", "verb", "adjective", "adverb", "pronoun", "preposition")

        fun parse(csv: String): PosCategories {
            val map = HashMap<String, Set<String>>()
            csv.lineSequence().drop(1).filter { it.isNotBlank() }.forEach { line ->
                val f = splitCsv(line)
                if (f.size >= 2) map[f[0]] = f[1].split(';').filter { it.isNotBlank() }.toSet()
            }
            return PosCategories(map)
        }

        /** Minimal CSV line split: fields may be quoted ("a, b") and contain doubled quotes. */
        internal fun splitCsv(line: String): List<String> {
            val out = ArrayList<String>()
            val cur = StringBuilder()
            var quoted = false
            var i = 0
            while (i < line.length) {
                val c = line[i]
                when {
                    quoted && c == '"' && i + 1 < line.length && line[i + 1] == '"' -> { cur.append('"'); i++ }
                    c == '"' -> quoted = !quoted
                    c == ',' && !quoted -> { out.add(cur.toString()); cur.clear() }
                    else -> cur.append(c)
                }
                i++
            }
            out.add(cur.toString())
            return out
        }
    }
}

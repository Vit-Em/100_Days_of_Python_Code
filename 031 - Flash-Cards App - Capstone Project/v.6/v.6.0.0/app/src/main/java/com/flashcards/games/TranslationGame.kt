package com.flashcards.games

import com.flashcards.data.model.Flashcard
import kotlin.math.abs
import kotlin.random.Random

/**
 * Game "Guess the translation": a card comes with its true translation or, in about half of the cases, with a plausible
 * wrong one (a trap). The player swipes right for "correct" and left for "wrong".
 *
 * The trap is the translation of a word that is spelled almost the same (Levenshtein distance up to [MAX_DISTANCE],
 * e.g. affect / effect); the closest spelling wins. If no such word is in the pool, the translation of the neighbour
 * in the frequency order is used. The trap never equals the true translation. Pure logic, no state but [random].
 */
class TranslationGame(private val random: Random = Random.Default) {

    enum class Trap { NONE, SIMILAR, NEIGHBOR }

    /** [shown] is the translation on the card; [isCorrect] tells whether it is the true one. */
    class Question(val card: Flashcard, val shown: String, val isCorrect: Boolean, val trap: Trap)

    /** [pool]: cards that may supply a trap, normally the loaded window of the same dictionary. */
    fun question(card: Flashcard, pool: List<Flashcard>): Question {
        if (random.nextBoolean()) return correct(card)
        val word = bare(card.word)
        val usable = pool.filter { !it.def.equals(card.def, ignoreCase = true) && bare(it.word) != word }
        if (usable.isEmpty()) return correct(card) // nothing to confuse it with

        var best = MAX_DISTANCE + 1
        val similar = ArrayList<Flashcard>()
        for (other in usable) {
            val d = editDistance(word, bare(other.word), MAX_DISTANCE) ?: continue
            if (d < best) {
                best = d
                similar.clear()
            }
            if (d == best) similar.add(other)
        }
        if (similar.isNotEmpty()) return Question(card, similar.random(random).def, false, Trap.SIMILAR)

        val nearest = usable.minOf { abs(it.index - card.index) }
        val trap = usable.filter { abs(it.index - card.index) == nearest }.random(random)
        return Question(card, trap.def, false, Trap.NEIGHBOR)
    }

    private fun correct(card: Flashcard) = Question(card, card.def, true, Trap.NONE)

    private fun bare(word: String) = word.removeSuffix("*").lowercase()

    companion object {
        const val MAX_DISTANCE = 2
    }
}

/** Levenshtein distance of [a] and [b] if it is at most [max], otherwise null (stops early, so it is cheap for far words). */
fun editDistance(a: String, b: String, max: Int): Int? {
    if (abs(a.length - b.length) > max) return null
    var previous = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
        val current = IntArray(b.length + 1)
        current[0] = i
        var rowMin = i
        for (j in 1..b.length) {
            current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
            if (current[j] < rowMin) rowMin = current[j]
        }
        if (rowMin > max) return null
        previous = current
    }
    return previous[b.length].takeIf { it <= max }
}

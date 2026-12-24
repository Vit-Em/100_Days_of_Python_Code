package com.flashcards.util

import kotlin.random.Random

/**
 * The light part of the extended pick (plan 18, startup optimisation of 20.12.2026): only the ranks and white list levels of the cards of
 * one dictionary, no card objects. A rank is drawn by lot in O(log n) from the cumulative weights (the lower the rank, the likelier,
 * see [ExtendedPick.weight]); the card itself is read from the database by its id only when it is drawn.
 */
class ExtendedPickIndex(val ranks: IntArray, val levels: ByteArray) {
    init {
        require(ranks.size == levels.size) { "ranks and levels must have the same size" }
    }

    private val cumulative = DoubleArray(ranks.size).also { c ->
        var total = 0.0
        for (i in ranks.indices) {
            total += 1.0 / (1.0 + ranks[i] / ExtendedPick.RANK_SCALE)
            c[i] = total
        }
    }

    val size: Int get() = ranks.size

    /** Sum of all weights: dictionaries and layers are mixed in this proportion. */
    val total: Double get() = if (cumulative.isEmpty()) 0.0 else cumulative[cumulative.size - 1]

    /** The position of a card drawn by lot, -1 for an empty index. */
    fun draw(random: Random): Int {
        if (cumulative.isEmpty()) return -1
        val x = random.nextDouble() * total
        var lo = 0
        var hi = cumulative.size - 1
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (cumulative[mid] < x) lo = mid + 1 else hi = mid
        }
        return lo
    }

    companion object {
        val EMPTY = ExtendedPickIndex(IntArray(0), ByteArray(0))
    }
}

package com.flashcards.data.model

/**
 * Holds statistics for the current learning session.
 */
data class SessionStats(
    val viewed: Int = 0,
    val known: Int = 0,
    val unknown: Int = 0,
    val mrt: Double = 0.0 // Mean Reaction Time
)

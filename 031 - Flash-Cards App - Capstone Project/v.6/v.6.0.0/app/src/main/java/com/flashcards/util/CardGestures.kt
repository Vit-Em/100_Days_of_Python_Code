package com.flashcards.util

/**
 * What a gesture on the study card does. Front side: tap flips, swipe answers (Known / Unknown, scores).
 * Back side (the translation was seen): tap skips without scoring, a swipe does nothing — no points for an answer already seen.
 */
object CardGestures {
    enum class Tap { FLIP, SKIP }

    fun tap(isFlipped: Boolean): Tap = if (isFlipped) Tap.SKIP else Tap.FLIP

    fun swipeAnswers(isFlipped: Boolean): Boolean = !isFlipped
}

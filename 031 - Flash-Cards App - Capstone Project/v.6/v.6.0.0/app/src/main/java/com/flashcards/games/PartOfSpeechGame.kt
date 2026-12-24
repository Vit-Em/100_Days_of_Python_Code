package com.flashcards.games

import com.flashcards.data.model.Flashcard
import com.flashcards.util.PosCategories
import kotlin.random.Random

/**
 * Game "Guess the part of speech": a word comes with its true part of speech or, in about half of the cases, with another
 * common one. The player swipes right for "correct" and left for "wrong". Only cards with an unambiguous category are asked
 * (see [PosCategories.of]); [label] gives the category name in the language of the interface.
 */
class PartOfSpeechGame(
    private val categories: PosCategories,
    private val label: (String) -> String,
    private val random: Random = Random.Default,
) {
    fun question(card: Flashcard, @Suppress("UNUSED_PARAMETER") pool: List<Flashcard>): TranslationGame.Question {
        val truth = categories.of(card) ?: return TranslationGame.Question(card, "", true, TranslationGame.Trap.NONE)
        if (random.nextBoolean()) return TranslationGame.Question(card, label(truth), true, TranslationGame.Trap.NONE)
        val wrong = PosCategories.FALSE_LABELS.filter { it != truth }.random(random)
        return TranslationGame.Question(card, label(wrong), false, TranslationGame.Trap.NONE)
    }
}

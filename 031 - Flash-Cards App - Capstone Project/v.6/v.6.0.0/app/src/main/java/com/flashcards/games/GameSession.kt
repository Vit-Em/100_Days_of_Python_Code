package com.flashcards.games

import com.flashcards.data.model.Flashcard
import kotlin.random.Random

enum class GameKind { TRANSLATION, PART_OF_SPEECH }

/** One answered question for the results list: the pair as shown and whether the player was right. */
data class Answered(val word: String, val shown: String, val right: Boolean, val said: Boolean = true) // said = the swipe (right = "correct")

/** What the screen shows: the current question (null = finished), the position and the score. */
data class GameState(
    val question: TranslationGame.Question?,
    val index: Int,
    val total: Int,
    val correct: Int,
    val finished: Boolean,
    val lastRight: Boolean?, // result of the previous answer, for a short "right / wrong" mark
    val passScore: Int?, // knowledge check of a rank: correct answers needed (null = a free game)
    val passed: Boolean?, // known only at the end of a knowledge check
    val kind: GameKind,
    val answers: List<Answered> = emptyList(),
    val language: String? = null, // set when the game is played in the foreign language (part of speech), else the interface language
)

/**
 * One run of "Guess the translation": [length] cards of [cards], each with its true or a trap translation.
 * The player says "correct" (swipe right) or "wrong" (swipe left). The session only counts the answers: it never changes
 * card weights, points or the daily log, so normal learning is not affected by games.
 */
class GameSession(
    cards: List<Flashcard>,
    pool: List<Flashcard>,
    random: Random = Random.Default,
    length: Int = LENGTH,
    private val passScore: Int? = null,
    private val kind: GameKind = GameKind.TRANSLATION,
    private val language: String? = null,
    questions: ((Flashcard, List<Flashcard>) -> TranslationGame.Question)? = null,
) : GameRun {
    private val make: (Flashcard, List<Flashcard>) -> TranslationGame.Question = questions ?: TranslationGame(random)::question
    private val picked = cards.shuffled(random).distinctBy { it.word.removeSuffix("*").lowercase() }.take(length) // a word is asked once
    private val traps = pool
    private var index = 0
    private var correct = 0
    private var lastRight: Boolean? = null
    private val answered = ArrayList<Answered>()
    private var current: TranslationGame.Question? = picked.firstOrNull()?.let { make(it, traps) }

    /** [saidCorrect]: the player claims the shown translation is true. Ignored after the last question. */
    override fun answer(saidCorrect: Boolean) {
        val question = current ?: return
        val right = saidCorrect == question.isCorrect
        if (right) correct++
        answered.add(Answered(question.card.word, question.shown, right, saidCorrect))
        lastRight = right
        index++
        current = picked.getOrNull(index)?.let { make(it, traps) }
    }

    override fun state(): GameState {
        val finished = current == null
        return GameState(current, index, picked.size, correct, finished, lastRight, passScore, if (finished && passScore != null) correct >= passScore else null, kind, answered.toList(), language)
    }

    companion object {
        const val LENGTH = 20
    }
}

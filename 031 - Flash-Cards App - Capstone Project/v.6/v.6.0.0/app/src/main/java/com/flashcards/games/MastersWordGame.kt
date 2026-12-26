package com.flashcards.games

import com.flashcards.data.model.Flashcard
import com.flashcards.util.PosCategories
import kotlin.random.Random

/**
 * The time of a card of the Master's Word. The player sets it himself (default 3 s, 0.5 s ... 10 s; zero or a broken value is never kept).
 * Level 1: every card gets this time. Level 2: the first card gets it, then (time - 300 ms) is cut into ten parts and one part goes
 * away after every answer.
 */
object MastersWordTiming {
    const val MIN_MS = 500L
    const val MAX_MS = 10_000L
    const val DEFAULT_MS = 3000L
    const val STEP_MS = 500L // the step of the time setting on the screen
    const val FLOOR_MS = 300L // level 2 never goes below
    const val TIMEOUTS_TO_ASK = 3 // after this many missed answers in a round the player is asked, once, whether the time is enough

    /** A time that can be saved or used: null, zero and negative values become the default, others are cut to the range. */
    fun valid(ms: Long?): Long = if (ms == null || ms <= 0L) DEFAULT_MS else ms.coerceIn(MIN_MS, MAX_MS)

    /** The time of the card number [index] (0-based) without hints. */
    fun limitMs(level: Int, startMs: Long, index: Int): Long {
        val start = valid(startMs)
        if (level == 1) return start
        return (start - (start - FLOOR_MS) * index / MastersWordGame.ROUND).coerceAtLeast(FLOOR_MS)
    }
}

/**
 * "Master's Word": the player's hardest words, three translations to choose from, ten cards in every round. A wrong
 * answer and a time-out are mistakes; there are no lives and no hints. It never changes weights, points or the daily log.
 */
object MastersWordGame {
    const val POOL = 12 // the hardest words of the player
    const val ROUND = 10 // cards of one run
    const val CHOICES = 3
    const val HARD_WEIGHT = 1.0 // a word is "hard" above the start weight: at least one net "unknown" (a word is rarely answered "unknown" three times, so 1.5 left a normal player with no hard word at all)

    /** The [POOL] hardest cards: weight above [HARD_WEIGHT], heaviest first. Fewer than [POOL] = no Master's Word. */
    fun hardest(cards: List<Flashcard>): List<Flashcard> =
        cards.filter { it.weight > HARD_WEIGHT }.sortedByDescending { it.weight }
            .distinctBy { it.word.removeSuffix("*").lowercase() } // one word once, whatever its translations
            .take(POOL)

    /** The task "part of speech of the hard words": the true category among two others, named in the language of the dictionary. */
    fun posQuestion(card: Flashcard, pos: PosCategories, label: (String) -> String, random: Random = Random.Default): Question {
        val truth = pos.of(card) ?: return Question(card, listOf(card.def), 0) // the pool holds only cards with a clear category
        val categories = (PosCategories.FALSE_LABELS.filter { it != truth }.shuffled(random).take(CHOICES - 1) + truth).shuffled(random)
        return Question(card, categories.map(label), categories.indexOf(truth))
    }

    /** One question: the translation of [card] among traps taken from [window]; [correct] is the index in [choices]. */
    class Question(val card: Flashcard, val choices: List<String>, val correct: Int)

    fun question(card: Flashcard, window: List<Flashcard>, random: Random = Random.Default): Question {
        val traps = window.map { it.def }.filter { !it.equals(card.def, ignoreCase = true) }.distinct().shuffled(random).take(CHOICES - 1)
        val choices = (traps + card.def).shuffled(random)
        return Question(card, choices, choices.indexOf(card.def))
    }
}

enum class MastersWordOutcome { RIGHT, WRONG, TIMEOUT }

/** One answered card for the results: the three translations, the true one, what the player chose (null = nothing in time). */
class MastersWordRecord(val card: Flashcard, val choices: List<String>, val correct: Int, val chosen: Int?, val outcome: MastersWordOutcome)

/** What the Master's Word screen shows. [question] is null when the run is over. */
data class MastersWordState(
    val question: MastersWordGame.Question?,
    val index: Int,
    val total: Int,
    val correct: Int,
    val limitMs: Long, // the time of the current card
    val finished: Boolean,
    val selected: Int?, // chosen but not confirmed yet
    val askTime: Boolean, // the third missed answer just happened: ask once whether the time is enough (the card clock waits)
    val posMode: Boolean, // the task is the part of speech: the part of speech of the word is not shown
)

/**
 * One run: [MastersWordGame.ROUND] of the [hardest] words in random order, level 1 or 2 (see [MastersWordTiming]). An answer is a variant that
 * was selected AND confirmed: [select] only marks it, [confirm] gives the answer, [timeOut] is called by the screen when the
 * time is over (a selected but not confirmed variant counts as a time-out). The run always goes through all the cards.
 */
class MastersWordRun(
    hardest: List<Flashcard>,
    private val window: List<Flashcard>,
    val level: Int,
    startMs: Long = MastersWordTiming.DEFAULT_MS,
    private val random: Random = Random.Default,
    private val make: ((Flashcard) -> MastersWordGame.Question)? = null, // another kind of question (the part of speech); null = the translation
    private val posMode: Boolean = false,
) {
    /** The time of the first card; the player may raise it during the round (+1 s on the card on the screen and on all later ones). */
    var currentMs: Long = MastersWordTiming.valid(startMs)
        private set

    fun addTime(ms: Long) { currentMs = MastersWordTiming.valid(currentMs + ms) }

    private fun build(c: Flashcard): MastersWordGame.Question = make?.invoke(c) ?: MastersWordGame.question(c, window, random)
    private val picked = hardest.shuffled(random).take(MastersWordGame.ROUND)
    private var index = 0
    private var correct = 0
    private var selected: Int? = null
    private var timeouts = 0
    private var timeAsked = false
    private val log = ArrayList<MastersWordRecord>()
    private var current: MastersWordGame.Question? = picked.firstOrNull()?.let { build(it) }

    /** The answered cards in order, for the results screen. */
    val records: List<MastersWordRecord> get() = log.toList()

    fun select(choice: Int) {
        val q = current ?: return
        if (choice !in q.choices.indices) return
        selected = choice
    }

    /** Gives the answer: needs a selected variant. */
    fun confirm() {
        val q = current ?: return
        val chosen = selected ?: return
        next(q, chosen, if (chosen == q.correct) MastersWordOutcome.RIGHT else MastersWordOutcome.WRONG)
    }

    /** The time of the card is over: a mistake, whatever was selected. */
    fun timeOut() {
        val q = current ?: return
        timeouts++
        next(q, null, MastersWordOutcome.TIMEOUT)
    }

    /** The question about the time was answered (whatever the answer): it is not asked again in this round. */
    fun timeAnswered() { timeAsked = true }

    fun limitMs(): Long = MastersWordTiming.limitMs(level, currentMs, index)

    private fun next(q: MastersWordGame.Question, chosen: Int?, outcome: MastersWordOutcome) {
        if (outcome == MastersWordOutcome.RIGHT) correct++
        log.add(MastersWordRecord(q.card, q.choices, q.correct, chosen, outcome))
        index++
        selected = null
        current = picked.getOrNull(index)?.let { build(it) }
    }

    fun state(): MastersWordState {
        val over = current == null
        return MastersWordState(
            question = current, index = index, total = picked.size, correct = correct, limitMs = limitMs(),
            finished = over, selected = selected, askTime = !timeAsked && timeouts >= MastersWordTiming.TIMEOUTS_TO_ASK, posMode = posMode,
        )
    }
}

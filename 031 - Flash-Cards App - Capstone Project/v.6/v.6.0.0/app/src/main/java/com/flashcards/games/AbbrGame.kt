package com.flashcards.games

import com.flashcards.data.model.Flashcard
import kotlin.random.Random

/**
 * "What is it about?" (DE "Worum geht's?", UK "What's it short for?", US "What's the point?", RU "В чём суть?"): the player types
 * two answers per question; rules in materials/call_for_improvements.md 10 and 10.1. Pure logic, no Android: the games never touch weights.
 */
enum class AbbrFieldKind { ABBREVIATION, TRANSLATION }

/** One input field: [labelKey] names it, [accepted] are the right answers (the first one is shown when the player is wrong). */
// accepted.first() is what the player types and what Expected shows; withContext is the same with the text in brackets (context that is
// not typed): it is shown only when the player switches the context on.
class AbbrField(val labelKey: String, val kind: AbbrFieldKind, val accepted: List<String>, val withContext: String = accepted.first())

/** [shown] and [note] are what the player sees (class 1: the full name and what it is; class 2: the acronym and its full name). */
class AbbrQuestion(val shown: String, val note: String, val fields: List<AbbrField>)

/** The grade of one field: [score] 0..1 before hints, [typos] forgiven typos (each costs [AbbrCheck.TYPO_COST]), [partial] = some words missing or extra. */
class AbbrGrade(val score: Double, val typos: Int, val partial: Boolean)

object AbbrCheck {
    const val TYPO_COST = 0.25
    const val TYPO_FROM_LETTERS = 6 // a typo is forgiven only in a word of this length or longer

    private val TRANSLIT = mapOf(
        'a' to listOf("а"), 'b' to listOf("б"), 'c' to listOf("к", "с"), 'd' to listOf("д"), 'e' to listOf("е"), 'f' to listOf("ф"),
        'g' to listOf("г"), 'h' to listOf("х"), 'i' to listOf("и"), 'j' to listOf("дж"), 'k' to listOf("к"), 'l' to listOf("л"),
        'm' to listOf("м"), 'n' to listOf("н"), 'o' to listOf("о"), 'p' to listOf("п"), 'q' to listOf("к"), 'r' to listOf("р"),
        's' to listOf("с"), 't' to listOf("т"), 'u' to listOf("у"), 'v' to listOf("в"), 'w' to listOf("в"), 'x' to listOf("кс"),
        'y' to listOf("и", "й"), 'z' to listOf("з"),
    )
    private const val MAX_VARIANTS = 64 // shortcut: an acronym of 7+ letters with C or Y may lose some variants, raise when it matters

    /** Lower case, ё = е, OE/AE/UE/SS = Ö/Ä/Ü/ß, text in brackets dropped, everything but letters and digits is a separator. */
    fun words(s: String): List<String> =
        s.replace(Regex("[(\\[][^)\\]]*[)\\]]"), " ").lowercase()
            .replace('ё', 'е').replace("ö", "oe").replace("ä", "ae").replace("ü", "ue").replace("ß", "ss")
            .split(Regex("[^\\p{L}\\p{Nd}]+")).filter { it.isNotEmpty() }

    /** The text without anything in brackets: this is all the player has to type, and what the game shows as the expected answer. */
    fun plain(s: String): String = s.replace(Regex("\\s*[(\\[][^)\\]]*[)\\]]"), " ").replace(Regex("\\s+"), " ").trim()

    /** An abbreviation compares without spaces and hyphens. */
    fun squash(s: String): String = words(s).joinToString("")

    /** The usual Russian reading of a Latin acronym (NASA = НАСА); several variants where a letter has two. Empty = not a plain acronym. */
    fun translit(word: String): List<String> {
        val letters = word.lowercase().filter { it != ' ' && it != '-' && it != '.' }
        if (letters.isEmpty() || letters.any { it !in TRANSLIT }) return emptyList()
        var out = listOf("")
        for (ch in letters) out = out.flatMap { p -> TRANSLIT.getValue(ch).map { p + it } }.take(MAX_VARIANTS)
        return out
    }

    fun gradeAbbreviation(answer: String, accepted: List<String>): AbbrGrade {
        val a = squash(answer)
        return AbbrGrade(if (a.isNotEmpty() && accepted.any { squash(it) == a }) 1.0 else 0.0, 0, false)
    }

    /** Words may come in any order; a missing or extra word lowers the score, a typo is forgiven in words from [TYPO_FROM_LETTERS] letters. Best variant wins. */
    fun gradeText(answer: String, accepted: List<String>): AbbrGrade =
        accepted.map { gradeOne(answer, it) }.maxByOrNull { it.score } ?: AbbrGrade(0.0, 0, false)

    private fun gradeOne(answer: String, variant: String): AbbrGrade {
        val expected = words(variant)
        val given = words(answer).toMutableList()
        if (expected.isEmpty() || given.isEmpty()) return AbbrGrade(0.0, 0, expected.isNotEmpty())
        val missing = mutableListOf<String>()
        var matched = 0
        for (e in expected) if (given.remove(e)) matched++ else missing += e
        var typos = 0
        for (e in missing) {
            val i = if (e.length >= TYPO_FROM_LETTERS) given.indexOfFirst { editDistanceAtMostOne(it, e) } else -1
            if (i >= 0) { given.removeAt(i); matched++; typos++ }
        }
        val base = matched.toDouble() / (expected.size + given.size)
        return AbbrGrade((base - TYPO_COST * typos).coerceAtLeast(0.0), typos, matched != expected.size || given.isNotEmpty())
    }

    private fun editDistanceAtMostOne(a: String, b: String): Boolean {
        if (kotlin.math.abs(a.length - b.length) > 1) return false
        var i = 0
        while (i < a.length && i < b.length && a[i] == b[i]) i++
        return when {
            a.length == b.length -> a.substring(i + 1) == b.substring(i + 1) || a.substring(i) == b.substring(i) // substitution
            a.length > b.length -> a.substring(i + 1) == b.substring(i)
            else -> a.substring(i) == b.substring(i + 1)
        }
    }
}

object AbbrGame {
    const val ROUND = 10
    const val FIELD_POINTS = 1.0

    /** The two classes: 1 = the abbreviation decks, 2 = the acronyms of the dictionary (see 10.1). */
    private fun variants(s: String) = (listOf(s) + s.split(" / ")).map(String::trim).filter(String::isNotEmpty).distinct()

    fun question(c: Flashcard, cls: Int): AbbrQuestion {
        val e = requireNotNull(c.expansion) { "card without expansion" }
        val word = c.word.removeSuffix("*")
        // Only what the player can have learned in the app: the card shows the word, the translation and a note in brackets.
        // The translation of the card comes first (it is shown when the answer is wrong); the other spellings are accepted too.
        val all = variants(c.def) + variants(e.ru) + variants(e.shortRu.orEmpty())
        val russian = all.map(AbbrCheck::plain).filter { it.isNotEmpty() }.distinct().ifEmpty { all.distinct() } // nothing in brackets: that is not asked and not shown
        return if (cls == 1) {
            val translation = AbbrField("abbr_field_translation", AbbrFieldKind.TRANSLATION, russian, all.first())
            AbbrQuestion(e.native, c.wordPart, listOf(AbbrField("abbr_field_abbreviation", AbbrFieldKind.ABBREVIATION, listOf(word)), translation))
        } else {
            val translation = AbbrField("abbr_field_translation", AbbrFieldKind.TRANSLATION, (russian + AbbrCheck.translit(word)).distinct(), all.first())
            AbbrQuestion(word, c.wordPart, listOf(translation))
        }
    }

    /** The cards that may be asked: with an expansion, class 1 only up to the open [step]; the same word and name once. */
    fun pool(cards: List<Flashcard>, cls: Int, step: Int): List<Flashcard> =
        cards.filter { it.expansion != null && (cls == 2 || it.acronym <= step) }
            .distinctBy { it.word.removeSuffix("*").lowercase() to it.expansion!!.native }

    fun playable(pool: List<Flashcard>): Boolean = pool.size >= ROUND

    /** A round: a random sample of the WHOLE pool (not the cards seen in the training first: they come in the order of their rank). */
    fun round(pool: List<Flashcard>, cls: Int, random: Random = Random): List<AbbrQuestion> =
        pool.shuffled(random).take(ROUND).map { oneField(question(it, cls), random) }

    /** The screen is tight: each question asks ONE field, drawn at random (abbreviation or translation); class 2 has one field anyway. */
    fun oneField(q: AbbrQuestion, random: Random = Random) = AbbrQuestion(q.shown, q.note, listOf(q.fields.random(random)))
}

/** What the hint of a field says: [letters] in all, [words] words, [start] the first letters (level 2 only). */
class AbbrHint(val level: Int, val letters: Int, val words: Int, val start: String)

/** The result of one question for the list at the end: [score] is after the hints, [hints] and [grade] explain the deductions. */
class AbbrResult(val question: AbbrQuestion, val answers: List<String>, val grades: List<AbbrGrade>, val hints: List<Int>, val scores: List<Double>, val unanswered: Boolean = false) {
    /** Right = every asked field counts (1.0 each; see [AbbrRun.submit]). */
    val correct: Boolean get() = !unanswered && scores.all { it >= AbbrGame.FIELD_POINTS }
}

class AbbrState(
    val index: Int,
    val total: Int,
    val question: AbbrQuestion?,
    val hints: List<AbbrHint?>, // per field of the question
    val finished: Boolean,
    val score: Double,
    val maxScore: Double,
    val results: List<AbbrResult>,
    val revealed: Boolean = false, // the expected answer of the current question was shown: the question counts as not answered
)

/** One run: no timer; [abort] (the app left, the screen off) ends it with 0 points. */
class AbbrRun(private val questions: List<AbbrQuestion>) {
    private var index = 0
    private var aborted = false
    private var revealed = false
    private var hintLevels = IntArray(2)
    private val results = mutableListOf<AbbrResult>()

    private fun current() = questions.getOrNull(index)

    fun state(): AbbrState {
        val q = if (aborted) null else current()
        return AbbrState(
            index, questions.size, q, q?.fields?.indices?.map { hintOf(q, it) }.orEmpty(), q == null,
            if (aborted) 0.0 else results.sumOf { it.scores.sum() }, questions.sumOf { it.fields.size } * AbbrGame.FIELD_POINTS, results.toList(), revealed && q != null,
        )
    }

    private fun hintOf(q: AbbrQuestion, field: Int): AbbrHint? {
        val level = hintLevels[field]
        if (level == 0) return null
        val words = AbbrCheck.words(q.fields[field].accepted.first())
        val letters = words.sumOf { it.length }
        val start = if (level < 2) "" else if (q.fields[field].kind == AbbrFieldKind.ABBREVIATION) words.joinToString("").take(maxOf(1, letters / 2))
        else words.joinToString(" ") { it.take(1) }
        return AbbrHint(level, letters, words.size, start)
    }

    /** The next hint of [field]: 1 = the number of letters (the answer still counts), 2 = the first letters (the answer no longer counts). */
    fun hint(field: Int) {
        if (current() != null && !aborted && !revealed && field in hintLevels.indices && hintLevels[field] < 2) hintLevels[field]++
    }

    /** The third hint: shows what was expected; the question is then not answered (no points, neither right nor wrong). */
    fun reveal() { if (current() != null && !aborted) revealed = true }

    fun submit(answers: List<String>) {
        val q = current() ?: return
        if (aborted) return
        if (revealed) {
            val zero = q.fields.map { AbbrGrade(0.0, 0, false) }
            results += AbbrResult(q, q.fields.map { "" }, zero, hintLevels.take(q.fields.size), q.fields.map { 0.0 }, unanswered = true)
            index++
            hintLevels = IntArray(2)
            revealed = false
            return
        }
        val grades = q.fields.mapIndexed { i, f ->
            val a = answers.getOrElse(i) { "" }
            if (f.kind == AbbrFieldKind.ABBREVIATION) AbbrCheck.gradeAbbreviation(a, f.accepted) else AbbrCheck.gradeText(a, f.accepted)
        }
        val hints = hintLevels.take(q.fields.size)
        // A test, not a score: a field is right (1.0) when the whole answer is right (a forgiven typo is fine) and hint 2 was not used; else 0.0.
        val scores = grades.mapIndexed { i, g -> if (g.score > 0.0 && !g.partial && hints[i] < 2) AbbrGame.FIELD_POINTS else 0.0 }
        results += AbbrResult(q, answers, grades, hints, scores)
        index++
        hintLevels = IntArray(2)
    }

    fun abort() { aborted = true }
}

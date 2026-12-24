package com.flashcards.games

import com.flashcards.data.model.Expansion
import com.flashcards.data.model.Flashcard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AbbrGameTest {
    private fun acronym(word: String, native: String, ru: String, shortRu: String? = null, weight: Double = 1.0, step: Int = 3) =
        Flashcard(word, ru, "American", 1, weight = weight, acronym = step, expansion = Expansion(native, ru, shortRu))

    @Test
    fun transliterationOfAnAcronym() {
        assertEquals(listOf("наса"), AbbrCheck.translit("NASA").map { it.lowercase() }.filter { it == "наса" })
        assertTrue("наса" in AbbrCheck.translit("NASA"))
        assertEquals(setOf("кту", "сту"), AbbrCheck.translit("CTU").toSet())
        assertTrue(AbbrCheck.translit("3M").isEmpty()) // not a plain acronym: only Short_ru can be right
        assertTrue(AbbrCheck.translit("ÖVP").isEmpty())
    }

    @Test
    fun abbreviationIgnoresCaseSpacesHyphensAndUmlautSpelling() {
        assertEquals(1.0, AbbrCheck.gradeAbbreviation("co durham", listOf("Co Durham")).score, 0.0)
        assertEquals(1.0, AbbrCheck.gradeAbbreviation("BUE", listOf("BÜ")).score, 0.0)
        assertEquals(1.0, AbbrCheck.gradeAbbreviation("ms dos", listOf("MS-DOS")).score, 0.0)
        assertEquals(0.0, AbbrCheck.gradeAbbreviation("NAS", listOf("NASA")).score, 0.0) // no typo is forgiven here
        assertEquals(0.0, AbbrCheck.gradeAbbreviation("", listOf("NASA")).score, 0.0)
    }

    @Test
    fun translationIgnoresYoBracketsAndHyphens() {
        val ok = AbbrCheck.gradeText("федеральная земля", listOf("Фёдеральная земля (Германия)"))
        assertEquals(1.0, ok.score, 0.0)
        assertFalse(ok.partial)
        assertEquals(1.0, AbbrCheck.gradeText("социал демократическая партия", listOf("Социал-демократическая партия")).score, 0.0)
    }

    @Test
    fun oneTypoIsForgivenOnlyInAWordOfSixLettersOrMore() {
        val typo = AbbrCheck.gradeText("федеральная замля", listOf("федеральная земля"))
        assertEquals(0, typo.typos) // "земля" has 5 letters: no typo allowed
        assertTrue(typo.score < 1.0)
        val long = AbbrCheck.gradeText("Бранденбрг", listOf("Бранденбург"))
        assertEquals(1, long.typos)
        assertEquals(0.75, long.score, 1e-9)
        assertEquals(0.0, AbbrCheck.gradeText("Брандемберг", listOf("Бранденбург")).score, 0.0) // two letters away is not a typo
    }

    @Test
    fun partialAnswerAndExtraWordsLowerTheScore() {
        val half = AbbrCheck.gradeText("федеральная", listOf("федеральная земля"))
        assertEquals(0.5, half.score, 1e-9)
        assertTrue(half.partial)
        assertTrue(AbbrCheck.gradeText("федеральная земля германии", listOf("федеральная земля")).score < 1.0)
        assertEquals(0.0, AbbrCheck.gradeText("", listOf("федеральная земля")).score, 0.0)
    }

    @Test
    fun anyVariantOfAnAmbiguousNameIsRight() {
        val q = AbbrGame.question(acronym("CTU", "Clinical Trial Unit / Central Thermal Unit", "подразделение клинических исследований / центральный тепловой узел"), 2)
        val translation = q.fields[0].accepted
        assertEquals(1.0, AbbrCheck.gradeText("центральный тепловой узел", translation).score, 0.0)
        assertEquals(1.0, AbbrCheck.gradeText("Подразделение клинических исследований", translation).score, 0.0)
    }

    @Test
    fun classTwoAcceptsShortRuAndTransliteration() {
        val own = AbbrGame.question(acronym("SPD", "Sozialdemokratische Partei Deutschlands", "Социал-демократическая партия Германии", "СДПГ"), 2)
        assertEquals(1, own.fields.size) // class 2 asks one thing: what the acronym means in Russian
        assertEquals(AbbrFieldKind.TRANSLATION, own.fields[0].kind)
        assertEquals(1.0, AbbrCheck.gradeText("сдпг", own.fields[0].accepted).score, 0.0) // Short_ru
        assertEquals(1.0, AbbrCheck.gradeText("Социал-демократическая партия Германии", own.fields[0].accepted).score, 0.0)
        assertEquals(1.0, AbbrCheck.gradeText("спд", own.fields[0].accepted).score, 0.0) // the transliteration stays right
        val card = Flashcard("MP", "депутат (MP)", "British", 1, acronym = 3, expansion = Expansion("Member of Parliament", "депутат парламента", null))
        val mp = AbbrGame.question(card, 2)
        assertEquals("депутат", mp.fields[0].accepted.first()) // the translation of the card comes first, without the note in brackets: that is what is typed
        assertTrue(mp.fields[0].accepted.none { "(" in it })
        assertEquals("депутат (MP)", mp.fields[0].withContext) // the context in brackets is shown only on request
        assertEquals(1.0, AbbrCheck.gradeText("депутат", mp.fields[0].accepted).score, 0.0) // the note in brackets is not asked
        val vw = AbbrGame.question(acronym("VW", "Volkswagen", "Фольксваген"), 2)
        assertEquals(1.0, AbbrCheck.gradeText("Фольксваген", vw.fields[0].accepted).score, 0.0) // what the card says
    }

    @Test
    fun classOneShowsTheFullNameAndAsksTheAbbreviation() {
        val c = Flashcard("BB", "Бранденбург (Brandenburg)", "GermanAbbr", 1, wordPart = "Bundesland", acronym = 3, expansion = Expansion("Brandenburg", "Бранденбург", null))
        val q = AbbrGame.question(c, 1)
        assertEquals("Brandenburg", q.shown)
        assertEquals("Bundesland", q.note)
        assertEquals(AbbrFieldKind.ABBREVIATION, q.fields[0].kind)
        assertEquals(listOf("BB"), q.fields[0].accepted)
        assertEquals(1.0, AbbrCheck.gradeText("бранденбург", q.fields[1].accepted).score, 0.0)
        assertEquals("Бранденбург", q.fields[1].accepted.first()) // the expected answer has no text in brackets
    }

    @Test
    fun poolFiltersByStepAndRemovesDuplicates() {
        val deck = listOf(acronym("A", "a", "а", step = 3), acronym("B", "b", "б", step = 4), acronym("C", "c", "с", step = 5), acronym("A", "a", "а", step = 3))
        assertEquals(1, AbbrGame.pool(deck, 1, 3).size)
        assertEquals(2, AbbrGame.pool(deck, 1, 4).size)
        assertEquals(3, AbbrGame.pool(deck, 2, 3).size) // class 2 ignores the step
        assertTrue(AbbrGame.pool(listOf(Flashcard("x", "y", "American", 1)), 2, 5).isEmpty()) // no expansion: not asked
    }

    @Test
    fun roundIsARandomSampleOfTheWholePool() {
        val pool = (1..30).map { acronym("W$it", "n$it", "р$it", weight = if (it <= 4) 0.8 else 1.0) }
        val round = AbbrGame.round(pool, 2, Random(1))
        assertEquals(AbbrGame.ROUND, round.size)
        assertEquals(AbbrGame.ROUND, round.map { it.shown }.distinct().size)
        val firsts = (1..40).map { AbbrGame.round(pool, 2, Random(it)).first().shown }.toSet()
        assertTrue(firsts.size > 10) // the first question is not always the same, the rank does not decide
        assertTrue((1..40).any { seed -> AbbrGame.round(pool, 2, Random(seed)).map { it.shown } != (1..10).map { "W$it" } })
        assertFalse(AbbrGame.playable(pool.take(9)))
        assertTrue(AbbrGame.playable(pool))
    }

    @Test
    fun classOneAsksOneRandomFieldPerQuestion() {
        val pool = (1..30).map { acronym("W$it", "n$it", "р$it", step = 3) }
        val kinds = (1..20).flatMap { AbbrGame.round(pool, 1, Random(it)) }.onEach { assertEquals(1, it.fields.size) }.map { it.fields[0].kind }.toSet()
        assertEquals(setOf(AbbrFieldKind.ABBREVIATION, AbbrFieldKind.TRANSLATION), kinds) // both fields come up over the game
    }

    private fun runOf(cls: Int): AbbrRun = AbbrRun(listOf(AbbrGame.question(acronym("NASA", "National Aeronautics", "Национальная аэронавтика"), cls)))

    @Test
    fun aRunScoresTwoFieldsAndEndsAfterTheLastQuestion() {
        val run = runOf(2)
        assertEquals(1.0, run.state().maxScore, 0.0)
        run.submit(listOf("Национальная аэронавтика"))
        val s = run.state()
        assertTrue(s.finished)
        assertEquals(1.0, s.score, 1e-9)
        assertEquals(1, s.results.size)
    }

    @Test
    fun hintOneKeepsTheAnswerRightHintTwoDoesNot() {
        val run = runOf(2)
        run.hint(0)
        assertEquals(23, run.state().hints[0]!!.letters)
        assertEquals(2, run.state().hints[0]!!.words)
        run.hint(0)
        assertEquals("н а", run.state().hints[0]!!.start)
        run.hint(0) // a third hint does not exist
        run.submit(listOf("Национальная аэронавтика"))
        assertEquals(0.0, run.state().score, 1e-9) // hint 2 used: not counted
        assertEquals(listOf(2), run.state().results.single().hints)
        assertFalse(run.state().results.single().correct)
        val one = runOf(2)
        one.hint(0) // hint 1 (the number of letters) is free
        one.submit(listOf("Национальная аэронавтика"))
        assertEquals(1.0, one.state().score, 1e-9)
        assertTrue(one.state().results.single().correct)
        val typo = AbbrRun(listOf(AbbrGame.question(acronym("BB", "Brandenburg", "Бранденбург"), 2)))
        typo.submit(listOf("Бранденбурк")) // one forgiven typo in a long word
        assertTrue(typo.state().results.single().correct)
        val partial = AbbrRun(listOf(AbbrGame.question(acronym("NASA", "National Aeronautics", "Национальная аэронавтика"), 2)))
        partial.submit(listOf("Национальная")) // a word is missing
        assertFalse(partial.state().results.single().correct)
    }

    @Test
    fun hintsStartOverWithTheNextQuestion() {
        val q = AbbrGame.question(acronym("NASA", "National Aeronautics", "Национальная аэронавтика"), 2)
        val run = AbbrRun(listOf(q, q))
        run.hint(0)
        run.submit(listOf(""))
        assertNull(run.state().hints[0])
        assertNotNull(run.state().question)
    }

    @Test
    fun leavingTheGameEndsItWithZeroPoints() {
        val run = AbbrRun(listOf(AbbrGame.question(acronym("NASA", "National Aeronautics", "Национальная аэронавтика"), 2)))
        run.abort()
        val s = run.state()
        assertTrue(s.finished)
        assertEquals(0.0, s.score, 0.0)
    }

    @Test
    fun theExpectedAnswerHintMakesTheQuestionNotAnswered() {
        val q = AbbrQuestion("USA", "", listOf(AbbrField("abbr_field_translation", AbbrFieldKind.TRANSLATION, listOf("США", "Соединённые Штаты Америки"))))
        val run = AbbrRun(listOf(q, q))
        run.reveal()
        assertTrue(run.state().revealed)
        run.hint(0) // no hints after the answer was shown
        assertEquals(0, run.state().hints.count { it != null })
        run.submit(listOf("США")) // whatever was typed does not count
        val r = run.state().results.single()
        assertTrue(r.unanswered)
        assertEquals(0.0, r.scores.sum(), 0.0)
        assertFalse(run.state().revealed) // the next question starts clean
        run.submit(listOf("США"))
        assertEquals(1.0, run.state().results[1].scores.sum(), 0.0)
        assertFalse(run.state().results[1].unanswered)
    }
}

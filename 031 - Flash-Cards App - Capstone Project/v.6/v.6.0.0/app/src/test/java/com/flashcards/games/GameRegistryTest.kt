package com.flashcards.games

import com.flashcards.util.PosCategories
import com.flashcards.data.model.Flashcard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The game modules: registry order and levels, the part-of-speech filter, and a run from each module. */
class GameRegistryTest {
    private val pos = PosCategories(mapOf("Noun" to setOf("noun"), "существительное" to setOf("noun"), "Verb" to setOf("verb"), "глагол" to setOf("verb")))
    private val env = GameEnv(pos) { key, language -> "$key/$language" }

    private fun card(i: Int, word: String = "w$i", wordPart: String = "Noun", defPart: String = "существительное") =
        Flashcard(word, "перевод$i", "British", i, wordPart = wordPart, defPart = defPart)

    @Test
    fun registryHasTheGamesInTheOrderOfTheirLevels() {
        assertEquals(listOf(GameKind.TRANSLATION, GameKind.PART_OF_SPEECH), GameRegistry.modules.map { it.kind })
        assertEquals(listOf(1, 10), GameRegistry.modules.map { it.unlockLevel })
        assertEquals(listOf("game_translation", "game_pos", "game_masters_word", "game_abbr"), GameCatalog.all.map { it.nameKey })
        assertNull(GameCatalog.all.last().kind) // the Master's Word is announced, not built
    }

    @Test
    fun theNewGamesJoinTheChecksFromTheirOwnLevels() {
        assertEquals(listOf("game_translation", "game_pos"), GameCatalog.examGames(34).map { it.nameKey })
        assertEquals(listOf("game_translation", "game_pos", "game_masters_word"), GameCatalog.examGames(35).map { it.nameKey })
        assertEquals(4, GameCatalog.examGames(45).size)
        assertEquals(8 to 10, GameCatalog.examNeed(GameCatalog.MASTERS_WORD, 36)) // a round of 10, 8 right
        assertEquals(9 to 10, GameCatalog.examNeed(GameCatalog.ABBR, 46))
        assertEquals(4 to 5, GameCatalog.examNeed(GameCatalog.all.first(), 12)) // a swipe game keeps the pass mark of the level
        assertEquals("game_translation", GameCatalog.examGame(1, 2).nameKey) // below level 10 only the translation game
    }

    @Test
    fun partOfSpeechAsksOnlyCardsWithOneClearCategory() {
        val cards = listOf(card(1), card(2, word = "w2*"), card(3, wordPart = "Noun", defPart = "глагол"), card(4, wordPart = "Unknown"))
        assertEquals(listOf(cards[0]), PartOfSpeechModule.askable(cards, env))
        assertEquals(cards, TranslationModule.askable(cards, env))
    }

    @Test
    fun languageOfTheGame() {
        assertEquals("de", PartOfSpeechModule.language("German"))
        assertEquals("en", PartOfSpeechModule.language("British"))
        assertNull(TranslationModule.language("German"))
    }

    @Test
    fun theResultRowKnowsWhatThePlayerSaid() {
        val cards = (1..30).map { card(it) }
        val run = TranslationModule.create(cards, cards, 5, null, "British", env)
        run.answer(true)
        run.answer(false)
        val answers = run.state().answers
        assertEquals(listOf(true, false), answers.map { it.said })
        assertEquals(answers.map { it.right }, listOf(answers[0].right, answers[1].right)) // right = the swipe was the right one
    }

    @Test
    fun aWordIsAskedOnceInARound() {
        val cards = (1..30).map { card(it, word = "w${it % 10}") } // ten words, three translations each
        assertEquals(10, TranslationModule.create(cards, cards, 20, null, "British", env).state().total)
    }

    @Test
    fun eachModuleMakesARun() {
        val cards = (1..30).map { card(it) }
        val t = TranslationModule.create(cards, cards, 10, 4, "British", env).state()
        assertEquals(GameKind.TRANSLATION, t.kind)
        assertEquals(10, t.total)
        assertEquals(4, t.passScore)
        val p = PartOfSpeechModule.create(cards, cards, 10, null, "German", env)
        assertEquals("de", p.state().language)
        p.answer(true)
        assertEquals(1, p.state().index)
        assertTrue(p.state().question != null)
    }
}

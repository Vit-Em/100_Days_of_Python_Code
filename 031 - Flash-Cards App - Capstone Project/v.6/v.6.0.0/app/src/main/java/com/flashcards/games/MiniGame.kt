package com.flashcards.games

import com.flashcards.data.model.Flashcard
import com.flashcards.util.PosCategories

/** What a game module may use from the app: the part-of-speech categories and the texts (null language = the interface language). */
class GameEnv(val pos: PosCategories, val text: (key: String, language: String?) -> String)

/** One run of a game: what the screen shows and the player's answer (swipe right = true). */
interface GameRun {
    fun state(): GameState
    fun answer(saidCorrect: Boolean)
}

/**
 * A game module. The host (FlashcardViewModel) knows only this interface and the registry: it never looks inside a game, so a new
 * game is a new object here and one line in [GameRegistry]. Modules live inside the app (decision of 07.12.2026: no loading of
 * outside code, no dynamic features). A game never touches weights, points or the daily log; only a knowledge check opens a level.
 */
interface MiniGame {
    val kind: GameKind
    val nameKey: String
    val unlockLevel: Int

    /** The cards of [cards] this game may ask. */
    fun askable(cards: List<Flashcard>, env: GameEnv): List<Flashcard> = cards

    /** The language the game is played in (null = the interface language). */
    fun language(dict: String): String? = null

    /** A run on [cards] (questions) with the traps from [window]; [passScore] is set for a knowledge check. */
    fun create(cards: List<Flashcard>, window: List<Flashcard>, length: Int, passScore: Int?, dict: String, env: GameEnv): GameRun
}

/** "Guess the translation": the card with its true or a trap translation; swipe right = correct. */
object TranslationModule : MiniGame {
    override val kind = GameKind.TRANSLATION
    override val nameKey = "game_translation"
    override val unlockLevel = 1 // easy: the exam of level 2 is already this game

    override fun create(cards: List<Flashcard>, window: List<Flashcard>, length: Int, passScore: Int?, dict: String, env: GameEnv): GameRun =
        GameSession(cards, window, length = length, passScore = passScore, kind = kind)
}

/** "Guess the part of speech": played entirely in the language of the dictionary; only cards with one unambiguous category. */
object PartOfSpeechModule : MiniGame {
    override val kind = GameKind.PART_OF_SPEECH
    override val nameKey = "game_pos"
    override val unlockLevel = 10 // medium

    override fun askable(cards: List<Flashcard>, env: GameEnv) = cards.filter { env.pos.of(it) != null }

    override fun language(dict: String) = if (dict == "German") "de" else "en"

    override fun create(cards: List<Flashcard>, window: List<Flashcard>, length: Int, passScore: Int?, dict: String, env: GameEnv): GameRun {
        val lang = language(dict)
        return GameSession(
            cards, window, length = length, passScore = passScore, kind = kind, language = lang,
            questions = PartOfSpeechGame(env.pos, { env.text("pos_$it", lang) })::question,
        )
    }
}

/** The games in the order of their levels. A new game: write a module above and add it here. */
object GameRegistry {
    val modules: List<MiniGame> = listOf(TranslationModule, PartOfSpeechModule)

    fun of(kind: GameKind): MiniGame = modules.first { it.kind == kind }
}

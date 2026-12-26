package com.flashcards.games

import com.flashcards.util.LevelSystem

/**
 * The games are rewards and exams of different difficulty: each one opens at a level (the level shown on the badge). Until
 * then its name is grey in the game list. [kind] is null for a game that is announced but not built yet.
 */
class GameInfo(val kind: GameKind?, val nameKey: String, val unlockLevel: Int, val examLevel: Int = unlockLevel, val examPass: Int? = null) {
    fun unlocked(level: Int) = level >= unlockLevel
    /** From this shown level the game may be the game of a knowledge check; [examPass] = right answers needed of a round of 10 (null = the pass mark of the level). */
    fun inExams(level: Int) = level >= examLevel
    val built: Boolean get() = kind != null
}

object GameCatalog {
    /** The built games come from the registry (MiniGame.kt); announced games follow with kind = null. */
    // Own run and screen, not swipe games: no kind. The check of the Master Word is from level 35 (8 of 10), of "What is it about?" from 45 (9 of 10).
    val MASTERS_WORD = GameInfo(null, "game_masters_word", unlockLevel = 30, examLevel = 35, examPass = 8)
    val ABBR = GameInfo(null, "game_abbr", unlockLevel = GameLevelRules.ABBREVIATIONS.firstFrom, examLevel = 45, examPass = 9)
    val all = GameRegistry.modules.map { GameInfo(it.kind, it.nameKey, it.unlockLevel) } + MASTERS_WORD + ABBR

    fun isOpen(kind: GameKind, shownLevel: Int) = all.any { it.kind == kind && it.unlocked(shownLevel) }

    /** The games a knowledge check may use at the shown level, easiest first. */
    fun examGames(shownLevel: Int): List<GameInfo> = all.filter { it.inExams(shownLevel) }

    /** The game of the check that opens [examLevel]: the open games take turns by level. */
    fun examGame(shownLevel: Int, examLevel: Int): GameInfo {
        val games = examGames(shownLevel)
        return games.getOrNull(examLevel % maxOf(games.size, 1)) ?: all.first()
    }

    /** Right answers needed and questions asked in the check of [game] that opens [examLevel]. */
    fun examNeed(game: GameInfo, examLevel: Int): Pair<Int, Int> =
        if (game.examPass != null) game.examPass to MastersWordGame.ROUND else LevelSystem.passScore(examLevel) to LevelSystem.examQuestions(examLevel)

    fun nameKey(kind: GameKind): String = all.first { it.kind == kind }.nameKey
}

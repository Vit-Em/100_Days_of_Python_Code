package com.flashcards.games

/** State of one game level for a player: LOCKED = not open yet (grey, says when it opens), ACTIVE = can be played, RETIRED = replaced by the higher level (grey). */
enum class ModeState { LOCKED, ACTIVE, RETIRED }

/**
 * The two levels of a game ("Master's Word", "Worum geht's?") follow the level of the player (the shown level of the dictionary):
 * from [firstFrom] the first level is open and the second stays inactive; from [secondFrom] both can be chosen;
 * from [onlySecondFrom] only the second is left.
 */
class GameLevels(val firstFrom: Int, val secondFrom: Int, val onlySecondFrom: Int) {
    init {
        require(firstFrom < secondFrom && secondFrom <= onlySecondFrom) { "levels must grow: $firstFrom, $secondFrom, $onlySecondFrom" }
    }

    fun first(level: Int): ModeState = when {
        level < firstFrom -> ModeState.LOCKED
        level >= onlySecondFrom -> ModeState.RETIRED
        else -> ModeState.ACTIVE
    }

    fun second(level: Int): ModeState = if (level >= secondFrom) ModeState.ACTIVE else ModeState.LOCKED

    /** The game is playable at all (some level is active). */
    fun playable(level: Int): Boolean = first(level) == ModeState.ACTIVE || second(level) == ModeState.ACTIVE
}

object GameLevelRules {
    /** Master's Word: level 1 from 30, both from 50 (user decision 15.12.2026); only level 2 from 70 (default, to be confirmed). */
    val MASTERS_WORD = GameLevels(firstFrom = 30, secondFrom = 50, onlySecondFrom = 70)

    /** "Worum geht's?": the lower level from 40, the higher from 80 (user's table of 14.12.2026); only the higher from 100 (default, to be confirmed). */
    val ABBREVIATIONS = GameLevels(firstFrom = 40, secondFrom = 80, onlySecondFrom = 100)
}

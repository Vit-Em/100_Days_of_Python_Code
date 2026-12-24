package com.flashcards.data.model

/** Full names of an acronym or abbreviation card ([native] in the language of the word, [ru] in Russian); [shortRu] null = no own Russian abbreviation. */
class Expansion(val native: String, val ru: String, val shortRu: String?)

/**
 * One card of a dictionary. [index] is its position in the packaged packs (part * PART_SIZE + line).
 * Plain class: identity equality, so a weight change doesn't make two cards "equal" or "different".
 */
class Flashcard(
    val word: String,
    val def: String,
    val sourceId: String,
    val index: Int,
    var weight: Double = 1.0,
    val wordPart: String = "", // part of speech, in the language of [word]
    val defPart: String = "",
    val acronym: Int = 0, // 0, or the step (3 = B1, 4 = B2, 5 = C1) below which the card is hidden
    val level: Int = 0, // newest white list level 1..5 = A1..C1; 0 = not in a white list
    val profane: Int = 0, // 1 = strong language (swear words, rude entries): shown only when the switch "Strong language" is on and Google Play reports an adult
    val expansion: Expansion? = null, // only acronym cards and abbreviation-deck cards that lists.csv explains (game "What is it about?")
) {
    /** Key of the saved weight: word + translation, so it survives dictionary updates ('*' may come and go). */
    val key: String get() = "${word.removeSuffix("*")}\t$def"
}

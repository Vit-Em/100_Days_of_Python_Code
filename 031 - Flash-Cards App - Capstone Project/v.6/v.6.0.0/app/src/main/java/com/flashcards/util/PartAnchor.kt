package com.flashcards.util

/**
 * Keeps the reading position after a dictionary update. The saved position is a part number, but the ranks move
 * when the dictionary changes. The first word of every old part was read from the old database ([anchors]: part -> word);
 * the new part is the one that now holds that word.
 */
object PartAnchor {
    /** How many parts after the saved one are tried when the anchor word of the saved part is gone. */
    private const val TRIES = 5

    /**
     * @param anchors first word of each old part, by part number
     * @param rankOf rank of a word in the NEW dictionary (null = the word is not there any more)
     * @return the new part, or null when no anchor was found (the caller keeps the saved number)
     */
    fun newPart(oldPart: Int, anchors: Map<Int, String>, rankOf: (String) -> Int?): Int? {
        for (p in oldPart..oldPart + TRIES) {
            val rank = anchors[p]?.let(rankOf) ?: continue
            // A later anchor sits at least one part further on: step back by the parts skipped.
            return ((rank / Constants.PART_SIZE) - (p - oldPart)).coerceAtLeast(0)
        }
        return null
    }
}

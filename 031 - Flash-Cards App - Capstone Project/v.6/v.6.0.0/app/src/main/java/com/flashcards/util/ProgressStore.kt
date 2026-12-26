package com.flashcards.util

import java.io.File

/**
 * The dynamic index of learning progress for all dictionaries ("Save learning progress").
 * Per dictionary: the current part; per answered word: its weight and how often it was seen.
 * Stored on the phone in the app's private files as lines:
 *   P<TAB>dict<TAB>part
 *   W<TAB>dict<TAB>word<TAB>translation<TAB>weight<TAB>seen      (the word key survives dictionary updates)
 *   D<TAB>yyyy-MM-dd<TAB>dict<TAB>known<TAB>unknown<TAB>mastered<TAB>sessionMs<TAB>reactionMs<TAB>reactions
 *                                    (daily log for the progress chart; session time is under dict [SESSION])
 * Mutated on the main thread only; [serialize] makes the snapshot that is written in the background.
 */
class ProgressStore(private val file: File) {

    companion object {
        const val SESSION = "Session"
    }

    class WordState(var weight: Double, var seen: Int)

    class DayScore(
        var known: Int = 0,
        var unknown: Int = 0,
        var mastered: Int = 0,
        var sessionMs: Long = 0,
        var reactionMs: Long = 0, // sum over [reactions] answers, so means can be combined
        var reactions: Int = 0,
    )

    private val parts = HashMap<String, Int>()
    private val words = HashMap<String, HashMap<String, WordState>>() // dict -> Flashcard.key
    private val days = java.util.TreeMap<String, HashMap<String, DayScore>>() // sorted by date

    fun recordDay(date: String, dict: String, known: Boolean, mastered: Boolean, reactionMs: Long? = null) {
        val score = score(date, dict)
        if (known) score.known++ else score.unknown++
        if (mastered) score.mastered++
        if (reactionMs != null) {
            score.reactionMs += reactionMs
            score.reactions++
        }
    }

    /** Session time belongs to the app, not to a language; a span over midnight is split between the days. */
    fun addSessionTime(from: Long, to: Long) {
        var start = from
        while (start < to) {
            val end = minOf(to, nextMidnight(start))
            score(dayKey(start), SESSION).sessionMs += end - start
            start = end
        }
    }

    private fun score(date: String, dict: String) = days.getOrPut(date) { HashMap() }.getOrPut(dict) { DayScore() }

    fun day(date: String, dict: String): DayScore? = days[date]?.get(dict)

    fun firstDay(): String? = if (days.isEmpty()) null else days.firstKey()

    fun part(dict: String): Int = parts[dict] ?: 0

    fun setPart(dict: String, part: Int) {
        parts[dict] = part
    }

    fun word(dict: String, key: String): WordState? = words[dict]?.get(key)

    fun hasWords(dict: String): Boolean = words[dict]?.isNotEmpty() == true

    /**
     * After a dictionary update: a saved weight whose translation was corrected moves to the new key when the word has exactly
     * one translation in the new dictionary ([translationsOf] gives them) and that key is still free. Returns the number moved.
     */
    fun remapWords(dict: String, translationsOf: (String) -> List<String>): Int {
        val map = words[dict] ?: return 0
        val moves = ArrayList<Pair<String, String>>()
        for (key in map.keys) {
            val word = key.substringBefore('\t')
            val now = translationsOf(word)
            if (now.size != 1 || key.substringAfter('\t') == now[0]) continue
            moves += key to "$word\t${now[0]}"
        }
        var moved = 0
        for ((old, new) in moves) {
            if (new in map) continue
            map[new] = map.remove(old) ?: continue
            moved++
        }
        return moved
    }

    /** Returns true if this word is answered for the first time. */
    fun record(dict: String, key: String, weight: Double): Boolean {
        val state = words.getOrPut(dict) { HashMap() }.getOrPut(key) { WordState(weight, 0) }
        state.weight = weight
        return state.seen++ == 0
    }

    /** Deletes everything in memory (statistics reset). The caller has stored a backup with [writeBackup] first. */
    fun clear() {
        parts.clear()
        words.clear()
        days.clear()
    }

    /** Blocking file IO: stores [snapshot] next to the progress file as progress.tsv.reset-<stamp>; a reset never loses data. */
    fun writeBackup(snapshot: String, stamp: String) {
        File(file.parentFile, "${file.name}.reset-$stamp").writeText(snapshot)
    }

    fun serialize(): String = freeze().serialize()

    /** The weights of one dictionary as plain arrays (a cheap copy: no string is built, no object per word). */
    private class FrozenWords(val dict: String, val keys: Array<String>, val weights: DoubleArray, val seen: IntArray)

    private class FrozenDay(val date: String, val dict: String, val score: DayScore)

    /**
     * A copy of the state that can be turned into text on ANY thread while the app goes on changing the store: only the copy runs on
     * the main thread (about a millisecond), the string work (the old 15-40 ms of save_snapshot_ms) runs where the file is written.
     */
    class Frozen internal constructor(
        private val parts: Map<String, Int>,
        private val words: List<Any>,
        private val days: List<Any>,
    ) {
        fun serialize(): String = buildString {
            parts.forEach { (dict, part) -> append("P\t").append(dict).append('\t').append(part).append('\n') }
            for (w in words) {
                w as FrozenWords
                for (i in w.keys.indices) {
                    append("W\t").append(w.dict).append('\t').append(w.keys[i]).append('\t')
                        .append(w.weights[i]).append('\t').append(w.seen[i]).append('\n')
                }
            }
            for (d in days) {
                d as FrozenDay
                val s = d.score
                append("D\t").append(d.date).append('\t').append(d.dict).append('\t')
                    .append(s.known).append('\t').append(s.unknown).append('\t').append(s.mastered).append('\t')
                    .append(s.sessionMs).append('\t').append(s.reactionMs).append('\t').append(s.reactions).append('\n')
            }
        }
    }

    fun freeze(): Frozen {
        val w = ArrayList<Any>(words.size)
        for ((dict, map) in words) {
            val keys = arrayOfNulls<String>(map.size)
            val weights = DoubleArray(map.size)
            val seen = IntArray(map.size)
            var i = 0
            for ((key, s) in map) {
                keys[i] = key
                weights[i] = s.weight
                seen[i] = s.seen
                i++
            }
            @Suppress("UNCHECKED_CAST")
            w.add(FrozenWords(dict, keys as Array<String>, weights, seen))
        }
        val d = ArrayList<Any>()
        for ((date, map) in days) for ((dict, s) in map) d.add(FrozenDay(date, dict, DayScore(s.known, s.unknown, s.mastered, s.sessionMs, s.reactionMs, s.reactions)))
        return Frozen(HashMap(parts), w, d)
    }

    /** Replaces the in-memory index with [text]; malformed lines are skipped. */
    fun parse(text: String) {
        parts.clear()
        words.clear()
        days.clear()
        text.lineSequence().forEach { line ->
            val f = line.split('\t')
            when {
                f.size == 3 && f[0] == "P" -> f[2].toIntOrNull()?.let { parts[f[1]] = it }
                // Older position-keyed lines have 5 fields and are dropped: positions don't identify words.
                f.size == 6 && f[0] == "W" -> {
                    val weight = f[4].toDoubleOrNull() ?: return@forEach
                    val seen = f[5].toIntOrNull() ?: return@forEach
                    words.getOrPut(f[1]) { HashMap() }["${f[2]}\t${f[3]}"] = WordState(weight, seen)
                }
                // 6 fields: lines written before session and reaction time were logged.
                (f.size == 6 || f.size == 9) && f[0] == "D" -> {
                    val known = f[3].toIntOrNull() ?: return@forEach
                    val unknown = f[4].toIntOrNull() ?: return@forEach
                    val mastered = f[5].toIntOrNull() ?: return@forEach
                    val day = DayScore(known, unknown, mastered)
                    if (f.size == 9) {
                        day.sessionMs = f[6].toLongOrNull() ?: return@forEach
                        day.reactionMs = f[7].toLongOrNull() ?: return@forEach
                        day.reactions = f[8].toIntOrNull() ?: return@forEach
                    }
                    days.getOrPut(f[1]) { HashMap() }[f[2]] = day
                }
            }
        }
    }

    /** Blocking file IO: call from a background dispatcher. */
    fun readFile() {
        if (file.exists()) parse(file.readText())
    }

    /** Blocking file IO: atomic write via temp file + rename, so a crash never leaves half a file. */
    fun writeFile(text: String) {
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) {
            file.delete()
            tmp.renameTo(file)
        }
    }
}

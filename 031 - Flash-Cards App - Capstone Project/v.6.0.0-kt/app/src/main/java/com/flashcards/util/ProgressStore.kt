package com.flashcards.util

import java.io.File

/**
 * The dynamic index of learning progress for all dictionaries ("Save learning progress").
 * Per dictionary: the current part; per answered word: its weight and how often it was seen.
 * Stored on the phone in the app's private files as lines:
 *   V<TAB>dictionary version the P and W lines belong to
 *   P<TAB>dict<TAB>part
 *   W<TAB>dict<TAB>index<TAB>weight<TAB>seen
 *   D<TAB>yyyy-MM-dd<TAB>dict<TAB>known<TAB>unknown<TAB>mastered   (daily log for the progress chart)
 * Mutated on the main thread only; [serialize] makes the snapshot that is written in the background.
 */
class ProgressStore(private val file: File) {

    class WordState(var weight: Double, var seen: Int)

    class DayScore(var known: Int = 0, var unknown: Int = 0, var mastered: Int = 0)

    private var version = ""
    private val parts = HashMap<String, Int>()
    private val words = HashMap<String, HashMap<Int, WordState>>()
    private val days = java.util.TreeMap<String, HashMap<String, DayScore>>() // sorted by date

    fun recordDay(date: String, dict: String, known: Boolean, mastered: Boolean) {
        val score = days.getOrPut(date) { HashMap() }.getOrPut(dict) { DayScore() }
        if (known) score.known++ else score.unknown++
        if (mastered) score.mastered++
    }

    fun day(date: String, dict: String): DayScore? = days[date]?.get(dict)

    fun firstDay(): String? = if (days.isEmpty()) null else days.firstKey()

    /** Word and pack positions of other dictionaries would point at the wrong words; the daily log stays. */
    fun useDictionaries(current: String) {
        if (version == current) return
        parts.clear()
        words.clear()
        version = current
    }

    fun part(dict: String): Int = parts[dict] ?: 0

    fun setPart(dict: String, part: Int) {
        parts[dict] = part
    }

    fun word(dict: String, index: Int): WordState? = words[dict]?.get(index)

    fun record(dict: String, index: Int, weight: Double) {
        val state = words.getOrPut(dict) { HashMap() }.getOrPut(index) { WordState(weight, 0) }
        state.weight = weight
        state.seen++
    }

    fun answeredInPart(dict: String, part: Int): Int =
        words[dict]?.keys?.count { it / Constants.PART_SIZE == part } ?: 0

    fun serialize(): String = buildString {
        append("V\t").append(version).append('\n')
        parts.forEach { (dict, part) -> append("P\t").append(dict).append('\t').append(part).append('\n') }
        words.forEach { (dict, map) ->
            map.forEach { (index, s) ->
                append("W\t").append(dict).append('\t').append(index).append('\t')
                    .append(s.weight).append('\t').append(s.seen).append('\n')
            }
        }
        days.forEach { (date, map) ->
            map.forEach { (dict, s) ->
                append("D\t").append(date).append('\t').append(dict).append('\t')
                    .append(s.known).append('\t').append(s.unknown).append('\t').append(s.mastered).append('\n')
            }
        }
    }

    /** Replaces the in-memory index with [text]; malformed lines are skipped. */
    fun parse(text: String) {
        version = ""
        parts.clear()
        words.clear()
        days.clear()
        text.lineSequence().forEach { line ->
            val f = line.split('\t')
            when {
                f.size == 2 && f[0] == "V" -> version = f[1]
                f.size == 3 && f[0] == "P" -> f[2].toIntOrNull()?.let { parts[f[1]] = it }
                f.size == 5 && f[0] == "W" -> {
                    val index = f[2].toIntOrNull() ?: return@forEach
                    val weight = f[3].toDoubleOrNull() ?: return@forEach
                    val seen = f[4].toIntOrNull() ?: return@forEach
                    words.getOrPut(f[1]) { HashMap() }[index] = WordState(weight, seen)
                }
                f.size == 6 && f[0] == "D" -> {
                    val known = f[3].toIntOrNull() ?: return@forEach
                    val unknown = f[4].toIntOrNull() ?: return@forEach
                    val mastered = f[5].toIntOrNull() ?: return@forEach
                    days.getOrPut(f[1]) { HashMap() }[f[2]] = DayScore(known, unknown, mastered)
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

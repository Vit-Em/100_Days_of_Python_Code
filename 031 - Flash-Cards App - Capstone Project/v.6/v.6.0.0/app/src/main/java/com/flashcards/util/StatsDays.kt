package com.flashcards.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Day keys "yyyy-MM-dd" (sortable). SimpleDateFormat/Calendar because java.time needs API 26 (minSdk is 24).
private fun dayFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

fun dayKey(time: Long = System.currentTimeMillis()): String = dayFormat().format(Date(time))

/** Start of the calendar day after [time] (local time, DST-safe). */
fun nextMidnight(time: Long): Long = Calendar.getInstance().apply {
    timeInMillis = time
    add(Calendar.DAY_OF_YEAR, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

/** The last [count] calendar days ending today, oldest first. */
fun lastDays(count: Int, now: Long = System.currentTimeMillis()): List<String> {
    val c = Calendar.getInstance().apply {
        timeInMillis = now
        add(Calendar.DAY_OF_YEAR, -(count - 1))
    }
    val f = dayFormat()
    return List(count) { f.format(c.time).also { c.add(Calendar.DAY_OF_YEAR, 1) } }
}

/** Every calendar day from [first] up to today (DST-safe: steps by calendar day); 7 days if no history. */
fun daysSince(first: String?, now: Long = System.currentTimeMillis()): List<String> {
    val f = dayFormat()
    val start = first?.let { runCatching { f.parse(it) }.getOrNull() } ?: return lastDays(7, now)
    val today = f.format(Date(now))
    val c = Calendar.getInstance().apply { time = start }
    val result = mutableListOf<String>()
    while (result.size < 3650) {
        val key = f.format(c.time)
        result += key
        if (key >= today) break
        c.add(Calendar.DAY_OF_YEAR, 1)
    }
    return result
}

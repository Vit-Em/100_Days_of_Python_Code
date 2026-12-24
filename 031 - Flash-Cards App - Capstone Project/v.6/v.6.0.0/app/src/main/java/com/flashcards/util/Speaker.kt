package com.flashcards.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Speaks one foreign word per tap (no continuous mode) with the phone's own speech engine, nothing is generated or stored.
 * Offline voices only: a voice that needs the network is never used, so the app needs no INTERNET permission. The voice is the
 * one chosen on the voice screen, else the best offline voice of the language. The engine starts at the first use; [shutdown]
 * frees it when the screen is left. [onMissing] is called when there is no offline voice for the language.
 */
class Speaker(context: Context, private val onMissing: () -> Unit) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ready = false
    private val whenReady = ArrayList<() -> Unit>()

    /** Runs [block] as soon as the engine is ready (at once if it is). */
    private fun ensure(block: () -> Unit) {
        if (ready) {
            block()
            return
        }
        whenReady.add(block)
        if (tts == null) {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ready = true
                    whenReady.toList().forEach { it() }
                } else {
                    onMissing()
                }
                whenReady.clear()
            }
        }
    }

    /** The offline voices of [locale]'s language (names), best match first; empty if there is none. */
    fun voices(locale: Locale, onResult: (List<String>) -> Unit) = ensure { onResult(offlineVoices(locale).map { it.name }) }

    private fun offlineVoices(locale: Locale) = try {
        tts?.voices.orEmpty()
            .filter { it.locale.language == locale.language && !it.isNetworkConnectionRequired }
            .sortedWith(compareByDescending<android.speech.tts.Voice> { it.locale == locale }.thenBy { it.name })
    } catch (e: Exception) {
        emptyList() // some engines fail to list their voices: same as "no voice"
    }

    /** Speaks [text] with the voice called [voiceName] (null or unknown = the best offline voice of [locale]). */
    fun speak(text: String, locale: Locale, voiceName: String? = null) = ensure {
        val voices = offlineVoices(locale)
        val voice = voices.firstOrNull { it.name == voiceName } ?: voices.firstOrNull()
        val engine = tts
        if (voice == null || engine == null) {
            onMissing()
        } else {
            engine.voice = voice
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "word")
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
        whenReady.clear()
    }

    companion object {
        /** Language of the words of a dictionary (the foreign side of its cards). */
        fun localeOf(dict: String): Locale = when (Constants.baseDict(dict)) {
            "German" -> Locale.GERMAN
            "British" -> Locale.UK
            else -> Locale.US
        }
    }
}

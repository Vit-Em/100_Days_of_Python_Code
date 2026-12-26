package com.flashcards.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** The age category of the user. Only ADULT opens the switch "Strong language"; the other values keep it locked. */
enum class AgeCheckResult { ADULT, NOT_ADULT, NOT_SHARED, ERROR }

/** Texts of the confirmation dialog, in the language chosen in the app. */
class AgeTexts(val title: String, val message: String, val yes: String, val no: String)

/**
 * The switch "Strong language" opens after the user declares that they are 18 or older. Nothing is verified or sent anywhere:
 * the app has no network and no Google library (Play Age Signals is non-free and blocks F-Droid). The declaration stays on the phone.
 */
object AgeCheck {
    private const val FILE = "age_declaration"
    private const val KEY = "adult"

    /** The answer of the dialog: true = 18 or older, false = no, null = dialog dismissed (nothing declared). */
    fun resultOf(declaredAdult: Boolean?): AgeCheckResult = when (declaredAdult) {
        true -> AgeCheckResult.ADULT
        false -> AgeCheckResult.NOT_ADULT
        null -> AgeCheckResult.NOT_SHARED
    }

    /** Calls [onResult] on the main thread with the category and a short technical reason; every failure is an [AgeCheckResult], nothing is thrown. */
    fun check(activity: Activity, texts: AgeTexts, onResult: (AgeCheckResult, String) -> Unit) {
        try {
            val prefs = activity.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            if (prefs.getBoolean(KEY, false)) {
                onResult(AgeCheckResult.ADULT, "declared earlier")
                return
            }
            MaterialAlertDialogBuilder(activity)
                .setTitle(texts.title)
                .setMessage(texts.message)
                .setPositiveButton(texts.yes) { _, _ ->
                    prefs.edit().putBoolean(KEY, true).apply()
                    onResult(resultOf(true), "declared")
                }
                .setNegativeButton(texts.no) { _, _ -> onResult(resultOf(false), "declared under 18") }
                .setOnCancelListener { onResult(resultOf(null), "dialog dismissed") }
                .show()
        } catch (e: Exception) {
            onResult(AgeCheckResult.ERROR, "exception: $e")
        }
    }
}

/** The activity behind a (possibly wrapped) context, or null. */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

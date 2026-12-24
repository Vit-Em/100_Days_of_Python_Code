package com.flashcards.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.play.agesignals.AgeSignalsAccessRequest
import com.google.android.play.agesignals.AgeSignalsManagerFactory
import com.google.android.play.agesignals.AgeSignalsRequest
import com.google.android.play.agesignals.model.AgeSignalsStatus

/** What Google Play said about the age of the user (plan A31). Nothing but this category is kept, and only in memory. */
enum class AgeCheckResult { ADULT, NOT_ADULT, NOT_SHARED, VERIFICATION_REQUIRED, ERROR }

/**
 * The switch "Strong language" opens only for a user whom Google Play reports as 18 or older (Play Age Signals API, beta).
 * The age is used for nothing else (policy of the API): no storing, no logging of the range, no analytics.
 */
object AgeCheck {
    const val ADULT_FROM = 18

    /** The age range reaches 18+: [ageLower] is the lower bound of the range Play reports (null = not shared). */
    fun isAdult(ageLower: Int?): Boolean = ageLower != null && ageLower >= ADULT_FROM

    /** Asks Play (it may show its own consent prompt) and calls [onResult] on the main thread with the category and a short technical reason (never the age); every failure is an [AgeCheckResult], nothing is thrown. */
    fun check(activity: Activity, onResult: (AgeCheckResult, String) -> Unit) {
        try {
            val manager = AgeSignalsManagerFactory.create(activity.applicationContext)
            manager.requestAgeSignalsAccess(AgeSignalsAccessRequest.builder().setActivity(activity).build())
                .addOnSuccessListener { access ->
                    when (access.ageSignalsStatus()) {
                        AgeSignalsStatus.SHARED ->
                            manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                                .addOnSuccessListener { r -> onResult(if (isAdult(r.ageLower())) AgeCheckResult.ADULT else AgeCheckResult.NOT_ADULT, "checked") }
                                .addOnFailureListener { onResult(AgeCheckResult.ERROR, "check failed: $it") }
                        AgeSignalsStatus.VERIFICATION_REQUIRED -> onResult(AgeCheckResult.VERIFICATION_REQUIRED, "verification required")
                        else -> onResult(AgeCheckResult.NOT_SHARED, "not shared")
                    }
                }
                .addOnFailureListener { onResult(AgeCheckResult.ERROR, "access failed: $it") }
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

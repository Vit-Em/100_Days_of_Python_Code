package com.flashcards.util

/** Texts of the About window built from the strings of locales.json; pure functions, so a test can check them. */
object AboutText {
    fun version(template: String, versionName: String, versionCode: Long): String =
        template.replace("{version}", versionName).replace("{code}", versionCode.toString())

    fun database(template: String, dbVersion: Int): String = template.replace("{db}", dbVersion.toString())

    fun author(template: String, name: String): String = template.replace("{name}", name)

    /** Subject of the e-mail: only the version of the app, nothing about the device. */
    fun mailSubject(versionName: String, versionCode: Long): String = "FlashCards $versionName ($versionCode)"
}

package com.flashcards.games

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The games depend only on the shared objects (data.model, util): never on the screens or the ViewModel (OOP rule of materials/games_rules.md, 8.0). */
class GamesArchitectureTest {
    @Test
    fun gamesDoNotImportScreensOrTheViewModel() {
        val dir = File("src/main/java/com/flashcards/games")
        val files = dir.listFiles { f -> f.extension == "kt" }.orEmpty()
        assertTrue("no game files found in ${dir.absolutePath}", files.isNotEmpty())
        val bad = files.flatMap { f ->
            f.readLines().filter { it.startsWith("import ") && (".ui." in it || "ViewModel" in it || "androidx.compose" in it) }.map { "${f.name}: $it" }
        }
        assertTrue("forbidden imports: $bad", bad.isEmpty())
    }
}

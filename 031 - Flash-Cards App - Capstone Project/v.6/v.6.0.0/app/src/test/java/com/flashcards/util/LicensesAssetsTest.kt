package com.flashcards.util

import com.flashcards.ui.composables.LICENSE_FILES
import com.flashcards.ui.composables.paragraphs
import java.io.File
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/** The Licences window shows copies of the project files; the copies must stay equal to the originals (the unit tests run in app/). */
class LicensesAssetsTest {
    private val assets = File("src/main/assets/licenses")

    @Test
    fun noticeCopyEqualsProjectNotice() {
        assertEquals(File("../NOTICE").readText(), File(assets, "NOTICE.txt").readText())
    }

    @Test
    fun licenceCopiesEqualSpdxTexts() {
        LICENSE_FILES.filter { it != "NOTICE.txt" }.forEach { name ->
            assertEquals(File("../LICENSES/$name").readText(), File(assets, name).readText())
        }
    }

    @Test
    fun everyListedFileIsReadable() {
        LICENSE_FILES.forEach { assertTrue(it, paragraphs(File(assets, it).readText()).isNotEmpty()) }
    }

    @Test
    fun paragraphsSplitOnBlankLines() {
        assertEquals(listOf("a\nb", "c"), paragraphs("a\nb\n\n \n c \n"))
    }
}

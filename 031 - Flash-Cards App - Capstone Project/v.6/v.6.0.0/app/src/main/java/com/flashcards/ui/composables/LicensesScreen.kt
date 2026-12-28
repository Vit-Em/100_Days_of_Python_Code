package com.flashcards.ui.composables

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.util.LocalizationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Texts shown on the Sources and licences screen: file names in assets/licenses/ (NOTICE.txt is a copy of the NOTICE of the project, see LicensesAssetsTest). */
val LICENSE_FILES = listOf("NOTICE.txt", "MIT.txt", "CC-BY-SA-4.0.txt", "Apache-2.0.txt", "OFL-1.1.txt")

/** Splits a text into paragraphs (blank line = border) so that the LazyColumn composes only what is visible. */
internal fun paragraphs(text: String): List<String> =
    text.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }

/**
 * "Sources and licences" screen: the summary of the sources (help_sources), the NOTICE and the full licence texts.
 * It fills the settings drawer like the Help does (opened from the Help, OK goes back to it).
 */
@Composable
fun ColumnScope.licensesScreen(loc: LocalizationManager, onClose: () -> Unit) {
    val context = LocalContext.current
    val items by produceState(emptyList<Pair<Boolean, String>>()) {
        value = withContext(Dispatchers.IO) {
            LICENSE_FILES.flatMap { name ->
                val body = context.assets.open("licenses/$name").bufferedReader().use { it.readText() }
                listOf(true to name.removeSuffix(".txt")) + paragraphs(body).map { false to it }
            }
        }
    }
    Text(loc.getString("licenses_title"), fontSize = 20.sp, fontWeight = FontWeight.Bold)
    LazyColumn(Modifier.weight(1f).padding(vertical = 8.dp)) {
        item { Text(loc.getString("help_sources"), fontSize = 14.sp) }
        items(items) { (isHeading, text) ->
            Text(
                text,
                fontSize = if (isHeading) 16.sp else 12.sp,
                fontWeight = if (isHeading) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(top = if (isHeading) 16.dp else 4.dp),
            )
        }
    }
    okButton(loc.getString("btn_ok"), onClose)
}

package com.flashcards.ui.composables

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.Speaker

/**
 * The voice choice, shown INSIDE the settings menu (same width, like the help text): for each dictionary the offline voices of its
 * language; a tap chooses the voice and says a sample word with it. "Automatic" = the best offline voice. OK at the bottom closes it.
 */
@Composable
fun voiceScreen(viewModel: FlashcardViewModel, onClose: () -> Unit) {
    val prefs by viewModel.userPreferences.collectAsState()
    val loc = viewModel.localizationManager
    val context = LocalContext.current
    val speaker = remember { Speaker(context) { Toast.makeText(context, loc.getString("tts_missing"), Toast.LENGTH_LONG).show() } }
    DisposableEffect(speaker) { onDispose { speaker.shutdown() } }
    val sections = listOf(
        Triple("German", "dict_de", "Guten Tag"),
        Triple("British", "dict_gb", "Good morning"),
        Triple("American", "dict_us", "Good morning"),
    )
    Column(modifier = Modifier.fillMaxSize()) {
        Text(loc.getString("voice_title"), fontSize = 24.sp)
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sections.forEach { (dict, nameKey, sample) ->
                val locale = Speaker.localeOf(dict)
                var names by remember(dict) { mutableStateOf<List<String>?>(null) }
                LaunchedEffect(dict) { speaker.voices(locale) { names = it } }
                val chosen = prefs.voices[dict].orEmpty()
                Text(
                    loc.getString(nameKey),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 12.dp),
                )
                val list = names
                when {
                    list == null -> Unit // the engine is still starting
                    list.isEmpty() -> Text(loc.getString("tts_missing"), fontSize = 14.sp)
                    else -> (listOf("") + list).forEach { name ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .selectable(selected = chosen == name, role = Role.RadioButton) {
                                    viewModel.updateVoice(dict, name)
                                    speaker.speak(sample, locale, name.ifEmpty { null })
                                },
                        ) {
                            RadioButton(selected = chosen == name, onClick = null)
                            Text(name.ifEmpty { loc.getString("voice_auto") }, modifier = Modifier.padding(start = 12.dp))
                        }
                    }
                }
            }
        }
        okButton(loc.getString("btn_ok"), onClose)
    }
}

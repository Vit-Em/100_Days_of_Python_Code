package com.flashcards.ui.composables

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.pm.PackageInfoCompat
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.AboutText
import com.flashcards.util.Constants
import com.flashcards.util.DictionaryCounts
import com.flashcards.util.DictionaryIntegrity
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LocalizationManager
import kotlinx.coroutines.launch

/**
 * "About" window (plan 34): version, version of the dictionaries, number of cards, author, contact e-mail, a button to the Help.
 * It is called from the app title and from the settings drawer; OK, Back and a tap outside all mean [onDismiss].
 */
@Composable
fun aboutDialog(viewModel: FlashcardViewModel, onOpenHelp: () -> Unit, onDismiss: () -> Unit) {
    val loc = viewModel.localizationManager
    val context = LocalContext.current
    val info = remember { context.packageManager.getPackageInfo(context.packageName, 0) }
    val versionName = info.versionName.orEmpty()
    val versionCode = PackageInfoCompat.getLongVersionCode(info)
    val counts by produceState<Map<Int, DictionaryCounts>?>(null) { value = viewModel.dictionaryCounts() }
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var verdict by remember { mutableStateOf<DictionaryIntegrity.Status?>(null) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
          Box {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(loc.getString("about_app_title"), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(AboutText.version(loc.getString("about_app_version"), versionName, versionCode), fontSize = 15.sp)
                Text(AboutText.database(loc.getString("about_app_db"), DictionaryLoader.DB_VERSION), fontSize = 15.sp)
                Text(loc.withDictionaryNumbers(loc.getString("about_app_cards"), counts), fontSize = 15.sp, textAlign = TextAlign.Center)
                Text(AboutText.author(loc.getString("about_app_author"), loc.getString("about_app_name")), fontSize = 15.sp, textAlign = TextAlign.Center)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(loc.getString("about_app_contact"), fontSize = 15.sp)
                    Text(
                        text = Constants.CONTACT_EMAIL,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .heightIn(min = 48.dp) // touch target
                            .clickable(role = Role.Button) { sendMail(context, loc, versionName, versionCode) }
                            .wrapContentHeight(Alignment.CenterVertically),
                    )
                }
                TextButton(onClick = { onDismiss(); onOpenHelp() }) {
                    Text(loc.getString("about_app_help"), fontSize = 15.sp)
                }
                TextButton(enabled = !checking, onClick = {
                    checking = true
                    scope.launch { verdict = viewModel.verifyDictionary(); checking = false }
                }) {
                    Text(loc.getString("about_app_verify"), fontSize = 15.sp)
                }
                verdict?.let { VerdictText(it == DictionaryIntegrity.Status.SIGNED, loc) }
                okButton(loc.getString("btn_ok"), onDismiss)
            }
            if (checking) { // the wheel over the dialog; the pointer input swallows taps while the check runs
                Box(
                    Modifier.matchParentSize().background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)).pointerInput(Unit) {},
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }
            }
          }
        }
    }
}

/** Green "signed" or red "unsigned" (a file whose hash or signature does not fit is shown as unsigned too). */
@Composable
private fun VerdictText(signed: Boolean, loc: LocalizationManager) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val green = if (dark) Color(0xFF66BB6A) else Color(0xFF2E7D32)
    Text(
        text = loc.getString(if (signed) "about_app_signed" else "about_app_unsigned"),
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = if (signed) green else MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
    )
}

/** Opens the mail app with the address and the version as subject; without a mail app the address is copied. */
private fun sendMail(context: Context, loc: LocalizationManager, versionName: String, versionCode: Long) {
    val uri = Uri.parse("mailto:${Constants.CONTACT_EMAIL}?subject=" + Uri.encode(AboutText.mailSubject(versionName, versionCode)))
    try {
        context.startActivity(Intent(Intent.ACTION_SENDTO, uri))
    } catch (e: ActivityNotFoundException) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("e-mail", Constants.CONTACT_EMAIL))
        Toast.makeText(context, loc.getString("about_app_nomail"), Toast.LENGTH_LONG).show()
    }
}

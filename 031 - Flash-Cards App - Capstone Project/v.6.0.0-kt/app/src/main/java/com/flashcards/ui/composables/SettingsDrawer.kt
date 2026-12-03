package com.flashcards.ui.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.ui.viewmodel.FlashcardViewModel

@Composable
fun settingsDrawerContent(
    viewModel: FlashcardViewModel,
    isHelpMode: Boolean,
    onClose: () -> Unit,
    onSwitchMode: (Boolean) -> Unit,
) {
    val userPreferences by viewModel.userPreferences.collectAsState()
    val loc = viewModel.localizationManager
    val sectionColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

    AnimatedContent(
        targetState = isHelpMode,
        transitionSpec = {
            if (targetState) {
                slideInHorizontally { width -> width } togetherWith slideOutHorizontally { width -> -width }
            } else {
                slideInHorizontally { width -> -width } togetherWith slideOutHorizontally { width -> width }
            }.using(SizeTransform(clip = false))
        },
        label = "SettingsHelpAnimation",
    ) { helpMode ->
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(16.dp),
        ) {
            if (helpMode) {
                Text(
                    text = loc.getString("about_text"),
                    fontSize = 14.sp,
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                )
                okButton(loc.getString("btn_ok")) { onSwitchMode(false) }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = loc.getString("about_title"),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(role = Role.Button) { onSwitchMode(true) },
                        )

                        Text(loc.getString("lang_label"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = sectionColor)
                        languageLink(loc.getString("lang_en"), userPreferences.language == "en") { viewModel.updateLanguage("en") }
                        languageLink(loc.getString("lang_de"), userPreferences.language == "de") { viewModel.updateLanguage("de") }
                        languageLink(loc.getString("lang_ru"), userPreferences.language == "ru") { viewModel.updateLanguage("ru") }
                    }

                    HorizontalDivider()

                    Text(loc.getString("app_settings_section"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = sectionColor)

                    settingItem(loc.getString("theme_dark"), userPreferences.theme == "Dark") {
                        viewModel.updateTheme(if (it) "Dark" else "Light")
                    }
                    settingItem(loc.getString("foreign_first_label"), userPreferences.foreignFirst) {
                        viewModel.updateForeignFirst(it)
                    }
                    settingItem(loc.getString("save_progress"), userPreferences.saveProgress) {
                        viewModel.updateSaveProgress(it)
                    }
                    settingItem(loc.getString("weighted_selection"), userPreferences.weightedRandom) {
                        viewModel.updateWeightedRandom(it)
                    }
                    settingItem(loc.getString("challenge_timer"), userPreferences.challengeTimer) {
                        viewModel.updateChallengeTimer(it)
                    }
                    settingItem(loc.getString("auto_flip"), userPreferences.autoFlip) {
                        viewModel.updateAutoFlip(it)
                    }

                    Column {
                        Text(text = loc.getString("flip_rate"))
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                            Slider(
                                value = userPreferences.flipRate.toFloat(),
                                onValueChange = { viewModel.updateFlipRate(it.toInt()) },
                                valueRange = 1f..10f,
                                steps = 8,
                            )
                            Text(
                                text = "${userPreferences.flipRate}s",
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 32.dp),
                            )
                        }
                    }
                }

                okButton(loc.getString("btn_ok"), onClose)
            }
        }
    }
}

@Composable
private fun okButton(label: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onClick) {
            Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun settingItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
fun languageLink(lang: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = lang,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        fontSize = 16.sp,
        modifier = Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    )
}

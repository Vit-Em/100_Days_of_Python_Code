package com.flashcards.ui.composables

import com.flashcards.games.GameCatalog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Abc
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.AgeCheckResult
import com.flashcards.util.DictionaryCounts
import com.flashcards.util.LevelSystem
import com.flashcards.util.Metrics
import com.flashcards.util.findActivity
import kotlinx.coroutines.delay

@Composable
fun settingsDrawerContent(
    viewModel: FlashcardViewModel,
    isHelpMode: Boolean,
    onClose: () -> Unit,
    onSwitchMode: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
) {
    val userPreferences by viewModel.userPreferences.collectAsState()
    val loc = viewModel.localizationManager
    val sectionColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    var showVoices by rememberSaveable { mutableStateOf(false) }
    var showLicenses by rememberSaveable { mutableStateOf(false) }

    // Reset of the statistics needs two deliberate confirmations: 0 = closed, 1 = what will be deleted, 2 = the final question.
    var resetStep by rememberSaveable { mutableIntStateOf(0) }
    if (resetStep == 1) {
        AlertDialog(
            onDismissRequest = { resetStep = 0 },
            title = { Text(loc.getString("reset_stats")) },
            text = { Text(loc.getString("reset_info")) },
            dismissButton = { TextButton(onClick = { resetStep = 0 }) { Text(loc.getString("btn_cancel")) } },
            confirmButton = { TextButton(onClick = { resetStep = 2 }) { Text(loc.getString("reset_continue")) } },
        )
    }
    if (resetStep == 2) {
        var seconds by remember { mutableIntStateOf(3) } // the deleting button wakes up after 3 s: no accidental double tap
        LaunchedEffect(Unit) {
            while (seconds > 0) {
                delay(1000)
                seconds--
            }
        }
        AlertDialog(
            onDismissRequest = { resetStep = 0 },
            title = { Text(loc.getString("reset_question"), fontWeight = FontWeight.Bold) },
            dismissButton = { TextButton(onClick = { resetStep = 0 }) { Text(loc.getString("btn_cancel")) } },
            confirmButton = {
                TextButton(
                    enabled = seconds == 0,
                    onClick = {
                        resetStep = 0
                        viewModel.resetStatistics()
                    },
                ) {
                    val label = loc.getString("reset_delete")
                    Text(if (seconds > 0) "$label ($seconds)" else label, color = MaterialTheme.colorScheme.error)
                }
            },
        )
    }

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
            if (helpMode && showLicenses) {
                licensesScreen(loc) { showLicenses = false } // sources and licences: a screen of its own, same size as the Help
            } else if (helpMode) {
                LaunchedEffect(Unit) { Metrics.log("help_shown", 1) } // diagnostic: help bug, remove when fixed
                val counts by produceState<Map<Int, DictionaryCounts>?>(null) { value = viewModel.dictionaryCounts() } // numbers of the installed database
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Text(text = loc.withDictionaryNumbers(loc.getString("about_text"), counts), fontSize = 14.sp)
                    // The games: the same texts as the Rules window of the game list (written once in locales.json).
                    Text(loc.getString("help_games_title"), fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp))
                    GameCatalog.all.forEach { game ->
                        Text(loc.getString(game.nameKey), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        Text(loc.getString("rules_" + game.nameKey), fontSize = 14.sp)
                    }
                    Text(loc.getString("rules_end"), fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                    TextButton(onClick = { showLicenses = true }) { Text(loc.getString("licenses_open"), fontSize = 14.sp) } // sources and licences: always the last chapter
                }
                okButton(loc.getString("btn_ok")) { onSwitchMode(false) }
            } else if (showVoices) {
                voiceScreen(viewModel) { showVoices = false } // inside the menu, same width, OK at the bottom
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp), // compact: the menu should fit without scrolling (the scroll stays only as a safety net)
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(loc.getString("lang_label"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = sectionColor)
                    // One pill with three choices (as in the mock-up): the chosen language is filled.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50)),
                    ) {
                        languageSegment(Modifier.weight(1f), loc.getString("lang_en"), userPreferences.language == "en") { viewModel.updateLanguage("en") }
                        languageSegment(Modifier.weight(1f), loc.getString("lang_de"), userPreferences.language == "de") { viewModel.updateLanguage("de") }
                        languageSegment(Modifier.weight(1f), loc.getString("lang_ru"), userPreferences.language == "ru") { viewModel.updateLanguage("ru") }
                    }

                    Text(loc.getString("app_settings_section"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = sectionColor)

                    settingItem(Icons.Outlined.DarkMode, loc.getString("theme_dark"), userPreferences.theme == "Dark") {
                        viewModel.updateTheme(if (it) "Dark" else "Light")
                    }
                    settingItem(Icons.AutoMirrored.Outlined.MenuBook, loc.getString("foreign_first_label"), userPreferences.foreignFirst) {
                        viewModel.updateForeignFirst(it)
                    }
                    settingItem(Icons.Outlined.SaveAlt, loc.getString("save_progress"), userPreferences.saveProgress) {
                        viewModel.updateSaveProgress(it)
                    }
                    settingItem(Icons.Outlined.Balance, loc.getString("weighted_selection"), userPreferences.weightedRandom) { // scales
                        viewModel.updateWeightedRandom(it)
                    }
                    settingItem(Icons.Outlined.Timer, loc.getString("challenge_timer"), userPreferences.challengeTimer) {
                        viewModel.updateChallengeTimer(it)
                    }
                    settingItem(Icons.Outlined.Vibration, loc.getString("haptics"), userPreferences.haptics) {
                        viewModel.updateHaptics(it)
                    }

                    // Acronyms / abbreviations: an ordinary switch from level 1; each card opens at its own CEFR step (card.acronym).
                    settingItem(Icons.Outlined.Abc, loc.getString("abbreviations"), userPreferences.abbreviations) {
                        viewModel.updateAbbreviations(it)
                    }

                    // Strong language (plan A31): off and locked until the user declares 18+ in a dialog (AgeCheck: asked once, the answer stays on the phone); the choice of the switch is kept.
                    val age by viewModel.ageState.collectAsState()
                    val ageBusy by viewModel.ageBusy.collectAsState()
                    val adult = age == AgeCheckResult.ADULT
                    val ageActivity = LocalContext.current.findActivity()
                    // One line BEFORE the switch (the menu must not grow): the state of the declaration and a small "Confirm" button.
                    if (!adult) {
                        val note = when (age) {
                            AgeCheckResult.NOT_ADULT -> "profanity_not_adult"
                            AgeCheckResult.NOT_SHARED -> "profanity_not_shared"
                            AgeCheckResult.ERROR -> "profanity_error"
                            else -> "profanity_locked"
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                loc.getString(if (ageBusy) "profanity_checking" else note), fontSize = 12.sp, color = sectionColor,
                                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { ageActivity?.let { viewModel.checkAge(it) } }, enabled = !ageBusy) {
                                Text(loc.getString("profanity_check_short"), fontSize = 12.sp)
                            }
                        }
                    }
                    settingItem(Icons.Outlined.Warning, loc.getString("profanity"), adult && userPreferences.profanity, enabled = adult) {
                        viewModel.updateProfanity(it)
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Autorenew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(text = loc.getString("flip_rate"), modifier = Modifier.weight(1f).padding(start = 16.dp))
                            Text(text = if (userPreferences.autoFlip) "${userPreferences.flipRate} ${loc.getString("unit_s")}" else "0", fontSize = 12.sp)
                        }
                        Slider(
                            // One control: 0 = auto-flip off, 1..10 = seconds per card.
                            value = if (userPreferences.autoFlip) userPreferences.flipRate.toFloat() else 0f,
                            onValueChange = {
                                val seconds = it.toInt()
                                if (seconds == 0) {
                                    if (userPreferences.autoFlip) viewModel.updateAutoFlip(false)
                                } else {
                                    viewModel.updateFlipRate(seconds)
                                    if (!userPreferences.autoFlip) viewModel.updateAutoFlip(true)
                                }
                            },
                            valueRange = 0f..10f,
                            steps = 9,
                        )
                    }

                    // Debug builds only: set the points to the next level to try its exam at once.
                    val debuggable = (LocalContext.current.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
                    if (debuggable) {
                        Text(
                            text = "[debug] Fill the level",
                            fontSize = 14.sp,
                            color = sectionColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .clickable(role = Role.Button) { viewModel.debugFillLevel() }
                                .wrapContentHeight(Alignment.CenterVertically),
                        )
                        Text(
                            text = "[debug] Ready for games",
                            fontSize = 14.sp,
                            color = sectionColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .clickable(role = Role.Button) { viewModel.debugReadyForGames() }
                                .wrapContentHeight(Alignment.CenterVertically),
                        )

                        listOf("adult" to AgeCheckResult.ADULT, "under 18" to AgeCheckResult.NOT_ADULT, "not shared" to AgeCheckResult.NOT_SHARED, "reset" to null).forEach { (label, answer) ->
                            Text(
                                text = "[debug] age answer: $label",
                                fontSize = 14.sp,
                                color = sectionColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .clickable(role = Role.Button) { viewModel.debugSetAge(answer) }
                                    .wrapContentHeight(Alignment.CenterVertically),
                            )
                        }
                        listOf(20, 40, 60, 80).forEach { lv ->
                            Text(
                                text = "[debug] Set level $lv",
                                fontSize = 14.sp,
                                color = sectionColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .clickable(role = Role.Button) { viewModel.debugSetLevel(lv) }
                                    .wrapContentHeight(Alignment.CenterVertically),
                            )
                        }
                    }

                    // Voice, help, About and Reset (last, set apart) in ONE row (compact menu).
                    Row(modifier = Modifier.fillMaxWidth()) {
                        menuCell(Modifier.weight(1f), Icons.Outlined.RecordVoiceOver, loc.getString("voice_title"), MaterialTheme.colorScheme.primary) { showVoices = true }
                        menuCell(Modifier.weight(1f), Icons.AutoMirrored.Outlined.HelpOutline, loc.getString("about_title"), MaterialTheme.colorScheme.primary) {
                            Metrics.log("help_tap", 1, "isHelpMode=$isHelpMode") // diagnostic: help bug
                            onSwitchMode(true)
                        }
                        menuCell(Modifier.weight(1f), Icons.Outlined.Info, loc.getString("about_app_title"), MaterialTheme.colorScheme.primary) { onOpenAbout() }
                        // The destructive action stands last and apart (gap), its label is split into two lines.
                        menuCell(Modifier.weight(1f).padding(start = 16.dp), Icons.Outlined.CleaningServices, loc.getString("reset_stats").replace(' ', '\n'), MaterialTheme.colorScheme.error) { resetStep = 1 }
                    }
                }

                okButton(loc.getString("btn_ok"), onClose)
            }
        }
    }
}

@Composable
internal fun okButton(label: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onClick) {
            Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun settingItem(icon: ImageVector, label: String, checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.38f)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, modifier = Modifier.weight(1f).padding(horizontal = 16.dp))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
fun languageSegment(modifier: Modifier, lang: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = lang,
        textAlign = TextAlign.Center,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        fontSize = 16.sp,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .heightIn(min = 44.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .wrapContentHeight(Alignment.CenterVertically),
    )
}

@Composable
private fun menuCell(modifier: Modifier, icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Column(
        modifier = modifier.heightIn(min = 56.dp).clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Text(label, fontSize = 11.sp, color = tint, textAlign = TextAlign.Center, maxLines = 2)
    }
}

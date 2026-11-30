package com.flashcards.ui.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.ui.viewmodel.FlashcardViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun settingsDrawerContent(
    viewModel: FlashcardViewModel,
    isHelpMode: Boolean,
    onClose: () -> Unit,
    onSwitchMode: (Boolean) -> Unit
) {
    val userPreferences by viewModel.userPreferences.collectAsState()
    val loc = viewModel.localizationManager
    val themeColor = Color(0xFF8FBCA8)

    AnimatedContent(
        targetState = isHelpMode,
        transitionSpec = {
            if (targetState) {
                // Enter from right
                slideInHorizontally { width -> width } with
                slideOutHorizontally { width -> -width }
            } else {
                // Exit to right
                slideInHorizontally { width -> -width } with
                slideOutHorizontally { width -> width }
            }.using(SizeTransform(clip = false))
        },
        label = "SettingsHelpAnimation"
    ) { helpMode ->
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(16.dp)
        ) {
            if (helpMode) {
                // Help Content
                Text(
                    text = loc.getString("about_text"),
                    fontSize = 14.sp,
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "OK",
                    color = themeColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .clickable { onSwitchMode(false) } // Go back to settings
                        .align(Alignment.CenterHorizontally)
                )
            } else {
                // Settings Content
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // simple list of linked words in a column
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Help Link
                        Text(
                            text = loc.getString("about_title"),
                            color = Color.Black,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onSwitchMode(true) }
                        )
                        
                        Text(loc.getString("lang_label"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        // Localization (Word Links)
                        languageLink(loc.getString("lang_en"), userPreferences.language == "en") { viewModel.updateLanguage("en") }
                        languageLink(loc.getString("lang_de"), userPreferences.language == "de") { viewModel.updateLanguage("de") }
                        languageLink(loc.getString("lang_ru"), userPreferences.language == "ru") { viewModel.updateLanguage("ru") }
                    }

                    HorizontalDivider()

                    Text(loc.getString("app_settings_section"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    // Settings Controls (Sliders/Switches)
                    
                    // Day/Night
                    settingItem(loc.getString("theme_dark"), userPreferences.theme == "Dark") { 
                        viewModel.updateTheme(if (it) "Dark" else "Light") 
                    }
                    
                    // Foreign / Mother Tongue
                    settingItem(loc.getString("foreign_first_label"), userPreferences.foreignFirst) { 
                        viewModel.updateForeignFirst(it) 
                    } 
                    
                    // Weighted Random
                    settingItem(loc.getString("weighted_selection"), userPreferences.weightedRandom) {
                        viewModel.updateWeightedRandom(it)
                    }
                    
                    // Auto Flip Mode
                    settingItem(loc.getString("auto_flip"), userPreferences.autoFlip) { 
                        viewModel.updateAutoFlip(it) 
                    }

                    // Flip Rate
                    Column {
                        Text(
                            text = loc.getString("flip_rate"),
                            color = Color.Black,
                            fontWeight = FontWeight.Normal
                        )
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                             Slider(
                                value = userPreferences.flipRate.toFloat(),
                                onValueChange = { viewModel.updateFlipRate(it.toInt()) },
                                valueRange = 1f..10f,
                                steps = 8
                            )
                            Text(
                                text = "${userPreferences.flipRate}s",
                                fontSize = 12.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(bottom = 32.dp) // Offset above slider
                            )
                        }
                    }
                }
                
                Text(
                    text = "OK",
                    color = themeColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .clickable { onClose() }
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun settingItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.Black, fontWeight = FontWeight.Normal)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun languageLink(lang: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = lang,
        color = Color.Black,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        fontSize = 16.sp,
        modifier = Modifier.clickable { onClick() }
    )
}

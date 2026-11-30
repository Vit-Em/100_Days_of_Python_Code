package com.flashcards.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.ui.components.flashcardComponent
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.Constants
import com.flashcards.util.LevelSystem
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalView
import com.flashcards.mobile.R

import androidx.compose.foundation.layout.offset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun appScaffold(
    viewModel: FlashcardViewModel,
    levelSystem: LevelSystem,
    onOpenDrawer: () -> Unit
) {
    val stats by viewModel.stats.collectAsState()
    val currentCard by viewModel.currentCard.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeSources by viewModel.activeSources.collectAsState()
    val userPreferences by viewModel.userPreferences.collectAsState()
    
    val context = LocalContext.current as ComponentActivity
    val view = LocalView.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = Color.Black,
                        )
                    } else {
                        Text(
                            text = getDynamicTitle(
                                viewModel.localizationManager,
                                activeSources,
                                userPreferences.foreignFirst,
                            ),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Color.Black,
                        )
                    }
                },
                navigationIcon = {
                    Row(
                        modifier = Modifier.padding(start = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val loc = viewModel.localizationManager
                        flagIcon(
                            icon = R.drawable.ic_direction_de_ru,
                            contentDescription = loc.getString("dict_de"),
                            active = activeSources.contains("German"),
                            onClick = { viewModel.toggleDictionary("German", Constants.ASSET_DEU) },
                            size = 27.dp,
                        )
                        flagIcon(
                            icon = R.drawable.ic_direction_gb_ru,
                            contentDescription = loc.getString("dict_gb"),
                            active = activeSources.contains("British"),
                            onClick = { viewModel.toggleDictionary("British", Constants.ASSET_OXFORD) },
                            size = 27.dp,
                        )
                        flagIcon(
                            icon = R.drawable.ic_direction_us_ru,
                            contentDescription = loc.getString("dict_us"),
                            active = activeSources.contains("American"),
                            onClick = { viewModel.toggleDictionary("American", Constants.ASSET_ANC) },
                            size = 27.dp,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Settings", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Constants.COLOR_FRONT,
                ),
            )
        },
        bottomBar = {
            infoBar(stats, view, viewModel) { bitmap ->
                viewModel.takeScreenshot(bitmap, context)
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .offset(y = (-40).dp), // Shift entire block up further
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            if (currentCard != null) {
                // Card Area - Takes fixed size or wraps
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 32.dp), // Shifted up by 20dp (32 - 20 = 12)
                    contentAlignment = Alignment.Center,
                ) {
                    flashcardComponent(
                        card = currentCard!!,
                        showForeignFirst = userPreferences.foreignFirst,
                        onFlip = { viewModel.toggleFlip() },
                        onSkip = { viewModel.nextCard(userPreferences.weightedRandom) },
                        onSwipe = { isKnown: Boolean ->
                            viewModel.updateWeight(isKnown)
                            viewModel.nextCard(userPreferences.weightedRandom)
                        },
                    )
                }

                // Achievement Badges Area - Now directly below the card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(top = 16.dp, bottom = 32.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    levelBadge(
                        userPreferences.totalKnownCount,
                        levelSystem,
                        viewModel.localizationManager,
                        userPreferences.language,
                    )
                }
            } else {
                Text(
                    text = viewModel.localizationManager.getString("select_dictionary_prompt"),
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
            }
        }
    }
}

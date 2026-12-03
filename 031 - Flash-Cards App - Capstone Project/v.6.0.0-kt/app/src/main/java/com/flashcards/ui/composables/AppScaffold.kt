package com.flashcards.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.mobile.R
import com.flashcards.ui.components.flashcardComponent
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.Constants
import com.flashcards.util.LevelSystem

/**
 * Screen = independent parts; each one watches only its own data, so e.g. a swipe redraws the
 * card, the badge points and the stats line, but not the top bar.
 */
@Composable
fun appScaffold(
    viewModel: FlashcardViewModel,
    levelSystem: LevelSystem,
    onOpenDrawer: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenCollection: () -> Unit,
) {
    Scaffold(
        topBar = { topBar(viewModel, onOpenDrawer) },
        bottomBar = { infoBar(viewModel, onOpenStats) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .offset(y = (-40).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            cardArea(
                viewModel,
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 32.dp),
            )
            badgeArea(viewModel, levelSystem, onOpenCollection)
        }
    }
}

/** Static part: redraws only on language, dictionary or loading changes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun topBar(viewModel: FlashcardViewModel, onOpenDrawer: () -> Unit) {
    val isLoading by viewModel.isLoading.collectAsState()
    val activeSources by viewModel.activeSources.collectAsState()
    val prefs = viewModel.userPreferences.collectAsState()
    val language by remember { derivedStateOf { prefs.value.language } }
    val loc = viewModel.localizationManager

    CenterAlignedTopAppBar(
        title = {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Color.Black)
            } else {
                Text(
                    text = getDynamicTitle(loc, activeSources, language),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.Black,
                )
            }
        },
        navigationIcon = {
            Row(modifier = Modifier.padding(start = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                flagIcon(R.drawable.ic_direction_de_ru, loc.getString("dict_de"), "German" in activeSources, { viewModel.toggleDictionary("German") }, 27.dp)
                flagIcon(R.drawable.ic_direction_gb_ru, loc.getString("dict_gb"), "British" in activeSources, { viewModel.toggleDictionary("British") }, 27.dp)
                flagIcon(R.drawable.ic_direction_us_ru, loc.getString("dict_us"), "American" in activeSources, { viewModel.toggleDictionary("American") }, 27.dp)
            }
        },
        actions = {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.MoreVert, contentDescription = loc.getString("settings"), tint = Color.Black)
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Constants.COLOR_FRONT),
    )
}

/** Dynamic part: redraws on next card / flip only. */
@Composable
private fun cardArea(viewModel: FlashcardViewModel, modifier: Modifier) {
    val card by viewModel.currentCard.collectAsState()
    val isFlipped by viewModel.isFlipped.collectAsState()
    val prefs = viewModel.userPreferences.collectAsState()
    val foreignFirst by remember { derivedStateOf { prefs.value.foreignFirst } }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val current = card
        if (current == null) {
            Text(
                text = viewModel.localizationManager.getString("select_dictionary_prompt"),
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        } else {
            flashcardComponent(
                card = current,
                isFlipped = isFlipped,
                showForeignFirst = foreignFirst,
                onFlip = viewModel::toggleFlip,
                onSkip = viewModel::nextCard,
                onSwipe = viewModel::answer,
            )
        }
    }
}

/** Dynamic part: redraws when the known-count (points/level) or the language changes. */
@Composable
private fun badgeArea(viewModel: FlashcardViewModel, levelSystem: LevelSystem, onOpenCollection: () -> Unit) {
    val prefs = viewModel.userPreferences.collectAsState()
    val knownCount by remember { derivedStateOf { prefs.value.totalKnownCount } }
    val language by remember { derivedStateOf { prefs.value.language } }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 32.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        levelBadge(knownCount, levelSystem, viewModel.localizationManager, language, onOpenCollection)
    }
}

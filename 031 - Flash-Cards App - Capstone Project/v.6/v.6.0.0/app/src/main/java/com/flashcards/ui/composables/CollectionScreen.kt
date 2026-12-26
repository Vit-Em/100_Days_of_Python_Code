package com.flashcards.ui.composables

import androidx.compose.ui.text.style.TextAlign
import com.flashcards.ui.LatoBlack
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.Constants
import com.flashcards.util.LevelSystem
import com.flashcards.ui.appFooter

/** All 101 badges by tier: earned ones in colour, the others as silhouettes. Opened by tapping the badge. */
@Composable
fun collectionScreen(viewModel: FlashcardViewModel, levelSystem: LevelSystem, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val loc = viewModel.localizationManager
    val prefs by viewModel.userPreferences.collectAsState()
    val level = levelSystem.calculateLevel(prefs.totalKnownCount, prefs.unlockedLevel)
    val silhouette = ColorFilter.tint(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.18f))
    val tiers = (0..LevelSystem.MAX_LEVEL).groupBy { levelSystem.getTierTitle(it, prefs.language) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) { // sage page: the badges' white rings stand out
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .statusBarsPadding()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = loc.getString("back"), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Text(
                    "${loc.getString("collection_title")}  ${level + 1} / ${LevelSystem.MAX_LEVEL + 1}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(88.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                tiers.forEach { (tier, levels) ->
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        val earned = levels.count { it <= level }
                        Text("$tier  $earned / ${levels.size}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    }
                    levels.forEach { l ->
                        item(key = l) {
                            val earned = l <= level
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(BADGES[l]),
                                    // Names stay secret until earned.
                                    contentDescription = if (earned) levelSystem.getLevelTitle(l, prefs.language) else loc.getString("badge_locked"),
                                    colorFilter = if (earned) null else silhouette,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(512f / 525f),
                                )
                                // The art carries no text; a locked badge keeps the room and shows no name.
                                Text(
                                    text = if (earned) levelSystem.getLevelTitle(l, prefs.language).substringBefore(" (").uppercase() else "",
                                    fontFamily = LatoBlack, fontWeight = FontWeight.Black, fontSize = 10.sp, lineHeight = 11.sp,
                                    textAlign = TextAlign.Center, minLines = 2, maxLines = 3,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .background(appFooter())
                    .windowInsetsBottomHeight(WindowInsets.navigationBars),
            )
        }
    }
}

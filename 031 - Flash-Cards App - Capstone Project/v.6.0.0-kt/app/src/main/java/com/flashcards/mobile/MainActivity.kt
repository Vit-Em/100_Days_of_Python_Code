package com.flashcards.mobile

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.ui.components.edgeSwipeWrapper
import com.flashcards.ui.components.flashcardComponent
import com.flashcards.ui.composables.flagIcon
import com.flashcards.ui.composables.getDynamicTitle
import com.flashcards.ui.composables.infoBar
import com.flashcards.ui.composables.levelBadge
import com.flashcards.ui.composables.settingsDrawerContent
import com.flashcards.ui.composables.splashScreen
import com.flashcards.ui.flashcardsMobileTheme
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.ui.viewmodel.FlashcardViewModelFactory
import com.flashcards.util.Constants
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LevelSystem
import com.flashcards.util.LocalizationManager
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dictionaryLoader = DictionaryLoader(applicationContext)
        val settingsRepository = SettingsRepository(applicationContext)
        val localizationManager = LocalizationManager(applicationContext)
        val levelSystem = LevelSystem(applicationContext)
        val factory = FlashcardViewModelFactory(dictionaryLoader, settingsRepository, localizationManager)

        setContent {
            var showSplash by remember { mutableStateOf(true) }

            flashcardsMobileTheme {
                if (showSplash) {
                    splashScreen(onFinished = { showSplash = false })
                } else {
                    val viewModel: FlashcardViewModel = viewModel(factory = factory)
                    flashcardApp(viewModel, levelSystem)
                }
            }
        }
    }
}

@Composable
fun loadImageFromAssets(
    context: Context,
    assetPath: String,
): ImageBitmap? =
    try {
        context.assets.open(assetPath).use {
            BitmapFactory.decodeStream(it)?.asImageBitmap()
        }
    } catch (e: IOException) {
        e.printStackTrace()
        null
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun flashcardApp(
    viewModel: FlashcardViewModel,
    levelSystem: LevelSystem,
) {
    val stats by viewModel.stats.collectAsState()
    val currentCard by viewModel.currentCard.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeSources by viewModel.activeSources.collectAsState()
    val userPreferences by viewModel.userPreferences.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var isHelpMode by remember { mutableStateOf(false) }
    val view = LocalView.current
    val context = LocalContext.current as ComponentActivity

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true, // Enable native swipe for drawer
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surface,
                        modifier =
                            Modifier
                                .width(300.dp)
                                .pointerInput(isHelpMode) {
                                    detectHorizontalDragGestures { change, dragAmount ->
                                        change.consume()
                                        // Swipe left inside drawer to open Help
                                        if (dragAmount < -50 && !isHelpMode) {
                                            isHelpMode = true
                                        }
                                    }
                                },
                    ) {
                        settingsDrawerContent(
                            viewModel = viewModel,
                            isHelpMode = isHelpMode,
                            onClose = {
                                if (isHelpMode) {
                                    isHelpMode = false
                                } else {
                                    scope.launch { drawerState.close() }
                                }
                            },
                            onSwitchMode = { isHelpMode = it },
                        )
                    }
                }
            },
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                edgeSwipeWrapper(
                    onCloseApp = { context.finish() },
                    onOpenSettings = { scope.launch { drawerState.open() } },
                ) {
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
                                            text =
                                                getDynamicTitle(
                                                    viewModel.localizationManager,
                                                    activeSources,
                                                    userPreferences.foreignFirst,
                                                ),
                                            fontSize = 14.sp,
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
                                        flagIcon(
                                            bitmap = loadImageFromAssets(context, Constants.ICON_GER),
                                            active = activeSources.contains("German"),
                                            onClick = { viewModel.toggleDictionary("German", Constants.ASSET_DEU) },
                                            size = 27.dp,
                                        )
                                        flagIcon(
                                            bitmap = loadImageFromAssets(context, Constants.ICON_ENG),
                                            active = activeSources.contains("British"),
                                            onClick = { viewModel.toggleDictionary("British", Constants.ASSET_OXFORD) },
                                            size = 27.dp,
                                        )
                                        flagIcon(
                                            bitmap = loadImageFromAssets(context, Constants.ICON_USA),
                                            active = activeSources.contains("American"),
                                            onClick = { viewModel.toggleDictionary("American", Constants.ASSET_ANC) },
                                            size = 27.dp,
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(onClick = {
                                        scope.launch { drawerState.open() }
                                    }) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "Settings", tint = Color.Black)
                                    }
                                },
                                colors =
                                    TopAppBarDefaults.centerAlignedTopAppBarColors(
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
                            modifier =
                                Modifier
                                    .padding(innerPadding)
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            if (currentCard != null) {
                                // Card Area
                                Box(
                                    modifier =
                                        Modifier
                                            .weight(0.7f)
                                            .fillMaxWidth(),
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

                                // Achievement Badges Area
                                Box(
                                    modifier =
                                        Modifier
                                            .weight(0.3f)
                                            .fillMaxWidth()
                                            .background(Constants.COLOR_BACK)
                                            .padding(bottom = 16.dp),
                                    contentAlignment = Alignment.TopCenter,
                                ) {
                                    levelBadge(userPreferences.totalKnownCount, levelSystem, userPreferences.language)
                                }
                            } else {
                                Text(
                                    text = "Select a dictionary to start",
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

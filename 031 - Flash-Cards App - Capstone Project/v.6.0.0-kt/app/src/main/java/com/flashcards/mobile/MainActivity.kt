package com.flashcards.mobile

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.ui.components.edgeSwipeWrapper
import com.flashcards.ui.components.helpSwipeWrapper
import com.flashcards.ui.composables.appScaffold
import com.flashcards.ui.composables.settingsDrawerContent
import com.flashcards.ui.composables.splashScreen
import com.flashcards.ui.flashcardsMobileTheme
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.ui.viewmodel.FlashcardViewModelFactory
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LevelSystem
import com.flashcards.util.LocalizationManager
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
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

fun loadImageFromAssets(
    context: Context,
    assetPath: String,
): ImageBitmap? =
    try {
        context.assets.open(assetPath).use {
            BitmapFactory.decodeStream(it)?.asImageBitmap()
        }
    } catch (e: IOException) {
        null
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun flashcardApp(
    viewModel: FlashcardViewModel,
    levelSystem: LevelSystem,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var isHelpMode by remember { mutableStateOf(false) }
    val context = LocalContext.current as? ComponentActivity ?: return

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true,
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.width(300.dp),
                    ) {
                        helpSwipeWrapper(
                            isHelpMode = isHelpMode,
                            onOpenHelp = { isHelpMode = true },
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
                }
            },
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                edgeSwipeWrapper(
                    onCloseApp = { context.finish() },
                    onOpenSettings = { scope.launch { drawerState.open() } },
                ) {
                    appScaffold(
                        viewModel = viewModel,
                        levelSystem = levelSystem,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                    )
                }
            }
        }
    }
}

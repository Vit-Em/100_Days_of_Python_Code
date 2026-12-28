package com.flashcards.mobile

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.ui.composables.aboutDialog
import com.flashcards.ui.composables.appScaffold
import com.flashcards.ui.composables.collectionScreen
import com.flashcards.ui.composables.settingsDrawerContent
import com.flashcards.ui.composables.statsScreen
import com.flashcards.ui.flashcardsMobileTheme
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.ui.viewmodel.FlashcardViewModelFactory
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LevelSystem
import com.flashcards.util.LocalizationManager
import com.flashcards.util.Metrics
import com.flashcards.util.ProgressStore
import java.io.File
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: FlashcardViewModel by viewModels {
        FlashcardViewModelFactory(
            DictionaryLoader(applicationContext),
            SettingsRepository(applicationContext),
            // Progress index lives in the app's private storage on the phone.
            ProgressStore(File(filesDir, "progress.tsv")),
            LocalizationManager(applicationContext),
            LevelSystem(applicationContext),
        )
    }

    override fun onStart() {
        super.onStart()
        Metrics.startFrames()
        viewModel.onScreen()
    }

    override fun onStop() {
        super.onStop()
        Metrics.stopFrames()
        viewModel.offScreen()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        Metrics.init(applicationContext)
        Metrics.logBuild(applicationContext)
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            Metrics.logNow("crash", 1, "${thread.name} ${error::class.java.name}: ${error.message?.take(200)} at ${error.stackTrace.firstOrNull()}")
            previousHandler?.uncaughtException(thread, error)
        }
        installSplashScreen().setKeepOnScreenCondition { !viewModel.isReady.value }
        super.onCreate(savedInstanceState)
        // Edge-to-edge (mandatory from target SDK 35). Every screen has the green header under the status
        // bar (dark icons) and a dark footer strip under the navigation bar (light icons), in Day and Night mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // Footer colour reaches the screen bottom; no system scrim over it.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false

        setContent {
            val isReady by viewModel.isReady.collectAsState()
            val prefs by viewModel.userPreferences.collectAsState()
            LaunchedEffect(isReady) { if (isReady) { withFrameNanos { }; Metrics.firstDraw() } }
            LaunchedEffect(isReady) { if (isReady && viewModel.wantsAgeCheck()) viewModel.checkAge(this@MainActivity, "auto") } // only for users who switched "Strong language" on
            flashcardsMobileTheme(darkTheme = prefs.theme == "Dark") {
                if (isReady) flashcardApp(viewModel, viewModel.levelSystem)
            }
        }
    }
}

@Composable
fun flashcardApp(
    viewModel: FlashcardViewModel,
    levelSystem: LevelSystem,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    // Every screen change writes the unsaved progress (nothing happens when there is none): drawer, progress chart, collection.
    LaunchedEffect(drawerState.targetValue) { viewModel.flushProgress("drawer ${drawerState.targetValue}") }
    var isHelpMode by rememberSaveable { mutableStateOf(false) }
    var showStats by rememberSaveable { mutableStateOf(false) }
    var showCollection by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }

    Box {
        // RTL wrapper makes the drawer slide in from the right edge (January notes item 4).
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
                                onOpenAbout = { scope.launch { drawerState.close() }; showAbout = true },
                            )
                        }
                    }
                },
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    appScaffold(
                        viewModel = viewModel,
                        levelSystem = levelSystem,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenStats = { viewModel.flushProgress("stats"); showStats = true },
                        onOpenCollection = { viewModel.flushProgress("collection"); showCollection = true },
                        onOpenAbout = { showAbout = true },
                    )
                }
            }
        }

        // Progress chart slides up from the footer; Back or the arrow closes it.
        AnimatedVisibility(
            visible = showStats,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
        ) {
            statsScreen(viewModel, levelSystem, onClose = { showStats = false })
        }
        AnimatedVisibility(
            visible = showCollection,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
        ) {
            collectionScreen(viewModel, levelSystem, onClose = { showCollection = false })
        }
        if (showAbout) {
            aboutDialog(
                viewModel = viewModel,
                onOpenHelp = { isHelpMode = true; scope.launch { drawerState.open() } },
                onDismiss = {
                    showAbout = false
                    if (viewModel.gameInProgress()) viewModel.restartGame() // plan 34: the round starts again, nothing is counted
                },
            )
        }
    }
}

package com.flashcards.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import com.flashcards.ui.composables.appScaffold
import com.flashcards.ui.composables.settingsDrawerContent
import com.flashcards.ui.composables.statsScreen
import com.flashcards.ui.flashcardsMobileTheme
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.ui.viewmodel.FlashcardViewModelFactory
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LevelSystem
import com.flashcards.util.LocalizationManager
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
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { !viewModel.isReady.value }
        super.onCreate(savedInstanceState)

        val levelSystem = LevelSystem(applicationContext)

        setContent {
            val isReady by viewModel.isReady.collectAsState()
            val prefs by viewModel.userPreferences.collectAsState()
            flashcardsMobileTheme(darkTheme = prefs.theme == "Dark") {
                if (isReady) flashcardApp(viewModel, levelSystem)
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
    var isHelpMode by rememberSaveable { mutableStateOf(false) }
    var showStats by rememberSaveable { mutableStateOf(false) }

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
                        onOpenStats = { showStats = true },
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
    }
}

package com.flashcards

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flashcards.data.repository.CloudRepository
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.ui.FlashCardsMobileTheme
import com.flashcards.ui.MainColorLight
import com.flashcards.ui.components.FlashcardComponent
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.ui.viewmodel.FlashcardViewModelFactory
import com.flashcards.util.Constants
import com.flashcards.util.LevelSystem
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.flashcards.mobile.R

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val repository = CloudRepository(applicationContext.cacheDir)
        val settingsRepository = SettingsRepository(applicationContext)
        val factory = FlashcardViewModelFactory(repository, settingsRepository)

        setContent {
            FlashCardsMobileTheme {
                val viewModel: FlashcardViewModel = viewModel(factory = factory)
                FlashcardApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardApp(viewModel: FlashcardViewModel) {
    val stats by viewModel.stats.collectAsState()
    val currentCard by viewModel.currentCard.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeSources by viewModel.activeSources.collectAsState()
    val userPreferences by viewModel.userPreferences.collectAsState()
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var isHelpMode by remember { mutableStateOf(false) }
    val view = LocalView.current
    val context = LocalContext.current

    // RTL for Right-Side Drawer (Curtain)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true, // Enable swipe
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.width(300.dp) // Curtain width
                    ) {
                        SettingsDrawerContent(
                            viewModel = viewModel,
                            isHelpMode = isHelpMode,
                            onClose = { scope.launch { drawerState.close() } },
                            onSwitchMode = { isHelpMode = it }
                        )
                    }
                }
            }
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { 
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = getDynamicTitle(userPreferences.language, activeSources),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            },
                            navigationIcon = {
                                Row(
                                    modifier = Modifier.padding(start = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FlagIcon(
                                        resId = R.drawable.ger_rus_icon,
                                        active = activeSources.contains("German"),
                                        onClick = { viewModel.toggleDictionary("German", Constants.URL_DEU) }
                                    )
                                    FlagIcon(
                                        resId = R.drawable.eng_rus_icon,
                                        active = activeSources.contains("British"),
                                        onClick = { viewModel.toggleDictionary("British", Constants.URL_OXFORD) }
                                    )
                                    FlagIcon(
                                        resId = R.drawable.usa_rus_icon,
                                        active = activeSources.contains("American"),
                                        onClick = { viewModel.toggleDictionary("American", Constants.URL_ANC) }
                                    )
                                }
                            },
                            actions = {
                                IconButton(onClick = { 
                                    isHelpMode = false
                                    scope.launch { drawerState.open() } 
                                }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Settings")
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MainColorLight
                            )
                        )
                    },
                    bottomBar = {
                        InfoBar(stats, view, viewModel) { bitmap ->
                             viewModel.takeScreenshot(bitmap, context)
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                            .background(Color.White), // Default bg
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (currentCard != null) {
                                // Card Area
                                Box(
                                    modifier = Modifier
                                        .weight(0.7f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FlashcardComponent(
                                        card = currentCard!!,
                                        showForeignFirst = userPreferences.foreignFirst,
                                        onFlip = { viewModel.toggleFlip() },
                                        onSwipe = { isKnown: Boolean ->
                                            viewModel.updateWeight(isKnown)
                                            viewModel.nextCard(userPreferences.weightedRandom)
                                        }
                                    )
                                }
                                
                                // Achievement Badges Area - Moved slightly up
                                Box(
                                    modifier = Modifier
                                        .weight(0.3f)
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    LevelBadge(stats.known)
                                }
                            } else {
                                Text(
                                    text = "Select a dictionary to start",
                                    fontSize = 18.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoBar(
    stats: com.flashcards.data.model.SessionStats,
    view: android.view.View,
    viewModel: FlashcardViewModel,
    onScreenshot: (Bitmap) -> Unit
) {
    var currentTime by remember { mutableStateOf(Date()) }
    var sessionTime by remember { mutableStateOf(viewModel.getSessionTime()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            sessionTime = viewModel.getSessionTime()
            kotlinx.coroutines.delay(1000)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp), // Fixed height as requested
        color = Color(0xFF212121) // Dark Footer
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Screenshot Button (Circle) - Alignment unchanged
            IconButton(
                onClick = { 
                    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bitmap)
                    view.draw(canvas)
                    onScreenshot(bitmap)
                },
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.AddAPhoto, 
                    contentDescription = "Screenshot", 
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            val dateFormat = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault())
            
            // Two lines of good readable clear text
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Line 1: Time and Reaction
                Text(
                    text = "${dateFormat.format(currentTime)} | Session: $sessionTime | Mean Reaction: %.2fs".format(stats.mrt),
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                // Line 2: Session counts
                Text(
                    text = "Viewed: ${stats.viewed} | Known: ${stats.known} | Unknown: ${stats.unknown}",
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.width(44.dp)) // Balance the icon
        }
    }
}

@Composable
fun SettingsDrawerContent(
    viewModel: FlashcardViewModel,
// ... (rest of function unchanged until LevelBadge)
    isHelpMode: Boolean,
    onClose: () -> Unit,
    onSwitchMode: (Boolean) -> Unit
) {
    val userPreferences by viewModel.userPreferences.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(16.dp)
    ) {
        if (isHelpMode) {
            // Help Content
            Text(
                text = getLocalizedHelp(userPreferences.language),
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onClose, // "OK" drops user in settings
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text("OK")
            }
        } else {
            // Settings Content
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Help Button
                Button(onClick = { onSwitchMode(true) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Help")
                }
                
                // Localization (Word Buttons)
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    LanguageButton("English", userPreferences.language == "en") { viewModel.updateLanguage("en") }
                    LanguageButton("Deutsch", userPreferences.language == "de") { viewModel.updateLanguage("de") }
                    LanguageButton("Русский", userPreferences.language == "ru") { viewModel.updateLanguage("ru") }
                }

                HorizontalDivider()

                // Settings Controls (Sliders/Switches)
                
                // Day/Night
                SettingItem("Day / Night", userPreferences.theme == "Dark") { 
                    viewModel.updateTheme(if (it) "Dark" else "Light") 
                }
                
                // Foreign / Mother Tongue
                SettingItem("Foreign / Mother", userPreferences.foreignFirst) { 
                    viewModel.updateForeignFirst(it) 
                } 
                
                // Cache Dictionaries
                SettingItem("Cache Dictionaries", userPreferences.cacheEnabled) { 
                    viewModel.updateCacheEnabled(it) 
                } 
                
                // Auto Flip Mode
                SettingItem("Auto Flip Mode", userPreferences.autoFlip) { 
                    viewModel.updateAutoFlip(it) 
                }

                // Flip Rate
                Column {
                    Text("Flip Rate: ${userPreferences.flipRate}s")
                    Slider(
                        value = userPreferences.flipRate.toFloat(),
                        onValueChange = { viewModel.updateFlipRate(it.toInt()) },
                        valueRange = 1f..10f,
                        steps = 9
                    )
                }
            }
            
            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text("OK")
            }
        }
    }
}

@Composable
fun SettingItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun LanguageButton(lang: String, selected: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        colors = if (selected) ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer) else ButtonDefaults.outlinedButtonColors()
    ) {
        Text(lang, fontSize = 12.sp)
    }
}

@Composable
fun FlagIcon(resId: Int, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (active) Color.Transparent else Color.Gray.copy(alpha = 0.3f))
            .clickable { onClick() }
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = "Dictionary Toggle",
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (active) 1.0f else 0.5f),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun LevelBadge(knownCount: Int) {
    val level = calculateLevel(knownCount)
    val title = LevelSystem.getLevelTitle(level)
    val name = LevelSystem.getLevelName(level)
    val pointsToNext = 10 - (knownCount % 10)
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(90.dp) // Increased from 80dp
                .background(MainColorLight, CircleShape)
                .clip(CircleShape)
        ) {
            Text(
                text = "$level",
                fontSize = 40.sp, // Increased from 32sp
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold) // Increased from 14sp
        Text(name, fontSize = 16.sp, color = Color.Gray) // Increased from 12sp
        Text(
            text = "$pointsToNext points till level ${level + 1}",
            fontSize = 14.sp, // Increased from 11sp
            color = Color.DarkGray
        )
    }
}

fun calculateLevel(knownCount: Int): Int {
    return (knownCount / 10).coerceAtMost(100)
}

fun getDynamicTitle(lang: String, sources: Set<String>): String {
    val base = when(lang) {
        "de" -> "Flashkarten"
        "ru" -> "Флэш-Карточки"
        else -> "Flash Cards"
    }
    
    if (sources.isEmpty()) return base

    val parts = mutableListOf<String>()
    if (sources.contains("British")) parts.add("GB")
    if (sources.contains("American")) parts.add("US")
    if (sources.contains("German")) parts.add("DE")
    
    val sourceCode = parts.joinToString("/")
    
    return if (lang == "ru") {
        "$base RU/$sourceCode" 
    } else {
        "$base $sourceCode/RU"
    }
}

fun getLocalizedHelp(lang: String): String {
    return when(lang) {
        "de" -> "WIE ZU LERNEN:\n\n• Wischen Rechts: Als 'Gewusst' markieren.\n• Wischen Links: Als 'Unbekannt' markieren.\n• Tippen: Übersetzung anzeigen.\n• Doppeltippen: Karte überspringen.\n\nEINSTELLUNGEN:\n• Vom rechten Rand nach links wischen: Einstellungen schnell öffnen."
        "ru" -> "КАК УЧИТЬСЯ:\n\n• Свайп вправо: Отметить как 'Знаю'.\n• Свайп влево: Отметить как 'Не знаю'.\n• Нажатие: Показать перевод.\n• Двойное нажатие: Пропустить карту.\n\nНАСТРОЙКИ:\n• Свайп влево от правого края: Быстро открыть настройки."
        else -> "HOW TO STUDY:\n\n• Swipe Right: Mark as 'Known'.\n• Swipe Left: Mark as 'Unknown'.\n• Tap Card: Flip to see translation.\n• Double Tap: Skip card.\n\nSETTINGS:\n• Swipe Left from Right Edge: Rapidly open Settings."
    }
}
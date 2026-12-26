package com.flashcards.ui

import androidx.compose.ui.graphics.Color

// "Sage and warm paper" (materials/FlashCards_Mobile_Design_Guide.pdf, call_for_improvements.md section 25)
val PaperLight = Color(0xFFFAF7F2)
val InkLight = Color(0xFF262B28)
val InkSoftLight = Color(0xFF5C635E)
val SageCard = Color(0xFFC9D6C0) // card front, top bar (day)
val SageCardBack = Color(0xFFB5C4AB) // card back (day); also the card outline
val SageButton = Color(0xFFDCE5D5)
val SageAccent = Color(0xFF6D7D67)
val CoralLight = Color(0xFFD47A72)

val GraphiteDark = Color(0xFF1C201E) // night: cool sage-graphite (hue 150); the guide's 1E211E (hue 120) read as khaki
val SheetDark = Color(0xFF272D2A) // dialogs, lists (night)
val MilkDark = Color(0xFFECEAE4)
val InkSoftDark = Color(0xFFA2ABA6)
val PineCard = Color(0xFF2F3E37) // card front, top bar (night)
val PineCardBack = Color(0xFF28352F) // card back (night)
val OliveButton = Color(0xFF3D4F46)
val SageAccentDark = Color(0xFF8FAB9B)
val OutlineDark = Color(0xFF435449)
val TerracottaDark = Color(0xFFB5655E)

// Answer colours: fills and shadows (guide) and, darker or lighter, the text versions that keep contrast >= 4.5 on page and card.
val RightLight = Color(0xFF6B9E78)
val RightDark = Color(0xFF4E8068)
val WrongLight = Color(0xFFD47A72)
val WrongDark = Color(0xFFB5655E)
val RightTextLight = Color(0xFF345C40)
val RightTextDark = Color(0xFF8CC49A)
val WrongTextLight = Color(0xFF9A433C)
val WrongTextDark = Color(0xFFE0958E)
val FooterLight = Color(0xFF2E3A34) // day: deep sage instead of the guide's brown 36332F
val FooterDark = Color(0xFF151917)
// Material 3 tonal surfaces: without them the app shows M3's default lilac/grey (dialog, inactive switch track, slider track, dividers).
val SurfaceLowDay = Color(0xFFF3F1EA)
val SurfaceDay = Color(0xFFDCE5D5)
val SurfaceHighestDay = Color(0xFFE3E9DE)
val OutlineVariantDay = Color(0xFFC5CFBF)
val SurfaceLowDark = Color(0xFF202523)
val SurfaceDark = Color(0xFF242A27)
val SurfaceHighestDark = Color(0xFF303833)
val OutlineVariantDark = Color(0xFF3F4D45)
val BadgeOutline = Color(0xFF383B3E)

// Used outside composables (level ring, time bar): one sage that reads on both themes.
val MainColorLight = SageCard

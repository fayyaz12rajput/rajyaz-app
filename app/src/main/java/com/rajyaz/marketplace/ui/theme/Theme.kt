package com.rajyaz.marketplace.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

val RajyazGold = Color(0xFFC58A32)
val RajyazGoldLight = Color(0xFFE8B45A)
val RajyazGoldDark = Color(0xFF9A6B1F)
val RajyazNavy = Color(0xFF111827)
val RajyazNavyLight = Color(0xFF1F2937)
val RajyazIvory = Color(0xFFF7F4ED)
val RajyazWhite = Color(0xFFFFFFFF)
val RajyazCharcoal = Color(0xFF252525)
val RajyazChampagne = Color(0xFFD9D1C2)
val RajyazTeal = Color(0xFF0E7C7B)

private val RajyazColors = lightColorScheme(
    primary = RajyazNavy,
    onPrimary = RajyazWhite,
    secondary = RajyazGold,
    onSecondary = RajyazWhite,
    tertiary = RajyazGoldLight,
    background = RajyazIvory,
    onBackground = RajyazCharcoal,
    surface = RajyazWhite,
    onSurface = RajyazCharcoal,
    error = Color(0xFFB3261E)
)

@Composable
fun RajyazTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RajyazColors,
        typography = MaterialTheme.typography.copy(
            headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, color = RajyazNavy),
            headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = RajyazNavy),
            headlineSmall = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazNavy),
            titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazNavy),
            titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = RajyazNavy),
            bodyLarge = TextStyle(fontSize = 16.sp, color = RajyazCharcoal),
            bodyMedium = TextStyle(fontSize = 14.sp, color = RajyazCharcoal),
            bodySmall = TextStyle(fontSize = 12.sp, color = Color(0xFF6B7280))
        ),
        content = content
    )
}

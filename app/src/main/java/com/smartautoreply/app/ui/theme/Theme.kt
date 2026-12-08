package com.smartautoreply.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartautoreply.app.data.settings.AccentColor
import com.smartautoreply.app.data.settings.ThemeMode

val WaGreen = Color(0xFF25D366)
val WaTeal = Color(0xFF128C7E)
val WaDark = Color(0xFF075E54)
val WaBubble = Color(0xFFDCF8C6)
val WaBubbleDark = Color(0xFF005C4B)

private val Light = lightColorScheme(
    primary = WaTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8F5DD),
    onPrimaryContainer = Color(0xFF00382A),
    secondary = WaGreen,
    onSecondary = Color(0xFF00210F),
    secondaryContainer = Color(0xFFD7F8E4),
    onSecondaryContainer = Color(0xFF00210F),
    tertiary = Color(0xFF34B7F1),
    background = Color(0xFFF6FAF8),
    onBackground = Color(0xFF161D1A),
    surface = Color(0xFFF6FAF8),
    onSurface = Color(0xFF161D1A),
    surfaceVariant = Color(0xFFDDE6E1),
    onSurfaceVariant = Color(0xFF414945),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F5F2),
    surfaceContainer = Color(0xFFEAF0ED),
    surfaceContainerHigh = Color(0xFFE4EBE7),
    surfaceContainerHighest = Color(0xFFDEE5E1),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF717975),
    outlineVariant = Color(0xFFC1C9C4),
)

private val Dark = darkColorScheme(
    primary = WaGreen,
    onPrimary = Color(0xFF003919),
    primaryContainer = Color(0xFF00513E),
    onPrimaryContainer = Color(0xFFB4F1D2),
    secondary = Color(0xFF5FDB97),
    onSecondary = Color(0xFF00391D),
    secondaryContainer = Color(0xFF1E3A2E),
    onSecondaryContainer = Color(0xFFC6F0D9),
    tertiary = Color(0xFF8ED2FF),
    background = Color(0xFF0B141A),
    onBackground = Color(0xFFE1E8E4),
    surface = Color(0xFF0B141A),
    onSurface = Color(0xFFE1E8E4),
    surfaceVariant = Color(0xFF2A3942),
    onSurfaceVariant = Color(0xFFBFC9C3),
    surfaceContainerLowest = Color(0xFF070E12),
    surfaceContainerLow = Color(0xFF111B21),
    surfaceContainer = Color(0xFF162229),
    surfaceContainerHigh = Color(0xFF1F2C34),
    surfaceContainerHighest = Color(0xFF26353E),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8A938E),
    outlineVariant = Color(0xFF3F4945),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val base = Typography()
private val AppTypography = base.copy(
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
)

/** Brand palettes for the in-app colour theme. */
data class AccentPalette(val deep: Color, val bright: Color, val lightContainer: Color, val onLightContainer: Color, val darkContainer: Color)

fun AccentColor.palette(): AccentPalette = when (this) {
    AccentColor.GREEN -> AccentPalette(WaTeal, WaGreen, Color(0xFFC8F5DD), Color(0xFF00382A), Color(0xFF00513E))
    AccentColor.BLUE -> AccentPalette(Color(0xFF1565C0), Color(0xFF64B5F6), Color(0xFFD3E4FF), Color(0xFF001C3A), Color(0xFF0D3C78))
    AccentColor.PURPLE -> AccentPalette(Color(0xFF6A1B9A), Color(0xFFCE93D8), Color(0xFFF3DAFF), Color(0xFF2E004E), Color(0xFF4A1470))
    AccentColor.ORANGE -> AccentPalette(Color(0xFFD84315), Color(0xFFFFB74D), Color(0xFFFFDCC2), Color(0xFF2E1500), Color(0xFF7A3000))
    AccentColor.ROSE -> AccentPalette(Color(0xFFC2185B), Color(0xFFF48FB1), Color(0xFFFFD9E2), Color(0xFF3E0021), Color(0xFF7D1240))
}

@Composable
fun SmartAutoReplyTheme(themeMode: ThemeMode, accent: AccentColor = AccentColor.GREEN, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val p = accent.palette()
    val scheme = if (dark) {
        Dark.copy(
            primary = p.bright, onPrimary = Color(0xFF111111),
            primaryContainer = p.darkContainer, onPrimaryContainer = p.lightContainer,
            secondary = p.deep, onSecondary = Color.White,
        )
    } else {
        Light.copy(
            primary = p.deep, onPrimary = Color.White,
            primaryContainer = p.lightContainer, onPrimaryContainer = p.onLightContainer,
            secondary = p.bright, onSecondary = Color(0xFF111111),
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

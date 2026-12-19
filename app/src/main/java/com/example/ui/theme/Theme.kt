package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage

private val GamerDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = NeonPurpleContainer,
    onPrimaryContainer = NeonPurpleLight,
    secondary = CyberBlue,
    onSecondary = ObsidianBg,
    secondaryContainer = CyberBlueContainer,
    onSecondaryContainer = CyberBlueLight,
    tertiary = PulseRed,
    onTertiary = Color.White,
    tertiaryContainer = PulseRedContainer,
    onTertiaryContainer = PulseRedLight,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = Color(0xFF272C40),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1E2233),
    error = PulseRed,
    onError = Color.White
)

val GamerNewsShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GamerNewsTheme(
    language: AppLanguage = AppLanguage.PT_BR,
    content: @Composable () -> Unit
) {
    val typography = remember(language.usesSystemFontFallback) {
        buildGamerNewsTypography(language.usesSystemFontFallback)
    }
    MaterialTheme(
        colorScheme = GamerDarkColorScheme,
        typography = typography,
        shapes = GamerNewsShapes,
        content = content
    )
}

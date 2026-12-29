package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HunterDarkColorScheme = darkColorScheme(
    primary = NeonBlue,
    secondary = NeonViolet,
    tertiary = NeonCyan,
    background = CyberBlack,
    surface = CyberDarkSurface,
    onPrimary = CyberBlack,
    onSecondary = Color.White,
    onTertiary = CyberBlack,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = CyberCard,
    outline = GlassBorder
)

@Composable
fun HunterAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HunterDarkColorScheme,
        typography = Typography,
        content = content
    )
}

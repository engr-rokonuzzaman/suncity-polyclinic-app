package com.suncitypolyclinicsa.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Suncity brand — taken from suncitypolyclinicsa.com style.css (2026-12-10)
val SuncityBlue = Color(0xFF2F89FC)
val SuncityBlueDark = Color(0xFF1B5FCC)
val SuncityTeal = Color(0xFF2CBCBC)
val SuncityTealDark = Color(0xFF1D8A8A)
val SuncityLightBlue = Color(0xFF78D5EF)
val SuncityGreen = Color(0xFF00DC94)
val SuncityNavy = Color(0xFF0B1F3A)
val SuncityNavyLight = Color(0xFF14315C)
val SuncityBackground = Color(0xFFF4F8FF)
val SuncitySurface = Color(0xFFFFFFFF)
val SuncityText = Color(0xFF14213D)
val SuncityMuted = Color(0xFF5B6B85)
val SuncityDanger = Color(0xFFE5484D)
val SuncityAmber = Color(0xFFFFA726)

private val LightColors = lightColorScheme(
    primary = SuncityBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = SuncityNavy,
    secondary = SuncityTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2F4F4),
    onSecondaryContainer = SuncityNavy,
    tertiary = SuncityGreen,
    background = SuncityBackground,
    onBackground = SuncityText,
    surface = SuncitySurface,
    onSurface = SuncityText,
    surfaceVariant = Color(0xFFEAF1FB),
    onSurfaceVariant = SuncityMuted,
    error = SuncityDanger,
    outline = Color(0xFFD5E2F2)
)

@Composable
fun SuncityTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}

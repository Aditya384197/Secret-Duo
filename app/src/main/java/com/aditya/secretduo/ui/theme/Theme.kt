package com.aditya.secretduo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SecretDuoColors = darkColorScheme(
    primary = Lavender,
    onPrimary = Midnight,
    secondary = SoftPink,
    onSecondary = Midnight,
    background = Midnight,
    onBackground = TextPrimary,
    surface = MidnightElevated,
    onSurface = TextPrimary,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = TextSecondary,
    outline = TextSecondary
)

@Composable
fun SecretDuoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SecretDuoColors,
        content = content
    )
}

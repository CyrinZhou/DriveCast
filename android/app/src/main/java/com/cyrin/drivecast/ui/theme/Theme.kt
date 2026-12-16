package com.cyrin.drivecast.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF3267D6),
    onPrimary = Color.White,
    secondary = Color(0xFF7454BD),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE7FC),
    onSecondaryContainer = Color(0xFF352254),
    tertiary = Color(0xFFB9661F),
    tertiaryContainer = Color(0xFFFFE9D3),
    onTertiaryContainer = Color(0xFF4B280C),
    primaryContainer = Color(0xFFE4ECFF),
    onPrimaryContainer = Color(0xFF1A346B),
    background = Color(0xFFF3F5FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFE9EEF7),
    onSurface = Color(0xFF1B253A),
    onSurfaceVariant = Color(0xFF68758B),
    outlineVariant = Color(0xFFDFE5F0),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFA7C3FF),
    onPrimary = Color(0xFF173567),
    secondary = Color(0xFFCAB5F5),
    onSecondary = Color(0xFF34234F),
    secondaryContainer = Color(0xFF342947),
    onSecondaryContainer = Color(0xFFEBDEFF),
    tertiary = Color(0xFFFFBF82),
    tertiaryContainer = Color(0xFF4A301E),
    onTertiaryContainer = Color(0xFFFFE4CD),
    primaryContainer = Color(0xFF263C61),
    onPrimaryContainer = Color(0xFFDCE7FF),
    background = Color(0xFF0D1320),
    surface = Color(0xFF171F30),
    surfaceVariant = Color(0xFF242F44),
    onSurface = Color(0xFFEAF0FC),
    onSurfaceVariant = Color(0xFFAAB8CF),
    outlineVariant = Color(0xFF303D55),
)

@Composable
fun DriveCastTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        typography = Typography,
        content = content,
    )
}


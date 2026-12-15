package com.example.carwithin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF176456),
    onPrimary = Color.White,
    secondary = Color(0xFF48666A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2EBE4),
    onSecondaryContainer = Color(0xFF173E36),
    tertiary = Color(0xFF947144),
    primaryContainer = Color(0xFFDDEFE5),
    onPrimaryContainer = Color(0xFF163D35),
    background = Color(0xFFF5F6F2),
    surface = Color.White,
    surfaceVariant = Color(0xFFEBF0EA),
    onSurface = Color(0xFF142D30),
    onSurfaceVariant = Color(0xFF637574),
    outlineVariant = Color(0xFFDAE4DD),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFA3DDC6),
    onPrimary = Color(0xFF14362F),
    secondary = Color(0xFFA4C7C9),
    onSecondary = Color(0xFF113137),
    secondaryContainer = Color(0xFF263E3B),
    onSecondaryContainer = Color(0xFFD6EEE5),
    tertiary = Color(0xFFE4BF89),
    primaryContainer = Color(0xFF1B4039),
    onPrimaryContainer = Color(0xFFD9F5E7),
    background = Color(0xFF0B171C),
    surface = Color(0xFF14252C),
    surfaceVariant = Color(0xFF21383D),
    onSurface = Color(0xFFECF4ED),
    onSurfaceVariant = Color(0xFFACC3BE),
    outlineVariant = Color(0xFF2B4447),
)

@Composable
fun DriveCastTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        typography = Typography,
        content = content,
    )
}


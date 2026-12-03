package com.zouviro.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkBackground = Color(0xFF111315)
private val DarkSurface = Color(0xFF1C2023)
private val DarkSurfaceVariant = Color(0xFF262B2F)
private val DarkText = Color(0xFFF4F3EF)
private val DarkSecondaryText = Color(0xFF9BA2A8)

private val LightBackground = Color(0xFFF5F6F7)
private val LightSurface = Color(0xFFFFFFFF)
private val LightSurfaceVariant = Color(0xFFE8EAED)
private val LightText = Color(0xFF191C1F)
private val LightSecondaryText = Color(0xFF626A73)

@Composable
fun ZouviroTheme(
    darkTheme: Boolean = true,
    accentColor: Color = Color(0xFFE5AD45),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color(0xFF191919),
            secondary = accentColor,
            onSecondary = Color(0xFF191919),
            background = DarkBackground,
            onBackground = DarkText,
            surface = DarkSurface,
            onSurface = DarkText,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkSecondaryText,
            secondaryContainer = Color(0xFF393329),
            onSecondaryContainer = DarkText
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = accentColor,
            onSecondary = Color.White,
            background = LightBackground,
            onBackground = LightText,
            surface = LightSurface,
            onSurface = LightText,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightSecondaryText,
            secondaryContainer = accentColor.copy(alpha = 0.14f),
            onSecondaryContainer = LightText
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
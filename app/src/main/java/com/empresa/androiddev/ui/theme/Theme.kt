package com.empresa.androiddev.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable


private val vividColorScheme = lightColorScheme(
    primary = AzulMetalico,
    secondary = VivaMagenta,
    tertiary = GrisCarbon
)

private val darkColorScheme = darkColorScheme(
    primary = GrisPizzarraOscuro,
    secondary = AzulMarino,
    tertiary = CarbonOscuro
)

@Composable
fun AndroidDevTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkColorScheme else vividColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
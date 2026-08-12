package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme =
  darkColorScheme(
    primary = CosmicDarkPrimary,
    onPrimary = CosmicDarkOnPrimary,
    primaryContainer = CosmicDarkPrimaryContainer,
    onPrimaryContainer = CosmicDarkOnPrimaryContainer,
    secondary = CosmicDarkSecondary,
    tertiary = CosmicDarkTertiary,
    background = CosmicDarkBackground,
    onBackground = CosmicDarkOnBackground,
    surface = CosmicDarkSurface,
    onSurface = CosmicDarkOnSurface,
    surfaceVariant = CosmicDarkSurfaceVariant,
    onSurfaceVariant = CosmicDarkOnSurfaceVariant,
    outline = CosmicDarkOutline
  )

@Composable
fun GovMilestoneTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(colorScheme = DarkColorScheme, typography = Typography, content = content)
}

@Composable
fun STAR365Theme(
  content: @Composable () -> Unit,
) {
  GovMilestoneTheme(content = content)
}


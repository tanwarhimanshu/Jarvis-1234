package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JarvisDarkColorScheme = darkColorScheme(
    primary = JarvisCrimson,
    onPrimary = JarvisTextPrimary,
    primaryContainer = JarvisCrimsonSurface,
    onPrimaryContainer = JarvisNeonRed,
    secondary = JarvisNeonRed,
    onSecondary = JarvisTextPrimary,
    secondaryContainer = JarvisGraphite,
    onSecondaryContainer = JarvisTextPrimary,
    tertiary = JarvisStatusConnected,
    onTertiary = JarvisVoidBlack,
    background = JarvisVoidBlack,
    onBackground = JarvisTextPrimary,
    surface = JarvisObsidian,
    onSurface = JarvisTextPrimary,
    surfaceVariant = JarvisCarbon,
    onSurfaceVariant = JarvisTextSecondary,
    surfaceContainerLowest = JarvisVoidBlack,
    surfaceContainerLow = JarvisObsidian,
    surfaceContainer = JarvisCarbon,
    surfaceContainerHigh = JarvisGraphite,
    surfaceContainerHighest = JarvisGraphite,
    outline = JarvisSteelBorder,
    outlineVariant = JarvisCrimsonBorder,
    error = JarvisNeonRed,
    onError = JarvisTextPrimary,
    errorContainer = JarvisCrimsonSurface,
    onErrorContainer = JarvisTextPrimary
)

val JarvisShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JarvisTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JarvisDarkColorScheme,
        typography = JarvisTypography,
        shapes = JarvisShapes,
        content = content
    )
}

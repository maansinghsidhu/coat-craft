package com.northfield.coatcraft.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightBenchColors = lightColorScheme(
    primary = BenchLightPrimary,
    onPrimary = BenchLightOnPrimary,
    primaryContainer = BenchLightPrimaryContainer,
    onPrimaryContainer = BenchLightOnPrimaryContainer,
    secondary = BenchLightSecondary,
    onSecondary = BenchLightOnSecondary,
    secondaryContainer = BenchLightSecondaryContainer,
    onSecondaryContainer = BenchLightOnSecondaryContainer,
    tertiary = BenchLightTertiary,
    onTertiary = BenchLightOnTertiary,
    tertiaryContainer = BenchLightTertiaryContainer,
    onTertiaryContainer = BenchLightOnTertiaryContainer,
    background = BenchLightBackground,
    onBackground = BenchLightOnSurface,
    surface = BenchLightSurface,
    onSurface = BenchLightOnSurface,
    surfaceVariant = BenchLightSurfaceLow,
    onSurfaceVariant = BenchLightOnSurfaceVariant,
    surfaceContainerLow = BenchLightSurfaceLow,
    surfaceContainerHigh = BenchLightSurfaceHigh,
    outline = BenchLightOutline,
    outlineVariant = BenchLightOutlineVariant,
    error = BenchLightError,
    onError = BenchLightOnError,
)

private val DarkBenchColors = darkColorScheme(
    primary = BenchDarkPrimary,
    onPrimary = BenchDarkOnPrimary,
    primaryContainer = BenchDarkPrimaryContainer,
    onPrimaryContainer = BenchDarkOnPrimaryContainer,
    secondary = BenchDarkSecondary,
    onSecondary = BenchDarkOnSecondary,
    secondaryContainer = BenchDarkSecondaryContainer,
    onSecondaryContainer = BenchDarkOnSecondaryContainer,
    tertiary = BenchDarkTertiary,
    onTertiary = BenchDarkOnTertiary,
    tertiaryContainer = BenchDarkTertiaryContainer,
    onTertiaryContainer = BenchDarkOnTertiaryContainer,
    background = BenchDarkBackground,
    onBackground = BenchDarkOnSurface,
    surface = BenchDarkSurface,
    onSurface = BenchDarkOnSurface,
    surfaceVariant = BenchDarkSurfaceLow,
    onSurfaceVariant = BenchDarkOnSurfaceVariant,
    surfaceContainerLow = BenchDarkSurfaceLow,
    surfaceContainerHigh = BenchDarkSurfaceHigh,
    outline = BenchDarkOutline,
    outlineVariant = BenchDarkOutlineVariant,
    error = BenchDarkError,
    onError = BenchDarkOnError,
)

@Composable
fun CoatCraftTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkBenchColors
        else -> LightBenchColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CoatCraftTypography,
        content = content,
    )
}

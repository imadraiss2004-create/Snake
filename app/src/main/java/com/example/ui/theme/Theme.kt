package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val PixelSnakeColorScheme = lightColorScheme(
    primary = LcdDarkInk,
    onPrimary = LcdBase,
    primaryContainer = LcdBase,
    onPrimaryContainer = LcdDarkInk,
    secondary = ActionButtonPrimary,
    onSecondary = ActionButtonLabel,
    secondaryContainer = BezelSurface,
    onSecondaryContainer = BezelSilkscreen,
    tertiary = ShellSilkscreen,
    onTertiary = ShellHighlight,
    background = ShellBody,
    onBackground = LcdDarkInk,
    surface = ShellBody,
    onSurface = LcdDarkInk,
    surfaceVariant = ShellBodyLower,
    onSurfaceVariant = BezelSurfaceDark,
    outline = ShellShadow,
    outlineVariant = ShellDeepShadow
)

val MaterialTheme.handheldColors: HandheldColors
    @Composable
    @ReadOnlyComposable
    get() = LocalHandheldColors.current

@Composable
fun PixelSnakeTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalHandheldColors provides HandheldColors()) {
        MaterialTheme(
            colorScheme = PixelSnakeColorScheme,
            typography = PixelSnakeTypography,
            content = content
        )
    }
}

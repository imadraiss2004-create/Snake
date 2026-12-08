package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Classic Handheld Casing Palette
val ShellBody = Color(0xFFC8C6BC)
val ShellBodyLower = Color(0xFFB9B6AA)
val ShellHighlight = Color(0xFFE2E0D8)
val ShellShadow = Color(0xFF99968A)
val ShellDeepShadow = Color(0xFF727065)
val ShellSilkscreen = Color(0xFF333C6B)

// Recessed Bezel & Accents
val BezelSurface = Color(0xFF4B524C)
val BezelSurfaceDark = Color(0xFF383E39)
val BezelInnerWell = Color(0xFF232824)
val BezelSilkscreen = Color(0xFFCDD1C9)
val PowerLedOn = Color(0xFFD93829)
val PowerLedOff = Color(0xFF5A2520)
val PowerLedGlow = Color(0x66FF5544)
val AccentStripeBurgundy = Color(0xFF832747)
val AccentStripeNavy = Color(0xFF2D3975)

// Signature Dot-Matrix Green LCD Palette
val LcdBase = Color(0xFF9BBC0F)
val LcdBaseHighlight = Color(0xFFA8C91C)
val LcdBaseShadow = Color(0xFF88A90C)
val LcdGhostPixel = Color(0xFF8BAC0F)
val LcdMidInk = Color(0xFF306230)
val LcdDarkInk = Color(0xFF0F380F)

// Tactile Controls
val DpadSurface = Color(0xFF2A2D2A)
val DpadHighlight = Color(0xFF424742)
val DpadPressed = Color(0xFF171917)
val DpadChevron = Color(0xFF666C66)
val DpadWell = Color(0xFFABA89D)

val PillButtonSurface = Color(0xFF666862)
val PillButtonHighlight = Color(0xFF81847C)
val PillButtonPressed = Color(0xFF4B4D48)

val ActionButtonPrimary = Color(0xFF8E2948)
val ActionButtonHighlight = Color(0xFFAD395C)
val ActionButtonPressed = Color(0xFF691B33)
val ActionButtonLabel = Color(0xFFF5F3EC)

@Immutable
data class HandheldColors(
    val shellBody: Color = ShellBody,
    val shellBodyLower: Color = ShellBodyLower,
    val shellHighlight: Color = ShellHighlight,
    val shellShadow: Color = ShellShadow,
    val shellDeepShadow: Color = ShellDeepShadow,
    val shellSilkscreen: Color = ShellSilkscreen,
    val bezelSurface: Color = BezelSurface,
    val bezelSurfaceDark: Color = BezelSurfaceDark,
    val bezelInnerWell: Color = BezelInnerWell,
    val bezelSilkscreen: Color = BezelSilkscreen,
    val powerLedOn: Color = PowerLedOn,
    val powerLedOff: Color = PowerLedOff,
    val powerLedGlow: Color = PowerLedGlow,
    val accentStripeBurgundy: Color = AccentStripeBurgundy,
    val accentStripeNavy: Color = AccentStripeNavy,
    val lcdBase: Color = LcdBase,
    val lcdBaseHighlight: Color = LcdBaseHighlight,
    val lcdBaseShadow: Color = LcdBaseShadow,
    val lcdGhostPixel: Color = LcdGhostPixel,
    val lcdMidInk: Color = LcdMidInk,
    val lcdDarkInk: Color = LcdDarkInk,
    val dpadSurface: Color = DpadSurface,
    val dpadHighlight: Color = DpadHighlight,
    val dpadPressed: Color = DpadPressed,
    val dpadChevron: Color = DpadChevron,
    val dpadWell: Color = DpadWell,
    val pillButtonSurface: Color = PillButtonSurface,
    val pillButtonHighlight: Color = PillButtonHighlight,
    val pillButtonPressed: Color = PillButtonPressed,
    val actionButtonPrimary: Color = ActionButtonPrimary,
    val actionButtonHighlight: Color = ActionButtonHighlight,
    val actionButtonPressed: Color = ActionButtonPressed,
    val actionButtonLabel: Color = ActionButtonLabel
)

val LocalHandheldColors = staticCompositionLocalOf { HandheldColors() }

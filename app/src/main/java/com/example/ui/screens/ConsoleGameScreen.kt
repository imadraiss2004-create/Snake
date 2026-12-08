package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.R
import com.example.game.Direction
import com.example.game.GameFeedbackEvent
import com.example.game.GameMode
import com.example.game.GameStatus
import com.example.game.GameUiState
import com.example.ui.components.ConsolePillButton
import com.example.ui.components.ConsoleRoundActionButton
import com.example.ui.components.HandheldLcdUnit
import com.example.ui.components.SculptedCrossDpad
import com.example.ui.components.SpeakerGrille
import com.example.ui.theme.handheldColors
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun ConsoleGameScreen(
    gameState: GameUiState,
    feedbackEvents: SharedFlow<GameFeedbackEvent>,
    onDirectionPress: (Direction) -> Unit,
    onStartOrPausePress: () -> Unit,
    onRestartPress: () -> Unit,
    onModeTogglePress: () -> Unit,
    onConfirmModeSwitch: () -> Unit,
    onDismissModeSwitch: () -> Unit,
    onOpenScores: () -> Unit,
    onAutoPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors
    val haptic = LocalHapticFeedback.current

    // Auto-pause active run whenever app moves to background
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        onAutoPause()
    }

    // Play crisp tactile haptic feedback on fruit eaten and crash events
    LaunchedEffect(feedbackEvents) {
        feedbackEvents.collect { event ->
            when (event) {
                GameFeedbackEvent.FRUIT_EATEN -> {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }

                GameFeedbackEvent.CRASHED -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
        }
    }

    val primaryButtonGlyph = when (gameState.status) {
        GameStatus.READY -> stringResource(R.string.action_start)
        GameStatus.PLAYING -> stringResource(R.string.action_pause)
        GameStatus.PAUSED -> stringResource(R.string.action_resume)
        GameStatus.DYING -> "..."
        GameStatus.GAME_OVER -> stringResource(R.string.action_retry)
    }

    val modeBadge = if (gameState.mode == GameMode.CLASSIC) {
        stringResource(R.string.mode_classic)
    } else {
        stringResource(R.string.mode_wrap)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.shellHighlight, colors.shellBody, colors.shellBodyLower)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWideLandscape = maxWidth >= 600.dp && maxWidth > maxHeight

        if (isWideLandscape) {
            LandscapeConsoleLayout(
                gameState = gameState,
                primaryButtonGlyph = primaryButtonGlyph,
                modeBadge = modeBadge,
                onDirectionPress = onDirectionPress,
                onStartOrPausePress = onStartOrPausePress,
                onRestartPress = onRestartPress,
                onModeTogglePress = onModeTogglePress,
                onOpenScores = onOpenScores
            )
        } else {
            PortraitConsoleLayout(
                gameState = gameState,
                primaryButtonGlyph = primaryButtonGlyph,
                modeBadge = modeBadge,
                compactVertical = maxHeight < 680.dp,
                onDirectionPress = onDirectionPress,
                onStartOrPausePress = onStartOrPausePress,
                onRestartPress = onRestartPress,
                onModeTogglePress = onModeTogglePress,
                onOpenScores = onOpenScores
            )
        }
    }

    // Confirmation dialog when toggling wall mode during an active/paused run
    val targetMode = gameState.pendingModeSwitch
    if (targetMode != null) {
        val currentName = if (gameState.mode == GameMode.CLASSIC) {
            stringResource(R.string.mode_classic)
        } else {
            stringResource(R.string.mode_wrap)
        }
        val targetName = if (targetMode == GameMode.CLASSIC) {
            stringResource(R.string.mode_classic)
        } else {
            stringResource(R.string.mode_wrap)
        }

        AlertDialog(
            onDismissRequest = onDismissModeSwitch,
            shape = RoundedCornerShape(12.dp),
            containerColor = colors.shellHighlight,
            titleContentColor = colors.lcdDarkInk,
            textContentColor = colors.bezelSurfaceDark,
            title = {
                Text(
                    text = stringResource(R.string.switch_mode_title),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.switch_mode_message, currentName, targetName),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmModeSwitch) {
                    Text(
                        text = stringResource(R.string.action_switch_mode),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.actionButtonPrimary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissModeSwitch) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.shellSilkscreen
                    )
                }
            }
        )
    }
}

@Composable
private fun PortraitConsoleLayout(
    gameState: GameUiState,
    primaryButtonGlyph: String,
    modeBadge: String,
    compactVertical: Boolean,
    onDirectionPress: (Direction) -> Unit,
    onStartOrPausePress: () -> Unit,
    onRestartPress: () -> Unit,
    onModeTogglePress: () -> Unit,
    onOpenScores: () -> Unit
) {
    val colors = MaterialTheme.handheldColors
    val dpadArmSize = if (compactVertical) 54.dp else 62.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Recessed LCD screen unit centered within ergonomic console width
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .weight(1f, fill = false),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HandheldLcdUnit(
                gameState = gameState,
                onStartOrResume = onStartOrPausePress,
                onRestart = onRestartPress,
                onOpenScores = onOpenScores,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.console_brand),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.shellSilkscreen
                )
                Text(
                    text = if (gameState.mode == GameMode.CLASSIC) {
                        stringResource(R.string.mode_classic_desc)
                    } else {
                        stringResource(R.string.mode_wrap_desc)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.shellSilkscreen.copy(alpha = 0.78f)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.35f))

        // Main Tactile Controls Deck: Dedicated D-Pad + Classic Round Action Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SculptedCrossDpad(
                onDirectionPress = onDirectionPress,
                armSize = dpadArmSize
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ConsoleRoundActionButton(
                    label = stringResource(R.string.action_start) + "/" + stringResource(R.string.action_pause),
                    glyphText = primaryButtonGlyph,
                    contentDescriptionText = stringResource(R.string.cd_start_pause),
                    tag = "primary_action_button",
                    diameter = if (compactVertical) 68.dp else 76.dp,
                    onClick = onStartOrPausePress
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.35f))

        // Lower Shell Utility Pills (MODE / SCORES) + Molded Speaker Grille
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(bottom = 4.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ConsolePillButton(
                    label = stringResource(R.string.action_mode),
                    badgeText = modeBadge,
                    contentDescriptionText = stringResource(R.string.cd_mode_toggle),
                    tag = "mode_toggle_button",
                    onClick = onModeTogglePress
                )
                ConsolePillButton(
                    label = stringResource(R.string.action_scores),
                    badgeText = "TOP",
                    contentDescriptionText = stringResource(R.string.cd_open_scores),
                    tag = "open_scores_button",
                    onClick = onOpenScores
                )
            }

            SpeakerGrille(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 2.dp)
            )
        }
    }
}

@Composable
private fun LandscapeConsoleLayout(
    gameState: GameUiState,
    primaryButtonGlyph: String,
    modeBadge: String,
    onDirectionPress: (Direction) -> Unit,
    onStartOrPausePress: () -> Unit,
    onRestartPress: () -> Unit,
    onModeTogglePress: () -> Unit,
    onOpenScores: () -> Unit
) {
    val colors = MaterialTheme.handheldColors

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left side: Dedicated D-Pad
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.console_brand),
                style = MaterialTheme.typography.titleSmall,
                color = colors.shellSilkscreen
            )
            Spacer(modifier = Modifier.height(14.dp))
            SculptedCrossDpad(
                onDirectionPress = onDirectionPress,
                armSize = 58.dp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Center: Recessed LCD Screen Unit
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 380.dp)
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            HandheldLcdUnit(
                gameState = gameState,
                onStartOrResume = onStartOrPausePress,
                onRestart = onRestartPress,
                onOpenScores = onOpenScores
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Right side: Action Button + Utility Pills + Speaker Grille
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ConsoleRoundActionButton(
                label = stringResource(R.string.action_start) + "/" + stringResource(R.string.action_pause),
                glyphText = primaryButtonGlyph,
                contentDescriptionText = stringResource(R.string.cd_start_pause),
                tag = "primary_action_button",
                diameter = 74.dp,
                onClick = onStartOrPausePress
            )
            ConsolePillButton(
                label = stringResource(R.string.action_mode),
                badgeText = modeBadge,
                contentDescriptionText = stringResource(R.string.cd_mode_toggle),
                tag = "mode_toggle_button",
                onClick = onModeTogglePress
            )
            ConsolePillButton(
                label = stringResource(R.string.action_scores),
                badgeText = "TOP",
                contentDescriptionText = stringResource(R.string.cd_open_scores),
                tag = "open_scores_button",
                onClick = onOpenScores
            )
            SpeakerGrille()
        }
    }
}

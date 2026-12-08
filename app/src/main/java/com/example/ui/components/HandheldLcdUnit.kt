package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameMode
import com.example.game.GameStatus
import com.example.game.GameUiState
import com.example.ui.theme.handheldColors
import java.util.Locale

@Composable
fun HandheldLcdUnit(
    gameState: GameUiState,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenScores: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors
    val bezelShape = RoundedCornerShape(
        topStart = 14.dp,
        topEnd = 14.dp,
        bottomStart = 14.dp,
        bottomEnd = 34.dp
    )

    Column(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = bezelShape)
            .clip(bezelShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.bezelSurface, colors.bezelSurfaceDark)
                )
            )
            .border(2.dp, colors.shellDeepShadow.copy(alpha = 0.6f), bezelShape)
            .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 14.dp)
    ) {
        // Bezel decorative header stripes + model silkscreen
        BezelTopStripeHeader()

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Battery Power LED indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(end = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(colors.powerLedGlow),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.powerLedOn)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.battery_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.bezelSilkscreen.copy(alpha = 0.8f),
                    maxLines = 1
                )
            }

            // Sunken green LCD viewport container
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.bezelInnerWell)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.lcdBase)
            ) {
                // Live LCD HUD Strip
                LcdHudStrip(gameState = gameState)

                HorizontalDivider(
                    thickness = 1.5.dp,
                    color = colors.lcdDarkInk
                )

                // Square Dot-Matrix Playfield + Crisp Pixel Overlays
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    LcdPixelMatrixCanvas(
                        gameState = gameState,
                        modifier = Modifier.fillMaxSize()
                    )

                    LcdStatusOverlays(
                        gameState = gameState,
                        onStartOrResume = onStartOrResume,
                        onRestart = onRestart,
                        onOpenScores = onOpenScores
                    )
                }
            }
        }
    }
}

@Composable
private fun BezelTopStripeHeader() {
    val colors = MaterialTheme.handheldColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(colors.accentStripeBurgundy)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(colors.accentStripeNavy)
            )
        }
        Text(
            text = stringResource(R.string.console_model),
            style = MaterialTheme.typography.labelSmall,
            color = colors.bezelSilkscreen,
            modifier = Modifier.padding(horizontal = 8.dp),
            maxLines = 1
        )
        Column(modifier = Modifier.width(28.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(colors.accentStripeBurgundy)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(colors.accentStripeNavy)
            )
        }
    }
}

@Composable
private fun LcdHudStrip(gameState: GameUiState) {
    val colors = MaterialTheme.handheldColors
    val modeLabel = if (gameState.mode == GameMode.CLASSIC) {
        stringResource(R.string.mode_classic)
    } else {
        stringResource(R.string.mode_wrap)
    }
    val displayBest = maxOf(gameState.currentModeBest, gameState.score)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.lcdBaseHighlight)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.hud_score),
                style = MaterialTheme.typography.labelSmall,
                color = colors.lcdMidInk
            )
            Text(
                text = String.format(Locale.US, "%04d", gameState.score),
                style = MaterialTheme.typography.titleMedium,
                color = colors.lcdDarkInk,
                modifier = Modifier.testTag("hud_score_value")
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ModeRuleChip(label = modeLabel, active = true)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${stringResource(R.string.hud_speed)} ${String.format(Locale.US, "%02d", gameState.speedLevel)}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.lcdDarkInk
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.hud_best),
                style = MaterialTheme.typography.labelSmall,
                color = colors.lcdMidInk
            )
            Text(
                text = String.format(Locale.US, "%04d", displayBest),
                style = MaterialTheme.typography.titleMedium,
                color = colors.lcdDarkInk,
                modifier = Modifier.testTag("hud_best_value")
            )
        }
    }
}

@Composable
private fun LcdStatusOverlays(
    gameState: GameUiState,
    onStartOrResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenScores: () -> Unit
) {
    val colors = MaterialTheme.handheldColors
    val blinkTransition = rememberInfiniteTransition(label = "lcd_prompt_blink")
    val blinkAlpha by blinkTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink_alpha"
    )

    // READY OVERLAY
    AnimatedVisibility(
        visible = gameState.status == GameStatus.READY,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(150))
    ) {
        LcdModalCard(modifier = Modifier.testTag("ready_overlay")) {
            Text(
                text = stringResource(R.string.ready_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.lcdDarkInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            val ruleDesc = if (gameState.mode == GameMode.CLASSIC) {
                "${stringResource(R.string.mode_classic)} • ${stringResource(R.string.mode_classic_desc)}"
            } else {
                "${stringResource(R.string.mode_wrap)} • ${stringResource(R.string.mode_wrap_desc)}"
            }
            Text(
                text = ruleDesc,
                style = MaterialTheme.typography.labelSmall,
                color = colors.lcdMidInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            LcdInlineButton(
                label = stringResource(R.string.action_start),
                inverted = true,
                tag = "lcd_start_button",
                onClick = onStartOrResume
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.ready_prompt),
                style = MaterialTheme.typography.labelSmall,
                color = colors.lcdDarkInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(blinkAlpha)
            )
        }
    }

    // PAUSED OVERLAY
    AnimatedVisibility(
        visible = gameState.status == GameStatus.PAUSED,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(120))
    ) {
        LcdModalCard(modifier = Modifier.testTag("paused_overlay")) {
            Text(
                text = stringResource(R.string.paused_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.lcdDarkInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.paused_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = colors.lcdMidInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LcdInlineButton(
                    label = stringResource(R.string.action_resume),
                    inverted = true,
                    tag = "lcd_resume_button",
                    onClick = onStartOrResume
                )
                LcdInlineButton(
                    label = stringResource(R.string.action_restart),
                    inverted = false,
                    tag = "lcd_restart_button",
                    onClick = onRestart
                )
            }
        }
    }

    // GAME OVER OVERLAY
    AnimatedVisibility(
        visible = gameState.status == GameStatus.GAME_OVER,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(120))
    ) {
        LcdModalCard(modifier = Modifier.testTag("game_over_overlay")) {
            Text(
                text = stringResource(R.string.game_over_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.lcdDarkInk,
                textAlign = TextAlign.Center
            )
            if (gameState.isNewBest) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(colors.lcdDarkInk, RoundedCornerShape(3.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.new_best_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.lcdBase
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${stringResource(R.string.hud_score)} ${String.format(Locale.US, "%04d", gameState.score)}",
                style = MaterialTheme.typography.titleMedium,
                color = colors.lcdDarkInk
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${stringResource(R.string.final_length_fmt, gameState.snake.size)}  •  ${
                    stringResource(R.string.final_time_fmt, formatDuration(gameState.elapsedSeconds))
                }",
                style = MaterialTheme.typography.labelSmall,
                color = colors.lcdMidInk
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LcdInlineButton(
                    label = stringResource(R.string.action_retry),
                    inverted = true,
                    tag = "lcd_retry_button",
                    onClick = onStartOrResume
                )
                LcdInlineButton(
                    label = stringResource(R.string.action_scores),
                    inverted = false,
                    tag = "lcd_scores_button",
                    onClick = onOpenScores
                )
            }
        }
    }
}

@Composable
private fun LcdModalCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.handheldColors
    Column(
        modifier = modifier
            .padding(14.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(colors.lcdBase.copy(alpha = 0.94f))
            .border(2.dp, colors.lcdDarkInk, RoundedCornerShape(4.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
    }
}

@Composable
private fun LcdInlineButton(
    label: String,
    inverted: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.handheldColors
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 84.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (inverted) colors.lcdDarkInk else colors.lcdBase)
            .border(1.5.dp, colors.lcdDarkInk, RoundedCornerShape(3.dp))
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (inverted) colors.lcdBase else colors.lcdDarkInk
        )
    }
}

fun formatDuration(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val mins = clamped / 60
    val secs = clamped % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

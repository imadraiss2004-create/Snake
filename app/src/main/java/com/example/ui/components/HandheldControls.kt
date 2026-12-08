package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Direction
import com.example.ui.theme.handheldColors

@Composable
fun SculptedCrossDpad(
    onDirectionPress: (Direction) -> Unit,
    modifier: Modifier = Modifier,
    armSize: Dp = 62.dp
) {
    val colors = MaterialTheme.handheldColors
    val padSize = armSize * 3
    val wellSize = padSize + 18.dp

    Box(
        modifier = modifier.size(wellSize),
        contentAlignment = Alignment.Center
    ) {
        // Recessed circular plastic dish molded into the handheld shell
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(colors.shellShadow, colors.dpadWell, colors.shellHighlight)
                    )
                )
                .border(1.5.dp, colors.shellShadow.copy(alpha = 0.7f), CircleShape)
        )

        // Raised cross D-pad body
        Box(
            modifier = Modifier.size(padSize),
            contentAlignment = Alignment.Center
        ) {
            // Center pivot block with subtle concave dimple
            Box(
                modifier = Modifier
                    .size(armSize + 2.dp)
                    .background(colors.dpadSurface),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(armSize * 0.46f)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(colors.dpadPressed, colors.dpadSurface)
                            )
                        )
                        .border(1.dp, colors.dpadHighlight.copy(alpha = 0.35f), CircleShape)
                )
            }

            // UP Arm
            DpadArmButton(
                direction = Direction.UP,
                icon = Icons.Rounded.KeyboardArrowUp,
                description = stringResource(R.string.cd_dpad_up),
                tag = "dpad_up",
                shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 2.dp, bottomEnd = 2.dp),
                armSize = armSize,
                onDirectionPress = onDirectionPress,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // DOWN Arm
            DpadArmButton(
                direction = Direction.DOWN,
                icon = Icons.Rounded.KeyboardArrowDown,
                description = stringResource(R.string.cd_dpad_down),
                tag = "dpad_down",
                shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp, bottomStart = 10.dp, bottomEnd = 10.dp),
                armSize = armSize,
                onDirectionPress = onDirectionPress,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // LEFT Arm
            DpadArmButton(
                direction = Direction.LEFT,
                icon = Icons.Rounded.KeyboardArrowLeft,
                description = stringResource(R.string.cd_dpad_left),
                tag = "dpad_left",
                shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 2.dp, bottomEnd = 2.dp),
                armSize = armSize,
                onDirectionPress = onDirectionPress,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            // RIGHT Arm
            DpadArmButton(
                direction = Direction.RIGHT,
                icon = Icons.Rounded.KeyboardArrowRight,
                description = stringResource(R.string.cd_dpad_right),
                tag = "dpad_right",
                shape = RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp, topStart = 2.dp, bottomStart = 2.dp),
                armSize = armSize,
                onDirectionPress = onDirectionPress,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
private fun DpadArmButton(
    direction: Direction,
    icon: ImageVector,
    description: String,
    tag: String,
    shape: RoundedCornerShape,
    armSize: Dp,
    onDirectionPress: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var firedOnPress by remember { mutableStateOf(false) }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    firedOnPress = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDirectionPress(direction)
                }

                is PressInteraction.Cancel -> {
                    firedOnPress = false
                }
            }
        }
    }

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 0.dp,
        animationSpec = spring(stiffness = 900f),
        label = "dpad_press_offset"
    )

    val faceBrush = if (isPressed) {
        Brush.verticalGradient(listOf(colors.dpadPressed, colors.dpadSurface))
    } else {
        Brush.verticalGradient(listOf(colors.dpadHighlight, colors.dpadSurface))
    }

    Box(
        modifier = modifier
            .size(armSize)
            .offset(y = pressOffset)
            .shadow(elevation = if (isPressed) 1.dp else 4.dp, shape = shape)
            .clip(shape)
            .background(faceBrush)
            .border(
                width = 1.dp,
                color = if (isPressed) colors.dpadPressed else colors.dpadHighlight.copy(alpha = 0.6f),
                shape = shape
            )
            .testTag(tag)
            .semantics {
                contentDescription = description
                role = Role.Button
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = colors.lcdBase),
                onClick = {
                    if (firedOnPress) {
                        firedOnPress = false
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDirectionPress(direction)
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isPressed) colors.lcdBase else colors.dpadChevron,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
fun ConsoleRoundActionButton(
    label: String,
    glyphText: String,
    contentDescriptionText: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    diameter: Dp = 74.dp
) {
    val colors = MaterialTheme.handheldColors
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 2.5.dp else 0.dp,
        animationSpec = spring(stiffness = 800f),
        label = "round_btn_press"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(diameter + 10.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(colors.shellShadow, colors.dpadWell, colors.shellHighlight)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(diameter)
                    .offset(y = pressOffset)
                    .shadow(elevation = if (isPressed) 1.dp else 6.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(
                        if (isPressed) {
                            Brush.radialGradient(
                                colors = listOf(colors.actionButtonPressed, colors.actionButtonPrimary)
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(colors.actionButtonHighlight, colors.actionButtonPrimary)
                            )
                        }
                    )
                    .border(1.5.dp, colors.actionButtonPressed, CircleShape)
                    .testTag(tag)
                    .semantics {
                        contentDescription = contentDescriptionText
                        role = Role.Button
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, color = colors.actionButtonLabel),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onClick()
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = glyphText,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.actionButtonLabel,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.shellSilkscreen
        )
    }
}

@Composable
fun ConsolePillButton(
    label: String,
    badgeText: String? = null,
    contentDescriptionText: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 1.5.dp else 0.dp,
        animationSpec = spring(stiffness = 800f),
        label = "pill_press"
    )

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 76.dp, minHeight = 48.dp)
            .testTag(tag)
            .semantics(mergeDescendants = true) {
                contentDescription = contentDescriptionText
                role = Role.Button
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 38.dp),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(72.dp)
                .height(22.dp)
                .offset(y = pressOffset)
                .shadow(elevation = if (isPressed) 0.5.dp else 3.dp, shape = RoundedCornerShape(11.dp))
                .clip(RoundedCornerShape(11.dp))
                .background(
                    if (isPressed) {
                        Brush.verticalGradient(listOf(colors.pillButtonPressed, colors.pillButtonSurface))
                    } else {
                        Brush.verticalGradient(listOf(colors.pillButtonHighlight, colors.pillButtonSurface))
                    }
                )
                .border(1.dp, colors.pillButtonPressed, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (badgeText != null) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.shellHighlight,
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.shellSilkscreen,
            maxLines = 1
        )
    }
}

@Composable
fun SpeakerGrille(
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors
    Canvas(modifier = modifier.size(width = 64.dp, height = 36.dp)) {
        rotate(degrees = -26f) {
            val slotCount = 5
            val slotWidth = size.width * 0.08f
            val slotHeight = size.height * 0.85f
            val spacing = size.width / (slotCount + 1)
            for (i in 0 until slotCount) {
                val x = spacing * (i + 0.7f)
                val y = (size.height - slotHeight) / 2f
                drawRoundRect(
                    color = colors.shellDeepShadow,
                    topLeft = Offset(x, y),
                    size = Size(slotWidth, slotHeight),
                    cornerRadius = CornerRadius(slotWidth / 2f, slotWidth / 2f)
                )
                drawRoundRect(
                    color = colors.shellHighlight.copy(alpha = 0.5f),
                    topLeft = Offset(x + slotWidth * 0.7f, y + 1f),
                    size = Size(slotWidth * 0.25f, slotHeight - 2f),
                    cornerRadius = CornerRadius(slotWidth / 4f, slotWidth / 4f)
                )
            }
        }
    }
}

@Composable
fun ModeRuleChip(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) colors.lcdDarkInk else colors.lcdBase)
            .border(1.dp, colors.lcdDarkInk, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) colors.lcdBase else colors.lcdDarkInk
        )
    }
}

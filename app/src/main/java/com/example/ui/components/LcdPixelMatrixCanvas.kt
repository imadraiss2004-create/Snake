package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.game.Direction
import com.example.game.GameMode
import com.example.game.GameStatus
import com.example.game.GameUiState
import com.example.game.GridPoint
import com.example.ui.theme.handheldColors
import kotlin.math.abs
import kotlin.math.min

@Composable
fun LcdPixelMatrixCanvas(
    gameState: GameUiState,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors
    val boardDescription = stringResource(R.string.cd_lcd_board)

    val infiniteTransition = rememberInfiniteTransition(label = "lcd_fruit_pulse")
    val fruitPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fruit_pulse_alpha"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = boardDescription }
    ) {
        // Backlit olive-lime LCD glass base with subtle diagonal light sheen
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(colors.lcdBaseHighlight, colors.lcdBase, colors.lcdBaseShadow),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )

        val gridSize = gameState.gridSize
        val outerMargin = min(size.width, size.height) * 0.032f
        val playAreaSize = min(size.width, size.height) - outerMargin * 2f
        val originX = (size.width - playAreaSize) / 2f
        val originY = (size.height - playAreaSize) / 2f
        val cellSize = playAreaSize / gridSize.toFloat()
        val cellGap = (cellSize * 0.12f).coerceAtLeast(1f)

        // 1. Draw recessed wall frame distinguishing CLASSIC (solid) vs WRAP (dashed portal border)
        drawWallFrame(
            originX = originX,
            originY = originY,
            playAreaSize = playAreaSize,
            mode = gameState.mode,
            darkInk = colors.lcdDarkInk,
            midInk = colors.lcdMidInk,
            gridSize = gridSize
        )

        // 2. Draw faint unlit LCD ghost-pixel matrix across every cell
        val innerPadding = cellSize * 0.08f
        val pixelSize = (cellSize - cellGap).coerceAtLeast(1f)
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                val left = originX + x * cellSize + cellGap / 2f
                val top = originY + y * cellSize + cellGap / 2f
                drawRect(
                    color = colors.lcdGhostPixel,
                    topLeft = Offset(left, top),
                    size = Size(pixelSize, pixelSize)
                )
            }
        }

        // 3. Draw pulsing pixel-art fruit
        val food = gameState.food
        if (food != null) {
            drawPixelFruit(
                point = food,
                originX = originX,
                originY = originY,
                cellSize = cellSize,
                darkInk = colors.lcdDarkInk,
                midInk = colors.lcdMidInk,
                pulse = fruitPulse
            )
        }

        // 4. Draw pixel snake (respecting dying blink animation)
        val shouldDrawSnake = gameState.status != GameStatus.DYING || gameState.dyingFlashVisible
        if (shouldDrawSnake && gameState.snake.isNotEmpty()) {
            drawPixelSnake(
                snake = gameState.snake,
                direction = gameState.direction,
                originX = originX,
                originY = originY,
                cellSize = cellSize,
                cellGap = cellGap,
                innerPadding = innerPadding,
                darkInk = colors.lcdDarkInk,
                midInk = colors.lcdMidInk,
                lcdBase = colors.lcdBase
            )
        }

        // 5. Subtle recessed polarizer top-left shadow
        drawLine(
            color = colors.lcdMidInk.copy(alpha = 0.25f),
            start = Offset(0f, 1.5f),
            end = Offset(size.width, 1.5f),
            strokeWidth = 3f
        )
        drawLine(
            color = colors.lcdMidInk.copy(alpha = 0.20f),
            start = Offset(1.5f, 0f),
            end = Offset(1.5f, size.height),
            strokeWidth = 3f
        )
    }
}

private fun DrawScope.drawWallFrame(
    originX: Float,
    originY: Float,
    playAreaSize: Float,
    mode: GameMode,
    darkInk: Color,
    midInk: Color,
    gridSize: Int
) {
    val frameInset = (playAreaSize * 0.012f).coerceAtLeast(2.5f)
    val left = originX - frameInset
    val top = originY - frameInset
    val frameSize = playAreaSize + frameInset * 2f

    when (mode) {
        GameMode.CLASSIC -> {
            // Solid crisp double-pixel wall frame signaling wall collision
            drawRect(
                color = darkInk,
                topLeft = Offset(left, top),
                size = Size(frameSize, frameSize),
                style = Stroke(width = (frameInset * 1.15f).coerceAtLeast(2.5f))
            )
        }

        GameMode.WRAP_AROUND -> {
            // Dashed open-edge pixel border signaling seamless edge wrap-around
            val step = frameSize / gridSize.toFloat()
            val dashWidth = step * 0.45f
            val stroke = (frameInset * 0.9f).coerceAtLeast(2f)

            for (i in 0 until gridSize) {
                val segStart = i * step + step * 0.275f
                // Top & bottom dashes
                drawLine(
                    color = midInk,
                    start = Offset(left + segStart, top),
                    end = Offset(left + segStart + dashWidth, top),
                    strokeWidth = stroke
                )
                drawLine(
                    color = midInk,
                    start = Offset(left + segStart, top + frameSize),
                    end = Offset(left + segStart + dashWidth, top + frameSize),
                    strokeWidth = stroke
                )
                // Left & right dashes
                drawLine(
                    color = midInk,
                    start = Offset(left, top + segStart),
                    end = Offset(left, top + segStart + dashWidth),
                    strokeWidth = stroke
                )
                drawLine(
                    color = midInk,
                    start = Offset(left + frameSize, top + segStart),
                    end = Offset(left + frameSize, top + segStart + dashWidth),
                    strokeWidth = stroke
                )
            }
        }
    }
}

private fun DrawScope.drawPixelFruit(
    point: GridPoint,
    originX: Float,
    originY: Float,
    cellSize: Float,
    darkInk: Color,
    midInk: Color,
    pulse: Float
) {
    val cellLeft = originX + point.x * cellSize
    val cellTop = originY + point.y * cellSize
    val sub = cellSize / 3f
    val pad = (cellSize * 0.04f).coerceAtLeast(0.5f)
    val ink = if (pulse > 0.2f) darkInk else midInk

    // Classic 4-petal dot-matrix diamond fruit (top, bottom, left, right sub-pixels + pulsing core)
    drawRect(
        color = ink,
        topLeft = Offset(cellLeft + sub + pad, cellTop + pad),
        size = Size(sub - pad * 2f, sub - pad * 2f)
    )
    drawRect(
        color = ink,
        topLeft = Offset(cellLeft + sub + pad, cellTop + sub * 2f + pad),
        size = Size(sub - pad * 2f, sub - pad * 2f)
    )
    drawRect(
        color = ink,
        topLeft = Offset(cellLeft + pad, cellTop + sub + pad),
        size = Size(sub - pad * 2f, sub - pad * 2f)
    )
    drawRect(
        color = ink,
        topLeft = Offset(cellLeft + sub * 2f + pad, cellTop + sub + pad),
        size = Size(sub - pad * 2f, sub - pad * 2f)
    )
    if (pulse > 0.5f) {
        drawRect(
            color = midInk,
            topLeft = Offset(cellLeft + sub + pad, cellTop + sub + pad),
            size = Size(sub - pad * 2f, sub - pad * 2f)
        )
    }
}

private fun DrawScope.drawPixelSnake(
    snake: List<GridPoint>,
    direction: Direction,
    originX: Float,
    originY: Float,
    cellSize: Float,
    cellGap: Float,
    innerPadding: Float,
    darkInk: Color,
    midInk: Color,
    lcdBase: Color
) {
    val blockSize = (cellSize - cellGap).coerceAtLeast(1f)

    // Draw subtle connector bridges between adjacent non-wrapping segments
    for (i in 0 until snake.lastIndex) {
        val current = snake[i]
        val next = snake[i + 1]
        val dx = next.x - current.x
        val dy = next.y - current.y
        if (abs(dx) + abs(dy) == 1) {
            val minX = min(current.x, next.x)
            val minY = min(current.y, next.y)
            val bridgeThickness = blockSize * 0.56f
            val offsetInside = (cellSize - bridgeThickness) / 2f
            if (dx != 0) {
                drawRect(
                    color = darkInk,
                    topLeft = Offset(
                        originX + minX * cellSize + cellSize * 0.5f,
                        originY + minY * cellSize + offsetInside
                    ),
                    size = Size(cellSize, bridgeThickness)
                )
            } else {
                drawRect(
                    color = darkInk,
                    topLeft = Offset(
                        originX + minX * cellSize + offsetInside,
                        originY + minY * cellSize + cellSize * 0.5f
                    ),
                    size = Size(bridgeThickness, cellSize)
                )
            }
        }
    }

    // Draw each segment from tail to head
    for (index in snake.lastIndex downTo 0) {
        val seg = snake[index]
        val left = originX + seg.x * cellSize + cellGap / 2f
        val top = originY + seg.y * cellSize + cellGap / 2f

        when (index) {
            0 -> {
                // Crisp full head block with directional pixel eyes
                drawRect(
                    color = darkInk,
                    topLeft = Offset(left, top),
                    size = Size(blockSize, blockSize)
                )
                val eyeSize = (blockSize * 0.22f).coerceAtLeast(1.8f)
                val nearEdge = blockSize * 0.16f
                val farEdge = blockSize - nearEdge - eyeSize
                val (eye1, eye2) = when (direction) {
                    Direction.RIGHT -> Pair(
                        Offset(left + farEdge, top + nearEdge),
                        Offset(left + farEdge, top + farEdge)
                    )
                    Direction.LEFT -> Pair(
                        Offset(left + nearEdge, top + nearEdge),
                        Offset(left + nearEdge, top + farEdge)
                    )
                    Direction.UP -> Pair(
                        Offset(left + nearEdge, top + nearEdge),
                        Offset(left + farEdge, top + nearEdge)
                    )
                    Direction.DOWN -> Pair(
                        Offset(left + nearEdge, top + farEdge),
                        Offset(left + farEdge, top + farEdge)
                    )
                }
                drawRect(color = lcdBase, topLeft = eye1, size = Size(eyeSize, eyeSize))
                drawRect(color = lcdBase, topLeft = eye2, size = Size(eyeSize, eyeSize))
            }

            snake.lastIndex -> {
                // Slightly tapered pixel tail tip
                val tailInset = blockSize * 0.14f
                drawRect(
                    color = darkInk,
                    topLeft = Offset(left + tailInset, top + tailInset),
                    size = Size(blockSize - tailInset * 2f, blockSize - tailInset * 2f)
                )
            }

            else -> {
                // Body segment with subtle classic dot-matrix hollow pixel highlight
                drawRect(
                    color = darkInk,
                    topLeft = Offset(left, top),
                    size = Size(blockSize, blockSize)
                )
                val coreInset = (innerPadding + blockSize * 0.24f)
                val coreSize = (blockSize - coreInset * 2f).coerceAtLeast(1.5f)
                if (index % 2 == 0) {
                    drawRect(
                        color = midInk,
                        topLeft = Offset(left + coreInset, top + coreInset),
                        size = Size(coreSize, coreSize)
                    )
                }
            }
        }
    }
}

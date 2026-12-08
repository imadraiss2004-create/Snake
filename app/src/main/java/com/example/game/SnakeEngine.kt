package com.example.game

import kotlin.random.Random

sealed interface StepResult {
    data class Moved(
        val snake: List<GridPoint>,
        val food: GridPoint?,
        val ateFood: Boolean
    ) : StepResult

    data class BoardCleared(
        val snake: List<GridPoint>
    ) : StepResult

    data object Collision : StepResult
}

object SnakeEngine {
    const val GRID_SIZE = 18
    const val POINTS_PER_FRUIT = 10
    const val MAX_SPEED_LEVEL = 10

    fun initialSnake(gridSize: Int = GRID_SIZE): List<GridPoint> {
        val midY = gridSize / 2
        val headX = gridSize / 2
        return listOf(
            GridPoint(headX, midY),
            GridPoint(headX - 1, midY),
            GridPoint(headX - 2, midY),
            GridPoint(headX - 3, midY)
        )
    }

    fun initialFood(gridSize: Int = GRID_SIZE): GridPoint {
        val midY = gridSize / 2
        return GridPoint((gridSize / 2 + 4).coerceAtMost(gridSize - 2), midY)
    }

    fun spawnFood(
        snake: List<GridPoint>,
        gridSize: Int = GRID_SIZE,
        random: Random = Random.Default
    ): GridPoint? {
        val occupied = snake.toHashSet()
        val available = ArrayList<GridPoint>(gridSize * gridSize - occupied.size)
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                val pt = GridPoint(x, y)
                if (pt !in occupied) {
                    available.add(pt)
                }
            }
        }
        if (available.isEmpty()) return null
        return available[random.nextInt(available.size)]
    }

    fun speedLevelForScore(score: Int): Int {
        val fruitsEaten = score / POINTS_PER_FRUIT
        return (1 + fruitsEaten / 4).coerceIn(1, MAX_SPEED_LEVEL)
    }

    fun tickDelayMillis(speedLevel: Int): Long {
        val clamped = speedLevel.coerceIn(1, MAX_SPEED_LEVEL)
        return (165L - (clamped - 1) * 10L).coerceAtLeast(75L)
    }

    fun step(
        snake: List<GridPoint>,
        direction: Direction,
        food: GridPoint?,
        mode: GameMode,
        gridSize: Int = GRID_SIZE,
        random: Random = Random.Default
    ): StepResult {
        if (snake.isEmpty()) return StepResult.Collision

        val head = snake.first()
        val rawX = head.x + direction.dx
        val rawY = head.y + direction.dy

        val nextHead = when (mode) {
            GameMode.CLASSIC -> {
                if (rawX !in 0 until gridSize || rawY !in 0 until gridSize) {
                    return StepResult.Collision
                }
                GridPoint(rawX, rawY)
            }
            GameMode.WRAP_AROUND -> {
                val wrappedX = ((rawX % gridSize) + gridSize) % gridSize
                val wrappedY = ((rawY % gridSize) + gridSize) % gridSize
                GridPoint(wrappedX, wrappedY)
            }
        }

        val ateFood = food != null && nextHead == food
        val bodyToCheck = if (ateFood) snake else snake.dropLast(1)
        if (nextHead in bodyToCheck) {
            return StepResult.Collision
        }

        val nextSnake = buildList(snake.size + if (ateFood) 1 else 0) {
            add(nextHead)
            addAll(bodyToCheck)
        }

        if (ateFood) {
            val nextFood = spawnFood(nextSnake, gridSize, random)
                ?: return StepResult.BoardCleared(nextSnake)
            return StepResult.Moved(
                snake = nextSnake,
                food = nextFood,
                ateFood = true
            )
        }

        return StepResult.Moved(
            snake = nextSnake,
            food = food,
            ateFood = false
        )
    }
}

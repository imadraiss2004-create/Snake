package com.example

import com.example.game.Direction
import com.example.game.GameMode
import com.example.game.GridPoint
import com.example.game.SnakeEngine
import com.example.game.StepResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SnakeEngineTest {

    @Test
    fun `classic mode collides with all walls`() {
        val rightEdgeSnake = listOf(GridPoint(17, 5), GridPoint(16, 5), GridPoint(15, 5))
        val rightResult = SnakeEngine.step(
            snake = rightEdgeSnake,
            direction = Direction.RIGHT,
            food = GridPoint(0, 0),
            mode = GameMode.CLASSIC
        )
        assertTrue(rightResult is StepResult.Collision)

        val topEdgeSnake = listOf(GridPoint(5, 0), GridPoint(5, 1), GridPoint(5, 2))
        val topResult = SnakeEngine.step(
            snake = topEdgeSnake,
            direction = Direction.UP,
            food = GridPoint(10, 10),
            mode = GameMode.CLASSIC
        )
        assertTrue(topResult is StepResult.Collision)
    }

    @Test
    fun `wrap around mode teleports across opposite borders`() {
        val rightEdgeSnake = listOf(GridPoint(17, 5), GridPoint(16, 5), GridPoint(15, 5))
        val rightWrap = SnakeEngine.step(
            snake = rightEdgeSnake,
            direction = Direction.RIGHT,
            food = GridPoint(3, 3),
            mode = GameMode.WRAP_AROUND
        )
        assertTrue(rightWrap is StepResult.Moved)
        val movedRight = rightWrap as StepResult.Moved
        assertEquals(GridPoint(0, 5), movedRight.snake.first())
        assertFalse(movedRight.ateFood)

        val topEdgeSnake = listOf(GridPoint(4, 0), GridPoint(4, 1), GridPoint(4, 2))
        val topWrap = SnakeEngine.step(
            snake = topEdgeSnake,
            direction = Direction.UP,
            food = GridPoint(3, 3),
            mode = GameMode.WRAP_AROUND
        )
        assertTrue(topWrap is StepResult.Moved)
        assertEquals(GridPoint(4, 17), (topWrap as StepResult.Moved).snake.first())
    }

    @Test
    fun `eating food grows snake and respawns food on free cell`() {
        val snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5))
        val food = GridPoint(6, 5)
        val result = SnakeEngine.step(
            snake = snake,
            direction = Direction.RIGHT,
            food = food,
            mode = GameMode.CLASSIC,
            random = Random(42)
        )
        assertTrue(result is StepResult.Moved)
        val moved = result as StepResult.Moved
        assertTrue(moved.ateFood)
        assertEquals(4, moved.snake.size)
        assertEquals(GridPoint(6, 5), moved.snake.first())
        assertNotNull(moved.food)
        assertFalse(moved.food!! in moved.snake)
    }

    @Test
    fun `moving into vacating tail cell is allowed when not eating`() {
        val snake = listOf(
            GridPoint(5, 5),
            GridPoint(6, 5),
            GridPoint(6, 6),
            GridPoint(5, 6)
        )
        val result = SnakeEngine.step(
            snake = snake,
            direction = Direction.DOWN,
            food = GridPoint(0, 0),
            mode = GameMode.CLASSIC
        )
        assertTrue(result is StepResult.Moved)
        assertEquals(GridPoint(5, 6), (result as StepResult.Moved).snake.first())
    }

    @Test
    fun `colliding with own body ends run`() {
        val snake = listOf(
            GridPoint(5, 5),
            GridPoint(6, 5),
            GridPoint(6, 6),
            GridPoint(5, 6),
            GridPoint(4, 6)
        )
        val result = SnakeEngine.step(
            snake = snake,
            direction = Direction.DOWN,
            food = GridPoint(0, 0),
            mode = GameMode.CLASSIC
        )
        assertTrue(result is StepResult.Collision)
    }

    @Test
    fun `speed level scales smoothly and respects cap`() {
        assertEquals(1, SnakeEngine.speedLevelForScore(0))
        assertEquals(2, SnakeEngine.speedLevelForScore(40))
        assertEquals(SnakeEngine.MAX_SPEED_LEVEL, SnakeEngine.speedLevelForScore(1000))
        assertTrue(SnakeEngine.tickDelayMillis(1) > SnakeEngine.tickDelayMillis(10))
    }
}

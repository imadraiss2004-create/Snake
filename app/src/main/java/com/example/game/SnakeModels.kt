package com.example.game

import com.example.data.ScoreRecord

data class GridPoint(val x: Int, val y: Int)

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOppositeOf(other: Direction): Boolean =
        (this == UP && other == DOWN) ||
            (this == DOWN && other == UP) ||
            (this == LEFT && other == RIGHT) ||
            (this == RIGHT && other == LEFT)
}

enum class GameMode(val storageKey: String) {
    CLASSIC("CLASSIC"),
    WRAP_AROUND("WRAP_AROUND");

    fun toggled(): GameMode = if (this == CLASSIC) WRAP_AROUND else CLASSIC

    companion object {
        fun fromStorageKey(key: String): GameMode =
            entries.firstOrNull { it.storageKey == key } ?: CLASSIC
    }
}

enum class GameStatus {
    READY,
    PLAYING,
    PAUSED,
    DYING,
    GAME_OVER
}

enum class ScreenRoute {
    CONSOLE,
    SCORES
}

enum class ScoreFilter {
    ALL,
    CLASSIC,
    WRAP_AROUND
}

enum class ScoreSort {
    TOP,
    RECENT
}

enum class GameFeedbackEvent {
    FRUIT_EATEN,
    CRASHED
}

data class GameUiState(
    val gridSize: Int = SnakeEngine.GRID_SIZE,
    val snake: List<GridPoint> = SnakeEngine.initialSnake(),
    val food: GridPoint? = GridPoint(13, 9),
    val direction: Direction = Direction.RIGHT,
    val mode: GameMode = GameMode.CLASSIC,
    val status: GameStatus = GameStatus.READY,
    val score: Int = 0,
    val classicBest: Int = 0,
    val wrapBest: Int = 0,
    val speedLevel: Int = 1,
    val isNewBest: Boolean = false,
    val isPerfectBoard: Boolean = false,
    val dyingFlashVisible: Boolean = true,
    val elapsedSeconds: Int = 0,
    val pendingModeSwitch: GameMode? = null
) {
    val currentModeBest: Int
        get() = if (mode == GameMode.CLASSIC) classicBest else wrapBest
}

data class HighScoresUiState(
    val classicBest: Int = 0,
    val wrapBest: Int = 0,
    val totalRuns: Int = 0,
    val maxSnakeLength: Int = 0,
    val selectedFilter: ScoreFilter = ScoreFilter.ALL,
    val selectedSort: ScoreSort = ScoreSort.TOP,
    val displayedRecords: List<ScoreRecord> = emptyList(),
    val showClearConfirmDialog: Boolean = false
)

package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ScoreRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SnakeGameViewModel(
    private val repository: ScoreRepository
) : ViewModel() {

    private val _currentScreen = MutableStateFlow(ScreenRoute.CONSOLE)
    val currentScreen: StateFlow<ScreenRoute> = _currentScreen.asStateFlow()

    private val _gameState = MutableStateFlow(
        GameUiState(
            snake = SnakeEngine.initialSnake(),
            food = SnakeEngine.initialFood()
        )
    )
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    private val _feedbackEvents = MutableSharedFlow<GameFeedbackEvent>(extraBufferCapacity = 8)
    val feedbackEvents: SharedFlow<GameFeedbackEvent> = _feedbackEvents.asSharedFlow()

    private val selectedFilter = MutableStateFlow(ScoreFilter.ALL)
    private val selectedSort = MutableStateFlow(ScoreSort.TOP)
    private val showClearDialog = MutableStateFlow(false)

    private val statsFlow = combine(
        repository.classicBestScore,
        repository.wrapBestScore,
        repository.totalRuns,
        repository.maxSnakeLength
    ) { classicBest, wrapBest, totalRuns, maxLen ->
        StatsSnapshot(
            classicBest = classicBest,
            wrapBest = wrapBest,
            totalRuns = totalRuns,
            maxSnakeLength = maxLen
        )
    }

    private val filterControlsFlow = combine(
        selectedFilter,
        selectedSort,
        showClearDialog
    ) { filter, sort, showDialog ->
        FilterSnapshot(filter = filter, sort = sort, showClearDialog = showDialog)
    }

    val highScoresState: StateFlow<HighScoresUiState> = combine(
        statsFlow,
        repository.topScores,
        repository.recentScores,
        filterControlsFlow
    ) { stats, topRecords, recentRecords, controls ->
        val source = when (controls.sort) {
            ScoreSort.TOP -> topRecords
            ScoreSort.RECENT -> recentRecords
        }
        val filtered = when (controls.filter) {
            ScoreFilter.ALL -> source
            ScoreFilter.CLASSIC -> source.filter { it.mode == GameMode.CLASSIC.storageKey }
            ScoreFilter.WRAP_AROUND -> source.filter { it.mode == GameMode.WRAP_AROUND.storageKey }
        }
        HighScoresUiState(
            classicBest = stats.classicBest,
            wrapBest = stats.wrapBest,
            totalRuns = stats.totalRuns,
            maxSnakeLength = stats.maxSnakeLength,
            selectedFilter = controls.filter,
            selectedSort = controls.sort,
            displayedRecords = filtered,
            showClearConfirmDialog = controls.showClearDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HighScoresUiState()
    )

    private val directionQueue = ArrayDeque<Direction>(2)
    private var gameLoopJob: Job? = null
    private var deathFlashJob: Job? = null
    private var activePlayMillis: Long = 0L

    init {
        viewModelScope.launch {
            combine(
                repository.classicBestScore,
                repository.wrapBestScore
            ) { classicBest, wrapBest -> classicBest to wrapBest }
                .collect { (classicBest, wrapBest) ->
                    _gameState.update { state ->
                        state.copy(
                            classicBest = classicBest,
                            wrapBest = wrapBest
                        )
                    }
                }
        }
    }

    fun onDirectionPress(direction: Direction) {
        val current = _gameState.value
        when (current.status) {
            GameStatus.READY -> {
                startNewRun(initialQueuedDirection = direction)
            }
            GameStatus.PLAYING -> {
                enqueueDirection(direction, current.direction)
            }
            GameStatus.PAUSED, GameStatus.DYING, GameStatus.GAME_OVER -> Unit
        }
    }

    fun onStartOrPausePress() {
        when (_gameState.value.status) {
            GameStatus.READY -> startNewRun()
            GameStatus.PLAYING -> pauseGame()
            GameStatus.PAUSED -> resumeGame()
            GameStatus.GAME_OVER -> startNewRun()
            GameStatus.DYING -> Unit
        }
    }

    fun onRestartPress() {
        startNewRun()
    }

    fun onModeTogglePress() {
        val current = _gameState.value
        val nextMode = current.mode.toggled()
        when (current.status) {
            GameStatus.READY, GameStatus.GAME_OVER -> {
                resetToReady(nextMode)
            }
            GameStatus.PLAYING, GameStatus.PAUSED -> {
                pauseGame()
                _gameState.update { it.copy(pendingModeSwitch = nextMode) }
            }
            GameStatus.DYING -> Unit
        }
    }

    fun confirmModeSwitch() {
        val targetMode = _gameState.value.pendingModeSwitch ?: return
        resetToReady(targetMode)
    }

    fun dismissModeSwitch() {
        _gameState.update { it.copy(pendingModeSwitch = null) }
    }

    fun pauseIfPlaying() {
        if (_gameState.value.status == GameStatus.PLAYING) {
            pauseGame()
        }
    }

    fun openScores() {
        pauseIfPlaying()
        _currentScreen.value = ScreenRoute.SCORES
    }

    fun closeScores() {
        showClearDialog.value = false
        _currentScreen.value = ScreenRoute.CONSOLE
    }

    fun setScoreFilter(filter: ScoreFilter) {
        selectedFilter.value = filter
    }

    fun setScoreSort(sort: ScoreSort) {
        selectedSort.value = sort
    }

    fun requestClearScores() {
        showClearDialog.value = true
    }

    fun dismissClearScores() {
        showClearDialog.value = false
    }

    fun confirmClearScores() {
        showClearDialog.value = false
        viewModelScope.launch {
            repository.clearAllScores()
        }
    }

    private fun resetToReady(mode: GameMode) {
        stopLoops()
        directionQueue.clear()
        activePlayMillis = 0L
        val initialSnake = SnakeEngine.initialSnake()
        _gameState.update { state ->
            state.copy(
                snake = initialSnake,
                food = SnakeEngine.initialFood(),
                direction = Direction.RIGHT,
                mode = mode,
                status = GameStatus.READY,
                score = 0,
                speedLevel = 1,
                isNewBest = false,
                isPerfectBoard = false,
                dyingFlashVisible = true,
                elapsedSeconds = 0,
                pendingModeSwitch = null
            )
        }
    }

    private fun startNewRun(initialQueuedDirection: Direction? = null) {
        stopLoops()
        directionQueue.clear()
        activePlayMillis = 0L

        val initialSnake = SnakeEngine.initialSnake()
        val initialDirection = Direction.RIGHT
        if (initialQueuedDirection != null &&
            initialQueuedDirection != initialDirection &&
            !initialQueuedDirection.isOppositeOf(initialDirection)
        ) {
            directionQueue.addLast(initialQueuedDirection)
        }

        _gameState.update { state ->
            state.copy(
                snake = initialSnake,
                food = SnakeEngine.spawnFood(initialSnake) ?: SnakeEngine.initialFood(),
                direction = initialDirection,
                status = GameStatus.PLAYING,
                score = 0,
                speedLevel = 1,
                isNewBest = false,
                isPerfectBoard = false,
                dyingFlashVisible = true,
                elapsedSeconds = 0,
                pendingModeSwitch = null
            )
        }
        startTickLoop()
    }

    private fun pauseGame() {
        gameLoopJob?.cancel()
        gameLoopJob = null
        _gameState.update { state ->
            if (state.status == GameStatus.PLAYING) {
                state.copy(status = GameStatus.PAUSED)
            } else {
                state
            }
        }
    }

    private fun resumeGame() {
        if (_gameState.value.status != GameStatus.PAUSED) return
        _gameState.update { it.copy(status = GameStatus.PLAYING, pendingModeSwitch = null) }
        startTickLoop()
    }

    private fun enqueueDirection(newDirection: Direction, currentDirection: Direction) {
        if (directionQueue.size >= 2) return
        val reference = directionQueue.lastOrNull() ?: currentDirection
        if (newDirection == reference || newDirection.isOppositeOf(reference)) return
        directionQueue.addLast(newDirection)
    }

    private fun startTickLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                val state = _gameState.value
                if (state.status != GameStatus.PLAYING) break

                val tickMs = SnakeEngine.tickDelayMillis(state.speedLevel)
                delay(tickMs)

                val latest = _gameState.value
                if (latest.status != GameStatus.PLAYING) break

                activePlayMillis += tickMs
                val nextDirection = if (directionQueue.isNotEmpty()) {
                    directionQueue.removeFirst()
                } else {
                    latest.direction
                }

                when (
                    val result = SnakeEngine.step(
                        snake = latest.snake,
                        direction = nextDirection,
                        food = latest.food,
                        mode = latest.mode,
                        gridSize = latest.gridSize
                    )
                ) {
                    is StepResult.Moved -> {
                        val nextScore = if (result.ateFood) {
                            latest.score + SnakeEngine.POINTS_PER_FRUIT
                        } else {
                            latest.score
                        }
                        val nextSpeed = SnakeEngine.speedLevelForScore(nextScore)
                        if (result.ateFood) {
                            _feedbackEvents.tryEmit(GameFeedbackEvent.FRUIT_EATEN)
                        }
                        _gameState.update {
                            it.copy(
                                snake = result.snake,
                                food = result.food,
                                direction = nextDirection,
                                score = nextScore,
                                speedLevel = nextSpeed,
                                elapsedSeconds = (activePlayMillis / 1_000L).toInt()
                            )
                        }
                    }

                    is StepResult.BoardCleared -> {
                        val finalScore = latest.score + SnakeEngine.POINTS_PER_FRUIT
                        val finalDuration = (activePlayMillis / 1_000L).toInt().coerceAtLeast(1)
                        val isNewBest = finalScore > latest.currentModeBest
                        _feedbackEvents.tryEmit(GameFeedbackEvent.FRUIT_EATEN)
                        _gameState.update {
                            it.copy(
                                snake = result.snake,
                                food = null,
                                direction = nextDirection,
                                score = finalScore,
                                speedLevel = SnakeEngine.MAX_SPEED_LEVEL,
                                status = GameStatus.GAME_OVER,
                                isNewBest = isNewBest,
                                isPerfectBoard = true,
                                elapsedSeconds = finalDuration
                            )
                        }
                        persistRun(
                            mode = latest.mode,
                            score = finalScore,
                            snakeLength = result.snake.size,
                            durationSeconds = finalDuration
                        )
                        break
                    }

                    StepResult.Collision -> {
                        triggerCollisionSequence(
                            finalMode = latest.mode,
                            finalScore = latest.score,
                            previousBest = latest.currentModeBest,
                            finalLength = latest.snake.size,
                            finalDuration = (activePlayMillis / 1_000L).toInt().coerceAtLeast(1)
                        )
                        break
                    }
                }
            }
        }
    }

    private fun triggerCollisionSequence(
        finalMode: GameMode,
        finalScore: Int,
        previousBest: Int,
        finalLength: Int,
        finalDuration: Int
    ) {
        directionQueue.clear()
        _feedbackEvents.tryEmit(GameFeedbackEvent.CRASHED)
        val isNewBest = finalScore > 0 && finalScore > previousBest

        deathFlashJob?.cancel()
        deathFlashJob = viewModelScope.launch {
            _gameState.update {
                it.copy(
                    status = GameStatus.DYING,
                    dyingFlashVisible = false,
                    elapsedSeconds = finalDuration
                )
            }
            repeat(5) { stepIndex ->
                delay(110L)
                _gameState.update { it.copy(dyingFlashVisible = stepIndex % 2 == 0) }
            }
            _gameState.update {
                it.copy(
                    status = GameStatus.GAME_OVER,
                    dyingFlashVisible = true,
                    isNewBest = isNewBest
                )
            }
            persistRun(
                mode = finalMode,
                score = finalScore,
                snakeLength = finalLength,
                durationSeconds = finalDuration
            )
        }
    }

    private fun persistRun(
        mode: GameMode,
        score: Int,
        snakeLength: Int,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            repository.saveRun(
                mode = mode,
                score = score,
                snakeLength = snakeLength,
                durationSeconds = durationSeconds
            )
        }
    }

    private fun stopLoops() {
        gameLoopJob?.cancel()
        gameLoopJob = null
        deathFlashJob?.cancel()
        deathFlashJob = null
    }

    override fun onCleared() {
        stopLoops()
        super.onCleared()
    }

    private data class StatsSnapshot(
        val classicBest: Int,
        val wrapBest: Int,
        val totalRuns: Int,
        val maxSnakeLength: Int
    )

    private data class FilterSnapshot(
        val filter: ScoreFilter,
        val sort: ScoreSort,
        val showClearDialog: Boolean
    )

    companion object {
        fun factory(repository: ScoreRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(SnakeGameViewModel::class.java)) {
                        return SnakeGameViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
    }
}

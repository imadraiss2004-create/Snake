package com.example.data

import com.example.game.GameMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ScoreRepository {
    val topScores: Flow<List<ScoreRecord>>
    val recentScores: Flow<List<ScoreRecord>>
    val classicBestScore: Flow<Int>
    val wrapBestScore: Flow<Int>
    val totalRuns: Flow<Int>
    val maxSnakeLength: Flow<Int>

    suspend fun saveRun(
        mode: GameMode,
        score: Int,
        snakeLength: Int,
        durationSeconds: Int
    )

    suspend fun clearAllScores()
}

class RoomScoreRepository(
    private val scoreDao: ScoreDao
) : ScoreRepository {

    override val topScores: Flow<List<ScoreRecord>> = scoreDao.observeTopScores()

    override val recentScores: Flow<List<ScoreRecord>> = scoreDao.observeRecentScores()

    override val classicBestScore: Flow<Int> =
        scoreDao.observeBestScoreForMode(GameMode.CLASSIC.storageKey).map { it ?: 0 }

    override val wrapBestScore: Flow<Int> =
        scoreDao.observeBestScoreForMode(GameMode.WRAP_AROUND.storageKey).map { it ?: 0 }

    override val totalRuns: Flow<Int> = scoreDao.observeTotalRuns()

    override val maxSnakeLength: Flow<Int> =
        scoreDao.observeMaxSnakeLength().map { it ?: 0 }

    override suspend fun saveRun(
        mode: GameMode,
        score: Int,
        snakeLength: Int,
        durationSeconds: Int
    ) {
        scoreDao.insert(
            ScoreRecord(
                mode = mode.storageKey,
                score = score,
                snakeLength = snakeLength,
                durationSeconds = durationSeconds,
                playedAtMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun clearAllScores() {
        scoreDao.clearAll()
    }
}

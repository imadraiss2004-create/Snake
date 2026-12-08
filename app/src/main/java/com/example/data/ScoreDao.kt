package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {
    @Query("SELECT * FROM score_records ORDER BY score DESC, playedAtMillis DESC LIMIT 50")
    fun observeTopScores(): Flow<List<ScoreRecord>>

    @Query("SELECT * FROM score_records ORDER BY playedAtMillis DESC LIMIT 50")
    fun observeRecentScores(): Flow<List<ScoreRecord>>

    @Query("SELECT MAX(score) FROM score_records WHERE mode = :mode")
    fun observeBestScoreForMode(mode: String): Flow<Int?>

    @Query("SELECT COUNT(*) FROM score_records")
    fun observeTotalRuns(): Flow<Int>

    @Query("SELECT MAX(snakeLength) FROM score_records")
    fun observeMaxSnakeLength(): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ScoreRecord)

    @Query("DELETE FROM score_records")
    suspend fun clearAll()
}

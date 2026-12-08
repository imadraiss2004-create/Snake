package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "score_records")
data class ScoreRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mode: String,
    val score: Int,
    val snakeLength: Int,
    val durationSeconds: Int,
    val playedAtMillis: Long = System.currentTimeMillis()
)

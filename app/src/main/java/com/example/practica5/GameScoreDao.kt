package com.example.practica5

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameScoreDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: GameScore)

    @Query("SELECT * FROM game_scores ORDER BY timestamp DESC")
    fun getAllScores(): Flow<List<GameScore>>
}
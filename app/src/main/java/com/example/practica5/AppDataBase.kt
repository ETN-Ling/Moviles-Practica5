package com.example.practica5

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Database(entities = [GameScore::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameScoreDao(): GameScoreDao
}
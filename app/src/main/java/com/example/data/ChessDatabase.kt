package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "game_records")
data class GameRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val difficultyId: Int,
    val playerIsWhite: Boolean,
    val result: String, // WIN, LOSS, DRAW
    val finalScore: Int,
    val accuracyPercent: Int,
    val bestMoves: Int,
    val goodMoves: Int,
    val inaccuracyMoves: Int,
    val mistakeMoves: Int,
    val blunderMoves: Int,
    val missedOpportunitiesCount: Int,
    val totalPlayerMoves: Int
)

@Entity(tableName = "puzzle_progress")
data class PuzzleProgressEntity(
    @PrimaryKey val puzzleId: String,
    val solved: Boolean,
    val solvedWithoutHint: Boolean,
    val bestPoints: Int,
    val attempts: Int,
    val solvedAt: Long = System.currentTimeMillis()
)

@Dao
interface ChessDao {
    @Query("SELECT * FROM game_records ORDER BY timestamp DESC")
    fun getAllGameRecords(): Flow<List<GameRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGameRecord(record: GameRecordEntity)

    @Query("DELETE FROM game_records")
    suspend fun clearGameRecords()

    @Query("SELECT * FROM puzzle_progress")
    fun getAllPuzzleProgress(): Flow<List<PuzzleProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPuzzleProgress(progress: PuzzleProgressEntity)
}

@Database(
    entities = [GameRecordEntity::class, PuzzleProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ChessDatabase : RoomDatabase() {
    abstract fun chessDao(): ChessDao

    companion object {
        @Volatile
        private var INSTANCE: ChessDatabase? = null

        fun getInstance(context: Context): ChessDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChessDatabase::class.java,
                    "shatranj_amuz.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

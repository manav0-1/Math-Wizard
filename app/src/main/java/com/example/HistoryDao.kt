package com.example

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_table ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<HistoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: HistoryItem)

    @Query("DELETE FROM history_table")
    suspend fun clearHistory()

    @Query("DELETE FROM history_table WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("SELECT * FROM saved_formulas ORDER BY timestamp DESC")
    fun getSavedFormulas(): Flow<List<SavedFormula>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedFormula(formula: SavedFormula)

    @Query("DELETE FROM saved_formulas WHERE id = :id")
    suspend fun deleteSavedFormulaById(id: Long)
}

package com.example

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_table")
data class HistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val expression: String,
    val result: String,
    val type: String, // "standard", "calculus", "graph"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_formulas")
data class SavedFormula(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val formula: String,
    val timestamp: Long = System.currentTimeMillis()
)

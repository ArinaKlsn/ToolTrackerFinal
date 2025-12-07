package com.Arina.tooltrackerfinal

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tool_operations")
data class ToolOperation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val operationType: String,
    val employeeName: String,
    val toolNumber: String,
    val toolType: String,
    val location: String,
    val locationType: String,
    val date: String
)
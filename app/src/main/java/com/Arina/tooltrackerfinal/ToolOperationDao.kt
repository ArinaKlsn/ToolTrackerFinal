package com.Arina.tooltrackerfinal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ToolOperationDao {
    @Insert
    suspend fun insertOperation(operation: ToolOperation)

    @Query("SELECT * FROM tool_operations ORDER BY id DESC")
    fun getAllOperations(): Flow<List<ToolOperation>>
}
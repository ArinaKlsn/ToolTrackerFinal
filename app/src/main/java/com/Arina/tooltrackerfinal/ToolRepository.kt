package com.Arina.tooltrackerfinal

import kotlinx.coroutines.flow.Flow

class ToolRepository(private val toolDao: ToolOperationDao) {

    suspend fun insertOperation(operation: ToolOperation) {
        toolDao.insertOperation(operation)
    }

    fun getAllOperations(): Flow<List<ToolOperation>> {
        return toolDao.getAllOperations()
    }

    suspend fun getAllOperationsOnce(): List<ToolOperation> {
        return toolDao.getAllOperationsOnce()
    }
}
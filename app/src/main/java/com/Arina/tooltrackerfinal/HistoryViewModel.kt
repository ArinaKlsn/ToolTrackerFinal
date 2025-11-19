package com.Arina.tooltrackerfinal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.Flow

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ToolRepository(AppDatabase.getDatabase(application).toolOperationDao())

    val operations: Flow<List<ToolOperation>> = repository.getAllOperations()
}
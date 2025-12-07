package com.Arina.tooltrackerfinal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ToolRepository(AppDatabase.getDatabase(application).toolOperationDao())

    private val _operations = MutableLiveData<List<ToolOperation>>()
    val operations: LiveData<List<ToolOperation>> = _operations

    private val _searchResults = MutableLiveData<List<ToolOperation>>()
    val searchResults: LiveData<List<ToolOperation>> = _searchResults

    private var allOperations: List<ToolOperation> = emptyList()

    init {
        loadOperations()
    }

    private fun loadOperations() {
        CoroutineScope(Dispatchers.IO).launch {
            repository.getAllOperations().collect { operationsList ->
                allOperations = operationsList
                _operations.postValue(operationsList)
            }
        }
    }

    fun searchByToolNumber(toolNumber: String) {
        val results = if (toolNumber.isBlank()) {
            allOperations
        } else {
            allOperations.filter { it.toolNumber.contains(toolNumber, ignoreCase = true) }
        }
        _searchResults.postValue(results)
    }
}
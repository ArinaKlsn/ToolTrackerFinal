package com.Arina.tooltrackerfinal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ToolRepository(AppDatabase.getDatabase(application).toolOperationDao())

    private val _operationStatus = MutableLiveData<String>()
    val operationStatus: LiveData<String> = _operationStatus

    private var hasSyncedOnStartup = false

    fun loadInitialDataFromCloud() {
        if (hasSyncedOnStartup) return

        CoroutineScope(Dispatchers.IO).launch {
            hasSyncedOnStartup = true
            try {
                val cloudOperations = FirebaseSyncService.getAllOperationsFromCloud()

                if (cloudOperations.isNotEmpty()) {
                    var newOperationsCount = 0
                    cloudOperations.forEach { cloudOperation ->
                        val existingOperations = repository.getAllOperationsOnce()
                        val exists = existingOperations.any {
                            it.toolNumber == cloudOperation.toolNumber &&
                                    it.date == cloudOperation.date
                        }

                        if (!exists) {

                            val newOperation = cloudOperation.copy(id = 0)
                            repository.insertOperation(newOperation)
                            newOperationsCount++
                        }
                    }

                    if (newOperationsCount > 0) {
                        _operationStatus.postValue("Загружено $newOperationsCount операций из облака")
                    }
                }
            } catch (e: Exception) {

            }
        }
    }

    fun saveOperation(operation: ToolOperation) {
        CoroutineScope(Dispatchers.IO).launch {
            try {

                repository.insertOperation(operation)
                val apiSuccess = sendToApi(operation)
                val syncSuccess = FirebaseSyncService.syncOperationToCloud(operation)

                val status = buildString {
                    append("Операция сохранена")
                    if (syncSuccess) append(" и синхронизирована")
                }

                _operationStatus.postValue(status)
            } catch (e: Exception) {
                _operationStatus.postValue("Ошибка: ${e.message}")
            }
        }
    }

    private suspend fun sendToApi(operation: ToolOperation): Boolean {
        return try {
            val apiProduct = ApiProduct(
                id = 0,
                title = "Операция: ${operation.operationType}",
                price = 0.0,
                description = "Сотрудник: ${operation.employeeName}, Инструмент: #${operation.toolNumber} ${operation.toolType}, Место: ${operation.location}, Дата: ${operation.date}",
                category = "tool_operations",
                image = ""
            )

            val response = RetrofitClient.fakeStoreApi.addProduct(apiProduct)
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }
}
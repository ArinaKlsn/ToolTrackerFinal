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

    fun saveOperation(operation: ToolOperation) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository.insertOperation(operation)
                val apiSuccess = sendToApi(operation)

                _operationStatus.postValue(
                    if (apiSuccess) "Успешно сохранено и отправлено на API"
                    else " Сохранено локально (ошибка API)"
                )
            } catch (e: Exception) {
                _operationStatus.postValue(" Ошибка сохранения: ${e.message}")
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
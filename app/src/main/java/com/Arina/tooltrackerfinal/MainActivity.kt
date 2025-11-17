package com.Arina.tooltrackerfinal

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        database = AppDatabase.getDatabase(this)


        val issueRadio = findViewById<RadioButton>(R.id.issueRadio)
        val employeeNameEditText = findViewById<EditText>(R.id.employeeNameEditText)
        val toolNumberEditText = findViewById<EditText>(R.id.toolNumberEditText)
        val toolTypeEditText = findViewById<EditText>(R.id.toolTypeEditText)
        val locationEditText = findViewById<EditText>(R.id.locationEditText)
        val executeButton = findViewById<Button>(R.id.executeButton)
        val historyButton = findViewById<Button>(R.id.historyButton)


        executeButton.setOnClickListener {

            val operationType = if (issueRadio.isChecked) "Выдача" else "Возврат"
            val employeeName = employeeNameEditText.text.toString()
            val toolNumber = toolNumberEditText.text.toString()
            val toolType = toolTypeEditText.text.toString()
            val location = locationEditText.text.toString()
            val currentDate = getCurrentDateTime()


            if (employeeName.isEmpty() || toolNumber.isEmpty() || toolType.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            val operation = ToolOperation(
                operationType = operationType,
                employeeName = employeeName,
                toolNumber = toolNumber,
                toolType = toolType,
                location = location,
                date = currentDate
            )


            CoroutineScope(Dispatchers.IO).launch {

                database.toolOperationDao().insertOperation(operation)


                val apiSuccess = sendToApi(operation)


                runOnUiThread {
                    val apiStatus = if (apiSuccess) "Успешно отправлено на API" else "⚠️ Ошибка отправки на API"

                    val message = """
                        $apiStatus
                         Сохранено в локальную БД
                        Тип: $operationType
                        Сотрудник: $employeeName
                        Инструмент: #$toolNumber - $toolType
                        Место: $location
                        Дата: $currentDate
                    """.trimIndent()

                    Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                    clearFields()
                }
            }
        }


        historyButton.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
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


    private fun getCurrentDateTime(): String {
        val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        return formatter.format(Date())
    }


    private fun clearFields() {
        findViewById<EditText>(R.id.employeeNameEditText).text.clear()
        findViewById<EditText>(R.id.toolNumberEditText).text.clear()
        findViewById<EditText>(R.id.toolTypeEditText).text.clear()
        findViewById<EditText>(R.id.locationEditText).text.clear()
    }
}
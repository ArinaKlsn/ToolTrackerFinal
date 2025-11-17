package com.Arina.tooltrackerfinal

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        // Инициализируем базу данных
        database = AppDatabase.getDatabase(this)

        val listView = findViewById<ListView>(R.id.historyListView)

        // Загружаем данные из базы данных в фоновом потоке
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Получаем все операции из БД
                val operations = database.toolOperationDao().getAllOperations()

                // Преобразуем в список строк для отображения
                val operationStrings = operations.map { operation ->
                    " ${operation.operationType} -  ${operation.employeeName}\n" +
                            " #${operation.toolNumber} ${operation.toolType}\n" +
                            " ${operation.location} -  ${operation.date}"
                }

                // Обновляем UI в основном потоке
                runOnUiThread {
                    if (operationStrings.isEmpty()) {
                        // Если нет данных, показываем сообщение
                        val emptyMessage = listOf(" История операций пуста")
                        val adapter = ArrayAdapter(
                            this@HistoryActivity,
                            android.R.layout.simple_list_item_1,
                            emptyMessage
                        )
                        listView.adapter = adapter
                    } else {
                        // Показываем реальные данные из БД
                        val adapter = ArrayAdapter(
                            this@HistoryActivity,
                            android.R.layout.simple_list_item_1,
                            operationStrings
                        )
                        listView.adapter = adapter
                    }
                }

            } catch (e: Exception) {
                // Если произошла ошибка, показываем сообщение об ошибке
                runOnUiThread {
                    val errorMessage = listOf(
                        " Ошибка загрузки данных",
                        "Проверьте подключение к базе данных"
                    )
                    val adapter = ArrayAdapter(
                        this@HistoryActivity,
                        android.R.layout.simple_list_item_1,
                        errorMessage
                    )
                    listView.adapter = adapter
                }
            }
        }
    }
}
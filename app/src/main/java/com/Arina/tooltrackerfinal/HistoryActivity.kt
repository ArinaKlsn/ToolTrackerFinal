package com.Arina.tooltrackerfinal

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var viewModel: HistoryViewModel
    private lateinit var listView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        viewModel = ViewModelProvider(this)[HistoryViewModel::class.java]

        listView = findViewById(R.id.historyListView)

        lifecycleScope.launch {
            viewModel.operations.collect { operations ->
                updateListView(operations)
            }
        }
    }

    private fun updateListView(operations: List<ToolOperation>) {
        val operationStrings = if (operations.isEmpty()) {
            listOf(" История операций пуста")
        } else {
            operations.map { operation ->
                " ${operation.operationType} -  ${operation.employeeName}\n" +
                        " #${operation.toolNumber} ${operation.toolType}\n" +
                        " ${operation.location} -  ${operation.date}"
            }
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            operationStrings
        )
        listView.adapter = adapter
    }
}
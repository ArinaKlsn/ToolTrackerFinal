package com.Arina.tooltrackerfinal

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.SearchView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.Observer

class HistoryActivity : AppCompatActivity() {

    private lateinit var viewModel: HistoryViewModel
    private lateinit var mainViewModel: MainViewModel
    private lateinit var listView: ListView
    private lateinit var searchView: SearchView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        viewModel = ViewModelProvider(this)[HistoryViewModel::class.java]

        listView = findViewById(R.id.historyListView)
        searchView = findViewById(R.id.searchView)

        setupSearchView()
        setupObservers()


    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                viewModel.searchByToolNumber(query)
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                viewModel.searchByToolNumber(newText)
                return true
            }
        })
    }

    private fun setupObservers() {
        viewModel.operations.observe(this, Observer { operations ->
            updateListView(operations, "История операций пуста")
        })

        viewModel.searchResults.observe(this, Observer { results ->
            if (searchView.query.isNotEmpty()) {
                val message = if (results.isEmpty()) {
                    "Инструмент с номером '${searchView.query}' не найден"
                } else {
                    "Найдено ${results.size} операций"
                }
                updateListView(results, message)
            }
        })
    }

    private fun updateListView(operations: List<ToolOperation>, emptyMessage: String) {
        val operationStrings = if (operations.isEmpty()) {
            listOf(emptyMessage)
        } else {
            operations.map { operation ->
                "${operation.operationType} - ${operation.employeeName}\n" +
                        "Инструмент: #${operation.toolNumber} ${operation.toolType}\n" +
                        "Место: ${operation.location} (${operation.locationType}) - ${operation.date}"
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
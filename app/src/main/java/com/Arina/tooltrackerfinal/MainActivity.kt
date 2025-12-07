package com.Arina.tooltrackerfinal

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var issueRadio: RadioButton
    private lateinit var employeeNameEditText: EditText
    private lateinit var toolNumberEditText: EditText
    private lateinit var toolTypeEditText: EditText
    private lateinit var locationTypeSpinner: Spinner
    private lateinit var locationEditText: EditText
    private lateinit var executeButton: Button
    private lateinit var historyButton: Button

    private var selectedLocationType = "объект"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        initializeViews()
        setupLocationTypeSpinner()
        viewModel.loadInitialDataFromCloud()
        viewModel.operationStatus.observe(this) { status ->
            Toast.makeText(this, status, Toast.LENGTH_LONG).show()
        }
        executeButton.setOnClickListener {
            saveOperation()
        }

        historyButton.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }
    }

    private fun initializeViews() {
        issueRadio = findViewById(R.id.issueRadio)
        employeeNameEditText = findViewById(R.id.employeeNameEditText)
        toolNumberEditText = findViewById(R.id.toolNumberEditText)
        toolTypeEditText = findViewById(R.id.toolTypeEditText)
        locationTypeSpinner = findViewById(R.id.locationTypeSpinner)
        locationEditText = findViewById(R.id.locationEditText)
        executeButton = findViewById(R.id.executeButton)
        historyButton = findViewById(R.id.historyButton)
    }

    private fun setupLocationTypeSpinner() {
        val locationTypes = arrayOf("объект", "склад", "ремонт")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locationTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        locationTypeSpinner.adapter = adapter

        locationTypeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                selectedLocationType = locationTypes[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedLocationType = "объект"
            }
        }
    }

    private fun saveOperation() {
        val operationType = if (issueRadio.isChecked) "Выдача" else "Возврат"
        val employeeName = employeeNameEditText.text.toString()
        val toolNumber = toolNumberEditText.text.toString()
        val toolType = toolTypeEditText.text.toString()
        val location = locationEditText.text.toString()
        val currentDate = getCurrentDateTime()
        if (employeeName.isEmpty() || toolNumber.isEmpty() || toolType.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show()
            return
        }
        val operation = ToolOperation(
            operationType = operationType,
            employeeName = employeeName,
            toolNumber = toolNumber,
            toolType = toolType,
            location = location,
            locationType = selectedLocationType,
            date = currentDate
        )
        viewModel.saveOperation(operation)
        clearFields()
    }

    private fun getCurrentDateTime(): String {
        val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        formatter.timeZone = TimeZone.getTimeZone("Europe/Moscow")
        return formatter.format(Date())
    }

    private fun clearFields() {
        employeeNameEditText.text.clear()
        toolNumberEditText.text.clear()
        toolTypeEditText.text.clear()
        locationEditText.text.clear()
        locationTypeSpinner.setSelection(0)
    }
}
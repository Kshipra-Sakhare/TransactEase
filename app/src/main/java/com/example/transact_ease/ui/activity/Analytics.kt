package com.example.transact_ease.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class Analytics : AppCompatActivity() {
    private lateinit var timePeriodSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Set the content view
        setContentView(com.example.transact_ease.R.layout.activity_analytics)

        // Set up window insets listener
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(com.example.transact_ease.R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        timePeriodSpinner = findViewById(R.id.time_period_spinner)

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = ArrayAdapter.createFromResource(
            this,
            com.example.transact_ease.R.array.time_periods,
            android.R.layout.simple_spinner_item
        ).apply {
            // Specify the layout to use when the list of choices appears
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // Apply the adapter to the spinner
        timePeriodSpinner.adapter = adapter

        // Set up a listener to handle selection
        timePeriodSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // Handle item selection
                val selectedPeriod = parent.getItemAtPosition(position).toString()

                // Update analytics based on selected time period
                when (selectedPeriod) {
                    "Daily" -> loadDailyAnalytics()
                    "Weekly" -> loadWeeklyAnalytics()
                    "Monthly" -> loadMonthlyAnalytics()
                    "Yearly" -> loadYearlyAnalytics()
                }

                // Optional: Show a toast to confirm selection
                Toast.makeText(this@Analytics, "Selected: $selectedPeriod", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: Handle case where nothing is selected
            }
        }
    }

    // Placeholder methods for loading different analytics
    private fun loadDailyAnalytics() {
        // Implement daily analytics loading logic
    }

    private fun loadWeeklyAnalytics() {
        // Implement weekly analytics loading logic
    }

    private fun loadMonthlyAnalytics() {
        // Implement monthly analytics loading logic
    }

    private fun loadYearlyAnalytics() {
        // Implement yearly analytics loading logic
    }
}
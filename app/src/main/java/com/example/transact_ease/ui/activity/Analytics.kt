package com.example.transact_ease.ui.activity

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import java.util.Calendar

class Analytics : AppCompatActivity() {
    private lateinit var timePeriodSpinner: Spinner
    private lateinit var pieChart: PieChart
    private lateinit var calendarButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_analytics)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize views
        pieChart = findViewById(R.id.pieChart)
        setupPieChart()

        // Initialize calendar button
        calendarButton = findViewById(R.id.calendarButton)
        calendarButton.setOnClickListener {
            showDatePicker()
        }
    }

    private fun showDatePicker() {
        // Get Current Date
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val date=findViewById<TextView>(R.id.selectedDate)

        DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                // Handle the selected date
                val selectedDate = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                date.setText(selectedDate)
                Toast.makeText(this, "Selected Date: $selectedDate", Toast.LENGTH_SHORT).show()

                // Here you can add logic to update your analytics based on selected date
                loadAnalyticsForDate(selectedYear, selectedMonth, selectedDay)
            },
            year,
            month,
            day
        ).show()
    }

    private fun loadAnalyticsForDate(year: Int, month: Int, day: Int) {
        // Implement your analytics loading logic for the specific date
        // This method will be called when a date is selected
    }

    private fun setupPieChart() {
        pieChart.apply {
            isDrawHoleEnabled = true
            setUsePercentValues(true)
            setEntryLabelTextSize(12f)
            setEntryLabelColor(Color.BLACK)
            centerText = "Transaction Analysis"
            setCenterTextSize(20f)
            description.isEnabled = false
            legend.isEnabled = true
            legend.textSize = 12f
            legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        }
    }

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
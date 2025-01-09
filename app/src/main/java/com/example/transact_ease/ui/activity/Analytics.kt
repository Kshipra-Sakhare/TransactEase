package com.example.transact_ease.ui.activity

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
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
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import java.util.Calendar

class Analytics : AppCompatActivity() {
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

        val date = findViewById<TextView>(R.id.selectedDate)

        date.text ="Today"

        // Initialize views
        pieChart = findViewById(R.id.pieChart)
        setupPieChart()
//        loadPieChartData()
        loadSamplePieChartData()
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
        val date = findViewById<TextView>(R.id.selectedDate)

        // Get the current date in milliseconds
        val today = calendar.timeInMillis

        // Create DatePickerDialog
        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                // Handle the selected date
                val selectedDate = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                date.text = selectedDate
//                Toast.makeText(this, "Selected Date: $selectedDate", Toast.LENGTH_SHORT).show()

                loadAnalyticsForDate(selectedYear, selectedMonth, selectedDay)
            },
            year,
            month,
            day
        )

        // Set max date to today (disable future dates)
        datePickerDialog.datePicker.maxDate = today

        // Show the dialog
        datePickerDialog.show()
    }


    private fun loadAnalyticsForDate(year: Int, month: Int, day: Int) {
        // Placeholder for loading analytics based on the selected date
    }
    private fun loadSamplePieChartData() {
        val entries = listOf(
            PieEntry(17f, "Cash"),
            PieEntry(17f, "UPI/QR"),
            PieEntry(17f, "IzzyPay\n Smartcard"),
            PieEntry(17f, "IzzyPay QR"),
            PieEntry(17f, "NFC"),
            PieEntry(17f, "Credit/\nDebit Card")
        )



        // Define colors for the pie chart
        val colors = listOf(
            Color.parseColor("#4b69a1"),
            Color.parseColor("#6c7eae"),
            Color.parseColor("#8a9ac1"),
            Color.parseColor("#3d72aa"),
            Color.parseColor("#2a4e76"),
            Color.parseColor("#547fa4")
        )

        // Setup dataset with colors and properties
        val dataSet = PieDataSet(entries, "Payment Methods").apply {
            this.colors = colors
            sliceSpace = 3f // Space between slices
            valueTextSize = 12f
            valueTextColor = Color.BLACK
        }

        // Create PieData object and disable value drawing by default
        val data = PieData(dataSet).apply {
            setDrawValues(false) // Hide values initially
        }

        // Set data to the pie chart and refresh it
        pieChart.data = data
        pieChart.invalidate()
    }

    private fun setupPieChart() {
        pieChart.apply {
            isDrawHoleEnabled = true
            setUsePercentValues(true)
            setEntryLabelTextSize(15f)
            setEntryLabelColor(Color.BLACK)
            setCenterTextSize(17f)
            setCenterTextOffset(5f, 5f)
            description.isEnabled = false
            legend.isEnabled = true
            legend.textSize = 12f
            legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER

            // Add value selection listener with proper casting
            setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: Entry?, h: Highlight?) {
                    if (e is PieEntry) { // Cast Entry to PieEntry
                        try {
                            val label = e.label // Access label from PieEntry
                            val value = e.value // Access value from PieEntry

                            centerText = "Selected: $label\nValue: ${value.toInt()}"

                            // Show a Toast with details
//                            Toast.makeText(
//                                this@Analytics,
//                                "Selected: $label\nValue: ${value.toInt()}",
//                                Toast.LENGTH_SHORT
//                            ).show()
                        } catch (ex: Exception) {
                            // Handle any unexpected issues
                            Toast.makeText(this@Analytics, "Error: ${ex.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                override fun onNothingSelected() {
                    // No action needed when no section is selected
//                    Toast.makeText(this@Analytics, "Nothing Selected", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }


    private fun loadPieChartData() {
        // Create entries for the pie chart
        val entries = listOf(
            PieEntry(1f, "Cash"),
            PieEntry(1f, "UPI/QR"),
            PieEntry(1f, "IzzyPay Smartcard"),
            PieEntry(1f, "IzzyPay QR"),
            PieEntry(1f, "NFC"),
            PieEntry(1f, "Credit/Debit Card")
        )

        // Define colors
        val colors = listOf(
            Color.parseColor("#4b69a1"), // Cash
            Color.parseColor("#6c7eae"), // UPI/QR
            Color.parseColor("#8a9ac1"), // IzzyPay Smartcard
            Color.parseColor("#3d72aa"), // IzzyPay QR
            Color.parseColor("#2a4e76"), // NFC
            Color.parseColor("#6c8aaf")  // Credit/Debit Card
        )

        // Create dataset and style it
        val dataSet = PieDataSet(entries, "Payment Methods")
        dataSet.colors = colors
        dataSet.sliceSpace = 2f

        // Create pie data and set it to the chart
        val pieData = PieData(dataSet)
        pieData.setValueTextSize(12f)
        pieData.setValueTextColor(Color.WHITE)

        pieChart.data = pieData
        pieChart.invalidate() // Refresh the chart
    }
}

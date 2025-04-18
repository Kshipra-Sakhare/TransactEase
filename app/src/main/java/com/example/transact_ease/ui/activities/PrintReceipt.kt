package com.example.transact_ease.ui.activities

import AmountRangeFilter
import DateRangeFilter
import FilterList
import FilterValue
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.TimeZone
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.TransactionSummary.Transaction
import com.example.transact_ease.ui.adapters.TransactionAdapter
import com.example.transact_ease.utils.TransactionHelper.searchTransaction
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class PrintReceipt : AppCompatActivity() {

    private lateinit var transactionAdapter: TransactionAdapter
    private val transactionList = mutableListOf<Transaction>()
    private lateinit var fromDateTime: String
    private lateinit var toDateTime: String
    val TAG = "TransactEase"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_print_recipt)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        fromDateTime = LocalDateTime.now().with(LocalTime.MIDNIGHT).format(formatter)
        toDateTime = LocalDateTime.now().format(formatter)

        val fromDateButton = findViewById<Button>(R.id.fromDateButton)
        val toDateButton = findViewById<Button>(R.id.toDateButton)

        // Date Picker
        var fromDate = ""
        var toDate = ""

        fromDateButton.setOnClickListener {
            pickDateTime { selectedDateTime ->
                fromDate = selectedDateTime
                fromDateButton.text = selectedDateTime
            }
        }

        toDateButton.setOnClickListener {
            pickDateTime { selectedDateTime ->
                toDate = selectedDateTime
                toDateButton.text = selectedDateTime
            }
        }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) {transactionId ->
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionId",transactionId)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        // Load all transactions by default
        searchTransaction(
            this,
            customerRefIdClass = FilterValue(filterApplied = false, value = ""),
            transactionIdClass = FilterValue(filterApplied = false, value = ""),
            transactionDateClass = DateRangeFilter(filterApplied = false, fromValue = "2025-01-22T23:36:30.162281", toValue = "2025-02-25T23:36:30.162281"),
            transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
            transactionStatusClass = FilterValue(filterApplied = false, value = ""),
            paymentModeClass = FilterList(filterApplied = false, values = listOf("IzzyPaySmartCard")),
            debitCreditClass = FilterValue(filterApplied = false, value = ""),
            transactionList = transactionList,  // Pass your list
            transactionAdapter = transactionAdapter // Pass your adapter
        )

        val search_receipt = findViewById<Button>(R.id.search_receipt)
        search_receipt.setOnClickListener {
            searchTransaction(
                this,
                customerRefIdClass = FilterValue(filterApplied = false, value = ""),
                transactionIdClass = FilterValue(filterApplied = false, value = ""),
                transactionDateClass = DateRangeFilter(
                    filterApplied = fromDate.isNotEmpty() || toDate.isNotEmpty(),
                    fromValue = fromDate.ifEmpty { fromDateTime },
                    toValue = toDate.ifEmpty { toDateTime }
                ),
                transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
                transactionStatusClass = FilterValue(filterApplied = false, value = ""),
                paymentModeClass = FilterList(filterApplied = false, values = listOf("IzzyPaySmartCard")),
                debitCreditClass = FilterValue(filterApplied = false, value = ""),
                transactionList = transactionList,  // Pass your list
                transactionAdapter = transactionAdapter // Pass your adapter
            )
        }

    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@PrintReceipt, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
    private fun pickDateTime(onDateTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)
                val timePickerDialog = TimePickerDialog(
                    this,
                    { _, hour, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)
                        val formattedDateTime = SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                            Locale.getDefault()
                        ).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }.format(calendar.time)
                        onDateTimeSelected(formattedDateTime)
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                )
                timePickerDialog.show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.datePicker.maxDate = calendar.timeInMillis
        datePickerDialog.show()
    }
}
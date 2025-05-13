package com.example.transact_ease.ui.activities

import AmountRangeFilter
import DateRangeFilter
import FilterList
import FilterValue
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.TimeZone
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.TransactionSummary.Transaction
import com.example.transact_ease.ui.adapters.TransactionAdapter
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.TransactionHelper.searchTransaction
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.TransactionUtils
import com.google.android.material.card.MaterialCardView
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class PrintReceipt : AppCompatActivity() {

    private lateinit var transactionAdapter: TransactionAdapter
    private val transactionList = mutableListOf<Transaction>()
    private lateinit var languageManager: LanguageManager
    private lateinit var currentLanguage: String
    private lateinit var fromDateTime: String
    private lateinit var toDateTime: String

    val TAG = "TransactEase"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_print_recipt)

        // Initialize LanguageManager
        languageManager = LanguageManager(this)
        currentLanguage = languageManager.getLanguageCode()
        Log.d(TAG, "Current language: $currentLanguage")

        // Update UI texts with translations
        updateUITexts()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize date values with current date
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        fromDateTime = LocalDateTime.now().with(LocalTime.MIDNIGHT).format(formatter)
        toDateTime = LocalDateTime.now().format(formatter)

        // Initialize RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) { transactionId, transactionDateTime ->
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionId", transactionId)
            intent.putExtra("transactionDateTime", transactionDateTime)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        // Load default transactions
        loadDefaultTransactions()

        // Set up date buttons
        val fromDateButton = findViewById<Button>(R.id.fromDateButton)
        val toDateButton = findViewById<Button>(R.id.toDateButton)

        // Date variables to store selected dates
        var fromDate = ""
        var toDate = ""

        fromDateButton.setOnClickListener {
            pickDateTime { selectedDateTime ->
                fromDate = selectedDateTime
                // Format the date for display in IST
                val displayDate = TransactionUtils.formatToIST(selectedDateTime)
                fromDateButton.text = displayDate
            }
        }

        toDateButton.setOnClickListener {
            pickDateTime { selectedDateTime ->
                toDate = selectedDateTime
                // Format the date for display in IST
                val displayDate = TransactionUtils.formatToIST(selectedDateTime)
                toDateButton.text = displayDate
            }
        }

        // Apply filters button
        val applyFiltersButton = findViewById<Button>(R.id.applyFiltersButton)
        applyFiltersButton.setOnClickListener {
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
                paymentModeClass = FilterList(filterApplied = false, values = listOf("")),
                debitCreditClass = FilterValue(filterApplied = false, value = ""),
                transactionList = transactionList,
                transactionAdapter = transactionAdapter
            )
        }

        val searchBarCard = findViewById<MaterialCardView>(R.id.searchBarCard)
        val searchView = findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView)

        searchView.isIconified = false
        searchView.clearFocus()

        searchBarCard.setOnClickListener {
            searchView.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(searchView, InputMethodManager.SHOW_IMPLICIT)
        }

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) {
                    searchTransaction(
                        context = this@PrintReceipt,
                        customerRefIdClass = FilterValue(filterApplied = false, value = ""),
                        transactionIdClass = FilterValue(filterApplied = true, value = query),
                        transactionDateClass = DateRangeFilter(filterApplied = false, fromValue = fromDateTime, toValue = toDateTime),
                        transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
                        transactionStatusClass = FilterValue(filterApplied = false, value = ""),
                        paymentModeClass = FilterList(filterApplied = false, values = listOf("")),
                        debitCreditClass = FilterValue(filterApplied = false, value = ""),
                        transactionList = transactionList,
                        transactionAdapter = transactionAdapter
                    )
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(searchView.windowToken, 0)
                } else {
                    Toast.makeText(
                        this@PrintReceipt,
                        LanguageUtils.getString(this@PrintReceipt, "transaction_history.enter_transaction_id"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    loadDefaultTransactions()
                }
                return true
            }
        })

    }

    private fun updateUITexts() {
        // Update main layout texts
        findViewById<Button>(R.id.fromDateButton).text =
            LanguageUtils.getString(this, "transaction_history.from_date")
        findViewById<Button>(R.id.toDateButton).text =
            LanguageUtils.getString(this, "transaction_history.to_date")
        findViewById<Button>(R.id.applyFiltersButton).text =
            LanguageUtils.getString(this, "transaction_history.apply_filters")
        findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView).queryHint =
            LanguageUtils.getString(this, "transaction_history.search_hint")
    }

    private fun loadDefaultTransactions() {
        Log.d("DATETIME", "From Date time: $fromDateTime \nTo Date time: $toDateTime")
        searchTransaction(
            this,
            customerRefIdClass = FilterValue(filterApplied = false, value = ""),
            transactionIdClass = FilterValue(filterApplied = false, value = ""),
            transactionDateClass = DateRangeFilter(filterApplied = true, fromValue = fromDateTime, toValue = toDateTime),
            transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
            transactionStatusClass = FilterValue(filterApplied = false, value = ""),
            paymentModeClass = FilterList(filterApplied = false, values = listOf("")),
            debitCreditClass = FilterValue(filterApplied = false, value = ""),
            transactionList = transactionList,
            transactionAdapter = transactionAdapter
        )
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

    // Helper method to format date for display
    private fun formatDisplayDate(isoDateString: String): String {
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")
            val date = inputFormat.parse(isoDateString)

            val outputFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            return outputFormat.format(date)
        } catch (e: Exception) {
            Log.e(TAG, "Error formatting date: ${e.message}")
            return isoDateString
        }
    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@PrintReceipt, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}